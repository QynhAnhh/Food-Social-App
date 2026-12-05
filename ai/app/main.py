import asyncio
from contextlib import asynccontextmanager
import logging
import os
from secrets import compare_digest
from time import perf_counter
from uuid import uuid4

from fastapi import FastAPI, Request, Response
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from .chatbot_engine import load_engine
from .demo_auth import AuthUnavailable, DemoAccess
from .schemas import ChatRequest, ChatResponse, ErrorResponse, HealthResponse

logger = logging.getLogger(__name__)
INFERENCE_TIMEOUT = 10.0


def error(status, code, message):
    return JSONResponse(status_code=status, content={"code": code, "message": message})


def create_app(engine_loader=load_engine, *, demo_verifier_factory=None):
    @asynccontextmanager
    async def lifespan(api):
        api.state.job = None
        production = os.environ.get("COOKMATE_PRODUCTION") == "1"
        api.state.service_token = os.environ.get("COOKMATE_SERVICE_TOKEN", "")
        api.state.demo_access = DemoAccess(demo_verifier_factory()) if demo_verifier_factory else None
        if production and api.state.demo_access is None and len(api.state.service_token.encode("utf-8")) < 32:
            raise RuntimeError("Production service token missing or too short")
        started = perf_counter()
        try:
            api.state.engine = await asyncio.to_thread(engine_loader)
        except Exception:
            logger.error("CookMate artifact initialization failed")
            if production:
                raise RuntimeError("Production artifacts could not be loaded") from None
            api.state.engine = None
        api.state.load_ms = (perf_counter() - started) * 1000
        try:
            yield
        finally:
            if api.state.job is not None:
                await asyncio.gather(api.state.job, return_exceptions=True)

    api = FastAPI(title="CookMate AI", version="1.0.0", lifespan=lifespan,
                  docs_url=None if demo_verifier_factory else "/docs",
                  redoc_url=None if demo_verifier_factory else "/redoc",
                  openapi_url=None if demo_verifier_factory else "/openapi.json")

    @api.exception_handler(RequestValidationError)
    async def invalid_request(_: Request, __: RequestValidationError):
        return error(422, "invalid_request", "Cần message dạng văn bản từ 1 đến 700 ký tự và session_id hợp lệ nếu có.")

    @api.get("/health", response_model=HealthResponse, responses={503: {"model": HealthResponse}})
    async def health(response: Response):
        ready = api.state.engine is not None
        if not ready:
            response.status_code = 503
        return HealthResponse(status="ok" if ready else "unavailable", ready=ready,
                              model_load_ms=api.state.load_ms)

    @api.post("/api/v1/chat", response_model=ChatResponse,
              responses={status: {"model": ErrorResponse} for status in (401, 404, 422, 429, 500, 503, 504)})
    async def chat(body: ChatRequest, request: Request):
        access = api.state.demo_access
        authorization = request.headers.get("authorization", "")
        user = None
        if access:
            scheme, _, credential = authorization.partition(" ")
            if scheme.lower() != "bearer" or not 1 <= len(credential) <= 8192:
                return error(401, "unauthorized", "Missing or invalid Firebase ID token.")
            if access.auth_busy:
                return error(429, "busy", "Authentication is busy. Try again shortly.")
            access.auth_busy = True
            verification = asyncio.create_task(asyncio.to_thread(access.verify, credential))

            def finish_auth(task):
                access.auth_busy = False
                if not task.cancelled():
                    task.exception()

            verification.add_done_callback(finish_auth)
            try:
                user = await asyncio.shield(verification)
            except AuthUnavailable:
                return error(503, "auth_unavailable", "Authentication is temporarily unavailable.")
            except ValueError:
                return error(401, "unauthorized", "Missing or invalid Firebase ID token.")
        else:
            token = api.state.service_token
            if token and not compare_digest(authorization.encode("utf-8"),
                                            ("Bearer " + token).encode("utf-8")):
                return error(401, "unauthorized", "Missing or invalid service authorization.")
        engine = api.state.engine
        if engine is None:
            return error(503, "not_ready", "Kho dữ liệu chatbot chưa sẵn sàng.")
        job = api.state.job
        if job is not None and not job.done():
            return error(429, "busy", "Chatbot đang xử lý một câu hỏi. Hãy thử lại sau.")
        session = body.session_id
        if session is not None and (session not in engine.sessions
                                    or (access and access.owners.get(session) != user)):
            return error(404, "session_not_found", "Phiên đã hết hoặc không tồn tại. Hãy bắt đầu phiên mới.")
        if access and (retry := access.retry_after(user)):
            response = error(429, "rate_limited", "Demo request limit reached.")
            response.headers["Retry-After"] = str(retry)
            return response
        session = session or uuid4().hex
        job = asyncio.create_task(asyncio.to_thread(engine.chat, body.message, session))
        api.state.job = job

        def consume_failure(task):
            if not task.cancelled():
                task.exception()

        job.add_done_callback(consume_failure)
        try:
            result = await asyncio.wait_for(asyncio.shield(job), timeout=INFERENCE_TIMEOUT)
            if result["status"] == "retrieval_error":
                return error(500, "inference_failed", "Không đọc được dữ liệu để trả lời.")
            if access:
                access.bind(session, user, engine.sessions)
            return ChatResponse(session_id=session, **result)
        except TimeoutError:
            return error(504, "timeout", "Chatbot chưa trả lời trong thời gian cho phép.")
        except Exception:
            logger.error("CookMate inference failed")
            return error(500, "inference_failed", "Không thể xử lý câu hỏi lúc này.")

    return api


app = create_app()

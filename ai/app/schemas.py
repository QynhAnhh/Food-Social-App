from typing import Annotated, Literal
from pydantic import BaseModel, ConfigDict, StringConstraints

SessionId = Annotated[str, StringConstraints(strict=True, pattern=r"^[0-9a-f]{32}$")]


class ChatRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    message: Annotated[str, StringConstraints(strict=True, strip_whitespace=True, min_length=1, max_length=700)]
    session_id: SessionId | None = None


class Source(BaseModel):
    citation: str
    document_id: str
    source: str
    source_record_id: str | int
    title: str
    url: str


class RetrievedDocument(BaseModel):
    document_id: str
    title: str
    source: str
    similarity_score: float | None


class ChatResponse(BaseModel):
    answer: str
    intent: list[str]
    sources: list[Source]
    retrieved_documents: list[RetrievedDocument]
    retrieval_backend: str
    generation_backend: str
    response_time_ms: float
    status: Literal["ok", "partial", "clarify", "insufficient_data", "out_of_scope", "conflict"]
    session_id: SessionId


class HealthResponse(BaseModel):
    model_config = ConfigDict(protected_namespaces=())

    status: Literal["ok", "unavailable"]
    ready: bool
    model_load_ms: float


class ErrorResponse(BaseModel):
    code: str
    message: str

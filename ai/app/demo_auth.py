"""Firebase authentication and bounded in-memory quotas for the public demo."""
from collections import OrderedDict, deque
from hashlib import sha256
import os
import re
from time import monotonic, time


class AuthUnavailable(Exception):
    pass


def uid_from_claims(claims, project):
    uid = claims.get("sub")
    auth_time = claims.get("auth_time")
    if (claims.get("iss") != f"https://securetoken.google.com/{project}"
            or claims.get("aud") != project
            or not isinstance(uid, str) or not 1 <= len(uid) <= 128
            or type(auth_time) is not int or not 0 <= auth_time <= time()):
        raise ValueError("Invalid Firebase claims")
    return sha256(uid.encode("utf-8")).hexdigest()


def firebase_verifier():
    project = os.environ.get("COOKMATE_FIREBASE_PROJECT", "")
    if not re.fullmatch(r"[a-z][a-z0-9-]{4,28}[a-z0-9]", project):
        raise RuntimeError("Firebase project ID is missing or invalid")

    from cachecontrol import CacheControl
    from google.auth.exceptions import TransportError
    from google.auth.transport.requests import Request
    from google.oauth2.id_token import verify_firebase_token
    from requests import Session

    transport = Request(session=CacheControl(Session()))

    def timed_transport(url, method="GET", body=None, headers=None, **_):
        return transport(url, method=method, body=body, headers=headers, timeout=4)

    def verify(token):
        try:
            claims = verify_firebase_token(token, timed_transport, audience=project)
        except TransportError as error:
            raise AuthUnavailable from error
        return uid_from_claims(claims, project)

    return verify


class DemoAccess:
    """Used on the event loop. Bound quota state and conversation ownership."""

    def __init__(self, verifier):
        self.verify = verifier
        self.owners = {}
        self.calls = OrderedDict()
        self.total = deque()
        self.auth_busy = False

    def retry_after(self, user, now=None):
        now = monotonic() if now is None else now
        for history in (self.total, self.calls.get(user, ())):
            while history and history[0] <= now - 60:
                history.popleft()
        for key in list(self.calls):
            if not self.calls[key] or self.calls[key][-1] <= now - 60:
                del self.calls[key]
        current = self.calls.get(user)
        if len(self.total) >= 30 or (current is not None and len(current) >= 6):
            return 60
        self.calls.setdefault(user, deque()).append(now)
        self.total.append(now)
        return None

    def bind(self, session, user, active_sessions):
        self.owners = {key: owner for key, owner in self.owners.items() if key in active_sessions}
        self.owners[session] = user

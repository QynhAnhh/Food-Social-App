"""Public HTTPS demo entry point. Local Debug keeps app.main:app."""
from .demo_auth import firebase_verifier
from .main import create_app

app = create_app(demo_verifier_factory=firebase_verifier)

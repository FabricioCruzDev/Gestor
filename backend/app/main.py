from fastapi import FastAPI

from app.api.routes import health, root
from app.core.config import settings

app = FastAPI(
    title=settings.app_name,
    description=settings.app_description,
    version=settings.app_version
)

app.include_router(health.router)
app.include_router(root.router)
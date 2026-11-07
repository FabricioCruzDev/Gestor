from fastapi import APIRouter

from app.core.config import settings

router = APIRouter()

@router.get("/")
def root():
    return {
        "messade": "Gestor API está funcionando",
        "version": settings.app_version,
    }
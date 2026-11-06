from fastapi import APIRouter

router = APIRouter()

@router.get("/health")
def health_check():
    return {
        "status": "online",
        "application": "Gestor API",
        "version": "0.1.0"
    }
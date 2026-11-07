from fastapi import APIRouter, HTTPException, Depends
from app.core.database import get_db
from sqlalchemy import text
from sqlalchemy.orm import Session


router = APIRouter()

@router.get("/health")
def health_check():
    return {
        "status": "online",
        "application": "Gestor API",
        "version": "0.1.0"
    }

@router.get("/health/db")
def database_health(db: Session = Depends(get_db)):
    try:
        db.execute(text("SELECT 1"))
        return {
            "status": "connected",
            "database": "PostgreSQL",
            "message": "Conexão estabelecida com sucesso."
        }
    except Exception:
        raise HTTPException(
            status_code=503,
            detail="Não foi possível conectar ao banco de dados."
        )
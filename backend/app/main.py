from fastapi import FastAPI, Depends, HTTPException
from sqlalchemy import text
from sqlalchemy.orm import Session

from app.api.routes import health
from app.core.config import settings
from app.core.database import get_db

app = FastAPI(
    title=settings.app_name,
    description=settings.app_description,
    version=settings.app_version
)

@app.get("/")
def root():
    return{
        "message": "Gestor API está funcionando",
        "version": settings.app_version,
    }

@app.get("/health/db")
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

app.include_router(health.router)
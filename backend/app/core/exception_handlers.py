import logging

from fastapi import Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from app.core.exceptions import AssetAlreadyExistsError, AssetNotFoundError

logger = logging.getLogger(__name__)

async def validation_exception_handler(request: Request, exc: RequestValidationError):
    details = []

    for error in exc.errors():
        location = error["loc"]

        field = ".".join(
            str(item) for item in location
            if item not in ("body", "query", "path")
        )

        details.append({
            "field": field,
            "message": error["msg"],
            "type": error["type"]
        })

    return JSONResponse(
        status_code=422,
        content={ 
            "error": "VALIDATION_ERROR",
            "message": "Os dados informados são inválidos",
            "details": details,
        },
    )

async def asset_not_found_handler(request: Request, exc: AssetNotFoundError):
    return JSONResponse(
        status_code=404,
        content={
            "error": "ASSET_NOT_FOUND",
            "message": str(exc) or "Ativo não encontrado.",
        },
    )

async def asset_already_exists_handler(request: Request, exc: AssetNotFoundError):
    return JSONResponse(
        status_code=409,
        content={
            "error": "ASSET_ALREADY_EXISTS",
            "message": str(exc) or "Este ativo já está cadastrado.",
        },
    )

async def internal_server_error_handler(request: Request, exc: Exception):
    logger.exception(
        "Unexpected application error",
        exc_info=exc,
    )

    return JSONResponse(
        status_code=500,
        content={
            "error": "INTERNAL_SERVER_ERROR",
            "message": "Ocorreu um erro interno no servidor.",
        },
    )
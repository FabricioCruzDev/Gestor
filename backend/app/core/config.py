import os
from dataclasses import dataclass
from dotenv import load_dotenv


load_dotenv()

@dataclass(frozen=True)
class Settings:
    app_name: str = "Gestor API"
    app_description: str = (
        "API para gerenciamento e acompanhamento de investimentos."
    )
    app_version: str = "0.1.0"
    database_url: str = os.getenv("DATABASE_URL", "")

settings = Settings()
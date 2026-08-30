from pydantic_settings import BaseSettings, SettingsConfigDict
from typing import Optional, List


class Settings(BaseSettings):
    PROJECT_NAME: str = "EcoWardOS ML Service"
    API_V1_STR: str = "/api/v1"
    PORT: int = 8000
    AI_PROVIDER: str = "computer_vision"
    GEMINI_API_KEY: Optional[str] = None
    MODEL_VERSION: str = "v1.2-botanical-cv"
    
    MAX_IMAGE_SIZE_BYTES: int = 15 * 1024 * 1024  # 15MB
    ALLOWED_EXTENSIONS: List[str] = ["jpg", "jpeg", "png", "webp"]

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")


settings = Settings()

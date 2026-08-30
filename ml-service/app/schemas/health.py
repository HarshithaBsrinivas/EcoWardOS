from pydantic import BaseModel, Field


class HealthResponse(BaseModel):
    status: str = Field(default="UP", description="Operational health status")

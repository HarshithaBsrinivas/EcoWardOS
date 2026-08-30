from fastapi import APIRouter
from app.schemas.health import HealthResponse

router = APIRouter()


@router.get(
    "/health",
    response_model=HealthResponse,
    summary="Get ML Service Health Status",
    description="Returns the operational status of the EcoWardOS Machine Learning service.",
)
async def get_health() -> HealthResponse:
    """Return operational readiness of the ML service."""
    return HealthResponse(status="UP")

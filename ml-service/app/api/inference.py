import base64
from typing import Optional
from fastapi import APIRouter, File, UploadFile, HTTPException, status
from pydantic import BaseModel, Field

from app.schemas.inference import TreeAnalysisResponse
from app.inference.vision_analyzer import BotanicalVisionAnalyzer
from app.core.config import settings

router = APIRouter(prefix="/api/v1", tags=["Tree Intelligence"])


class Base64AnalysisRequest(BaseModel):
    image_base64: str = Field(..., description="Base64-encoded image string (with or without data URI prefix)")
    filename: Optional[str] = Field("image.jpg", description="Original filename")


@router.post(
    "/analyze-tree",
    response_model=TreeAnalysisResponse,
    summary="Analyze Tree Image",
    description="Accepts a tree image (multipart/form-data) and computes botanical diagnostic health indices, confidence, severity, symptoms, and actionable recommendations.",
)
async def analyze_tree_upload(
    file: UploadFile = File(..., description="Tree image file (JPEG/PNG/WebP, max 15MB)")
) -> TreeAnalysisResponse:
    if not file.filename:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Missing filename in upload.")

    ext = file.filename.split(".")[-1].lower()
    if ext not in settings.ALLOWED_EXTENSIONS:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"Unsupported file format '.{ext}'. Allowed: {', '.join(settings.ALLOWED_EXTENSIONS)}",
        )

    content = await file.read()
    if len(content) == 0:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Uploaded file is empty (0 bytes).")

    if len(content) > settings.MAX_IMAGE_SIZE_BYTES:
        raise HTTPException(
            status_code=status.HTTP_413_REQUEST_ENTITY_TOO_LARGE,
            detail=f"File exceeds maximum allowed size of {settings.MAX_IMAGE_SIZE_BYTES // (1024*1024)}MB.",
        )

    return BotanicalVisionAnalyzer.analyze_image_bytes(content, filename=file.filename)


@router.post(
    "/analyze-tree-base64",
    response_model=TreeAnalysisResponse,
    summary="Analyze Tree Image (Base64)",
    description="Accepts base64 encoded image string for browser canvas / camera streaming.",
)
async def analyze_tree_base64(payload: Base64AnalysisRequest) -> TreeAnalysisResponse:
    raw_data = payload.image_base64
    if "," in raw_data:
        raw_data = raw_data.split(",", 1)[1]

    try:
        image_bytes = base64.b64decode(raw_data)
    except Exception:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid base64 image encoding.")

    if len(image_bytes) == 0:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Decoded image payload is empty.")

    return BotanicalVisionAnalyzer.analyze_image_bytes(image_bytes, filename=payload.filename or "base64.jpg")

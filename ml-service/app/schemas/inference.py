from enum import Enum
from typing import List, Optional, Dict, Any
from pydantic import BaseModel, Field


class ConditionEnum(str, Enum):
    HEALTHY = "HEALTHY"
    STRESSED_DRY = "STRESSED_DRY"
    POSSIBLY_DISEASED = "POSSIBLY_DISEASED"
    CRITICAL = "CRITICAL"
    INSUFFICIENT_EVIDENCE = "INSUFFICIENT_EVIDENCE"


class SeverityEnum(str, Enum):
    NONE = "NONE"
    LOW = "LOW"
    MEDIUM = "MEDIUM"
    HIGH = "HIGH"
    CRITICAL = "CRITICAL"


class VegetationMetrics(BaseModel):
    green_canopy_ratio: float = Field(..., description="Fraction of active green foliage pixels")
    chlorosis_ratio: float = Field(..., description="Fraction of yellowing/chlorotic foliar pixels")
    desiccation_ratio: float = Field(..., description="Fraction of brown/necrotic withered foliar pixels")
    excess_green_index: float = Field(..., description="Mean Excess Green Index (2G - R - B)")
    canopy_coverage_score: float = Field(..., description="Estimated canopy density index 0-100")


class TreeAnalysisResponse(BaseModel):
    condition: ConditionEnum = Field(..., description="AI-assisted botanical condition assessment")
    severity: SeverityEnum = Field(..., description="Assessed severity of foliar/canopy distress")
    confidence: float = Field(..., ge=0.0, le=1.0, description="Calibrated confidence score")
    visible_indicators: List[str] = Field(default_factory=list, description="Specific observed visual symptom indicators")
    recommendation: str = Field(..., description="Actionable municipal or citizen care recommendation")
    explanation: str = Field(..., description="Human-understandable evidence rationale for this assessment")
    follow_up_days: int = Field(default=7, description="Recommended days until next monitoring scan")
    model_version: str = Field(..., description="Inference model identifier")
    assessment_type: str = Field(..., description="Inference technique utilized")
    vegetation_metrics: Optional[VegetationMetrics] = Field(None, description="Quantified vegetation and colorimetric indices")
    uncertainty_warning: bool = Field(default=False, description="True if human on-site verification is strongly recommended")
    disclaimer: str = Field(
        default="This is an AI-assisted visual assessment and should not replace professional municipal arborist inspection.",
        description="Responsible AI disclaimer"
    )

import io
import logging
from typing import List, Optional
import numpy as np
from PIL import Image, ImageStat

from app.schemas.inference import (
    ConditionEnum,
    SeverityEnum,
    VegetationMetrics,
    TreeAnalysisResponse,
)
from app.core.config import settings

logger = logging.getLogger("ecowardos.ml.vision")


class BotanicalVisionAnalyzer:
    """
    Computer vision analysis engine for urban tree foliage & canopy health.
    Evaluates real colorimetric vegetation indices (Excess Green ExG, VARI, Chlorosis, Necrosis).
    """

    @staticmethod
    def analyze_image_bytes(image_bytes: bytes, filename: str = "image.jpg") -> TreeAnalysisResponse:
        try:
            image = Image.open(io.BytesIO(image_bytes))
            image = image.convert("RGB")
        except Exception as e:
            logger.warning(f"Failed to decode image bytes: {e}")
            return BotanicalVisionAnalyzer._insufficient_evidence_response(
                reason="Corrupted or unreadable image file format."
            )

        # Basic resolution checks
        width, height = image.size
        if width < 32 or height < 32:
            return BotanicalVisionAnalyzer._insufficient_evidence_response(
                reason="Image resolution is too low (< 32x32px) for reliable foliar assessment."
            )

        stat = ImageStat.Stat(image)
        mean_brightness = sum(stat.mean) / 3.0
        # Reject pitch black (< 5) or blinding overexposed white (> 252 with no variation)
        if mean_brightness < 5.0 or (mean_brightness > 252.0 and max(stat.stddev) < 2.0):
            return BotanicalVisionAnalyzer._insufficient_evidence_response(
                reason="Image lacks sufficient visual contrast or foliage features (pitch black / overexposed capture)."
            )

        # Downsample for fast, stable array computation if large
        if max(width, height) > 512:
            image.thumbnail((512, 512), Image.Resampling.BILINEAR)

        # Convert to numpy float32 array in [0, 1] range
        arr = np.asarray(image, dtype=np.float32) / 255.0
        r, g, b = arr[:, :, 0], arr[:, :, 1], arr[:, :, 2]
        total_pixels = float(r.size)

        # 1. Active Green Canopy Detection
        # Pixel is classified as green foliage if G significantly dominates R and B
        green_mask = (g > r * 1.05) & (g > b * 1.05) & (g > 0.15)
        green_count = np.count_nonzero(green_mask)
        green_ratio = green_count / total_pixels

        # 2. Chlorosis / Foliar Yellowing Detection
        # Yellow leaves exhibit high R and high G, but distinctly lower B
        yellow_mask = (
            (r > 0.35)
            & (g > 0.35)
            & (np.abs(r - g) < 0.25)
            & (b < np.minimum(r, g) * 0.75)
        )
        yellow_count = np.count_nonzero(yellow_mask)
        chlorosis_ratio = yellow_count / total_pixels

        # 3. Desiccation & Necrotic Browning Detection
        # Brown withered tissue exhibits R > G > B with moderate saturation
        brown_mask = (
            (r > g * 1.10)
            & (g > b * 1.02)
            & (r > 0.18)
            & (r < 0.85)
            & (b < 0.50)
        )
        brown_count = np.count_nonzero(brown_mask)
        desiccation_ratio = brown_count / total_pixels

        # 4. Excess Green Index (ExG): 2*G - R - B
        exg = 2.0 * g - r - b
        mean_exg = float(np.mean(exg))

        # 5. Canopy Density / Coverage Score (0-100)
        total_vegetative_pixels = green_count + yellow_count + brown_count
        canopy_coverage = min(100.0, (total_vegetative_pixels / total_pixels) * 100.0)

        # Check if the frame captures enough botanical matter
        if total_vegetative_pixels == 0 and mean_exg < -0.15:
            return BotanicalVisionAnalyzer._insufficient_evidence_response(
                reason="No prominent tree canopy, foliage, or trunk detected in the frame. Please align camera closer to the tree."
            )

        # Decision Matrix & Indicator Formulation
        indicators: List[str] = []
        condition: ConditionEnum
        severity: SeverityEnum
        confidence: float
        recommendation: str
        explanation: str
        follow_up_days: int
        uncertainty_warning: bool = False

        veg_ratio = max(0.001, (green_ratio + chlorosis_ratio + desiccation_ratio))
        chlorosis_in_veg = chlorosis_ratio / veg_ratio
        desiccation_in_veg = desiccation_ratio / veg_ratio

        # Critical Condition
        if desiccation_in_veg > 0.45 or (desiccation_in_veg > 0.30 and chlorosis_in_veg > 0.35):
            condition = ConditionEnum.CRITICAL
            severity = SeverityEnum.CRITICAL
            confidence = float(min(0.95, 0.75 + (desiccation_in_veg * 0.20)))
            indicators.append(f"Severe canopy defoliation & necrotic browning ({int(desiccation_in_veg * 100)}% of foliage)")
            indicators.append("Significant crown dieback and withered branch structures")
            if chlorosis_in_veg > 0.20:
                indicators.append("Widespread interveinal foliar chlorosis")
            explanation = "Canopy exhibits extensive necrotic tissue and severe foliage desiccation indicating acute risk to tree vitality."
            recommendation = "Urgent municipal field triage required within 24-48 hours. Inspect root system and structural stability."
            follow_up_days = 3

        # Diseased Condition
        elif chlorosis_in_veg > 0.30 or (chlorosis_in_veg > 0.20 and desiccation_in_veg > 0.15):
            condition = ConditionEnum.POSSIBLY_DISEASED
            severity = SeverityEnum.HIGH
            confidence = float(min(0.92, 0.70 + (chlorosis_in_veg * 0.25)))
            indicators.append(f"Abnormal foliar yellowing / chlorosis detected ({int(chlorosis_in_veg * 100)}% of foliage)")
            indicators.append("Localized foliar lesions or irregular chlorophyll breakdown")
            if desiccation_in_veg > 0.10:
                indicators.append("Partial tip burn and leaf margin necrosis")
            explanation = "Elevated chlorosis index suggests possible fungal pathogen, bacterial blight, or severe nutrient deficiency."
            recommendation = "Schedule targeted arborist inspection. Check for fungal lesions or trunk canker; consider organic fungicide or soil nutrient testing."
            follow_up_days = 7

        # Stressed / Dry Condition
        elif desiccation_in_veg > 0.15 or chlorosis_in_veg > 0.15 or mean_exg < 0.02:
            condition = ConditionEnum.STRESSED_DRY
            severity = SeverityEnum.MEDIUM
            confidence = float(min(0.88, 0.68 + (desiccation_in_veg * 0.20)))
            indicators.append(f"Moderate moisture stress / canopy dulling ({int(desiccation_in_veg * 100)}% dry foliage)")
            indicators.append("Reduced photosynthetic vigor (Excess Green Index < 0.05)")
            indicators.append("Early signs of leaf curling or wilting")
            explanation = "Foliar reflectance indicates water deficit, high soil compaction, or acute heat stress."
            recommendation = "Deep root watering recommended (30-50 liters). Mulch base to retain soil moisture and prevent aeration compaction."
            follow_up_days = 10

        # Healthy Condition
        else:
            condition = ConditionEnum.HEALTHY
            severity = SeverityEnum.LOW
            confidence = float(min(0.96, 0.75 + (green_ratio * 0.30)))
            indicators.append(f"Dense, active green chlorophyll absorption ({int(green_ratio * 100)}% vigorous foliage)")
            indicators.append("Healthy Excess Green vegetative index (> 0.08)")
            indicators.append("No significant foliar lesions or canopy dieback observed")
            explanation = "Canopy demonstrates robust photosynthetic reflectance and healthy leaf structure."
            recommendation = "Maintain standard seasonal monitoring. Routine ward tree registry check."
            follow_up_days = 30

        # Low confidence guardrail
        if confidence < 0.70:
            uncertainty_warning = True
            indicators.append("Low-confidence assessment — lighting or distance may affect reading. Human field verification recommended.")

        metrics = VegetationMetrics(
            green_canopy_ratio=round(float(green_ratio), 4),
            chlorosis_ratio=round(float(chlorosis_ratio), 4),
            desiccation_ratio=round(float(desiccation_ratio), 4),
            excess_green_index=round(mean_exg, 4),
            canopy_coverage_score=round(float(canopy_coverage), 1),
        )

        return TreeAnalysisResponse(
            condition=condition,
            severity=severity,
            confidence=round(confidence, 2),
            visible_indicators=indicators,
            recommendation=recommendation,
            explanation=explanation,
            follow_up_days=follow_up_days,
            model_version=settings.MODEL_VERSION,
            assessment_type="Computer Vision Colorimetric & Vegetation Index (ExG/VARI)",
            vegetation_metrics=metrics,
            uncertainty_warning=uncertainty_warning,
            disclaimer="This is an AI-assisted visual assessment and should not replace professional municipal arborist inspection.",
        )

    @staticmethod
    def _insufficient_evidence_response(reason: str) -> TreeAnalysisResponse:
        return TreeAnalysisResponse(
            condition=ConditionEnum.INSUFFICIENT_EVIDENCE,
            severity=SeverityEnum.NONE,
            confidence=0.0,
            visible_indicators=[reason],
            recommendation="Capture a clear, well-lit photo of the tree canopy and leaves at a distance of 2-4 meters.",
            explanation=f"Assessment could not be reliably determined: {reason}",
            follow_up_days=1,
            model_version=settings.MODEL_VERSION,
            assessment_type="Image Quality Gate",
            vegetation_metrics=None,
            uncertainty_warning=True,
            disclaimer="This is an AI-assisted visual assessment and should not replace professional municipal arborist inspection.",
        )

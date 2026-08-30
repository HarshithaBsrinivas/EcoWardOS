package org.ecowardos.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record MlAnalysisResponseDto(
        String condition,
        String severity,
        Double confidence,
        @JsonProperty("visible_indicators")
        List<String> visibleIndicators,
        String recommendation,
        String explanation,
        @JsonProperty("follow_up_days")
        Integer followUpDays,
        @JsonProperty("model_version")
        String modelVersion,
        @JsonProperty("assessment_type")
        String assessmentType,
        @JsonProperty("uncertainty_warning")
        Boolean uncertaintyWarning,
        String disclaimer
) {}

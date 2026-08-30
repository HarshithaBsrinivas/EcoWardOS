package org.ecowardos.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "System health check response payload")
public record HealthResponse(
        @Schema(description = "Health status indicator", example = "UP")
        String status
) {}

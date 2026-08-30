package org.ecowardos.dto;

import org.ecowardos.entity.TreeScan;

import java.time.LocalDateTime;
import java.util.UUID;

public record TreeScanDto(
        UUID id,
        UUID treeId,
        String treeCode,
        UUID userId,
        String userFullName,
        String imageUrl,
        Double latitude,
        Double longitude,
        String condition,
        String severity,
        Double confidence,
        String indicatorsJson,
        String recommendation,
        String explanation,
        String modelVersion,
        String assessmentType,
        LocalDateTime scannedAt
) {
    public static TreeScanDto fromEntity(TreeScan scan) {
        if (scan == null) return null;
        return new TreeScanDto(
                scan.getId(),
                scan.getTree() != null ? scan.getTree().getId() : null,
                scan.getTree() != null ? scan.getTree().getTreeCode() : null,
                scan.getUser() != null ? scan.getUser().getId() : null,
                scan.getUser() != null ? scan.getUser().getFullName() : null,
                scan.getImageUrl(),
                scan.getLatitude(),
                scan.getLongitude(),
                scan.getCondition(),
                scan.getSeverity(),
                scan.getConfidence(),
                scan.getIndicatorsJson(),
                scan.getRecommendation(),
                scan.getExplanation(),
                scan.getModelVersion(),
                scan.getAssessmentType(),
                scan.getScannedAt()
        );
    }
}

package org.ecowardos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.ecowardos.entity.CitizenReport;

import java.time.LocalDateTime;
import java.util.UUID;

public record CitizenReportDto(
        UUID id,
        UUID treeId,
        String treeCode,
        UUID userId,
        String userFullName,
        String category,
        String description,
        String imageUrl,
        Double latitude,
        Double longitude,
        String status,
        String severity,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CitizenReportDto fromEntity(CitizenReport report) {
        if (report == null) return null;
        return new CitizenReportDto(
                report.getId(),
                report.getTree() != null ? report.getTree().getId() : null,
                report.getTree() != null ? report.getTree().getTreeCode() : null,
                report.getUser() != null ? report.getUser().getId() : null,
                report.getUser() != null ? report.getUser().getFullName() : null,
                report.getCategory(),
                report.getDescription(),
                report.getImageUrl(),
                report.getLatitude(),
                report.getLongitude(),
                report.getStatus(),
                report.getSeverity(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }

    public record CreateRequest(
            @NotNull(message = "Tree ID is required")
            UUID treeId,

            @NotBlank(message = "Category is required")
            String category,

            @NotBlank(message = "Description is required")
            String description,

            String imageUrl,
            Double latitude,
            Double longitude,
            String severity
    ) {}
}

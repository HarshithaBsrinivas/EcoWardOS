package org.ecowardos.dto;

import org.ecowardos.entity.Tree;
import org.ecowardos.entity.TreeScan;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TreeDto {

    public record Summary(
            UUID id,
            String treeCode,
            String species,
            String commonName,
            String locationDescription,
            Double latitude,
            Double longitude,
            UUID wardId,
            String wardNumber,
            String wardName,
            String healthStatus,
            String severity,
            Double aiConfidence,
            Integer priorityScore,
            String priorityLevel,
            String lifecycleStatus,
            String imageUrl,
            LocalDateTime lastAssessedAt
    ) {
        public static Summary fromEntity(Tree tree) {
            if (tree == null) return null;
            return new Summary(
                    tree.getId(),
                    tree.getTreeCode(),
                    tree.getSpecies(),
                    tree.getCommonName(),
                    tree.getLocationDescription(),
                    tree.getLatitude(),
                    tree.getLongitude(),
                    tree.getWard() != null ? tree.getWard().getId() : null,
                    tree.getWard() != null ? tree.getWard().getWardNumber() : null,
                    tree.getWard() != null ? tree.getWard().getName() : null,
                    tree.getHealthStatus(),
                    tree.getSeverity(),
                    tree.getAiConfidence(),
                    tree.getPriorityScore(),
                    tree.getPriorityLevel(),
                    tree.getLifecycleStatus(),
                    tree.getImageUrl(),
                    tree.getLastAssessedAt()
            );
        }
    }

    public record Detail(
            UUID id,
            String treeCode,
            String species,
            String commonName,
            String locationDescription,
            Double latitude,
            Double longitude,
            UUID wardId,
            String wardNumber,
            String wardName,
            String healthStatus,
            String severity,
            Double aiConfidence,
            Integer priorityScore,
            String priorityLevel,
            String priorityReasonsJson,
            String lifecycleStatus,
            String imageUrl,
            LocalDateTime lastAssessedAt,
            LocalDateTime createdAt,
            Boolean isAdoptedByMe,
            Long totalScans,
            Long activeReports,
            List<TreeScanDto> recentScans,
            List<CitizenReportDto> recentReports,
            List<InterventionCaseDto> interventionHistory
    ) {}

    public record CreateRequest(
            String species,
            String commonName,
            String locationDescription,
            Double latitude,
            Double longitude,
            UUID wardId,
            String imageUrl
    ) {}
}

package org.ecowardos.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AnalyticsDto {

    public record Overview(
            Long totalTrees,
            Long healthyTrees,
            Long stressedTrees,
            Long diseasedTrees,
            Long criticalTrees,
            Long activeInterventions,
            Long completedInterventions,
            Long verifiedRecoveries,
            Double averageRecoveryRate,
            Long totalReports,
            Long totalScans,
            Long activeAdoptions,
            List<WardHealthStat> wardHealthStats,
            List<CategoryStat> reportCategoryStats,
            List<PriorityHotspot> priorityHotspots
    ) {}

    public record WardHealthStat(
            UUID wardId,
            String wardNumber,
            String wardName,
            Long totalTrees,
            Long healthyCount,
            Long stressedCount,
            Long diseasedCount,
            Long criticalCount,
            Double canopyHealthIndex
    ) {}

    public record CategoryStat(
            String category,
            Long count
    ) {}

    public record PriorityHotspot(
            UUID treeId,
            String treeCode,
            String species,
            String wardName,
            Double latitude,
            Double longitude,
            Integer priorityScore,
            String priorityLevel,
            String healthStatus
    ) {}
}

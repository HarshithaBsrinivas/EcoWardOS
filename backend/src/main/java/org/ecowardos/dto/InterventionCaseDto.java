package org.ecowardos.dto;

import org.ecowardos.entity.InterventionCase;

import java.time.LocalDateTime;
import java.util.UUID;

public record InterventionCaseDto(
        UUID id,
        UUID treeId,
        String treeCode,
        String species,
        String healthStatus,
        Double latitude,
        Double longitude,
        String locationDescription,
        UUID wardId,
        String wardName,
        UUID assignedToUserId,
        String assignedToFullName,
        Integer priorityScore,
        String status,
        String interventionType,
        String actionNotes,
        String beforeImageUrl,
        String afterImageUrl,
        LocalDateTime assignedAt,
        LocalDateTime completedAt,
        LocalDateTime verifiedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static InterventionCaseDto fromEntity(InterventionCase item) {
        if (item == null) return null;
        return new InterventionCaseDto(
                item.getId(),
                item.getTree() != null ? item.getTree().getId() : null,
                item.getTree() != null ? item.getTree().getTreeCode() : null,
                item.getTree() != null ? item.getTree().getSpecies() : null,
                item.getTree() != null ? item.getTree().getHealthStatus() : null,
                item.getTree() != null ? item.getTree().getLatitude() : null,
                item.getTree() != null ? item.getTree().getLongitude() : null,
                item.getTree() != null ? item.getTree().getLocationDescription() : null,
                item.getTree() != null && item.getTree().getWard() != null ? item.getTree().getWard().getId() : null,
                item.getTree() != null && item.getTree().getWard() != null ? item.getTree().getWard().getName() : null,
                item.getAssignedTo() != null ? item.getAssignedTo().getId() : null,
                item.getAssignedTo() != null ? item.getAssignedTo().getFullName() : null,
                item.getPriorityScore(),
                item.getStatus(),
                item.getInterventionType(),
                item.getActionNotes(),
                item.getBeforeImageUrl(),
                item.getAfterImageUrl(),
                item.getAssignedAt(),
                item.getCompletedAt(),
                item.getVerifiedAt(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }

    public record AssignRequest(
            UUID assignedToUserId,
            String interventionType,
            String actionNotes
    ) {}

    public record StatusUpdateRequest(
            String status,
            String actionNotes,
            String afterImageUrl
    ) {}
}

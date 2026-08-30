package org.ecowardos.dto;

import org.ecowardos.entity.TreeAdoption;

import java.time.LocalDateTime;
import java.util.UUID;

public record TreeAdoptionDto(
        UUID id,
        UUID treeId,
        String treeCode,
        String species,
        String healthStatus,
        String severity,
        String imageUrl,
        Double latitude,
        Double longitude,
        UUID userId,
        String userFullName,
        LocalDateTime adoptedAt,
        String status,
        LocalDateTime lastCaredAt,
        String notes
) {
    public static TreeAdoptionDto fromEntity(TreeAdoption adoption) {
        if (adoption == null) return null;
        return new TreeAdoptionDto(
                adoption.getId(),
                adoption.getTree() != null ? adoption.getTree().getId() : null,
                adoption.getTree() != null ? adoption.getTree().getTreeCode() : null,
                adoption.getTree() != null ? adoption.getTree().getSpecies() : null,
                adoption.getTree() != null ? adoption.getTree().getHealthStatus() : null,
                adoption.getTree() != null ? adoption.getTree().getSeverity() : null,
                adoption.getTree() != null ? adoption.getTree().getImageUrl() : null,
                adoption.getTree() != null ? adoption.getTree().getLatitude() : null,
                adoption.getTree() != null ? adoption.getTree().getLongitude() : null,
                adoption.getUser() != null ? adoption.getUser().getId() : null,
                adoption.getUser() != null ? adoption.getUser().getFullName() : null,
                adoption.getAdoptedAt(),
                adoption.getStatus(),
                adoption.getLastCaredAt(),
                adoption.getNotes()
        );
    }

    public record AdoptRequest(
            UUID treeId,
            String notes
    ) {}
}

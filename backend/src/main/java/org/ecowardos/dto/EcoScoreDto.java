package org.ecowardos.dto;

import org.ecowardos.entity.EcoScoreEvent;
import org.ecowardos.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class EcoScoreDto {

    public record Event(
            UUID id,
            Integer points,
            String actionType,
            String description,
            UUID referenceId,
            LocalDateTime createdAt
    ) {
        public static Event fromEntity(EcoScoreEvent e) {
            if (e == null) return null;
            return new Event(
                    e.getId(),
                    e.getPoints(),
                    e.getActionType(),
                    e.getDescription(),
                    e.getReferenceId(),
                    e.getCreatedAt()
            );
        }
    }

    public record LeaderboardEntry(
            UUID userId,
            String fullName,
            Integer ecoScore,
            String organization,
            Long treesScanned,
            Long reportsSubmitted,
            Long treesAdopted
    ) {}

    public record UserScoreSummary(
            Integer currentScore,
            Integer rank,
            Long treesScanned,
            Long reportsSubmitted,
            Long treesAdopted,
            List<Event> recentEvents,
            List<Badge> badges
    ) {}

    public record Badge(
            String id,
            String title,
            String description,
            String icon,
            Boolean unlocked
    ) {}
}

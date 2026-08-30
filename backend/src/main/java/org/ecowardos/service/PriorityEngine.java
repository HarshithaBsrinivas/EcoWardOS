package org.ecowardos.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ecowardos.entity.Tree;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PriorityEngine {

    private static final Logger logger = LoggerFactory.getLogger(PriorityEngine.class);
    private final ObjectMapper objectMapper;

    public record PriorityResult(
            int score,
            String level,
            List<String> reasons,
            String reasonsJson
    ) {}

    public PriorityEngine(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public PriorityResult calculatePriority(
            Tree tree,
            long activeReportCount,
            boolean nearPublicPathway,
            boolean hasPendingIntervention
    ) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        // 1. Health Severity Factor (Up to 40 pts)
        String severity = tree.getSeverity() != null ? tree.getSeverity().toUpperCase() : "LOW";
        switch (severity) {
            case "CRITICAL" -> {
                score += 40;
                reasons.add("+40 pts: Critical canopy defoliation / severe health distress");
            }
            case "HIGH" -> {
                score += 30;
                reasons.add("+30 pts: High disease susceptibility / localized chlorosis necrosis");
            }
            case "MEDIUM" -> {
                score += 18;
                reasons.add("+18 pts: Moderate moisture stress / foliar wilting");
            }
            default -> {
                score += 5;
                reasons.add("+5 pts: Normal baseline monitoring");
            }
        }

        // 2. Citizen Report Frequency & Density (Up to 25 pts)
        if (activeReportCount >= 4) {
            score += 25;
            reasons.add(String.format("+25 pts: High reporting density (%d active citizen reports)", activeReportCount));
        } else if (activeReportCount >= 2) {
            score += 18;
            reasons.add(String.format("+18 pts: Multiple recurring citizen complaints (%d active reports)", activeReportCount));
        } else if (activeReportCount == 1) {
            score += 8;
            reasons.add("+8 pts: Active verified citizen report on file");
        }

        // 3. Proximity to Public Infrastructure / Road Safety (Up to 15 pts)
        if (nearPublicPathway || (tree.getLocationDescription() != null && (
                tree.getLocationDescription().toLowerCase().contains("road") ||
                tree.getLocationDescription().toLowerCase().contains("avenue") ||
                tree.getLocationDescription().toLowerCase().contains("junction") ||
                tree.getLocationDescription().toLowerCase().contains("pathway")
        ))) {
            score += 15;
            reasons.add("+15 pts: Proximity to active public corridor / road infrastructure safety");
        }

        // 4. Time Elapsed Since Last Assessment (Up to 15 pts)
        if (tree.getLastAssessedAt() != null) {
            long daysSinceAssessment = Duration.between(tree.getLastAssessedAt(), LocalDateTime.now()).toDays();
            if (daysSinceAssessment > 60) {
                score += 15;
                reasons.add(String.format("+15 pts: Long time elapsed since last arborist inspection (%d days)", daysSinceAssessment));
            } else if (daysSinceAssessment > 30) {
                score += 8;
                reasons.add(String.format("+8 pts: Overdue for monthly ward monitoring (%d days)", daysSinceAssessment));
            }
        }

        // 5. Active Pending Intervention (Up to 10 pts)
        if (hasPendingIntervention) {
            score += 10;
            reasons.add("+10 pts: Open municipal intervention workflow pending field completion");
        }

        // Bound between 0 and 100
        score = Math.max(0, Math.min(100, score));

        // Determine Level
        String level;
        if (score >= 80) {
            level = "CRITICAL";
        } else if (score >= 60) {
            level = "HIGH";
        } else if (score >= 35) {
            level = "MODERATE";
        } else {
            level = "NORMAL";
        }

        String json = "[]";
        try {
            json = objectMapper.writeValueAsString(reasons);
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize priority reasons", e);
        }

        return new PriorityResult(score, level, reasons, json);
    }
}

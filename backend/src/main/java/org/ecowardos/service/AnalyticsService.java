package org.ecowardos.service;

import org.ecowardos.dto.AnalyticsDto;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.Ward;
import org.ecowardos.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final TreeRepository treeRepository;
    private final WardRepository wardRepository;
    private final CitizenReportRepository citizenReportRepository;
    private final TreeScanRepository treeScanRepository;
    private final TreeAdoptionRepository treeAdoptionRepository;
    private final InterventionCaseRepository interventionCaseRepository;
    private final RecoveryVerificationRepository recoveryVerificationRepository;

    public AnalyticsService(
            TreeRepository treeRepository,
            WardRepository wardRepository,
            CitizenReportRepository citizenReportRepository,
            TreeScanRepository treeScanRepository,
            TreeAdoptionRepository treeAdoptionRepository,
            InterventionCaseRepository interventionCaseRepository,
            RecoveryVerificationRepository recoveryVerificationRepository
    ) {
        this.treeRepository = treeRepository;
        this.wardRepository = wardRepository;
        this.citizenReportRepository = citizenReportRepository;
        this.treeScanRepository = treeScanRepository;
        this.treeAdoptionRepository = treeAdoptionRepository;
        this.interventionCaseRepository = interventionCaseRepository;
        this.recoveryVerificationRepository = recoveryVerificationRepository;
    }

    public AnalyticsDto.Overview getOverview() {
        List<Tree> allTrees = treeRepository.findAll();
        long totalTrees = allTrees.size();
        long healthy = allTrees.stream().filter(t -> "HEALTHY".equalsIgnoreCase(t.getHealthStatus())).count();
        long stressed = allTrees.stream().filter(t -> "STRESSED_DRY".equalsIgnoreCase(t.getHealthStatus())).count();
        long diseased = allTrees.stream().filter(t -> "POSSIBLY_DISEASED".equalsIgnoreCase(t.getHealthStatus())).count();
        long critical = allTrees.stream().filter(t -> "CRITICAL".equalsIgnoreCase(t.getHealthStatus())).count();

        long activeInterventions = interventionCaseRepository.countByStatus("IN_PROGRESS") +
                interventionCaseRepository.countByStatus("ASSIGNED") +
                interventionCaseRepository.countByStatus("REPORTED");
        long completedInterventions = interventionCaseRepository.countByStatus("ACTION_COMPLETED") +
                interventionCaseRepository.countByStatus("RECOVERY_MONITORING") +
                interventionCaseRepository.countByStatus("VERIFIED_RECOVERED");
        long verifiedRecoveries = recoveryVerificationRepository.countByOutcome("RECOVERED");

        double recoveryRate = 0.0;
        if (completedInterventions > 0) {
            recoveryRate = ((double) verifiedRecoveries / completedInterventions) * 100.0;
        }

        long totalReports = citizenReportRepository.count();
        long totalScans = treeScanRepository.count();
        long activeAdoptions = treeAdoptionRepository.count();

        // Ward-level stats
        List<Ward> wards = wardRepository.findAll();
        List<AnalyticsDto.WardHealthStat> wardStats = new ArrayList<>();
        for (Ward ward : wards) {
            List<Tree> wardTrees = treeRepository.findByWard(ward);
            long wTotal = wardTrees.size();
            long wHealthy = wardTrees.stream().filter(t -> "HEALTHY".equalsIgnoreCase(t.getHealthStatus())).count();
            long wStressed = wardTrees.stream().filter(t -> "STRESSED_DRY".equalsIgnoreCase(t.getHealthStatus())).count();
            long wDiseased = wardTrees.stream().filter(t -> "POSSIBLY_DISEASED".equalsIgnoreCase(t.getHealthStatus())).count();
            long wCritical = wardTrees.stream().filter(t -> "CRITICAL".equalsIgnoreCase(t.getHealthStatus())).count();

            double healthIndex = wTotal > 0 ? ((wHealthy * 1.0 + wStressed * 0.6 + wDiseased * 0.3) / wTotal) * 100.0 : 0.0;
            wardStats.add(new AnalyticsDto.WardHealthStat(
                    ward.getId(),
                    ward.getWardNumber(),
                    ward.getName(),
                    wTotal,
                    wHealthy,
                    wStressed,
                    wDiseased,
                    wCritical,
                    Math.round(healthIndex * 10.0) / 10.0
            ));
        }

        // Category stats
        var allReports = citizenReportRepository.findAll();
        Map<String, Long> catCounts = allReports.stream()
                .collect(Collectors.groupingBy(r -> r.getCategory() != null ? r.getCategory() : "OTHER", Collectors.counting()));
        List<AnalyticsDto.CategoryStat> categoryStats = catCounts.entrySet().stream()
                .map(e -> new AnalyticsDto.CategoryStat(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        // Hotspots (Top priority trees)
        List<AnalyticsDto.PriorityHotspot> hotspots = allTrees.stream()
                .filter(t -> t.getPriorityScore() != null && t.getPriorityScore() >= 50)
                .sorted((a, b) -> Integer.compare(b.getPriorityScore(), a.getPriorityScore()))
                .limit(8)
                .map(t -> new AnalyticsDto.PriorityHotspot(
                        t.getId(),
                        t.getTreeCode(),
                        t.getSpecies(),
                        t.getWard() != null ? t.getWard().getName() : "Central Ward",
                        t.getLatitude(),
                        t.getLongitude(),
                        t.getPriorityScore(),
                        t.getPriorityLevel(),
                        t.getHealthStatus()
                ))
                .collect(Collectors.toList());

        return new AnalyticsDto.Overview(
                totalTrees,
                healthy,
                stressed,
                diseased,
                critical,
                activeInterventions,
                completedInterventions,
                verifiedRecoveries,
                Math.round(recoveryRate * 10.0) / 10.0,
                totalReports,
                totalScans,
                activeAdoptions,
                wardStats,
                categoryStats,
                hotspots
        );
    }
}

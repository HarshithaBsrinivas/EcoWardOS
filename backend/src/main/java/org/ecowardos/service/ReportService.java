package org.ecowardos.service;

import org.ecowardos.dto.CitizenReportDto;
import org.ecowardos.entity.CitizenReport;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.User;
import org.ecowardos.repository.CitizenReportRepository;
import org.ecowardos.repository.InterventionCaseRepository;
import org.ecowardos.repository.TreeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final CitizenReportRepository citizenReportRepository;
    private final TreeRepository treeRepository;
    private final InterventionCaseRepository interventionCaseRepository;
    private final PriorityEngine priorityEngine;
    private final EcoScoreService ecoScoreService;

    public ReportService(
            CitizenReportRepository citizenReportRepository,
            TreeRepository treeRepository,
            InterventionCaseRepository interventionCaseRepository,
            PriorityEngine priorityEngine,
            EcoScoreService ecoScoreService
    ) {
        this.citizenReportRepository = citizenReportRepository;
        this.treeRepository = treeRepository;
        this.interventionCaseRepository = interventionCaseRepository;
        this.priorityEngine = priorityEngine;
        this.ecoScoreService = ecoScoreService;
    }

    @Transactional
    public CitizenReportDto submitReport(CitizenReportDto.CreateRequest request, User currentUser) {
        Tree tree = treeRepository.findById(request.treeId())
                .orElseThrow(() -> new IllegalArgumentException("Tree not found with ID: " + request.treeId()));

        CitizenReport report = new CitizenReport();
        report.setTree(tree);
        report.setUser(currentUser);
        report.setCategory(request.category());
        report.setDescription(request.description());
        report.setImageUrl(request.imageUrl());
        report.setLatitude(request.latitude() != null ? request.latitude() : tree.getLatitude());
        report.setLongitude(request.longitude() != null ? request.longitude() : tree.getLongitude());
        report.setStatus("SUBMITTED");
        report.setSeverity(request.severity() != null ? request.severity() : "MEDIUM");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());

        report = citizenReportRepository.save(report);

        // Recalculate tree priority
        long activeReports = citizenReportRepository.countByTreeAndStatus(tree, "SUBMITTED");
        boolean hasActiveIntervention = interventionCaseRepository.findTopByTreeOrderByCreatedAtDesc(tree)
                .map(i -> !"CLOSED".equals(i.getStatus()) && !"VERIFIED_RECOVERED".equals(i.getStatus()))
                .orElse(false);

        var priorityResult = priorityEngine.calculatePriority(tree, activeReports, false, hasActiveIntervention);
        tree.setPriorityScore(priorityResult.score());
        tree.setPriorityLevel(priorityResult.level());
        tree.setPriorityReasonsJson(priorityResult.reasonsJson());
        treeRepository.save(tree);

        // Award points (+15 points)
        if (currentUser != null) {
            ecoScoreService.awardPoints(
                    currentUser,
                    15,
                    "CITIZEN_REPORT",
                    "Reported issue '" + request.category() + "' on tree " + tree.getTreeCode(),
                    report.getId()
            );
        }

        return CitizenReportDto.fromEntity(report);
    }

    public List<CitizenReportDto> getMyReports(User currentUser) {
        return citizenReportRepository.findByUserOrderByCreatedAtDesc(currentUser).stream()
                .map(CitizenReportDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CitizenReportDto> getTreeReports(UUID treeId) {
        Tree tree = treeRepository.findById(treeId)
                .orElseThrow(() -> new IllegalArgumentException("Tree not found with ID: " + treeId));
        return citizenReportRepository.findByTreeOrderByCreatedAtDesc(tree).stream()
                .map(CitizenReportDto::fromEntity)
                .collect(Collectors.toList());
    }
}

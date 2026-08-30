package org.ecowardos.service;

import org.ecowardos.dto.RecoveryVerificationDto;
import org.ecowardos.entity.*;
import org.ecowardos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RecoveryService {

    private final RecoveryVerificationRepository recoveryVerificationRepository;
    private final InterventionCaseRepository interventionCaseRepository;
    private final TreeRepository treeRepository;
    private final EcoScoreService ecoScoreService;
    private final PriorityEngine priorityEngine;

    public RecoveryService(
            RecoveryVerificationRepository recoveryVerificationRepository,
            InterventionCaseRepository interventionCaseRepository,
            TreeRepository treeRepository,
            EcoScoreService ecoScoreService,
            PriorityEngine priorityEngine
    ) {
        this.recoveryVerificationRepository = recoveryVerificationRepository;
        this.interventionCaseRepository = interventionCaseRepository;
        this.treeRepository = treeRepository;
        this.ecoScoreService = ecoScoreService;
        this.priorityEngine = priorityEngine;
    }

    @Transactional
    public RecoveryVerificationDto submitVerification(RecoveryVerificationDto.VerifyRequest request, User currentUser) {
        InterventionCase intervention = interventionCaseRepository.findById(request.interventionCaseId())
                .orElseThrow(() -> new IllegalArgumentException("Intervention case not found with ID: " + request.interventionCaseId()));

        Tree tree = intervention.getTree();

        RecoveryVerification verification = new RecoveryVerification();
        verification.setInterventionCase(intervention);
        verification.setTree(tree);
        verification.setVerifiedBy(currentUser);
        verification.setVerificationImageUrl(request.verificationImageUrl());
        verification.setOutcome(request.outcome());
        verification.setAssessedHealthStatus(request.assessedHealthStatus() != null ? request.assessedHealthStatus() : "HEALTHY");
        verification.setNotes(request.notes());
        verification.setVerifiedAt(LocalDateTime.now());

        verification = recoveryVerificationRepository.save(verification);

        // Update intervention status
        if ("RECOVERED".equalsIgnoreCase(request.outcome())) {
            intervention.setStatus("VERIFIED_RECOVERED");
            intervention.setVerifiedAt(LocalDateTime.now());

            if (tree != null) {
                tree.setHealthStatus(request.assessedHealthStatus() != null ? request.assessedHealthStatus() : "HEALTHY");
                tree.setSeverity("LOW");
                tree.setLifecycleStatus("RECOVERED");
                tree.setLastAssessedAt(LocalDateTime.now());
                var pResult = priorityEngine.calculatePriority(tree, 0, false, false);
                tree.setPriorityScore(pResult.score());
                tree.setPriorityLevel(pResult.level());
                tree.setPriorityReasonsJson(pResult.reasonsJson());
                treeRepository.save(tree);
            }
        } else if ("NEEDS_FOLLOW_UP".equalsIgnoreCase(request.outcome())) {
            intervention.setStatus("IN_PROGRESS");
            intervention.setActionNotes("Follow-up required: " + request.notes());
        }

        interventionCaseRepository.save(intervention);

        // Award points
        if (currentUser != null) {
            ecoScoreService.awardPoints(
                    currentUser,
                    75,
                    "RECOVERY_VERIFICATION",
                    "Completed recovery verification audit for tree " + (tree != null ? tree.getTreeCode() : "N/A"),
                    verification.getId()
            );
        }

        return RecoveryVerificationDto.fromEntity(verification);
    }

    public List<RecoveryVerificationDto> getTreeVerifications(UUID treeId) {
        Tree tree = treeRepository.findById(treeId)
                .orElseThrow(() -> new IllegalArgumentException("Tree not found with ID: " + treeId));
        return recoveryVerificationRepository.findByTreeOrderByVerifiedAtDesc(tree).stream()
                .map(RecoveryVerificationDto::fromEntity)
                .collect(Collectors.toList());
    }
}

package org.ecowardos.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ecowardos.dto.MlAnalysisResponseDto;
import org.ecowardos.dto.TreeScanDto;
import org.ecowardos.entity.*;
import org.ecowardos.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ScanService {

    private static final Logger logger = LoggerFactory.getLogger(ScanService.class);

    private final FileStorageService fileStorageService;
    private final MlClientService mlClientService;
    private final TreeRepository treeRepository;
    private final WardRepository wardRepository;
    private final TreeScanRepository treeScanRepository;
    private final CitizenReportRepository citizenReportRepository;
    private final InterventionCaseRepository interventionCaseRepository;
    private final PriorityEngine priorityEngine;
    private final EcoScoreService ecoScoreService;
    private final ObjectMapper objectMapper;

    public ScanService(
            FileStorageService fileStorageService,
            MlClientService mlClientService,
            TreeRepository treeRepository,
            WardRepository wardRepository,
            TreeScanRepository treeScanRepository,
            CitizenReportRepository citizenReportRepository,
            InterventionCaseRepository interventionCaseRepository,
            PriorityEngine priorityEngine,
            EcoScoreService ecoScoreService,
            ObjectMapper objectMapper
    ) {
        this.fileStorageService = fileStorageService;
        this.mlClientService = mlClientService;
        this.treeRepository = treeRepository;
        this.wardRepository = wardRepository;
        this.treeScanRepository = treeScanRepository;
        this.citizenReportRepository = citizenReportRepository;
        this.interventionCaseRepository = interventionCaseRepository;
        this.priorityEngine = priorityEngine;
        this.ecoScoreService = ecoScoreService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TreeScanDto processScan(
            MultipartFile file,
            UUID treeId,
            Double latitude,
            Double longitude,
            String locationDescription,
            String species,
            User currentUser
    ) {
        // 1. Store image locally
        String imageUrl = fileStorageService.storeFile(file);

        // 2. Call ML Service for botanical computer vision analysis
        MlAnalysisResponseDto aiResult = mlClientService.analyzeTreeImage(file);

        // 3. Locate or create Tree
        Tree tree;
        if (treeId != null) {
            tree = treeRepository.findById(treeId)
                    .orElseThrow(() -> new IllegalArgumentException("Tree not found with ID: " + treeId));
        } else {
            // Auto-detect or select default ward
            Ward ward = wardRepository.findAll().stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("No default ward found in database."));

            String treeCode = "BLR-TREE-" + String.format("%05d", (int) (Math.random() * 90000 + 10000));
            tree = new Tree();
            tree.setTreeCode(treeCode);
            tree.setSpecies(species != null && !species.isBlank() ? species : "Urban Street Tree");
            tree.setCommonName(tree.getSpecies());
            tree.setLocationDescription(locationDescription != null ? locationDescription : "Citizen GPS Observation");
            tree.setLatitude(latitude != null ? latitude : 12.9716);
            tree.setLongitude(longitude != null ? longitude : 77.5946);
            tree.setWard(ward);
            tree.setCreatedAt(LocalDateTime.now());
            tree.setLifecycleStatus("ACTIVE");
        }

        // 4. Update Tree with latest AI assessment
        tree.setImageUrl(imageUrl);
        tree.setHealthStatus(aiResult.condition());
        tree.setSeverity(aiResult.severity());
        tree.setAiConfidence(aiResult.confidence());
        tree.setLastAssessedAt(LocalDateTime.now());
        tree.setUpdatedAt(LocalDateTime.now());

        // 5. Recalculate transparent Priority Score
        long activeReports = citizenReportRepository.countByTreeAndStatus(tree, "SUBMITTED");
        boolean hasActiveIntervention = interventionCaseRepository.findTopByTreeOrderByCreatedAtDesc(tree)
                .map(i -> !"CLOSED".equals(i.getStatus()) && !"VERIFIED_RECOVERED".equals(i.getStatus()))
                .orElse(false);

        var priorityResult = priorityEngine.calculatePriority(tree, activeReports, false, hasActiveIntervention);
        tree.setPriorityScore(priorityResult.score());
        tree.setPriorityLevel(priorityResult.level());
        tree.setPriorityReasonsJson(priorityResult.reasonsJson());

        tree = treeRepository.save(tree);

        // 6. Create and persist TreeScan entity
        TreeScan scan = new TreeScan();
        scan.setTree(tree);
        scan.setUser(currentUser);
        scan.setImageUrl(imageUrl);
        scan.setLatitude(latitude != null ? latitude : tree.getLatitude());
        scan.setLongitude(longitude != null ? longitude : tree.getLongitude());
        scan.setCondition(aiResult.condition());
        scan.setSeverity(aiResult.severity());
        scan.setConfidence(aiResult.confidence());
        scan.setRecommendation(aiResult.recommendation());
        scan.setExplanation(aiResult.explanation());
        scan.setModelVersion(aiResult.modelVersion());
        scan.setAssessmentType(aiResult.assessmentType());
        scan.setScannedAt(LocalDateTime.now());

        try {
            scan.setIndicatorsJson(objectMapper.writeValueAsString(aiResult.visibleIndicators()));
        } catch (JsonProcessingException e) {
            scan.setIndicatorsJson("[]");
        }

        scan = treeScanRepository.save(scan);

        // 7. If critical or diseased, create municipal intervention triage case if none exists
        if (("CRITICAL".equals(aiResult.condition()) || "POSSIBLY_DISEASED".equals(aiResult.condition())) && !hasActiveIntervention) {
            InterventionCase intervention = new InterventionCase();
            intervention.setTree(tree);
            intervention.setPriorityScore(tree.getPriorityScore());
            intervention.setStatus("REPORTED");
            intervention.setInterventionType("CRITICAL".equals(aiResult.condition()) ? "WATERING" : "PEST_TREATMENT");
            intervention.setActionNotes("Auto-triaged by AI Health Assessment: " + aiResult.explanation());
            intervention.setBeforeImageUrl(imageUrl);
            intervention.setCreatedAt(LocalDateTime.now());
            intervention.setUpdatedAt(LocalDateTime.now());
            interventionCaseRepository.save(intervention);
        }

        // 8. Award EcoScore (+25 points for valid scan)
        if (currentUser != null) {
            ecoScoreService.awardPoints(
                    currentUser,
                    25,
                    "TREE_SCAN",
                    "Scanned and cataloged tree " + tree.getTreeCode(),
                    scan.getId()
            );
        }

        return TreeScanDto.fromEntity(scan);
    }
}

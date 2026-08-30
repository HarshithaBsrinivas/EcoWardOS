package org.ecowardos.service;

import org.ecowardos.dto.*;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.User;
import org.ecowardos.entity.Ward;
import org.ecowardos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TreeService {

    private final TreeRepository treeRepository;
    private final WardRepository wardRepository;
    private final TreeScanRepository treeScanRepository;
    private final CitizenReportRepository citizenReportRepository;
    private final TreeAdoptionRepository treeAdoptionRepository;
    private final InterventionCaseRepository interventionCaseRepository;
    private final PriorityEngine priorityEngine;

    public TreeService(
            TreeRepository treeRepository,
            WardRepository wardRepository,
            TreeScanRepository treeScanRepository,
            CitizenReportRepository citizenReportRepository,
            TreeAdoptionRepository treeAdoptionRepository,
            InterventionCaseRepository interventionCaseRepository,
            PriorityEngine priorityEngine
    ) {
        this.treeRepository = treeRepository;
        this.wardRepository = wardRepository;
        this.treeScanRepository = treeScanRepository;
        this.citizenReportRepository = citizenReportRepository;
        this.treeAdoptionRepository = treeAdoptionRepository;
        this.interventionCaseRepository = interventionCaseRepository;
        this.priorityEngine = priorityEngine;
    }

    public List<TreeDto.Summary> getTrees(UUID wardId, String healthStatus, String severity, String query) {
        List<Tree> trees = treeRepository.filterTrees(wardId, healthStatus, severity, query);
        return trees.stream()
                .map(TreeDto.Summary::fromEntity)
                .collect(Collectors.toList());
    }

    public List<TreeDto.Summary> getNearbyTrees(Double lat, Double lng, Double radiusKm) {
        if (radiusKm == null || radiusKm <= 0) radiusKm = 2.0;

        // Bounding box approximation (~111km per latitude degree)
        double latDelta = radiusKm / 111.0;
        double lngDelta = radiusKm / (111.0 * Math.cos(Math.toRadians(lat)));

        List<Tree> candidates = treeRepository.findTreesInBoundingBox(
                lat - latDelta, lat + latDelta,
                lng - lngDelta, lng + lngDelta
        );

        final double finalRadius = radiusKm;
        return candidates.stream()
                .filter(t -> calculateHaversineDistance(lat, lng, t.getLatitude(), t.getLongitude()) <= finalRadius)
                .sorted(Comparator.comparingDouble(t -> calculateHaversineDistance(lat, lng, t.getLatitude(), t.getLongitude())))
                .map(TreeDto.Summary::fromEntity)
                .collect(Collectors.toList());
    }

    public TreeDto.Detail getTreeDetail(UUID id, User currentUser) {
        Tree tree = treeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tree not found with ID: " + id));

        boolean isAdoptedByMe = false;
        if (currentUser != null) {
            isAdoptedByMe = treeAdoptionRepository.existsByTreeAndUserAndStatus(tree, currentUser, "ACTIVE");
        }

        var scans = treeScanRepository.findByTreeOrderByScannedAtDesc(tree);
        var reports = citizenReportRepository.findByTreeOrderByCreatedAtDesc(tree);
        var interventions = interventionCaseRepository.findByTreeOrderByCreatedAtDesc(tree);

        return new TreeDto.Detail(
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
                tree.getPriorityReasonsJson(),
                tree.getLifecycleStatus(),
                tree.getImageUrl(),
                tree.getLastAssessedAt(),
                tree.getCreatedAt(),
                isAdoptedByMe,
                (long) scans.size(),
                (long) reports.stream().filter(r -> !"RESOLVED".equals(r.getStatus()) && !"REJECTED".equals(r.getStatus())).count(),
                scans.stream().limit(10).map(TreeScanDto::fromEntity).collect(Collectors.toList()),
                reports.stream().limit(10).map(CitizenReportDto::fromEntity).collect(Collectors.toList()),
                interventions.stream().map(InterventionCaseDto::fromEntity).collect(Collectors.toList())
        );
    }

    @Transactional
    public TreeDto.Summary createTree(TreeDto.CreateRequest request) {
        Ward ward = null;
        if (request.wardId() != null) {
            ward = wardRepository.findById(request.wardId()).orElse(null);
        }
        if (ward == null) {
            ward = wardRepository.findAll().stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("No default ward available."));
        }

        String treeCode = "BLR-TREE-" + String.format("%05d", (int) (Math.random() * 90000 + 10000));
        Tree tree = new Tree();
        tree.setTreeCode(treeCode);
        tree.setSpecies(request.species() != null && !request.species().isBlank() ? request.species() : "Urban Canopy Tree");
        tree.setCommonName(request.commonName() != null ? request.commonName() : tree.getSpecies());
        tree.setLocationDescription(request.locationDescription());
        tree.setLatitude(request.latitude());
        tree.setLongitude(request.longitude());
        tree.setWard(ward);
        tree.setHealthStatus("HEALTHY");
        tree.setSeverity("LOW");
        tree.setAiConfidence(0.90);
        tree.setPriorityScore(15);
        tree.setPriorityLevel("NORMAL");
        tree.setLifecycleStatus("ACTIVE");
        tree.setImageUrl(request.imageUrl());
        tree.setCreatedAt(LocalDateTime.now());
        tree.setUpdatedAt(LocalDateTime.now());
        tree.setLastAssessedAt(LocalDateTime.now());

        var priorityResult = priorityEngine.calculatePriority(tree, 0, false, false);
        tree.setPriorityScore(priorityResult.score());
        tree.setPriorityLevel(priorityResult.level());
        tree.setPriorityReasonsJson(priorityResult.reasonsJson());

        tree = treeRepository.save(tree);
        return TreeDto.Summary::fromEntity.apply(tree);
    }

    public double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of earth in KM
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}

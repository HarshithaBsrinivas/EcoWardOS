package org.ecowardos;

import org.ecowardos.dto.TreeDto;
import org.ecowardos.entity.Role;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.User;
import org.ecowardos.entity.Ward;
import org.ecowardos.repository.*;
import org.ecowardos.service.PriorityEngine;
import org.ecowardos.service.TreeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TreeServiceTest {

    @Mock
    private TreeRepository treeRepository;
    @Mock
    private WardRepository wardRepository;
    @Mock
    private TreeScanRepository treeScanRepository;
    @Mock
    private CitizenReportRepository citizenReportRepository;
    @Mock
    private TreeAdoptionRepository treeAdoptionRepository;
    @Mock
    private InterventionCaseRepository interventionCaseRepository;
    @Mock
    private PriorityEngine priorityEngine;

    @InjectMocks
    private TreeService treeService;

    private Tree sampleTree;
    private Ward sampleWard;

    @BeforeEach
    void setUp() {
        sampleWard = new Ward("W-082", "Indiranagar", "Bengaluru", "East", 12.9784, 77.6408);
        sampleWard.setId(UUID.randomUUID());

        sampleTree = new Tree();
        sampleTree.setId(UUID.randomUUID());
        sampleTree.setTreeCode("BLR-TREE-11111");
        sampleTree.setSpecies("Neem");
        sampleTree.setLatitude(12.9784);
        sampleTree.setLongitude(77.6408);
        sampleTree.setWard(sampleWard);
        sampleTree.setHealthStatus("HEALTHY");
        sampleTree.setSeverity("LOW");
        sampleTree.setPriorityScore(15);
    }

    @Test
    void getTreeDetail_ValidId_ReturnsDetail() {
        when(treeRepository.findById(sampleTree.getId())).thenReturn(Optional.of(sampleTree));
        when(treeScanRepository.findByTreeOrderByScannedAtDesc(sampleTree)).thenReturn(List.of());
        when(citizenReportRepository.findByTreeOrderByCreatedAtDesc(sampleTree)).thenReturn(List.of());
        when(interventionCaseRepository.findByTreeOrderByCreatedAtDesc(sampleTree)).thenReturn(List.of());

        TreeDto.Detail detail = treeService.getTreeDetail(sampleTree.getId(), null);

        assertNotNull(detail);
        assertEquals("BLR-TREE-11111", detail.treeCode());
        assertEquals("HEALTHY", detail.healthStatus());
    }

    @Test
    void calculateHaversineDistance_ValidCoords_ReturnsAccurateDistance() {
        // Distance between Indiranagar (12.9784, 77.6408) and MG Road (12.9756, 77.6066) ~ 3.7 km
        double distance = treeService.calculateHaversineDistance(12.9784, 77.6408, 12.9756, 77.6066);
        assertTrue(distance > 3.0 && distance < 4.5, "Distance should be ~3.7 km");
    }
}

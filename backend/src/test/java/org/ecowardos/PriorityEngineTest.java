package org.ecowardos;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.Ward;
import org.ecowardos.service.PriorityEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class PriorityEngineTest {

    private PriorityEngine priorityEngine;

    @BeforeEach
    void setUp() {
        priorityEngine = new PriorityEngine(new ObjectMapper());
    }

    @Test
    void calculatePriority_CriticalSeverity_YieldsHighPriorityScore() {
        Tree tree = new Tree();
        tree.setTreeCode("BLR-TREE-TEST1");
        tree.setSeverity("CRITICAL");
        tree.setLocationDescription("Main 100ft Road Avenue");
        tree.setLastAssessedAt(LocalDateTime.now().minusDays(45));

        var result = priorityEngine.calculatePriority(tree, 3, true, false);

        assertTrue(result.score() >= 70, "Score should be >= 70 for critical tree with reports and road proximity");
        assertEquals("CRITICAL", result.level());
        assertNotNull(result.reasons());
        assertFalse(result.reasons().isEmpty());
    }

    @Test
    void calculatePriority_HealthyTree_YieldsLowPriorityScore() {
        Tree tree = new Tree();
        tree.setTreeCode("BLR-TREE-TEST2");
        tree.setSeverity("LOW");
        tree.setLocationDescription("Private compound garden");
        tree.setLastAssessedAt(LocalDateTime.now().minusDays(5));

        var result = priorityEngine.calculatePriority(tree, 0, false, false);

        assertTrue(result.score() <= 30, "Score should be <= 30 for healthy tree with no reports");
        assertEquals("NORMAL", result.level());
    }
}

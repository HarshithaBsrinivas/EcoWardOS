package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ecowardos.dto.InterventionCaseDto;
import org.ecowardos.service.InterventionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/interventions")
@Tag(name = "Municipal Interventions", description = "Priority triage queue, arborist assignments, and lifecycle tracking")
public class InterventionController {

    private final InterventionService interventionService;

    public InterventionController(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @GetMapping("/queue")
    @Operation(summary = "Get authority priority triage queue", description = "Returns prioritized intervention cases sorted by explainable Priority Score.")
    public ResponseEntity<List<InterventionCaseDto>> getPriorityQueue(
            @RequestParam(required = false) UUID wardId,
            @RequestParam(required = false) String status
    ) {
        return ResponseEntity.ok(interventionService.getPriorityQueue(wardId, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get intervention details", description = "Retrieves an intervention case by ID.")
    public ResponseEntity<InterventionCaseDto> getInterventionById(@PathVariable UUID id) {
        return ResponseEntity.ok(interventionService.getInterventionById(id));
    }

    @PostMapping("/{id}/assign")
    @Operation(summary = "Assign intervention to officer/field team", description = "Updates intervention status to ASSIGNED and records target action.")
    public ResponseEntity<InterventionCaseDto> assignIntervention(
            @PathVariable UUID id,
            @RequestBody InterventionCaseDto.AssignRequest request
    ) {
        return ResponseEntity.ok(interventionService.assignIntervention(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update intervention lifecycle status", description = "Progresses case: ASSIGNED -> IN_PROGRESS -> ACTION_COMPLETED -> RECOVERY_MONITORING.")
    public ResponseEntity<InterventionCaseDto> updateStatus(
            @PathVariable UUID id,
            @RequestBody InterventionCaseDto.StatusUpdateRequest request
    ) {
        return ResponseEntity.ok(interventionService.updateStatus(id, request));
    }
}

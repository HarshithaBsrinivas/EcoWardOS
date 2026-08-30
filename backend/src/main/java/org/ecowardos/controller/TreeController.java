package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ecowardos.dto.TreeDto;
import org.ecowardos.entity.User;
import org.ecowardos.service.AuthService;
import org.ecowardos.service.TreeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/trees")
@Tag(name = "Tree Intelligence", description = "Urban tree registry, spatial queries, and digital profiles")
public class TreeController {

    private final TreeService treeService;
    private final AuthService authService;

    public TreeController(TreeService treeService, AuthService authService) {
        this.treeService = treeService;
        this.authService = authService;
    }

    @GetMapping
    @Operation(summary = "Query urban trees", description = "Filters trees by ward, health condition, severity, or search text.")
    public ResponseEntity<List<TreeDto.Summary>> getTrees(
            @RequestParam(required = false) UUID wardId,
            @RequestParam(required = false) String healthStatus,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String query
    ) {
        return ResponseEntity.ok(treeService.getTrees(wardId, healthStatus, severity, query));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby trees", description = "Computes spatial distance and returns trees within radius (km).")
    public ResponseEntity<List<TreeDto.Summary>> getNearbyTrees(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(required = false, defaultValue = "2.0") Double radiusKm
    ) {
        return ResponseEntity.ok(treeService.getNearbyTrees(lat, lng, radiusKm));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get digital tree profile", description = "Retrieves complete tree profile, scan history, citizen reports, and interventions.")
    public ResponseEntity<TreeDto.Detail> getTreeDetail(@PathVariable UUID id) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(treeService.getTreeDetail(id, currentUser));
    }

    @PostMapping
    @Operation(summary = "Register new tree", description = "Creates a new urban tree record in the municipal inventory.")
    public ResponseEntity<TreeDto.Summary> createTree(@RequestBody TreeDto.CreateRequest request) {
        return ResponseEntity.ok(treeService.createTree(request));
    }
}

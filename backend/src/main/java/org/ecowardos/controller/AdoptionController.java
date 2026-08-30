package org.ecowardos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ecowardos.dto.TreeAdoptionDto;
import org.ecowardos.entity.User;
import org.ecowardos.service.AdoptionService;
import org.ecowardos.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/adoptions")
@Tag(name = "Tree Adoption", description = "Civic guardianship and neighborhood tree care adoption")
public class AdoptionController {

    private final AdoptionService adoptionService;
    private final AuthService authService;

    public AdoptionController(AdoptionService adoptionService, AuthService authService) {
        this.adoptionService = adoptionService;
        this.authService = authService;
    }

    @PostMapping
    @Operation(summary = "Adopt an urban tree", description = "Enables a citizen to become the guardian of an urban tree.")
    public ResponseEntity<TreeAdoptionDto> adoptTree(@RequestBody TreeAdoptionDto.AdoptRequest request) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(adoptionService.adoptTree(request, currentUser));
    }

    @GetMapping("/my-adoptions")
    @Operation(summary = "Get my adopted trees", description = "Lists all trees currently adopted by the authenticated user.")
    public ResponseEntity<List<TreeAdoptionDto>> getMyAdoptions() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return ResponseEntity.ok(adoptionService.getMyAdoptions(currentUser));
    }

    @DeleteMapping("/{treeId}/relinquish")
    @Operation(summary = "Relinquish tree adoption", description = "Releases guardianship of a tree.")
    public ResponseEntity<Void> relinquishAdoption(@PathVariable UUID treeId) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        adoptionService.relinquishAdoption(treeId, currentUser);
        return ResponseEntity.noContent().build();
    }
}

package org.ecowardos.service;

import org.ecowardos.dto.TreeAdoptionDto;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.TreeAdoption;
import org.ecowardos.entity.User;
import org.ecowardos.repository.TreeAdoptionRepository;
import org.ecowardos.repository.TreeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdoptionService {

    private final TreeAdoptionRepository treeAdoptionRepository;
    private final TreeRepository treeRepository;
    private final EcoScoreService ecoScoreService;

    public AdoptionService(
            TreeAdoptionRepository treeAdoptionRepository,
            TreeRepository treeRepository,
            EcoScoreService ecoScoreService
    ) {
        this.treeAdoptionRepository = treeAdoptionRepository;
        this.treeRepository = treeRepository;
        this.ecoScoreService = ecoScoreService;
    }

    @Transactional
    public TreeAdoptionDto adoptTree(TreeAdoptionDto.AdoptRequest request, User currentUser) {
        Tree tree = treeRepository.findById(request.treeId())
                .orElseThrow(() -> new IllegalArgumentException("Tree not found with ID: " + request.treeId()));

        if (treeAdoptionRepository.existsByTreeAndUserAndStatus(tree, currentUser, "ACTIVE")) {
            throw new IllegalStateException("You have already adopted this tree.");
        }

        TreeAdoption adoption = new TreeAdoption(tree, currentUser, request.notes());
        adoption = treeAdoptionRepository.save(adoption);

        // Award points (+50 points for tree adoption)
        ecoScoreService.awardPoints(
                currentUser,
                50,
                "TREE_ADOPTION",
                "Adopted tree " + tree.getTreeCode() + " as a neighborhood guardian",
                adoption.getId()
        );

        return TreeAdoptionDto.fromEntity(adoption);
    }

    @Transactional
    public void relinquishAdoption(UUID treeId, User currentUser) {
        Tree tree = treeRepository.findById(treeId)
                .orElseThrow(() -> new IllegalArgumentException("Tree not found with ID: " + treeId));

        TreeAdoption adoption = treeAdoptionRepository.findByTreeAndStatus(tree, "ACTIVE")
                .filter(a -> a.getUser().getId().equals(currentUser.getId()))
                .orElseThrow(() -> new IllegalStateException("No active adoption found for this tree by current user."));

        adoption.setStatus("RELINQUISHED");
        treeAdoptionRepository.save(adoption);
    }

    public List<TreeAdoptionDto> getMyAdoptions(User currentUser) {
        return treeAdoptionRepository.findByUserAndStatus(currentUser, "ACTIVE").stream()
                .map(TreeAdoptionDto::fromEntity)
                .collect(Collectors.toList());
    }
}

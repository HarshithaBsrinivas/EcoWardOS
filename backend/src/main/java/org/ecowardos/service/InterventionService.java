package org.ecowardos.service;

import org.ecowardos.dto.InterventionCaseDto;
import org.ecowardos.entity.InterventionCase;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.User;
import org.ecowardos.repository.InterventionCaseRepository;
import org.ecowardos.repository.TreeRepository;
import org.ecowardos.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InterventionService {

    private final InterventionCaseRepository interventionCaseRepository;
    private final TreeRepository treeRepository;
    private final UserRepository userRepository;

    public InterventionService(
            InterventionCaseRepository interventionCaseRepository,
            TreeRepository treeRepository,
            UserRepository userRepository
    ) {
        this.interventionCaseRepository = interventionCaseRepository;
        this.treeRepository = treeRepository;
        this.userRepository = userRepository;
    }

    public List<InterventionCaseDto> getPriorityQueue(UUID wardId, String status) {
        return interventionCaseRepository.findPriorityQueue(wardId, status).stream()
                .map(InterventionCaseDto::fromEntity)
                .collect(Collectors.toList());
    }

    public InterventionCaseDto getInterventionById(UUID id) {
        InterventionCase item = interventionCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Intervention case not found with ID: " + id));
        return InterventionCaseDto.fromEntity(item);
    }

    @Transactional
    public InterventionCaseDto assignIntervention(UUID caseId, InterventionCaseDto.AssignRequest request) {
        InterventionCase item = interventionCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Intervention case not found with ID: " + caseId));

        if (request.assignedToUserId() != null) {
            User officer = userRepository.findById(request.assignedToUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Assigned officer user not found with ID: " + request.assignedToUserId()));
            item.setAssignedTo(officer);
        }

        if (request.interventionType() != null) {
            item.setInterventionType(request.interventionType());
        }
        if (request.actionNotes() != null) {
            item.setActionNotes(request.actionNotes());
        }

        item.setStatus("ASSIGNED");
        item.setAssignedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());

        Tree tree = item.getTree();
        if (tree != null) {
            tree.setLifecycleStatus("UNDER_INTERVENTION");
            treeRepository.save(tree);
        }

        item = interventionCaseRepository.save(item);
        return InterventionCaseDto.fromEntity(item);
    }

    @Transactional
    public InterventionCaseDto updateStatus(UUID caseId, InterventionCaseDto.StatusUpdateRequest request) {
        InterventionCase item = interventionCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Intervention case not found with ID: " + caseId));

        String newStatus = request.status();
        item.setStatus(newStatus);
        if (request.actionNotes() != null) {
            item.setActionNotes(request.actionNotes());
        }
        if (request.afterImageUrl() != null) {
            item.setAfterImageUrl(request.afterImageUrl());
        }

        if ("ACTION_COMPLETED".equals(newStatus)) {
            item.setCompletedAt(LocalDateTime.now());
            item.setStatus("RECOVERY_MONITORING");
        }

        item.setUpdatedAt(LocalDateTime.now());
        item = interventionCaseRepository.save(item);
        return InterventionCaseDto.fromEntity(item);
    }
}

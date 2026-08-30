package org.ecowardos.repository;

import org.ecowardos.entity.InterventionCase;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InterventionCaseRepository extends JpaRepository<InterventionCase, UUID> {
    List<InterventionCase> findByTreeOrderByCreatedAtDesc(Tree tree);
    List<InterventionCase> findByAssignedToOrderByCreatedAtDesc(User user);
    List<InterventionCase> findByStatusOrderByPriorityScoreDesc(String status);
    Optional<InterventionCase> findTopByTreeOrderByCreatedAtDesc(Tree tree);

    @Query("SELECT i FROM InterventionCase i WHERE " +
           "(:wardId IS NULL OR i.tree.ward.id = :wardId) AND " +
           "(:status IS NULL OR i.status = :status) " +
           "ORDER BY i.priorityScore DESC, i.createdAt DESC")
    List<InterventionCase> findPriorityQueue(
            @Param("wardId") UUID wardId,
            @Param("status") String status
    );

    long countByStatus(String status);
}

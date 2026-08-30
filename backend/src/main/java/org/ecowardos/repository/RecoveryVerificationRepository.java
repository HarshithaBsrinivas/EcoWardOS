package org.ecowardos.repository;

import org.ecowardos.entity.InterventionCase;
import org.ecowardos.entity.RecoveryVerification;
import org.ecowardos.entity.Tree;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecoveryVerificationRepository extends JpaRepository<RecoveryVerification, UUID> {
    List<RecoveryVerification> findByTreeOrderByVerifiedAtDesc(Tree tree);
    Optional<RecoveryVerification> findByInterventionCase(InterventionCase interventionCase);
    long countByOutcome(String outcome);
}

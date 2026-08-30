package org.ecowardos.repository;

import org.ecowardos.entity.Tree;
import org.ecowardos.entity.TreeAdoption;
import org.ecowardos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TreeAdoptionRepository extends JpaRepository<TreeAdoption, UUID> {
    List<TreeAdoption> findByUserAndStatus(User user, String status);
    Optional<TreeAdoption> findByTreeAndStatus(Tree tree, String status);
    boolean existsByTreeAndStatus(Tree tree, String status);
    boolean existsByTreeAndUserAndStatus(Tree tree, User user, String status);
    long countByUserAndStatus(User user, String status);
}

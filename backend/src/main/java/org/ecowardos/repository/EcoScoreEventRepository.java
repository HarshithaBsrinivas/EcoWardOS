package org.ecowardos.repository;

import org.ecowardos.entity.EcoScoreEvent;
import org.ecowardos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EcoScoreEventRepository extends JpaRepository<EcoScoreEvent, UUID> {
    List<EcoScoreEvent> findByUserOrderByCreatedAtDesc(User user);
    long countByUser(User user);
}

package org.ecowardos.repository;

import org.ecowardos.entity.CitizenReport;
import org.ecowardos.entity.Tree;
import org.ecowardos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CitizenReportRepository extends JpaRepository<CitizenReport, UUID> {
    List<CitizenReport> findByTreeOrderByCreatedAtDesc(Tree tree);
    List<CitizenReport> findByUserOrderByCreatedAtDesc(User user);
    List<CitizenReport> findByStatusOrderByCreatedAtDesc(String status);
    long countByTreeAndStatus(Tree tree, String status);
    long countByUser(User user);
    long countByStatus(String status);
}

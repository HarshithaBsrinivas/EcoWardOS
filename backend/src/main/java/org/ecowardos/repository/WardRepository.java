package org.ecowardos.repository;

import org.ecowardos.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WardRepository extends JpaRepository<Ward, UUID> {
    Optional<Ward> findByWardNumber(String wardNumber);
    Optional<Ward> findByNameIgnoreCase(String name);
}

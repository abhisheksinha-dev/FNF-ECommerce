package com.fnf.repository.catalog;

import com.fnf.entity.catalog.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BrandRepository extends JpaRepository<Brand, UUID> {

    boolean existsByName(String name);

    boolean existsBySlug(String slug);

    Optional<Brand> findByIdAndIsDeletedFalse(UUID id);

    List<Brand> findAllByIsActiveTrueAndIsDeletedFalse();
}

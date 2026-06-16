package com.fnf.repository.catalog;

import com.fnf.entity.catalog.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsBySlug(String slug);

    boolean existsBySku(String sku);

    Optional<Product> findByIdAndIsDeletedFalse(UUID id);

    List<Product> findAllByIsActiveTrueAndIsDeletedFalse();
}

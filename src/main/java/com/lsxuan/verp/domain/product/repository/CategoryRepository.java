package com.lsxuan.verp.domain.product.repository;

import com.lsxuan.verp.domain.product.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {

    Optional<Category> findById(UUID id);

    /**
     * Returns all top-level and second-level categories in one call — the tree is small enough to assemble in memory.
     */
    List<Category> findAll();

    List<Category> findByParentId(UUID parentId);

    void save(Category category);
}
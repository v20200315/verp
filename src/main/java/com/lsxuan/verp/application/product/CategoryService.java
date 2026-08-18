package com.lsxuan.verp.application.product;

import com.lsxuan.verp.domain.product.model.Category;
import com.lsxuan.verp.domain.product.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    private final CategoryRepository repository; // Sole dependency; all persistence goes through this port

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UUID createTopLevel(String name) {
        Category category = Category.createTopLevel(name);
        repository.save(category);
        return category.getId();
    }

    @Transactional
    public UUID createSubCategory(UUID parentId, String name) {
        Category parent = repository.findById(parentId)
                .orElseThrow(() -> new IllegalArgumentException("Parent category not found: " + parentId));
        Category child = Category.createSubCategory(parent, name);  // depth rule enforced inside the aggregate
        repository.save(child);
        return child.getId();
    }

    @Transactional
    public void rename(UUID categoryId, String newName) {
        Category category = repository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));
        category.rename(newName);
        repository.save(category);
    }

    @Transactional
    public void disable(UUID categoryId) {
        Category category = repository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));
        category.disable();
        repository.save(category);
    }

    public List<Category> listAll() {
        return repository.findAll();
    }
}
package com.lsxuan.verp.interfaces.product;

import com.lsxuan.verp.application.product.CategoryService;
import com.lsxuan.verp.domain.product.model.Category;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service; // Only talks to the application service, never touches Category directly

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @PostMapping("/top-level")
    public UUID createTopLevel(@RequestBody CreateCategoryRequest req) {
        return service.createTopLevel(req.name());
    }

    @PostMapping("/{parentId}/sub")
    public UUID createSubCategory(@PathVariable UUID parentId, @RequestBody CreateCategoryRequest req) {
        return service.createSubCategory(parentId, req.name());
    }

    @PutMapping("/{categoryId}/name")
    public void rename(@PathVariable UUID categoryId, @RequestBody CreateCategoryRequest req) {
        service.rename(categoryId, req.name());
    }

    @DeleteMapping("/{categoryId}")
    public void disable(@PathVariable UUID categoryId) {
        service.disable(categoryId);
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return service.listAll().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getParentId(), c.getCategoryName(), c.getLevel(), c.isEnabled()))
                .toList();
    }

    public record CreateCategoryRequest(
            String name  // Category name entered by the caller
    ) {
    }

    public record CategoryResponse(
            UUID id,          // Category's own id
            UUID parentId,     // Parent category's id; null if top-level
            String name,       // Display name
            int level,         // 1 = top-level, 2 = sub-category
            boolean enabled     // Whether this category is currently active
    ) {
    }
}
package com.lsxuan.verp.domain.product.model;

import com.github.f4b6a3.uuid.UuidCreator;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(of = "id")
public class Category {

    private final UUID id;              // Primary key, UUIDv7 — time-ordered for index-friendly writes
    private final UUID parentId;        // Points to the parent category's id; null means this is a top-level (level 1) category
    private String categoryName;        // Display name of the category, e.g. "Smart Phone"
    private final int level;            // Depth in the tree: 1 = top-level, 2 = sub-category. Never exceeds 2 by design
    private int sortOrder;              // Display order among siblings at the same level
    private boolean enabled;            // Soft on/off switch; disabled categories are hidden but not deleted

    // All final fields are assigned here, and only here — this is the one place Java allows it
    private Category(UUID id, UUID parentId, String categoryName, int level, int sortOrder, boolean enabled) {
        this.id = id;
        this.parentId = parentId;
        this.categoryName = categoryName;
        this.level = level;
        this.sortOrder = sortOrder;
        this.enabled = enabled;
    }

    /**
     * Creates a new top-level (level 1) category.
     */
    public static Category createTopLevel(String categoryName) {
        return new Category(UuidCreator.getTimeOrderedEpoch(), null, categoryName, 1, 0, true);
    }

    /**
     * Creates a sub-category under an existing category. Fails if the parent is already level 2.
     */
    public static Category createSubCategory(Category parent, String categoryName) {
        if (parent.level >= 2) {
            throw new IllegalStateException(
                    "Category depth cannot exceed 2 levels; parent '" + parent.categoryName + "' is already level 2");
        }
        return new Category(UuidCreator.getTimeOrderedEpoch(), parent.id, categoryName, parent.level + 1, 0, true);
    }

    /**
     * Reconstructs a Category from persisted data. Used only by the infrastructure layer's converter.
     */
    public static Category rehydrate(UUID id, UUID parentId, String categoryName,
                                     int level, int sortOrder, boolean enabled) {
        return new Category(id, parentId, categoryName, level, sortOrder, enabled);
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be blank");
        }
        this.categoryName = newName;
    }

    public void disable() {
        this.enabled = false;
    }

    public void enable() {
        this.enabled = true;
    }

    public boolean isLeaf() {
        return this.level == 2;
    }
}
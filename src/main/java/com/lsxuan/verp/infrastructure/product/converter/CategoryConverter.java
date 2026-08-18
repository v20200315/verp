package com.lsxuan.verp.infrastructure.product.converter;

import com.lsxuan.verp.domain.product.model.Category;
import com.lsxuan.verp.infrastructure.product.dataobject.CategoryDO;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CategoryConverter {

    public CategoryDO toDO(Category category) {
        CategoryDO dataObject = new CategoryDO();
        dataObject.setId(category.getId().toString());                                  // UUID -> string for CHAR(36) column
        dataObject.setParentId(category.getParentId() != null ? category.getParentId().toString() : null); // null-safe for top-level
        dataObject.setCategoryName(category.getCategoryName());
        dataObject.setLevel(category.getLevel());
        dataObject.setSortOrder(category.getSortOrder());
        dataObject.setStatus(category.isEnabled());
        return dataObject;
    }

    public Category toDomain(CategoryDO d) {
        return Category.rehydrate(
                UUID.fromString(d.getId()),                                                  // string -> UUID
                d.getParentId() != null ? UUID.fromString(d.getParentId()) : null,            // null-safe for top-level
                d.getCategoryName(),
                d.getLevel(),
                d.getSortOrder(),
                d.getStatus()
        );
    }
}
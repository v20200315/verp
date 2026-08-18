package com.lsxuan.verp.infrastructure.product.dataobject;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("category")
public class CategoryDO {

    @TableId(value = "id", type = IdType.INPUT)  // ID is generated in the domain layer (UUIDv7), not by MyBatis-Plus
    private String id;                            // Stored as CHAR(36) string form of the UUID

    private String parentId;     // FK to category.id; null for top-level rows
    private String categoryName; // Mirrors Category.categoryName
    private Integer level;       // Mirrors Category.level (1 or 2)
    private Integer sortOrder;   // Mirrors Category.sortOrder
    private Boolean status;      // Maps DB column "status"; true = enabled, false = disabled

    @TableField(fill = FieldFill.INSERT)              // Auto-populated by MetaObjectHandler on insert only
    private LocalDateTime createdAt;                   // Row creation timestamp, set once and never changed

    @TableField(fill = FieldFill.INSERT_UPDATE)        // Auto-populated on both insert and update
    private LocalDateTime updatedAt;                    // Last-modified timestamp

    @TableField(fill = FieldFill.INSERT)               // Who created this row — set once, never overwritten
    private String createdBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)        // Who last modified this row
    private String updatedBy;
}
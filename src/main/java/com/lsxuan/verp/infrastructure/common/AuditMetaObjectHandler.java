package com.lsxuan.verp.infrastructure.common;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AuditMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        // Runs automatically whenever mapper.insert(...) is called on any DO with @TableField(fill=...)
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "createdBy", String.class, currentUser());
        this.strictInsertFill(metaObject, "updatedBy", String.class, currentUser());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // Runs automatically whenever mapper.updateById(...) is called; only touches the "updated" fields
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updatedBy", String.class, currentUser());
    }

    private String currentUser() {
        // Placeholder until Spring Security is wired up — see note below
        return "system";
    }
}
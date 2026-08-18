package com.lsxuan.verp.infrastructure.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsxuan.verp.infrastructure.product.dataobject.CategoryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<CategoryDO> {
    // Simple CRUD is handled by BaseMapper; no custom SQL needed for a 2-level tree
}
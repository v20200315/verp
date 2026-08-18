package com.lsxuan.verp.infrastructure.product.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lsxuan.verp.domain.product.model.Category;
import com.lsxuan.verp.domain.product.repository.CategoryRepository;
import com.lsxuan.verp.infrastructure.product.converter.CategoryConverter;
import com.lsxuan.verp.infrastructure.product.dataobject.CategoryDO;
import com.lsxuan.verp.infrastructure.product.mapper.CategoryMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class CategoryRepositoryImpl implements CategoryRepository {

    private final CategoryMapper mapper;         // MyBatis-Plus generated CRUD for CategoryDO
    private final CategoryConverter converter;   // Translates between Category (domain) and CategoryDO (persistence)

    public CategoryRepositoryImpl(CategoryMapper mapper, CategoryConverter converter) {
        this.mapper = mapper;
        this.converter = converter;
    }

    @Override
    public Optional<Category> findById(UUID id) {
        CategoryDO d = mapper.selectById(id.toString());
        return Optional.ofNullable(d).map(converter::toDomain);
    }

    @Override
    public List<Category> findAll() {
        return mapper.selectList(Wrappers.<CategoryDO>lambdaQuery().orderByAsc(CategoryDO::getLevel, CategoryDO::getSortOrder))
                .stream().map(converter::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Category> findByParentId(UUID parentId) {
        return mapper.selectList(Wrappers.<CategoryDO>lambdaQuery().eq(CategoryDO::getParentId, parentId.toString()))
                .stream().map(converter::toDomain).collect(Collectors.toList());
    }

    @Override
    public void save(Category category) {
        CategoryDO d = converter.toDO(category);
        if (mapper.selectById(d.getId()) == null) {
            mapper.insert(d);
        } else {
            mapper.updateById(d);
        }
    }
}
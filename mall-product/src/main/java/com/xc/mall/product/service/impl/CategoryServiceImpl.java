package com.xc.mall.product.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xc.mall.product.entity.Category;
import com.xc.mall.product.mapper.CategoryMapper;
import com.xc.mall.product.service.CategoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<Category> listAll() {
        return categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery().orderByAsc(Category::getSort));
    }

    @Override
    public Long create(Category category) {
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        category.setCreateTime(LocalDateTime.now());
        categoryMapper.insert(category);
        return category.getId();
    }
}

package com.xc.mall.product.service;

import com.xc.mall.product.entity.Category;

import java.util.List;

/**
 * 商品分类服务。
 */
public interface CategoryService {

    List<Category> listAll();

    Long create(Category category);
}

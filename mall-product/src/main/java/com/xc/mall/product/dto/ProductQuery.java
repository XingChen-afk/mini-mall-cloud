package com.xc.mall.product.dto;

import lombok.Data;

/**
 * 商品分页查询条件。
 */
@Data
public class ProductQuery {

    private long pageNum = 1;
    private long pageSize = 10;

    /** 按分类过滤，可空 */
    private Long categoryId;

    /** 按名称模糊搜索，可空 */
    private String keyword;
}

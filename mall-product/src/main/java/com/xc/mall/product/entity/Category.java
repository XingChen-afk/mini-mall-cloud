package com.xc.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品分类表 pms_category。支持一级 parentId=0 / 二级。
 */
@Data
@TableName("pms_category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 父分类 ID，顶级为 0 */
    private Long parentId;

    /** 排序值，越小越靠前 */
    private Integer sort;

    private LocalDateTime createTime;
}

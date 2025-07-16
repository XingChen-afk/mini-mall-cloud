package com.xc.mall.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xc.mall.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}

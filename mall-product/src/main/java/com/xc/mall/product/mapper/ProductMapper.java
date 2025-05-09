package com.xc.mall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xc.mall.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 原子扣减库存：只有库存足够时才会更新成功。
     *
     * @return 受影响行数，0 表示库存不足
     */
    @Update("update pms_product set stock = stock - #{count}, sales = sales + #{count} "
            + "where id = #{id} and stock >= #{count}")
    int deductStock(@Param("id") Long id, @Param("count") int count);
}

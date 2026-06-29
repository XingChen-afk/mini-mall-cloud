package com.xc.mall.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xc.mall.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper，基础 CRUD 由 MyBatis-Plus 提供。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}

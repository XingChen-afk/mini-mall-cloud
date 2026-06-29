package com.xc.mall.user.service;

import com.xc.mall.user.dto.LoginDTO;
import com.xc.mall.user.dto.RegisterDTO;
import com.xc.mall.user.vo.LoginVO;
import com.xc.mall.user.vo.UserVO;

/**
 * 用户服务。
 */
public interface UserService {

    /**
     * 注册新用户，返回新用户 ID。
     */
    Long register(RegisterDTO dto);

    /**
     * 登录并签发 token。
     */
    LoginVO login(LoginDTO dto);

    /**
     * 按 ID 查询用户信息。
     */
    UserVO getById(Long id);
}

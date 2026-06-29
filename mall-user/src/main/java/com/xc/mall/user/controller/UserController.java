package com.xc.mall.user.controller;

import com.xc.mall.common.api.Result;
import com.xc.mall.common.security.UserContext;
import com.xc.mall.user.service.UserService;
import com.xc.mall.user.vo.UserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户信息接口。需要登录后访问（网关已校验 token）。
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 当前登录用户的信息。
     */
    @GetMapping("/me")
    public Result<UserVO> currentUser() {
        Long userId = UserContext.requireUserId();
        return Result.success(userService.getById(userId));
    }

    /**
     * 按 ID 查询（供后台管理或其他服务调用）。
     */
    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }
}

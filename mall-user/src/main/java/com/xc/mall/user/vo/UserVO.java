package com.xc.mall.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对外返回的用户信息，不含密码。
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private Integer status;
    private LocalDateTime createTime;
}

package com.xc.mall.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xc.mall.common.api.ResultCode;
import com.xc.mall.common.constant.CommonConstants;
import com.xc.mall.common.exception.BizException;
import com.xc.mall.common.security.JwtUtil;
import com.xc.mall.user.dto.LoginDTO;
import com.xc.mall.user.dto.RegisterDTO;
import com.xc.mall.user.entity.User;
import com.xc.mall.user.mapper.UserMapper;
import com.xc.mall.user.service.UserService;
import com.xc.mall.user.vo.LoginVO;
import com.xc.mall.user.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 用户服务实现。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil, StringRedisTemplate redisTemplate) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Long register(RegisterDTO dto) {
        String username = dto.getUsername().trim();
        Long exists = userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.USERNAME_EXISTS);
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() == null ? username : dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
        return user.getId();
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, dto.getUsername().trim()));
        if (user == null) {
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        // 同时把 token 缓存到 Redis，方便后续做强制下线、续期等扩展
        redisTemplate.opsForValue().set(
                CommonConstants.USER_TOKEN_PREFIX + user.getId(), token, Duration.ofHours(2));
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname());
    }

    @Override
    public UserVO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}

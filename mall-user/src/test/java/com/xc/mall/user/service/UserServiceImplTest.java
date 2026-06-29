package com.xc.mall.user.service;

import com.xc.mall.common.exception.BizException;
import com.xc.mall.common.security.JwtUtil;
import com.xc.mall.user.dto.LoginDTO;
import com.xc.mall.user.dto.RegisterDTO;
import com.xc.mall.user.entity.User;
import com.xc.mall.user.mapper.UserMapper;
import com.xc.mall.user.service.impl.UserServiceImpl;
import com.xc.mall.user.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOps;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOps);
        userService = new UserServiceImpl(userMapper, jwtUtil, redisTemplate);
    }

    @Test
    void register_should_reject_duplicate_username() {
        when(userMapper.selectCount(any())).thenReturn(1L);

        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("alice");
        dto.setPassword("secret123");

        assertThatThrownBy(() -> userService.register(dto))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("用户名已存在");
    }

    @Test
    void register_should_insert_when_username_free() {
        when(userMapper.selectCount(any())).thenReturn(0L);

        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("bob");
        dto.setPassword("secret123");

        userService.register(dto);

        verify(userMapper, times(1)).insert(any(User.class));
    }

    @Test
    void login_should_return_token_on_correct_password() {
        User stored = new User();
        stored.setId(7L);
        stored.setUsername("carol");
        stored.setNickname("Carol");
        stored.setPassword(new BCryptPasswordEncoder().encode("right-pass"));
        when(userMapper.selectOne(any())).thenReturn(stored);
        when(jwtUtil.generateToken(7L, "carol")).thenReturn("signed-token");

        LoginDTO dto = new LoginDTO();
        dto.setUsername("carol");
        dto.setPassword("right-pass");

        LoginVO vo = userService.login(dto);

        assertThat(vo.getToken()).isEqualTo("signed-token");
        assertThat(vo.getUserId()).isEqualTo(7L);
        verify(valueOps).set(any(), any(), any());
    }

    @Test
    void login_should_fail_on_wrong_password() {
        User stored = new User();
        stored.setId(7L);
        stored.setUsername("carol");
        stored.setPassword(new BCryptPasswordEncoder().encode("right-pass"));
        when(userMapper.selectOne(any())).thenReturn(stored);

        LoginDTO dto = new LoginDTO();
        dto.setUsername("carol");
        dto.setPassword("wrong-pass");

        assertThatThrownBy(() -> userService.login(dto))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    void login_should_fail_when_user_missing() {
        when(userMapper.selectOne(any())).thenReturn(null);

        LoginDTO dto = new LoginDTO();
        dto.setUsername("ghost");
        dto.setPassword("whatever");

        assertThatThrownBy(() -> userService.login(dto))
                .isInstanceOf(BizException.class);
    }
}

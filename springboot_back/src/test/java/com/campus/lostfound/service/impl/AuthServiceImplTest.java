package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.SysRole;
import com.campus.lostfound.entity.SysUser;
import com.campus.lostfound.mapper.RoleMapper;
import com.campus.lostfound.mapper.UserMapper;
import com.campus.lostfound.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceImplTest {

    private UserMapper userMapper;
    private RoleMapper roleMapper;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        userMapper = mock(UserMapper.class);
        roleMapper = mock(RoleMapper.class);
        authService = new AuthServiceImpl(userMapper, roleMapper);
        ReflectionTestUtils.setField(authService, "jwtUtil", mock(JwtUtil.class));
    }

    @Test
    void registerCreatesOrdinaryUserWithStudentRoleOnly() {
        SysRole studentRole = new SysRole(1L, "STUDENT", "普通用户", null);
        when(userMapper.findByUsername("newuser")).thenReturn(null);
        when(roleMapper.findByCode("STUDENT")).thenReturn(studentRole);
        when(userMapper.insert(any())).thenAnswer(invocation -> {
            SysUser user = invocation.getArgument(0);
            user.setId(9L);
            return 1;
        });

        SysUser registerUser = new SysUser();
        registerUser.setUsername("newuser");
        registerUser.setPassword("123456");
        registerUser.setRealName("New User");
        registerUser.setPhone("13800000009");

        authService.register(registerUser);

        assertThat(registerUser.getUserType()).isEqualTo(1);
        assertThat(registerUser.getStatus()).isEqualTo(1);
        verify(userMapper).insert(registerUser);
        verify(userMapper).insertUserRole(Map.of("userId", 9L, "roleId", 1L));
    }
}

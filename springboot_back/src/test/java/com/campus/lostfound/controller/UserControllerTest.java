package com.campus.lostfound.controller;

import com.campus.lostfound.common.Result;
import com.campus.lostfound.entity.SysRole;
import com.campus.lostfound.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserControllerTest {

    @Test
    void getAllRolesRejectsNonAdminUsers() {
        UserService userService = mock(UserService.class);
        UserController controller = new UserController(userService, null);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute("roles", "STUDENT");

        Result<List<SysRole>> result = controller.getAllRoles(request);

        assertThat(result.getCode()).isEqualTo(403);
        verify(userService, never()).getAllRoles();
    }

    @Test
    void getAllRolesAllowsAdminUsers() {
        UserService userService = mock(UserService.class);
        UserController controller = new UserController(userService, null);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute("roles", "ADMIN");
        when(userService.getAllRoles()).thenReturn(List.of(new SysRole(1L, "ADMIN", "管理员", null)));

        Result<List<SysRole>> result = controller.getAllRoles(request);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).hasSize(1);
        verify(userService).getAllRoles();
    }
}

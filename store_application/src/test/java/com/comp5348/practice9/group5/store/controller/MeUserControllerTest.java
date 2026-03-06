package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.UserDTO;
import com.comp5348.practice9.group5.store.model.User;
import com.comp5348.practice9.group5.store.security.AuthenticatedUserPrincipal;
import com.comp5348.practice9.group5.store.service.UserService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeUserControllerTest {

    @Mock
    private UserService userService;

    private MeUserController meUserController;

    @BeforeEach
    void setUp() {
        meUserController = new MeUserController(userService);
    }

    @Test
    void getCurrentUserInfoShouldUseAuthenticatedPrincipal() {
        User user = new User("Test", "User", "user@example.com", "encoded");
        user.setId(7L);
        when(userService.getUserInfoById(7L)).thenReturn(ServiceResult.success(new UserDTO(user)));

        ResponseEntity<?> response = meUserController.getCurrentUserInfo(
                new AuthenticatedUserPrincipal(7L, "user@example.com")
        );

        assertEquals(200, response.getStatusCode().value());
        verify(userService).getUserInfoById(7L);
    }
}

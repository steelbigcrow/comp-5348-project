package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.UserDTO;
import com.comp5348.practice9.group5.store.model.User;
import com.comp5348.practice9.group5.store.dto.AuthTokens;
import com.comp5348.practice9.group5.store.service.AuthService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private AuthController authController;

    @BeforeEach
    void setUp() {
        authController = new AuthController(authService, "refreshToken", true);
    }

    @Test
    void loginShouldReturnAccessTokenAndSetRefreshCookie() {
        User user = new User("Test", "User", "user@example.com", "encoded");
        user.setId(1L);
        UserDTO userDTO = new UserDTO(user);
        AuthTokens authTokens = new AuthTokens("access-1", "refresh-1", userDTO);
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.email = "user@example.com";
        request.password = "password123";

        when(authService.login("user@example.com", "password123"))
                .thenReturn(ServiceResult.success(authTokens));

        ResponseEntity<?> response = authController.login(request);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.contains("refreshToken="));
        assertTrue(setCookie.contains("HttpOnly"));
        assertTrue(setCookie.contains("Secure"));
    }
}

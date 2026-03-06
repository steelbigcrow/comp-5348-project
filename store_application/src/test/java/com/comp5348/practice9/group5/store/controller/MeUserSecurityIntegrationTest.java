package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.security.JwtAuthenticationFilter;
import com.comp5348.practice9.group5.store.security.JwtService;
import com.comp5348.practice9.group5.store.security.SecurityConfig;
import com.comp5348.practice9.group5.store.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MeUserController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class MeUserSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtService jwtService;

    @Test
    void currentUserEndpointShouldRequireAuthentication() throws Exception {
        mockMvc.perform(get("/store/me/info"))
                .andExpect(status().isUnauthorized());
    }
}

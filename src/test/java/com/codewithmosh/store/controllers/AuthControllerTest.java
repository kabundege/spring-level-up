package com.codewithmosh.store.controllers;

import com.codewithmosh.store.services.JwtService;
import com.codewithmosh.store.config.JwtConfig;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {
    private final JwtService jwtService = mock(JwtService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        var controller = new AuthController(jwtService, mock(UserMapper.class), mock(UserRepository.class),
                mock(PasswordEncoder.class), mock(AuthenticationManager.class), mock(JwtConfig.class));
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void validateAcceptsJwtInAuthorizationHeader() throws Exception {
        var token = "jwt-token";
        when(jwtService.parseToken(token)).thenReturn(null);

        mockMvc.perform(post("/auth/validate").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
        verify(jwtService).parseToken(token);
    }

    @Test
    void validateAcceptsBearerTokenInAuthorizationHeader() throws Exception {
        var token = "jwt-token";
        when(jwtService.parseToken(token)).thenReturn(null);

        mockMvc.perform(post("/auth/validate").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
        verify(jwtService).parseToken(token);
    }

    @Test
    void validateContinuesToAcceptTokenHeader() throws Exception {
        var token = "jwt-token";
        mockMvc.perform(post("/auth/validate").header("token", token))
                .andExpect(status().isBadRequest());
    }
}

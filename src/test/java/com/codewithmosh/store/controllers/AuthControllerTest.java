package com.codewithmosh.store.controllers;

import com.codewithmosh.store.services.JwtService;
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
        var controller = new AuthController(jwtService, null, null, null, null);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void validateAcceptsJwtInAuthorizationHeader() throws Exception {
        var token = "jwt-token";
        when(jwtService.validateToken(token)).thenReturn(true);

        mockMvc.perform(post("/auth/validate").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(jwtService).validateToken(token);
    }

    @Test
    void validateAcceptsBearerTokenInAuthorizationHeader() throws Exception {
        var token = "jwt-token";
        when(jwtService.validateToken(token)).thenReturn(true);

        mockMvc.perform(post("/auth/validate").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(jwtService).validateToken(token);
    }

    @Test
    void validateContinuesToAcceptTokenHeader() throws Exception {
        var token = "jwt-token";
        when(jwtService.validateToken(token)).thenReturn(true);

        mockMvc.perform(post("/auth/validate").header("token", token))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(jwtService).validateToken(token);
    }
}
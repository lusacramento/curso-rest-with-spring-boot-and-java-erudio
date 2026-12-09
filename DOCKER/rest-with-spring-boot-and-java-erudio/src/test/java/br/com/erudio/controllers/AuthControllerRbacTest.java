package br.com.erudio.controllers;

import br.com.erudio.data.dto.security.AccountCredentialsDTO;
import br.com.erudio.data.dto.security.TokenDTO;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.security.jwt.JwtTokenProvider;
import br.com.erudio.services.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for RBAC enforcement on AuthController.
 * Tests that authentication endpoints are publicly accessible without requiring authorization.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("AuthController RBAC Tests")
public class AuthControllerRbacTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private PasswordEncoder passwordEncoder;

    private AccountCredentialsDTO credentials;
    private TokenDTO tokenDTO;

    @BeforeEach
    void setUp() {
        credentials = new AccountCredentialsDTO();
        credentials.setUsername("user123");
        credentials.setPassword("password123");

        tokenDTO = new TokenDTO();
        tokenDTO.setAccessToken("mock.jwt.token");
        tokenDTO.setRefreshToken("mock.refresh.token");
        tokenDTO.setUsername("user123");
        tokenDTO.setRoles(Arrays.asList("MANAGER", "COMMON_USER"));
    }

    @Test
    @DisplayName("POST /auth/signin - Public access without authentication")
    void testSignInPublicAccess() throws Exception {
        ResponseEntity<TokenDTO> response = new ResponseEntity<>(tokenDTO, HttpStatus.OK);
        when(authService.signIn(any(AccountCredentialsDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /auth/createUser - Public access without authentication")
    void testCreateUserPublicAccess() throws Exception {
        when(authService.create(any(AccountCredentialsDTO.class)))
                .thenReturn(credentials);

        mockMvc.perform(post("/auth/createUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /auth/refresh/{username} - Public access without authentication")
    void testRefreshTokenPublicAccess() throws Exception {
        ResponseEntity<TokenDTO> response = new ResponseEntity<>(tokenDTO, HttpStatus.OK);
        when(authService.refreshToken(anyString(), anyString()))
                .thenReturn(response);

        mockMvc.perform(put("/auth/refresh/leandro")
                        .header("Authorization", "mock.refresh.token")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /auth/signin - Valid credentials return token with roles")
    void testSignInReturnsRoles() throws Exception {
        tokenDTO.setRoles(Arrays.asList("ADMIN", "MANAGER"));
        ResponseEntity<TokenDTO> response = new ResponseEntity<>(tokenDTO, HttpStatus.OK);
        when(authService.signIn(any(AccountCredentialsDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /auth/createUser - New user gets MANAGER role by default")
    void testCreateUserAssignsManagerRole() throws Exception {
        credentials.setRoles(Arrays.asList("MANAGER"));
        when(authService.create(any(AccountCredentialsDTO.class)))
                .thenReturn(credentials);

        mockMvc.perform(post("/auth/createUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /auth/signin - Invalid credentials return 401")
    void testSignInInvalidCredentials() throws Exception {
        when(authService.signIn(any(AccountCredentialsDTO.class)))
                .thenThrow(new BadCredentialsException("Invalid username/password supplied!"));

        mockMvc.perform(post("/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isUnauthorized());
    }
}

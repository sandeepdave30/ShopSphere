package com.shopsphere.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopsphere.dto.request.LoginRequest;
import com.shopsphere.dto.request.RegisterRequest;
import com.shopsphere.dto.response.JwtResponse;
import com.shopsphere.dto.response.ApiResponse;
import com.shopsphere.service.AuthService;
import com.shopsphere.config.SecurityConfig;
import com.shopsphere.filter.JwtAuthenticationFilter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for AuthController
 * 
 * Tests authentication endpoints including:
 * - User login
 * - User registration
 * - Token validation
 * - Error handling
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    private LoginRequest validLoginRequest;
    private RegisterRequest validRegisterRequest;
    private JwtResponse jwtResponse;

    @BeforeEach
    void setUp() {
        // Setup valid login request
        validLoginRequest = new LoginRequest();
        validLoginRequest.setUsername("testuser");
        validLoginRequest.setPassword("password123");

        // Setup valid register request
        validRegisterRequest = new RegisterRequest();
        validRegisterRequest.setUsername("newuser");
        validRegisterRequest.setEmail("newuser@example.com");
        validRegisterRequest.setFirstName("New");
        validRegisterRequest.setLastName("User");
        validRegisterRequest.setPassword("password123");
        validRegisterRequest.setConfirmPassword("password123");

        // Setup JWT response
        jwtResponse = new JwtResponse();
        jwtResponse.setToken("eyJhbGciOiJIUzUxMiJ9...");
        jwtResponse.setType("Bearer");
        jwtResponse.setUsername("testuser");
        jwtResponse.setEmail("testuser@example.com");
        jwtResponse.setRoles(java.util.List.of("ROLE_USER"));
    }

    @Test
    void login_WithValidCredentials_ShouldReturnJwtToken() throws Exception {
        // Given
        given(authService.authenticateUser(any(LoginRequest.class))).willReturn(jwtResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("testuser@example.com"));
    }

    @Test
    void login_WithInvalidCredentials_ShouldReturnUnauthorized() throws Exception {
        // Given
        LoginRequest invalidRequest = new LoginRequest();
        invalidRequest.setUsername("wronguser");
        invalidRequest.setPassword("wrongpassword");

        given(authService.authenticateUser(any(LoginRequest.class)))
                .willThrow(new RuntimeException("Invalid credentials"));

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_WithEmptyUsername_ShouldReturnBadRequest() throws Exception {
        // Given
        LoginRequest emptyUsernameRequest = new LoginRequest();
        emptyUsernameRequest.setUsername("");
        emptyUsernameRequest.setPassword("password123");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyUsernameRequest)))
                .andExpected(status().isBadRequest());
    }

    @Test
    void login_WithEmptyPassword_ShouldReturnBadRequest() throws Exception {
        // Given
        LoginRequest emptyPasswordRequest = new LoginRequest();
        emptyPasswordRequest.setUsername("testuser");
        emptyPasswordRequest.setPassword("");

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyPasswordRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WithValidData_ShouldCreateUser() throws Exception {
        // Given
        ApiResponse successResponse = new ApiResponse(true, "User registered successfully");
        given(authService.registerUser(any(RegisterRequest.class))).willReturn(successResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully"));
    }

    @Test
    void register_WithExistingUsername_ShouldReturnBadRequest() throws Exception {
        // Given
        given(authService.registerUser(any(RegisterRequest.class)))
                .willThrow(new RuntimeException("Username already exists"));

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WithInvalidEmail_ShouldReturnBadRequest() throws Exception {
        // Given
        RegisterRequest invalidEmailRequest = new RegisterRequest();
        invalidEmailRequest.setUsername("testuser");
        invalidEmailRequest.setEmail("invalid-email");
        invalidEmailRequest.setFirstName("Test");
        invalidEmailRequest.setLastName("User");
        invalidEmailRequest.setPassword("password123");
        invalidEmailRequest.setConfirmPassword("password123");

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidEmailRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_WithMismatchedPasswords_ShouldReturnBadRequest() throws Exception {
        // Given
        RegisterRequest mismatchedPasswordRequest = new RegisterRequest();
        mismatchedPasswordRequest.setUsername("testuser");
        mismatchedPasswordRequest.setEmail("test@example.com");
        mismatchedPasswordRequest.setFirstName("Test");
        mismatchedPasswordRequest.setLastName("User");
        mismatchedPasswordRequest.setPassword("password123");
        mismatchedPasswordRequest.setConfirmPassword("differentpassword");

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mismatchedPasswordRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    void validateToken_WithValidToken_ShouldReturnSuccess() throws Exception {
        // Given
        ApiResponse validResponse = new ApiResponse(true, "Token is valid");
        given(authService.validateToken(any(String.class))).willReturn(validResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/validate")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Token is valid"));
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnUnauthorized() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/auth/validate")
                .header("Authorization", "Bearer invalid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validateToken_WithMissingToken_ShouldReturnUnauthorized() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/auth/validate")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}

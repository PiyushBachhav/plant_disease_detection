package com.plantcare.nursery_expert.Controller;

import com.plantcare.nursery_expert.DTO.request.GoogleAuthRequest;
import com.plantcare.nursery_expert.DTO.request.LoginRequest;
import com.plantcare.nursery_expert.DTO.request.SignupRequest;
import com.plantcare.nursery_expert.DTO.response.ApiResponse;
import com.plantcare.nursery_expert.DTO.response.AuthResponse;
import com.plantcare.nursery_expert.Service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication endpoints — all public (no JWT required).
 *
 * POST /api/auth/signup   — register with email + password
 * POST /api/auth/login    — login with email + password → JWT
 * POST /api/auth/google   — login/register with Google id_token → JWT
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthResponse>> signup(
            @Valid @RequestBody SignupRequest request) {

        AuthResponse auth = authService.signup(request);
        return ResponseEntity.ok(ApiResponse.success("Account created successfully", auth));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse auth = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", auth));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<AuthResponse>> googleLogin(
            @Valid @RequestBody GoogleAuthRequest request) {

        AuthResponse auth = authService.googleLogin(request);
        return ResponseEntity.ok(ApiResponse.success("Google login successful", auth));
    }
}

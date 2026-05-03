package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.DTO.request.LoginRequest;
import com.plantcare.nursery_expert.DTO.request.SignupRequest;
import com.plantcare.nursery_expert.DTO.request.GoogleAuthRequest;
import com.plantcare.nursery_expert.DTO.response.AuthResponse;
import com.plantcare.nursery_expert.Entity.User;
import com.plantcare.nursery_expert.Enum.Role;
import com.plantcare.nursery_expert.Exception.ValidationException;
import com.plantcare.nursery_expert.Repository.UserRepository;
import com.plantcare.nursery_expert.Security.GoogleTokenVerifier;
import com.plantcare.nursery_expert.Security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtTokenProvider      jwtProvider;
    private final AuthenticationManager authManager;
    private final GoogleTokenVerifier   googleVerifier;

    public AuthService(UserRepository        userRepository,
                       PasswordEncoder       passwordEncoder,
                       JwtTokenProvider      jwtProvider,
                       AuthenticationManager authManager,
                       GoogleTokenVerifier   googleVerifier) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider    = jwtProvider;
        this.authManager    = authManager;
        this.googleVerifier = googleVerifier;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("An account with this email already exists");
        }

        Role assignedRole = Role.WORKER;
        if (request.getRole() != null) {
            try {
                assignedRole = Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid role, default to WORKER
            }
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(assignedRole)
                .isActive(true)
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        String token = jwtProvider.generateToken(user);
        return buildAuthResponse(user, token);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = (User) auth.getPrincipal();
        String token = jwtProvider.generateToken(user);
        log.info("User logged in: {}", user.getEmail());
        return buildAuthResponse(user, token);
    }

    @Transactional
    public AuthResponse googleLogin(GoogleAuthRequest request) {
        GoogleTokenVerifier.GoogleUserInfo info = googleVerifier.verify(request.getIdToken());

        // Find by googleId first, then by email
        User user = userRepository.findByGoogleId(info.getGoogleId())
                .orElseGet(() -> userRepository.findByEmail(info.getEmail())
                        .map(existing -> {
                            // Link existing account to Google
                            existing.setGoogleId(info.getGoogleId());
                            return userRepository.save(existing);
                        })
                        .orElseGet(() -> {
                            // Create new OAuth2 user (no password)
                            User newUser = User.builder()
                                    .name(info.getName())
                                    .email(info.getEmail())
                                    .googleId(info.getGoogleId())
                                    .role(Role.WORKER)
                                    .isActive(true)
                                    .build();
                            return userRepository.save(newUser);
                        }));

        String token = jwtProvider.generateToken(user);
        log.info("Google OAuth2 login: {}", user.getEmail());
        return buildAuthResponse(user, token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}

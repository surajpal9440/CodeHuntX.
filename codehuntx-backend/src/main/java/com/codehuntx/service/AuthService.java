package com.codehuntx.service;

import com.codehuntx.dto.AuthLoginRequest;
import com.codehuntx.dto.AuthRegisterRequest;
import com.codehuntx.dto.AuthResponseDto;
import com.codehuntx.dto.UserSummaryDto;
import com.codehuntx.model.User;
import com.codehuntx.repository.SubmissionRepository;
import com.codehuntx.repository.UserRepository;
import com.codehuntx.security.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StringRedisTemplate redisTemplate;

    @Value("${jwt.cookie-name:token}")
    private String cookieName;

    public AuthResponseDto register(AuthRegisterRequest request, HttpServletResponse response) {
        if (userRepository.existsByEmailId(request.getEmailId())) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .emailId(request.getEmailId().toLowerCase().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .age(request.getAge())
                .role("user")
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getEmailId(), user.getRole());
        setAuthCookie(response, token, Duration.ofHours(1));

        return AuthResponseDto.builder()
                .user(toSummaryDto(user))
                .message("Registered successfully")
                .build();
    }

    public AuthResponseDto adminRegister(AuthRegisterRequest request, HttpServletResponse response) {
        if (userRepository.existsByEmailId(request.getEmailId())) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .emailId(request.getEmailId().toLowerCase().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .age(request.getAge())
                .role("admin")
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getEmailId(), user.getRole());
        setAuthCookie(response, token, Duration.ofHours(1));

        return AuthResponseDto.builder()
                .user(toSummaryDto(user))
                .message("user registered successfully")
                .build();
    }

    public AuthResponseDto login(AuthLoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmailId(request.getEmailId().toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid Credentials");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmailId(), user.getRole());
        setAuthCookie(response, token, Duration.ofHours(1));

        return AuthResponseDto.builder()
                .user(toSummaryDto(user))
                .message("Login Successful")
                .build();
    }

    public void logout(String rawToken, HttpServletResponse response) {
        if (rawToken != null && jwtService.isTokenValid(rawToken)) {
            try {
                Date expiration = jwtService.extractExpiration(rawToken);
                long ttlSeconds = Math.max(0, (expiration.getTime() - System.currentTimeMillis()) / 1000);
                if (ttlSeconds > 0) {
                    redisTemplate.opsForValue().set("token:" + rawToken, "Blocked", Duration.ofSeconds(ttlSeconds));
                }
            } catch (Exception e) {
                log.warn("Failed to block token in Redis: {}", e.getMessage());
            }
        }

        clearAuthCookie(response);
    }

    public void deleteProfile(String userId, HttpServletResponse response) {
        userRepository.deleteById(userId);
        submissionRepository.deleteByUserId(userId);
        clearAuthCookie(response);
    }

    public AuthResponseDto checkAuth(User user) {
        return AuthResponseDto.builder()
                .user(toSummaryDto(user))
                .message("valid user")
                .build();
    }

    public UserSummaryDto toSummaryDto(User user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .emailId(user.getEmailId())
                .role(user.getRole())
                .build();
    }

    private void setAuthCookie(HttpServletResponse response, String token, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(false) // Set to true in production over HTTPS
                .path("/")
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearAuthCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}

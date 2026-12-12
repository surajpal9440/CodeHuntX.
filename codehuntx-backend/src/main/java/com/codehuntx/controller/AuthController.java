package com.codehuntx.controller;

import com.codehuntx.dto.AuthLoginRequest;
import com.codehuntx.dto.AuthRegisterRequest;
import com.codehuntx.dto.AuthResponseDto;
import com.codehuntx.model.User;
import com.codehuntx.security.UserPrincipal;
import com.codehuntx.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody AuthRegisterRequest request,
                                                    HttpServletResponse response) {
        AuthResponseDto result = authService.register(request, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/admin/register")
    public ResponseEntity<AuthResponseDto> adminRegister(@Valid @RequestBody AuthRegisterRequest request,
                                                         HttpServletResponse response) {
        AuthResponseDto result = authService.adminRegister(request, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthLoginRequest request,
                                                 HttpServletResponse response) {
        AuthResponseDto result = authService.login(request, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        String token = null;
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("token".equals(c.getName())) {
                    token = c.getValue();
                    break;
                }
            }
        }
        if (token == null && request.getHeader("Authorization") != null && request.getHeader("Authorization").startsWith("Bearer ")) {
            token = request.getHeader("Authorization").substring(7);
        }

        authService.logout(token, response);
        return ResponseEntity.ok("Logged Out Successfully");
    }

    @GetMapping("/checkAuth")
    public ResponseEntity<AuthResponseDto> checkAuth(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        AuthResponseDto result = authService.checkAuth(userPrincipal.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @DeleteMapping("/delete/profile")
    public ResponseEntity<String> deleteProfile(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                HttpServletResponse response) {
        authService.deleteProfile(userPrincipal.getId(), response);
        return ResponseEntity.ok("Deleted Successfully");
    }

    /**
     * Bridges React frontend window.location.href = "http://localhost:3000/user/google"
     * to Spring Security's OAuth2 authorization endpoint.
     */
    @GetMapping("/google")
    public void googleLoginRedirect(HttpServletResponse response) throws java.io.IOException {
        response.sendRedirect("/oauth2/authorization/google");
    }
}

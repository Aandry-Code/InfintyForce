package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.LoginRequest;
import com.infiniteforce.gym.dto.LoginResponse;
import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("authenticated", true);
        response.put("user", authService.toUserSummary(userDetails));
        return ResponseEntity.ok(response);
    }
}

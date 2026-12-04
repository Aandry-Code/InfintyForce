package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RbacStatusController {

    private final AuthService authService;

    @GetMapping("/socio/status")
    public ResponseEntity<Map<String, Object>> socioStatus(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("module", "socio");
        body.put("message", "Acceso autorizado al módulo de Socio.");
        body.put("user", authService.toUserSummary(userDetails));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/admin/status")
    public ResponseEntity<Map<String, Object>> adminStatus(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("module", "admin");
        body.put("message", "Acceso autorizado al módulo de Administrador.");
        body.put("user", authService.toUserSummary(userDetails));
        return ResponseEntity.ok(body);
    }
}

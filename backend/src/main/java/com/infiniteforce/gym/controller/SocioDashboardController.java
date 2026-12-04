package com.infiniteforce.gym.controller;

import com.infiniteforce.gym.dto.SocioDashboardResponse;
import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.service.SocioDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/socio")
@RequiredArgsConstructor
public class SocioDashboardController {

    private final SocioDashboardService socioDashboardService;

    @GetMapping("/dashboard-data")
    public ResponseEntity<SocioDashboardResponse> getDashboardData(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(socioDashboardService.getDashboardData(userDetails));
    }
}

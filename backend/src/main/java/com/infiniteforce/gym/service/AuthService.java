package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.LoginRequest;
import com.infiniteforce.gym.dto.LoginResponse;
import com.infiniteforce.gym.dto.UserSummaryDto;
import com.infiniteforce.gym.security.CustomUserDetails;
import com.infiniteforce.gym.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String GENERIC_BAD_CREDENTIALS =
            "Credenciales inválidas. Verifique los datos ingresados.";

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail() != null
                ? request.getEmail().trim().toLowerCase()
                : "";

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(userDetails);

            return LoginResponse.builder()
                    .success(true)
                    .token(token)
                    .tokenType("Bearer")
                    .user(toUserSummary(userDetails))
                    .build();
        } catch (AuthenticationException ex) {
            throw new BadCredentialsException(GENERIC_BAD_CREDENTIALS);
        }
    }

    public UserSummaryDto toUserSummary(CustomUserDetails userDetails) {
        return UserSummaryDto.builder()
                .id(userDetails.getId())
                .nombre(userDetails.getNombre())
                .email(userDetails.getEmail())
                .rol(userDetails.getRol().getDbValue())
                .build();
    }
}

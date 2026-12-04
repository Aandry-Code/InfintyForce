package com.infiniteforce.gym.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LoginRequest {

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(
            regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$",
            message = "El correo electrónico no tiene un formato válido."
    )
    private String email;

    @NotBlank(message = "La contraseña es requerida y no puede estar vacía.")
    private String password;

    public LoginRequest(String email, String password) {
        setEmail(email);
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : null;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

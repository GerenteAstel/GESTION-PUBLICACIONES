package com.arquitecturasoftware.service_auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequest {

    @Email(message = "Correo inválido")
    @NotBlank(message = "Correo requerido")
    private String email;

    @NotBlank(message = "Contraseña requerida")
    private String password;
}
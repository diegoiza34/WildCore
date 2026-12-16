package com.wildcore.api.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El formato del correo no es valido")
        String correo,

        @NotBlank(message = "La contrasena es obligatorio")
        String password) {
}

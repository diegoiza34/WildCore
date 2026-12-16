package com.wildcore.api.dto.auth;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnMs,
        Integer idUsuario,
        String nombres,
        String apellidos,
        String correo,
        String rol) {
}

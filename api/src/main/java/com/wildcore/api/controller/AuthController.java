package com.wildcore.api.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wildcore.api.dto.auth.LoginRequest;
import com.wildcore.api.dto.auth.LoginResponse;
import com.wildcore.api.security.JwtService;
import com.wildcore.api.security.WildCoreUserDetails;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> iniciarSesion(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.correo(), request.password()));

            WildCoreUserDetails principal = (WildCoreUserDetails) authentication.getPrincipal();
            String token = jwtService.generarToken(
                    principal.getIdUsuario(),
                    principal.getUsername(),
                    principal.getRol());

            LoginResponse response = new LoginResponse(
                    token,
                    "Bearer",
                    jwtService.getExpirationMs(),
                    principal.getIdUsuario(),
                    principal.getNombres(),
                    principal.getApellidos(),
                    principal.getUsername(),
                    principal.getRol());

            return ResponseEntity.ok(response);
        } catch (DisabledException | LockedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "La cuenta de usuario esta desactivada"));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales invalidas"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> usuarioActual(@AuthenticationPrincipal WildCoreUserDetails principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "No autenticado"));
        }
        return ResponseEntity.ok(Map.of(
                "idUsuario", principal.getIdUsuario(),
                "nombres", principal.getNombres(),
                "apellidos", principal.getApellidos(),
                "correo", principal.getUsername(),
                "rol", principal.getRol()));
    }
}

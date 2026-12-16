package com.wildcore.api.security;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final List<String> allowedOrigins;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            @Value("${wildcore.cors.allowed-origins:http://localhost:5173}") String allowedOriginsProperty) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.allowedOrigins = Arrays.stream(allowedOriginsProperty.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write("{\"error\":\"No autenticado. Se requiere un token JWT valido.\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write("{\"error\":\"Acceso denegado. No tiene permisos para esta operacion.\"}");
                        }))
                .authorizeHttpRequests(auth -> auth
                        // Preflight CORS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // RF01: Inicio de sesion publico
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                        // RNF04: Portal publico (solo RF02 y RF03)
                        .requestMatchers(HttpMethod.POST, "/api/reportes").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/reportes/seguimiento/**").permitAll()

                        // RNF03: Administracion de personal, roles y auditoria (RF17, RF18, RF24)
                        .requestMatchers("/api/usuarios/**", "/api/roles/**", "/api/auditorias/**")
                        .hasRole("ADMINISTRADOR")

                        // RNF03: Lectura de catalogos para roles internos; escritura solo ADMINISTRADOR (RF19-RF22)
                        .requestMatchers(HttpMethod.GET, "/api/especies/**", "/api/insumos/**", "/api/recintos/**")
                        .hasAnyRole("ADMINISTRADOR", "VETERINARIO", "CUIDADOR", "RESCATISTA")
                        .requestMatchers("/api/especies/**", "/api/insumos/**", "/api/recintos/**")
                        .hasRole("ADMINISTRADOR")

                        // RNF03: Gestion de reportes (RF04-RF07 y lectura clinica para admision RF08)
                        .requestMatchers(HttpMethod.GET, "/api/reportes/**")
                        .hasAnyRole("ADMINISTRADOR", "RESCATISTA", "VETERINARIO")
                        .requestMatchers(HttpMethod.PUT, "/api/reportes/**")
                        .hasAnyRole("ADMINISTRADOR", "RESCATISTA")
                        .requestMatchers(HttpMethod.DELETE, "/api/reportes/**")
                        .hasRole("ADMINISTRADOR")

                        // RNF03: Atencion clinica (RF08-RF14) y lectura por Cuidador/Admin
                        .requestMatchers(HttpMethod.GET, "/api/pacientes/**")
                        .hasAnyRole("VETERINARIO", "CUIDADOR", "ADMINISTRADOR")
                        .requestMatchers("/api/pacientes/**", "/api/notas-evolucion/**", "/api/traslados/**")
                        .hasRole("VETERINARIO")
                        .requestMatchers(HttpMethod.GET, "/api/tratamientos/**")
                        .hasAnyRole("VETERINARIO", "CUIDADOR", "ADMINISTRADOR")
                        .requestMatchers("/api/tratamientos/**")
                        .hasRole("VETERINARIO")

                        // RNF03: Cuidados diarios (RF15, RF16)
                        .requestMatchers(HttpMethod.GET, "/api/cuidados/**")
                        .hasAnyRole("CUIDADOR", "VETERINARIO", "ADMINISTRADOR")
                        .requestMatchers("/api/cuidados/**")
                        .hasRole("CUIDADOR")

                        // Cualquier otro endpoint requiere autenticacion
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

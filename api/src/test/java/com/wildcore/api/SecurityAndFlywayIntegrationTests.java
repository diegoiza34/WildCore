package com.wildcore.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.wildcore.api.entity.Rol;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.RolRepository;
import com.wildcore.api.repository.UsuarioRepository;
import com.wildcore.api.service.UsuarioService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityAndFlywayIntegrationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void prepararUsuariosDePrueba() {
        Rol rolAdmin = rolRepository.findAll().stream()
                .filter(r -> "ADMINISTRADOR".equals(r.getNombre()))
                .findFirst()
                .orElseThrow();

        Rol rolCuidador = rolRepository.findAll().stream()
                .filter(r -> "CUIDADOR".equals(r.getNombre()))
                .findFirst()
                .orElseThrow();

        if (usuarioRepository.findByCorreo("admin@wildcore.test").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setCedula("1700000001");
            admin.setNombres("Admin");
            admin.setApellidos("WildCore");
            admin.setCorreo("admin@wildcore.test");
            admin.setPasswordHash("Admin123!");
            admin.setRol(rolAdmin);
            usuarioService.guardar(admin);
        }

        if (usuarioRepository.findByCorreo("cuidador@wildcore.test").isEmpty()) {
            Usuario cuidador = new Usuario();
            cuidador.setCedula("1700000002");
            cuidador.setNombres("Cuidador");
            cuidador.setApellidos("WildCore");
            cuidador.setCorreo("cuidador@wildcore.test");
            cuidador.setPasswordHash("Cuidador123!");
            cuidador.setRol(rolCuidador);
            usuarioService.guardar(cuidador);
        }
    }

    @Test
    void rolesBaseCreadosPorFlyway() {
        assertThat(rolRepository.findAll())
                .extracting(Rol::getNombre)
                .contains("ADMINISTRADOR", "RESCATISTA", "VETERINARIO", "CUIDADOR");
    }

    @Test
    void endpointProtegidoSinTokenDevuelve401() throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/usuarios"))
                .GET()
                .build();

        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        assertThat(resp.statusCode()).isEqualTo(401);
    }

    @Test
    void portalPublicoPermiteCrearYConsultarReporteSinToken() throws Exception {
        String body = """
                {
                  "tipo": "AVE_HERIDA",
                  "descripcion": "Colibri con ala herida",
                  "referenciaUbicacion": "Parque de Tumbaco",
                  "esAnonimo": true
                }
                """;
        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/reportes"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> postResp = httpClient.send(postReq, HttpResponse.BodyHandlers.ofString());
        assertThat(postResp.statusCode()).isEqualTo(201);
        assertThat(postResp.body()).contains("codigoSeguimiento");
    }

    @Test
    void loginEmiteJwtYControlaAccesoPorRol() throws Exception {
        // 1. Login como ADMINISTRADOR
        String adminToken = iniciarSesionYObtenerToken("admin@wildcore.test", "Admin123!");
        assertThat(adminToken).isNotBlank();

        HttpRequest adminReq = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/usuarios"))
                .header("Authorization", "Bearer " + adminToken)
                .GET()
                .build();
        HttpResponse<String> adminResp = httpClient.send(adminReq, HttpResponse.BodyHandlers.ofString());
        assertThat(adminResp.statusCode()).isEqualTo(200);
        assertThat(adminResp.body()).doesNotContain("passwordHash");

        // 2. Login como CUIDADOR -> 403 en /api/usuarios (solo ADMINISTRADOR)
        String cuidadorToken = iniciarSesionYObtenerToken("cuidador@wildcore.test", "Cuidador123!");
        HttpRequest cuidadorReq = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/usuarios"))
                .header("Authorization", "Bearer " + cuidadorToken)
                .GET()
                .build();
        HttpResponse<String> cuidadorResp = httpClient.send(cuidadorReq, HttpResponse.BodyHandlers.ofString());
        assertThat(cuidadorResp.statusCode()).isEqualTo(403);
    }

    private String iniciarSesionYObtenerToken(String correo, String password) throws Exception {
        String loginBody = String.format("{\"correo\":\"%s\",\"password\":\"%s\"}", correo, password);
        HttpRequest loginReq = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginBody))
                .build();

        HttpResponse<String> loginResp = httpClient.send(loginReq, HttpResponse.BodyHandlers.ofString());
        assertThat(loginResp.statusCode()).isEqualTo(200);

        String body = loginResp.body();
        String marker = "\"token\":\"";
        int start = body.indexOf(marker) + marker.length();
        int end = body.indexOf("\"", start);
        return body.substring(start, end);
    }
}

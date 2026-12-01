package cl.duoc.mastermartini.auth.cliente;

import cl.duoc.mastermartini.auth.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class ClienteUsuarios {

    private static final Logger registro = LoggerFactory.getLogger(ClienteUsuarios.class);

    private final String baseUrl;

    private final JwtService jwtService;

    private final HttpClient cliente;

    public ClienteUsuarios(@Value("${usuarios.url}") String baseUrl, JwtService jwtService) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.jwtService = jwtService;
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    public void notificarRegistro(Long idCredencial, String correo, String nombre) {
        try {
            String url = baseUrl
                    + "/api/usuarios/interno?idCredencial=" + idCredencial
                    + "&correo=" + URLEncoder.encode(correo, StandardCharsets.UTF_8)
                    + "&nombre=" + URLEncoder.encode(nombre == null ? "" : nombre, StandardCharsets.UTF_8);

            HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(3))
                    .header("Authorization", "Bearer " + jwtService.generarServicio())
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() >= 300) {
                registro.warn("Usuarios respondió {} al crear el perfil de {}", respuesta.statusCode(), correo);
            }
        } catch (InterruptedException excepcion) {
            Thread.currentThread().interrupt();
            registro.warn("Se interrumpió el aviso al servicio de usuarios para {}", correo);
        } catch (Exception excepcion) {
            registro.warn("No se pudo avisar a usuarios sobre {}: {}", correo, excepcion.getMessage());
        }
    }
}

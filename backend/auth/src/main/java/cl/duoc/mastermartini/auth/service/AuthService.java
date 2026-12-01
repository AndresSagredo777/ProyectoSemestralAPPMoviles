package cl.duoc.mastermartini.auth.service;

import cl.duoc.mastermartini.auth.cliente.ClienteUsuarios;
import cl.duoc.mastermartini.auth.dto.LoginDTO;
import cl.duoc.mastermartini.auth.dto.RegistroDTO;
import cl.duoc.mastermartini.auth.dto.SesionDTO;
import cl.duoc.mastermartini.auth.dto.TokenDTO;
import cl.duoc.mastermartini.auth.model.Credencial;
import cl.duoc.mastermartini.auth.repository.CredencialRepository;
import cl.duoc.mastermartini.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Set;

@Service
public class AuthService {

    private static final Set<String> ROLES_VALIDOS = Set.of("USUARIO", "CHEF", "ADMIN");

    private static final String ROL_POR_DEFECTO = "USUARIO";

    private final CredencialRepository repository;

    private final PasswordEncoder codificador;

    private final JwtService jwtService;

    private final ClienteUsuarios clienteUsuarios;

    public AuthService(CredencialRepository repository,
                       PasswordEncoder codificador,
                       JwtService jwtService,
                       ClienteUsuarios clienteUsuarios) {
        this.repository = repository;
        this.codificador = codificador;
        this.jwtService = jwtService;
        this.clienteUsuarios = clienteUsuarios;
    }

    public TokenDTO registrar(RegistroDTO dto) {
        String correo = normalizarCorreo(dto.getCorreo());

        if (repository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Credencial credencial = new Credencial();
        credencial.setCorreo(correo);
        credencial.setClaveHash(codificador.encode(dto.getClave()));
        credencial.setRol(rolValido(dto.getRol()));

        Credencial guardada = repository.save(credencial);

        clienteUsuarios.notificarRegistro(guardada.getId(), guardada.getCorreo(), dto.getNombre());

        return construirToken(guardada);
    }

    public TokenDTO iniciarSesion(LoginDTO dto) {
        String correo = normalizarCorreo(dto.getCorreo());

        Credencial credencial = repository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        boolean coincide = codificador.matches(dto.getClave(), credencial.getClaveHash());

        if (!credencial.isActivo() || !coincide) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }

        return construirToken(credencial);
    }

    public SesionDTO describir(Claims claims) {
        return new SesionDTO(
                claims.getSubject(),
                claims.get("rol", String.class),
                numero(claims.get("idCredencial")),
                numero(claims.get("idUsuario")),
                claims.getExpiration().toInstant().getEpochSecond());
    }

    public SesionDTO cambiarRol(Long id, String rol) {
        Credencial credencial = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Credencial no encontrada"));

        credencial.setRol(rolValido(rol));
        Credencial guardada = repository.save(credencial);

        return new SesionDTO(
                guardada.getCorreo(),
                guardada.getRol(),
                guardada.getId(),
                guardada.getIdUsuario(),
                System.currentTimeMillis() / 1000);
    }

    public SesionDTO cambiarEstado(Long id, boolean activo) {
        Credencial credencial = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Credencial no encontrada"));

        credencial.setActivo(activo);
        Credencial guardada = repository.save(credencial);

        return new SesionDTO(
                guardada.getCorreo(),
                guardada.getRol(),
                guardada.getId(),
                guardada.getIdUsuario(),
                System.currentTimeMillis() / 1000);
    }

    private TokenDTO construirToken(Credencial credencial) {
        String token = jwtService.generar(credencial);
        return new TokenDTO(
                token,
                "Bearer",
                jwtService.getExpiracionSegundos(),
                credencial.getCorreo(),
                credencial.getRol());
    }

    private String rolValido(String rol) {
        if (rol == null || rol.isBlank()) {
            return ROL_POR_DEFECTO;
        }

        String normalizado = rol.trim().toUpperCase(Locale.ROOT);

        if (!ROLES_VALIDOS.contains(normalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Rol no válido. Use USUARIO, CHEF o ADMIN");
        }

        return normalizado;
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }

    private Long numero(Object valor) {
        return valor instanceof Number numero ? numero.longValue() : null;
    }
}

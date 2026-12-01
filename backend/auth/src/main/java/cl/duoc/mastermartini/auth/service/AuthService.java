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

    /** Registra credenciales nuevas y devuelve el token de la cuenta creada. */
    public TokenDTO registrar(RegistroDTO dto, boolean puedeElegirRol) {
        String correo = normalizarCorreo(dto.getCorreo());

        if (repository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Credencial credencial = new Credencial();
        credencial.setCorreo(correo);
        credencial.setClaveHash(codificador.encode(dto.getClave()));
        // Un registro anónimo siempre nace como USUARIO: el rol no se elige desde fuera.
        credencial.setRol(rolValido(puedeElegirRol ? dto.getRol() : null));

        Credencial guardada = repository.save(credencial);

        // Los datos personales viven en usuarios; si no responde, el registro vale igual.
        clienteUsuarios.notificarRegistro(guardada.getId(), guardada.getCorreo(), dto.getNombre());

        return construirToken(guardada);
    }

    /** Verifica correo y contraseña, y devuelve un token nuevo. */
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

    /** Describe un token ya validado, sin volver a consultar la base de datos. */
    public SesionDTO describir(Claims claims) {
        return new SesionDTO(
                claims.getSubject(),
                claims.get("rol", String.class),
                numero(claims.get("idCredencial")),
                numero(claims.get("idUsuario")),
                claims.getExpiration().toInstant().getEpochSecond());
    }

    /** Cambio de rol, solo para administradores (lo valida el controlador). */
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

    /** Activa o desactiva una cuenta sin borrar sus credenciales. */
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

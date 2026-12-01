package cl.duoc.mastermartini.auth.controller;

import cl.duoc.mastermartini.auth.dto.CambioRolDTO;
import cl.duoc.mastermartini.auth.dto.LoginDTO;
import cl.duoc.mastermartini.auth.dto.RegistroDTO;
import cl.duoc.mastermartini.auth.dto.SesionDTO;
import cl.duoc.mastermartini.auth.dto.TokenDTO;
import cl.duoc.mastermartini.auth.security.JwtService;
import cl.duoc.mastermartini.auth.service.AuthService;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API de identidad.
 *
 * No expone usuarios: no hay listado de cuentas ni consulta de perfiles.
 * Solo registro, inicio de sesión, verificación de token y las operaciones
 * administrativas de rol y estado.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String PREFIJO_BEARER = "Bearer ";

    private final AuthService service;

    private final JwtService jwtService;

    public AuthController(AuthService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    @PostMapping("/registro")
    public ResponseEntity<TokenDTO> registrar(@Valid @RequestBody RegistroDTO dto, Authentication autenticacion) {
        // Solo un administrador puede crear cuentas con un rol distinto de USUARIO.
        boolean puedeElegirRol = esAdministrador(autenticacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto, puedeElegirRol));
    }

    @PostMapping("/login")
    public TokenDTO iniciarSesion(@Valid @RequestBody LoginDTO dto) {
        return service.iniciarSesion(dto);
    }

    /** Devuelve los datos del token que se está usando. Útil para validar sesiones. */
    @GetMapping("/verificar")
    public SesionDTO verificar(
            @RequestHeader(value = "Authorization", required = false) String cabecera) {

        if (cabecera == null || !cabecera.startsWith(PREFIJO_BEARER)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Falta el token de acceso");
        }

        String token = cabecera.substring(PREFIJO_BEARER.length()).trim();

        try {
            return service.describir(jwtService.leer(token));
        } catch (JwtException | IllegalArgumentException excepcion) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido o vencido");
        }
    }

    @PatchMapping("/credenciales/{id}/rol")
    public SesionDTO cambiarRol(@PathVariable Long id,
                                @Valid @RequestBody CambioRolDTO dto,
                                Authentication autenticacion) {
        exigirAdministrador(autenticacion);
        return service.cambiarRol(id, dto.getRol());
    }

    @PatchMapping("/credenciales/{id}/estado")
    public SesionDTO cambiarEstado(@PathVariable Long id,
                                   @RequestParam boolean activo,
                                   Authentication autenticacion) {
        exigirAdministrador(autenticacion);
        return service.cambiarEstado(id, activo);
    }

    private void exigirAdministrador(Authentication autenticacion) {
        if (!esAdministrador(autenticacion)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un administrador puede hacer esta operación");
        }
    }

    private boolean esAdministrador(Authentication autenticacion) {
        return autenticacion != null
                && autenticacion.getAuthorities().stream()
                        .anyMatch(autoridad -> "ROLE_ADMIN".equals(autoridad.getAuthority()));
    }
}

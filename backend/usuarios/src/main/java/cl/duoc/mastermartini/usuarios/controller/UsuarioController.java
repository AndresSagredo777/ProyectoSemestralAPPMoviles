package cl.duoc.mastermartini.usuarios.controller;

import cl.duoc.mastermartini.usuarios.dto.ActualizarPerfilDTO;
import cl.duoc.mastermartini.usuarios.model.Usuario;
import cl.duoc.mastermartini.usuarios.service.UsuarioService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/interno")
    public ResponseEntity<Usuario> crearInterno(@RequestParam Long idCredencial,
                                                @RequestParam String correo,
                                                @RequestParam(required = false) String nombre) {
        Usuario usuario = service.crearDesdeAuth(idCredencial, correo, nombre);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @GetMapping("/me")
    public Usuario perfilPropio(Authentication autenticacion) {
        Claims claims = claims(autenticacion);
        return service.perfilPropio(idCredencial(claims), claims.getSubject());
    }

    @PutMapping("/me")
    public Usuario actualizarPerfil(@Valid @RequestBody ActualizarPerfilDTO dto, Authentication autenticacion) {
        Claims claims = claims(autenticacion);
        return service.actualizar(idCredencial(claims), dto);
    }

    @GetMapping
    public List<Usuario> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Claims claims(Authentication autenticacion) {
        if (autenticacion == null || !(autenticacion.getDetails() instanceof Claims claims)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
        if (idCredencial(claims) == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El token no identifica una credencial");
        }
        return claims;
    }

    private Long idCredencial(Claims claims) {
        Object valor = claims.get("idCredencial");
        return valor instanceof Number numero ? numero.longValue() : null;
    }
}

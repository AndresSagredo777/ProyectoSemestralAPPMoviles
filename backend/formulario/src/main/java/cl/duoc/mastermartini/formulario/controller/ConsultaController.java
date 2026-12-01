package cl.duoc.mastermartini.formulario.controller;

import cl.duoc.mastermartini.formulario.dto.ConsultaDTO;
import cl.duoc.mastermartini.formulario.dto.EstadoDTO;
import cl.duoc.mastermartini.formulario.model.Consulta;
import cl.duoc.mastermartini.formulario.service.ConsultaService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formulario")
public class ConsultaController {

    private final ConsultaService service;

    public ConsultaController(ConsultaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Consulta> registrar(@Valid @RequestBody ConsultaDTO dto, Authentication autenticacion) {
        Consulta consulta = service.registrar(dto, idCredencial(autenticacion));
        return ResponseEntity.status(HttpStatus.CREATED).body(consulta);
    }

    @GetMapping
    public List<Consulta> listar(@RequestParam(required = false) String estado) {
        return service.listar(estado);
    }

    @GetMapping("/{id}")
    public Consulta obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PatchMapping("/{id}/estado")
    public Consulta cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoDTO dto) {
        return service.cambiarEstado(id, dto.getEstado());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Long idCredencial(Authentication autenticacion) {
        if (autenticacion == null || !(autenticacion.getDetails() instanceof Claims claims)) {
            return null;
        }
        Object valor = claims.get("idCredencial");
        return valor instanceof Number numero ? numero.longValue() : null;
    }
}

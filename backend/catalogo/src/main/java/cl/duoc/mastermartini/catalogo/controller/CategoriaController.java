package cl.duoc.mastermartini.catalogo.controller;

import cl.duoc.mastermartini.catalogo.dto.CatalogoDTO;
import cl.duoc.mastermartini.catalogo.model.Categoria;
import cl.duoc.mastermartini.catalogo.service.CatalogoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CatalogoService service;

    public CategoriaController(CatalogoService service) { 
        this.service = service; 
    }

    @GetMapping public List<Categoria> listar() { 
        return service.listar(); 
    }

    @GetMapping("/{id}") 
    public Categoria obtener(@PathVariable Long id) { 
        return service.obtener(id); 
    }

    @PostMapping 
    public ResponseEntity<Categoria> crear(@Valid @RequestBody CatalogoDTO dto) { 
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto)); 
    }

    @PutMapping("/{id}") 
    public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody CatalogoDTO dto) { 
        return service.actualizar(id, dto); 
    }

    @DeleteMapping("/{id}") 
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { 
        service.eliminar(id); 
        return ResponseEntity.noContent().build(); 
    }
}

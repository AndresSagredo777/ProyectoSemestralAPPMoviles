package cl.duoc.mastermartini.videos.controller;

import cl.duoc.mastermartini.videos.dto.VideoDTO;
import cl.duoc.mastermartini.videos.model.Video;
import cl.duoc.mastermartini.videos.service.VideoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {
    private final VideoService service;

    public VideoController(VideoService service) { 
        this.service = service; 
    }

    @GetMapping public List<Video> listar() { 
        return service.listar(); 
    }

    @GetMapping("/{id}") 
    public Video obtener(@PathVariable Long id) { 
        return service.obtener(id); 
    }

    @PostMapping public ResponseEntity<Video> crear(@Valid @RequestBody VideoDTO dto) { 
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto)); 
    }

    @PutMapping("/{id}") public Video actualizar(@PathVariable Long id, @Valid @RequestBody VideoDTO dto) { 
        return service.actualizar(id, dto); 
    }

    @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) { 
        service.eliminar(id); 
        return ResponseEntity.noContent().build(); 
    }
}

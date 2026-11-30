package cl.duoc.mastermartini.controller;

import cl.duoc.mastermartini.model.Video;
import cl.duoc.mastermartini.service.VideoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    public List<Video> obtenerVideos() {
        return videoService.obtenerVideos();
    }

    @PostMapping
    public ResponseEntity<?> guardarVideo(@RequestBody Video video) {
        String error = videoService.validar(video);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", error));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(videoService.guardarVideo(video));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarVideo(
            @PathVariable Long id,
            @RequestBody Video video
    ) {
        String error = videoService.validar(video);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", error));
        }
        return videoService.actualizarVideo(id, video)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVideo(@PathVariable Long id) {

        if (!videoService.eliminarVideo(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}

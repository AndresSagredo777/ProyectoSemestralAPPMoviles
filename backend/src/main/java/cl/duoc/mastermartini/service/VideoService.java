package cl.duoc.mastermartini.service;

import cl.duoc.mastermartini.model.Video;
import cl.duoc.mastermartini.repository.VideoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VideoService {

    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public List<Video> obtenerVideos() {
        return videoRepository.findAll();
    }

    /**
     * Guarda un video. Si llega sin id (como lo envía la app al crear uno nuevo),
     * se le asigna el siguiente id disponible.
     */
    public Video guardarVideo(Video video) {
        if (video.getId() == null || video.getId() <= 0) {
            video.setId(siguienteId());
        }
        return videoRepository.save(video);
    }

    /** Reemplaza los datos de un video existente. Devuelve vacío si no existe. */
    public Optional<Video> actualizarVideo(Long id, Video datos) {
        if (!videoRepository.existsById(id)) {
            return Optional.empty();
        }
        datos.setId(id);
        return Optional.of(videoRepository.save(datos));
    }

    public boolean eliminarVideo(Long id) {
        if (!videoRepository.existsById(id)) {
            return false;
        }

        videoRepository.deleteById(id);
        return true;
    }

    /** Revisa los campos obligatorios. Devuelve el mensaje de error o null si está bien. */
    public String validar(Video video) {
        if (video.getTitulo() == null || video.getTitulo().isBlank()) {
            return "El título es obligatorio.";
        }
        if (video.getCategoria() == null || video.getCategoria().isBlank()) {
            return "La categoría es obligatoria.";
        }
        if (video.getUrlVideo() == null || video.getUrlVideo().isBlank()) {
            return "La URL del video es obligatoria.";
        }
        return null;
    }

    private Long siguienteId() {
        return videoRepository.findTopByOrderByIdDesc()
                .map(ultimo -> ultimo.getId() + 1)
                .orElse(1L);
    }
}

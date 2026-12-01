package cl.duoc.mastermartini.videos.service;

import cl.duoc.mastermartini.videos.dto.VideoDTO;
import cl.duoc.mastermartini.videos.model.Video;
import cl.duoc.mastermartini.videos.repository.VideoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class VideoService {
    private final VideoRepository repository;

    public VideoService(VideoRepository repository) { 
        this.repository = repository; 
    }

    public List<Video> listar() { 
        return repository.findAllByOrderByIdAsc(); 
    }

    public Video obtener(Long id) { 
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Video no encontrado")); 
    }

    public Video crear(VideoDTO dto) { 
        return repository.save(mapear(new Video(), dto)); 
    }

    public Video actualizar(Long id, VideoDTO dto) { 
        return repository.save(mapear(obtener(id), dto)); 
    }

    public void eliminar(Long id) { 
        if (!repository.existsById(id)) 
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Video no encontrado");
        repository.deleteById(id); 
    }

    private Video mapear(Video v, VideoDTO d) { 
        v.setTitulo(d.getTitulo().trim()); 
        v.setDescripcion(d.getDescripcion().trim()); 
        v.setCategoria(d.getCategoria().trim()); 
        v.setUrlVideo(d.getUrlVideo().trim()); 
        v.setUrlRecetaPdf(d.getUrlRecetaPdf() == null || d.getUrlRecetaPdf().isBlank() ? null : d.getUrlRecetaPdf().trim()); 
        return v; 
    }
}


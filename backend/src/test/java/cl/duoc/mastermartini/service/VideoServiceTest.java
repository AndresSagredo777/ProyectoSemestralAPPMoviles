package cl.duoc.mastermartini.service;

import cl.duoc.mastermartini.model.Video;
import cl.duoc.mastermartini.repository.VideoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VideoServiceTest {

    private final VideoRepository repository = mock(VideoRepository.class);
    private final VideoService service = new VideoService(repository);

    @Test
    void obtenerVideosDevuelveLosDatos() {
        Video video = new Video(1L, "Chocolate", "Receta", "Chocolateria", "url", "pdf");
        when(repository.findAll()).thenReturn(List.of(video));

        List<Video> resultado = service.obtenerVideos();

        assertEquals(1, resultado.size());
        assertEquals("Chocolate", resultado.get(0).getTitulo());
        verify(repository).findAll();
    }

    @Test
    void guardarVideoUtilizaRepositorio() {
        Video video = new Video(2L, "Pan", "Receta", "Panaderia", "url", "pdf");
        when(repository.save(video)).thenReturn(video);

        Video resultado = service.guardarVideo(video);

        assertEquals(2L, resultado.getId());
        verify(repository).save(video);
    }

    @Test
    void eliminarVideoExistenteDevuelveTrue() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean resultado = service.eliminarVideo(1L);

        assertTrue(resultado);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminarVideoInexistenteDevuelveFalse() {
        when(repository.existsById(99L)).thenReturn(false);

        boolean resultado = service.eliminarVideo(99L);

        assertFalse(resultado);
        verify(repository, never()).deleteById(anyLong());
    }
}
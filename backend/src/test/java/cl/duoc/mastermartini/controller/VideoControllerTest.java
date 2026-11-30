
package cl.duoc.mastermartini.controller;

import cl.duoc.mastermartini.model.Video;
import cl.duoc.mastermartini.service.VideoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class VideoControllerTest {

    private VideoService videoService;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        videoService = mock(VideoService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new VideoController(videoService))
                .build();
    }

    @Test
    void getVideosDevuelve200() throws Exception {
        Video video = new Video(
                1L, "Chocolate", "Receta",
                "Chocolateria", "url", "pdf"
        );

        when(videoService.obtenerVideos())
                .thenReturn(List.of(video));

        mockMvc.perform(get("/api/videos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo")
                        .value("Chocolate"));
    }

    @Test
    void postVideoDevuelve201() throws Exception {
        Video video = new Video(
                10L, "Pan", "Receta",
                "Panaderia", "url", "pdf"
        );

        when(videoService.guardarVideo(any(Video.class)))
                .thenReturn(video);

        String json = """
                {
                  "id": 10,
                  "titulo": "Pan",
                  "descripcion": "Receta",
                  "categoria": "Panaderia",
                  "urlVideo": "url",
                  "urlRecetaPdf": "pdf"
                }
                """;

        mockMvc.perform(post("/api/videos")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void deleteExistenteDevuelve204() throws Exception {
        when(videoService.eliminarVideo(1L))
                .thenReturn(true);

        mockMvc.perform(delete("/api/videos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteInexistenteDevuelve404() throws Exception {
        when(videoService.eliminarVideo(99L))
                .thenReturn(false);

        mockMvc.perform(delete("/api/videos/99"))
                .andExpect(status().isNotFound());
    }

    private static final String JSON_VIDEO = """
            {
              "titulo": "Pan amasado",
              "descripcion": "Receta paso a paso",
              "categoria": "Panaderia",
              "urlVideo": "https://www.youtube.com/watch?v=abc",
              "urlRecetaPdf": null
            }
            """;

    @Test
    void postVideoInvalidoDevuelve400() throws Exception {
        when(videoService.validar(any(Video.class)))
                .thenReturn("El título es obligatorio.");

        mockMvc.perform(post("/api/videos")
                        .contentType("application/json")
                        .content(JSON_VIDEO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje")
                        .value("El título es obligatorio."));
    }

    @Test
    void putExistenteDevuelve200() throws Exception {
        Video actualizado = new Video(
                3L, "Pan amasado", "Receta paso a paso",
                "Panaderia", "https://www.youtube.com/watch?v=abc", null
        );

        when(videoService.actualizarVideo(eq(3L), any(Video.class)))
                .thenReturn(Optional.of(actualizado));

        mockMvc.perform(put("/api/videos/3")
                        .contentType("application/json")
                        .content(JSON_VIDEO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.titulo").value("Pan amasado"));
    }

    @Test
    void putInexistenteDevuelve404() throws Exception {
        when(videoService.actualizarVideo(eq(99L), any(Video.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/videos/99")
                        .contentType("application/json")
                        .content(JSON_VIDEO))
                .andExpect(status().isNotFound());
    }
}

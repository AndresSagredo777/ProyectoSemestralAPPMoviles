package cl.duoc.mastermartini.videos;

import cl.duoc.mastermartini.videos.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VideosApplicationTests {

    private static final String VIDEO = """
            {"titulo":"Nuevo video","descripcion":"Contenido de prueba","categoria":"Panadería",
             "urlVideo":"https://www.youtube.com/watch?v=abc123"}""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    private String token(String rol) {
        return "Bearer " + jwtService.generar("prueba@mastermartini.cl", rol, 1L, null, 600);
    }

    @Test
    void listarVideosEsPublicoYEntregaLosDatosIniciales() throws Exception {
        mvc.perform(get("/api/videos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Técnica con chocolate"))
                .andExpect(jsonPath("$[0].urlRecetaPdf").value("/recetas/receta-chocolate.pdf"))
                .andExpect(jsonPath("$[3].categoria").value("Bollería"));
    }

    @Test
    void unUsuarioNormalNoPuedePublicarVideos() throws Exception {
        mvc.perform(post("/api/videos")
                        .header("Authorization", token("USUARIO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VIDEO))
                .andExpect(status().isForbidden());
    }

    @Test
    void unChefPublicaVideos() throws Exception {
        mvc.perform(post("/api/videos")
                        .header("Authorization", token("CHEF"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VIDEO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Nuevo video"));
    }

    @Test
    void publicarSinTokenResponde401() throws Exception {
        mvc.perform(post("/api/videos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VIDEO))
                .andExpect(status().isUnauthorized());
    }
}

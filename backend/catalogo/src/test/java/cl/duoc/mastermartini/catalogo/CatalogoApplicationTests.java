package cl.duoc.mastermartini.catalogo;

import cl.duoc.mastermartini.catalogo.security.JwtService;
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
class CatalogoApplicationTests {

    private static final String CATEGORIA = """
            {"nombre":"Vinos","descripcion":"Catálogo de vinos","icono":"🍷"}""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    private String token(String rol) {
        return "Bearer " + jwtService.generar("prueba@mastermartini.cl", rol, 1L, null, 600);
    }

    @Test
    void listarCategoriasEsPublicoYEntregaLosDatosIniciales() throws Exception {
        mvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Chocolatería"))
                .andExpect(jsonPath("$[5].nombre").value("Galletas y horneo"));
    }

    @Test
    void crearCategoriaSinTokenResponde401() throws Exception {
        mvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CATEGORIA))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unChefNoPuedeCrearCategorias() throws Exception {
        mvc.perform(post("/api/categorias")
                        .header("Authorization", token("CHEF"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CATEGORIA))
                .andExpect(status().isForbidden());
    }

    @Test
    void unAdministradorCreaCategorias() throws Exception {
        mvc.perform(post("/api/categorias")
                        .header("Authorization", token("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CATEGORIA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Vinos"));
    }

    @Test
    void unTokenFalsificadoNoAutorizaLaEscritura() throws Exception {
        mvc.perform(post("/api/categorias")
                        .header("Authorization", "Bearer token.inventado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CATEGORIA))
                .andExpect(status().isUnauthorized());
    }
}

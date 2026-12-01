package cl.duoc.mastermartini.formulario;

import cl.duoc.mastermartini.formulario.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FormularioApplicationTests {

    private static final String CONSULTA = """
            {"nombre":"María González","correo":"Maria@MasterMartini.cl","mensaje":"Quiero información del curso de chocolatería."}""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    private String token(String rol) {
        return "Bearer " + jwtService.generar("admin@mastermartini.cl", rol, 1L, null, 600);
    }

    @Test
    void enviarUnaConsultaNoRequiereCuenta() throws Exception {
        mvc.perform(post("/api/formulario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CONSULTA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("María González"))
                .andExpect(jsonPath("$.correo").value("maria@mastermartini.cl"))
                .andExpect(jsonPath("$.estado").value("NUEVO"));
    }

    @Test
    void siHaySesionLaConsultaQuedaAsociadaAlUsuario() throws Exception {
        String autorizacion = "Bearer " + jwtService.generar("cliente@mastermartini.cl", "USUARIO", 55L, null, 600);

        mvc.perform(post("/api/formulario")
                        .header("Authorization", autorizacion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CONSULTA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCredencial").value(55));
    }

    @Test
    void elBackendValidaLoMismoQueLaApp() throws Exception {
        mvc.perform(post("/api/formulario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"A\",\"correo\":\"no-es-correo\",\"mensaje\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombre").exists())
                .andExpect(jsonPath("$.campos.correo").exists())
                .andExpect(jsonPath("$.campos.mensaje").exists());
    }

    @Test
    void lasConsultasNoSePuedenLeerSinSerAdministrador() throws Exception {
        mvc.perform(get("/api/formulario"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/formulario")
                        .header("Authorization", token("USUARIO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void elAdministradorLeeYCambiaElEstado() throws Exception {
        String autorizacion = token("ADMIN");

        String respuesta = mvc.perform(post("/api/formulario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CONSULTA))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = ((Number) com.jayway.jsonpath.JsonPath.read(respuesta, "$.id")).intValue();

        mvc.perform(get("/api/formulario").header("Authorization", autorizacion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());

        mvc.perform(patch("/api/formulario/" + id + "/estado")
                        .header("Authorization", autorizacion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"RESPONDIDO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RESPONDIDO"));
    }

    @Test
    void filtrarPorEstadoFunciona() throws Exception {
        mvc.perform(get("/api/formulario")
                        .header("Authorization", token("ADMIN"))
                        .param("estado", "NUEVO"))
                .andExpect(status().isOk());
    }
}

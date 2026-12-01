package cl.duoc.mastermartini.auth;

import cl.duoc.mastermartini.auth.repository.CredencialRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CredencialRepository credenciales;

    private String tokenDe(String correo, String clave) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(respuesta, "$.token");
    }

    private void registrar(String correo, String clave) throws Exception {
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isCreated());
    }

    private Long idDe(String correo) {
        return credenciales.findByCorreo(correo)
                .orElseThrow(() -> new IllegalStateException("No existe la credencial " + correo))
                .getId();
    }

    @Test
    void elLoginDeUnaCuentaDemoDevuelveTokenConSuRol() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@mastermartini.cl\",\"clave\":\"Admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.correo").value("admin@mastermartini.cl"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void unaClaveIncorrectaResponde401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@mastermartini.cl\",\"clave\":\"ClaveEquivocada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unCorreoDesconocidoResponde401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"nadie@mastermartini.cl\",\"clave\":\"Clave12345\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void verificarSinTokenResponde401() throws Exception {
        mvc.perform(get("/api/auth/verificar"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void verificarConTokenDevuelveLaSesion() throws Exception {
        String token = tokenDe("chef@mastermartini.cl", "Chef123");

        mvc.perform(get("/api/auth/verificar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("chef@mastermartini.cl"))
                .andExpect(jsonPath("$.rol").value("CHEF"))
                .andExpect(jsonPath("$.idCredencial").isNumber());
    }

    @Test
    void verificarConTokenFalsificadoResponde401() throws Exception {
        mvc.perform(get("/api/auth/verificar")
                        .header("Authorization", "Bearer token.inventado.que.no.firma"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elRegistroCreaLaCuentaConRolUsuarioYNormalizaElCorreo() throws Exception {
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"Nueva.Cuenta@MasterMartini.cl\",\"clave\":\"ClaveSegura1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(jsonPath("$.correo").value("nueva.cuenta@mastermartini.cl"));
    }

    @Test
    void registrarDosVecesElMismoCorreoResponde409() throws Exception {
        String cuerpo = "{\"correo\":\"repetida@mastermartini.cl\",\"clave\":\"ClaveSegura1\"}";

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El correo ya está registrado"));
    }

    @Test
    void elRegistroValidaLosDatos() throws Exception {
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"no-es-correo\",\"clave\":\"corta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.correo").exists())
                .andExpect(jsonPath("$.campos.clave").exists());
    }

    @Test
    void elRegistroRechazaUnRolInventado() throws Exception {
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"rol.raro@mastermartini.cl\",\"clave\":\"ClaveSegura1\",\"rol\":\"SUPER\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unRegistroAnonimoNoPuedePedirRolAdministrador() throws Exception {
        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"listillo@mastermartini.cl\",\"clave\":\"ClaveSegura1\",\"rol\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("USUARIO"));
    }

    @Test
    void unAdministradorSiPuedeCrearUnaCuentaChef() throws Exception {
        String admin = tokenDe("admin@mastermartini.cl", "Admin123");

        mvc.perform(post("/api/auth/registro")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"nuevo.chef@mastermartini.cl\",\"clave\":\"ClaveSegura1\",\"rol\":\"CHEF\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CHEF"));
    }

    @Test
    void unUsuarioNormalNoPuedeCambiarRoles() throws Exception {
        String token = tokenDe("usuario@mastermartini.cl", "Usuario123");
        Long id = idDe("usuario@mastermartini.cl");

        mvc.perform(patch("/api/auth/credenciales/" + id + "/rol")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rol\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unAdministradorPuedeCambiarElRol() throws Exception {
        registrar("cambio.rol@mastermartini.cl", "ClaveSegura1");
        String admin = tokenDe("admin@mastermartini.cl", "Admin123");
        Long id = idDe("cambio.rol@mastermartini.cl");

        mvc.perform(patch("/api/auth/credenciales/" + id + "/rol")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rol\":\"CHEF\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CHEF"));
    }

    @Test
    void unaCuentaDesactivadaNoPuedeIniciarSesion() throws Exception {
        registrar("temporal@mastermartini.cl", "ClaveSegura1");
        String admin = tokenDe("admin@mastermartini.cl", "Admin123");
        Long id = idDe("temporal@mastermartini.cl");

        mvc.perform(patch("/api/auth/credenciales/" + id + "/estado")
                        .header("Authorization", "Bearer " + admin)
                        .param("activo", "false"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"temporal@mastermartini.cl\",\"clave\":\"ClaveSegura1\"}"))
                .andExpect(status().isUnauthorized());
    }
}

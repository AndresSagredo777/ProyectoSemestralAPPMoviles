package cl.duoc.mastermartini.usuarios;

import cl.duoc.mastermartini.usuarios.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UsuariosApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    private String token(String correo, String rol, Long idCredencial) {
        return "Bearer " + jwtService.generar(correo, rol, idCredencial, null, 600);
    }

    @Test
    void sinTokenNoHayPerfil() throws Exception {
        mvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elPerfilSeCreaAlConsultarloPorPrimeraVez() throws Exception {
        mvc.perform(get("/api/usuarios/me")
                        .header("Authorization", token("nueva@mastermartini.cl", "USUARIO", 101L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("nueva@mastermartini.cl"))
                .andExpect(jsonPath("$.idCredencial").value(101));
    }

    @Test
    void elUsuarioActualizaSuNombreYTelefono() throws Exception {
        String autorizacion = token("edita@mastermartini.cl", "USUARIO", 102L);

        mvc.perform(get("/api/usuarios/me").header("Authorization", autorizacion))
                .andExpect(status().isOk());

        mvc.perform(put("/api/usuarios/me")
                        .header("Authorization", autorizacion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana Pérez\",\"telefono\":\"+56911112222\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Pérez"))
                .andExpect(jsonPath("$.telefono").value("+56911112222"));
    }

    @Test
    void elPerfilValidaLosDatos() throws Exception {
        String autorizacion = token("valida@mastermartini.cl", "USUARIO", 103L);

        mvc.perform(put("/api/usuarios/me")
                        .header("Authorization", autorizacion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"telefono\":\"12345678901234567890\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombre").exists());
    }

    @Test
    void elAltaInternaLaHaceElServicioDeAuth() throws Exception {
        mvc.perform(post("/api/usuarios/interno")
                        .header("Authorization", token("auth-servicio", "SERVICIO", null))
                        .param("idCredencial", "201")
                        .param("correo", "Interno@MasterMartini.cl")
                        .param("nombre", "Cuenta Interna"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correo").value("interno@mastermartini.cl"))
                .andExpect(jsonPath("$.nombre").value("Cuenta Interna"));
    }

    @Test
    void unUsuarioNoPuedeHacerElAltaInterna() throws Exception {
        mvc.perform(post("/api/usuarios/interno")
                        .header("Authorization", token("intruso@mastermartini.cl", "USUARIO", 202L))
                        .param("idCredencial", "202")
                        .param("correo", "intruso@mastermartini.cl"))
                .andExpect(status().isForbidden());
    }

    @Test
    void soloElAdministradorListaUsuarios() throws Exception {
        mvc.perform(get("/api/usuarios")
                        .header("Authorization", token("comun@mastermartini.cl", "USUARIO", 104L)))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/usuarios")
                        .header("Authorization", token("admin@mastermartini.cl", "ADMIN", 1L)))
                .andExpect(status().isOk());
    }
}

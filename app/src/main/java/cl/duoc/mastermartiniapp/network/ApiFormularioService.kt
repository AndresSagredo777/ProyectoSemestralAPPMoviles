package cl.duoc.mastermartiniapp.network

import cl.duoc.mastermartiniapp.network.dto.ConsultaRespuesta
import cl.duoc.mastermartiniapp.network.dto.ConsultaSolicitud
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoints del microservicio de formulario (puerto 8085). */
interface ApiFormularioService {

    /** Enviar una consulta no requiere sesión. */
    @POST("api/formulario")
    suspend fun enviarConsulta(@Body consulta: ConsultaSolicitud): Response<ConsultaRespuesta>
}

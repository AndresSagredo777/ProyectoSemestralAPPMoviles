package cl.duoc.mastermartiniapp.network

import cl.duoc.mastermartiniapp.network.dto.PerfilRespuesta
import cl.duoc.mastermartiniapp.network.dto.PerfilSolicitud
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

/** Endpoints del microservicio de usuarios (puerto 8084). */
interface ApiUsuariosService {

    /** Perfil de la persona del token; el servidor lo crea si aún no existe. */
    @GET("api/usuarios/me")
    suspend fun miPerfil(): Response<PerfilRespuesta>

    @PUT("api/usuarios/me")
    suspend fun actualizarPerfil(@Body perfil: PerfilSolicitud): Response<PerfilRespuesta>
}

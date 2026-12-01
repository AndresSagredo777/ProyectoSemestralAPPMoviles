package cl.duoc.mastermartiniapp.network

import cl.duoc.mastermartiniapp.network.dto.LoginSolicitud
import cl.duoc.mastermartiniapp.network.dto.RegistroSolicitud
import cl.duoc.mastermartiniapp.network.dto.SesionRespuesta
import cl.duoc.mastermartiniapp.network.dto.TokenRespuesta
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Endpoints del microservicio de identidad (puerto 8083). */
interface ApiAuthService {

    @POST("api/auth/login")
    suspend fun iniciarSesion(@Body solicitud: LoginSolicitud): Response<TokenRespuesta>

    @POST("api/auth/registro")
    suspend fun registrar(@Body solicitud: RegistroSolicitud): Response<TokenRespuesta>

    /** Comprueba si el token guardado sigue vigente. */
    @GET("api/auth/verificar")
    suspend fun verificarSesion(): Response<SesionRespuesta>
}

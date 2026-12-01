package cl.duoc.mastermartiniapp.network

import cl.duoc.mastermartiniapp.model.Categoria
import cl.duoc.mastermartiniapp.model.Video
import cl.duoc.mastermartiniapp.model.VideoSolicitud
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del backend Spring Boot de Master Martini. */
interface ApiService {

    @GET("api/categorias")
    suspend fun obtenerCategorias(): List<Categoria>

    @GET("api/videos")
    suspend fun obtenerVideos(): List<Video>

    /** Crea un video. El backend responde 201 con el video y su id nuevo. */
    @POST("api/videos")
    suspend fun crearVideo(@Body video: VideoSolicitud): Response<Video>

    /** Reemplaza los datos de un video. Responde 200, o 404 si no existe. */
    @PUT("api/videos/{id}")
    suspend fun actualizarVideo(
        @Path("id") id: Long,
        @Body video: VideoSolicitud
    ): Response<Video>

    /** Elimina un video. Responde 204, o 404 si no existe. */
    @DELETE("api/videos/{id}")
    suspend fun eliminarVideo(@Path("id") id: Long): Response<Unit>
}

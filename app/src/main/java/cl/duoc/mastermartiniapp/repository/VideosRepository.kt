package cl.duoc.mastermartiniapp.repository

import cl.duoc.mastermartiniapp.model.Video
import cl.duoc.mastermartiniapp.model.VideoSolicitud
import cl.duoc.mastermartiniapp.network.ApiService
import cl.duoc.mastermartiniapp.network.ClienteRetrofit
import retrofit2.Response

/** Error que devuelve el backend (código HTTP distinto de 2xx). */
class ErrorServidorException(val codigo: Int, mensaje: String) : Exception(mensaje)

/**
 * Habla con el backend para leer, crear, editar y eliminar videos.
 * Recibe el ApiService por parámetro para poder probarlo con uno falso.
 */
class VideosRepository(
    private val api: ApiService = ClienteRetrofit.api
) {

    suspend fun obtenerVideos(): List<Video> {
        return api.obtenerVideos()
    }

    suspend fun crearVideo(video: VideoSolicitud): Video =
        cuerpoOError(api.crearVideo(video))

    suspend fun actualizarVideo(id: Long, video: VideoSolicitud): Video =
        cuerpoOError(api.actualizarVideo(id, video))

    suspend fun eliminarVideo(id: Long) {
        val respuesta = api.eliminarVideo(id)
        if (!respuesta.isSuccessful) throw errorDe(respuesta.code())
    }

    private fun cuerpoOError(respuesta: Response<Video>): Video {
        val cuerpo = respuesta.body()
        if (!respuesta.isSuccessful || cuerpo == null) throw errorDe(respuesta.code())
        return cuerpo
    }

    private fun errorDe(codigo: Int) = ErrorServidorException(
        codigo,
        when (codigo) {
            400 -> "El servidor rechazó los datos del video."
            404 -> "El video ya no existe en el servidor."
            else -> "El servidor respondió con un error ($codigo)."
        }
    )
}

package cl.duoc.mastermartiniapp.repository

import android.content.Context
import cl.duoc.mastermartiniapp.data.local.SesionRemota
import cl.duoc.mastermartiniapp.network.ApiUsuariosService
import cl.duoc.mastermartiniapp.network.ClienteRetrofit
import cl.duoc.mastermartiniapp.network.dto.PerfilRespuesta
import cl.duoc.mastermartiniapp.network.dto.PerfilSolicitud
import kotlinx.coroutines.flow.first
import java.io.IOException

/**
 * Perfil guardado en el microservicio de usuarios.
 *
 * Si no hay sesión (token) no se llama al servidor: la app sigue funcionando
 * con el perfil local, como hasta ahora.
 */
class PerfilRemotoRepository(
    context: Context,
    private val api: ApiUsuariosService = ClienteRetrofit.usuarios,
    private val sesion: SesionRemota = SesionRemota(context)
) {

    /** Perfil del servidor, o null si no hay sesión o el servidor no responde. */
    suspend fun obtener(): PerfilRespuesta? {
        if (sesion.token.first().isNullOrBlank()) return null

        return try {
            val respuesta = api.miPerfil()
            if (respuesta.isSuccessful) respuesta.body() else null
        } catch (error: IOException) {
            null
        }
    }

    /** Guarda los datos en el servidor. Devuelve false si no se pudo. */
    suspend fun guardar(nombre: String, telefono: String): Boolean {
        if (sesion.token.first().isNullOrBlank()) return false

        return try {
            val respuesta = api.actualizarPerfil(
                PerfilSolicitud(
                    nombre = nombre,
                    telefono = telefono.ifBlank { null }
                )
            )
            respuesta.isSuccessful
        } catch (error: IOException) {
            false
        }
    }
}

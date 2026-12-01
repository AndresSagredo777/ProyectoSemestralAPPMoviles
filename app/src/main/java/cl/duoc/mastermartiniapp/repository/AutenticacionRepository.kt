package cl.duoc.mastermartiniapp.repository

import android.content.Context
import cl.duoc.mastermartiniapp.data.local.SesionRemota
import cl.duoc.mastermartiniapp.network.ApiAuthService
import cl.duoc.mastermartiniapp.network.ClienteRetrofit
import cl.duoc.mastermartiniapp.network.dto.LoginSolicitud
import cl.duoc.mastermartiniapp.network.dto.RegistroSolicitud
import cl.duoc.mastermartiniapp.network.dto.TokenRespuesta
import java.io.IOException

/** Resultado de un intento de acceso, para que el ViewModel decida qué mostrar. */
sealed interface ResultadoAcceso {
    /** Sesión abierta: token guardado y rol devuelto por el servidor. */
    data class Ok(val rol: String) : ResultadoAcceso

    data object CredencialesInvalidas : ResultadoAcceso

    data object CorreoDuplicado : ResultadoAcceso

    /** El servidor rechazó los datos (correo inválido, clave corta...). */
    data class DatosInvalidos(val mensaje: String?) : ResultadoAcceso

    data class ErrorServidor(val codigo: Int) : ResultadoAcceso

    data object SinConexion : ResultadoAcceso
}

/**
 * Inicia sesión y registra cuentas contra el microservicio de auth.
 *
 * Cuando el servidor responde bien, guarda el token y refleja la cuenta en
 * DataStore para que la navegación y los roles de la app sigan funcionando
 * sin cambios (SesionViewModel observa esa sesión local).
 */
class AutenticacionRepository(
    context: Context,
    private val api: ApiAuthService = ClienteRetrofit.auth
) {

    private val sesion = SesionRemota(context)

    private val cuentas = CuentasRepository(context)

    suspend fun iniciarSesion(correo: String, clave: String): ResultadoAcceso = try {
        val respuesta = api.iniciarSesion(LoginSolicitud(correo.trim().lowercase(), clave))

        when {
            respuesta.isSuccessful && respuesta.body() != null ->
                abrirSesion(respuesta.body()!!, nombre = null)

            respuesta.code() == 401 -> ResultadoAcceso.CredencialesInvalidas
            else -> ResultadoAcceso.ErrorServidor(respuesta.code())
        }
    } catch (error: IOException) {
        ResultadoAcceso.SinConexion
    }

    suspend fun registrar(nombre: String, correo: String, clave: String): ResultadoAcceso = try {
        val respuesta = api.registrar(
            RegistroSolicitud(
                correo = correo.trim().lowercase(),
                clave = clave,
                nombre = nombre.trim()
            )
        )

        when {
            respuesta.isSuccessful && respuesta.body() != null ->
                abrirSesion(respuesta.body()!!, nombre = nombre.trim())

            respuesta.code() == 409 -> ResultadoAcceso.CorreoDuplicado
            respuesta.code() == 400 -> ResultadoAcceso.DatosInvalidos(mensajeDeError(respuesta.errorBody()?.string()))
            else -> ResultadoAcceso.ErrorServidor(respuesta.code())
        }
    } catch (error: IOException) {
        ResultadoAcceso.SinConexion
    }

    /** Cierra la sesión en el dispositivo (el JWT no se puede "revocar" desde la app). */
    suspend fun cerrarSesion() {
        sesion.limpiar()
        cuentas.cerrarSesion()
    }

    suspend fun hidratarToken() = sesion.hidratar()

    private suspend fun abrirSesion(respuesta: TokenRespuesta, nombre: String?): ResultadoAcceso {
        sesion.guardar(
            token = respuesta.token,
            correo = respuesta.correo,
            rol = respuesta.rol,
            idCredencial = null
        )

        cuentas.reflejarSesion(
            nombre = nombre ?: respuesta.correo.substringBefore('@'),
            correo = respuesta.correo,
            rol = respuesta.rol
        )

        return ResultadoAcceso.Ok(respuesta.rol)
    }

    /** Extrae el campo "mensaje" del JSON de error, si viene. */
    private fun mensajeDeError(cuerpo: String?): String? {
        if (cuerpo.isNullOrBlank()) return null
        return try {
            val inicio = cuerpo.indexOf("\"mensaje\"")
            if (inicio < 0) return null
            val desde = cuerpo.indexOf('"', cuerpo.indexOf(':', inicio)) + 1
            val hasta = cuerpo.indexOf('"', desde)
            if (desde <= 0 || hasta <= desde) null else cuerpo.substring(desde, hasta)
        } catch (error: Exception) {
            null
        }
    }
}

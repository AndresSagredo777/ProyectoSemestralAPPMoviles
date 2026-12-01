package cl.duoc.mastermartiniapp.repository

import cl.duoc.mastermartiniapp.network.ApiFormularioService
import cl.duoc.mastermartiniapp.network.ClienteRetrofit
import cl.duoc.mastermartiniapp.network.dto.ConsultaSolicitud
import java.io.IOException

/** Envía la consulta del formulario al microservicio (puerto 8085). */
class FormularioRemotoRepository(
    private val api: ApiFormularioService = ClienteRetrofit.formulario
) {

    /** true si el servidor guardó la consulta. */
    suspend fun enviar(nombre: String, correo: String, mensaje: String): Boolean = try {
        api.enviarConsulta(
            ConsultaSolicitud(
                nombre = nombre.trim(),
                correo = correo.trim().lowercase(),
                mensaje = mensaje.trim()
            )
        ).isSuccessful
    } catch (error: IOException) {
        false
    }
}

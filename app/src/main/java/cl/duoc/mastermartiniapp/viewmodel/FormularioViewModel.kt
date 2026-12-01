package cl.duoc.mastermartiniapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartiniapp.repository.FormularioLocalRepository
import cl.duoc.mastermartiniapp.repository.FormularioRemotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FormularioUiState(
    val nombre: String = "",
    val correo: String = "",
    val mensaje: String = "",
    val nombreError: String? = null,
    val correoError: String? = null,
    val mensajeError: String? = null,
    val enviado: Boolean = false,
    val enviando: Boolean = false,
    val errorEnvio: String? = null
)

/**
 * Formulario de contacto.
 *
 * Valida en el dispositivo (las mismas reglas que aplica el servidor) y envía
 * la consulta al microservicio de formulario. El borrador se sigue guardando
 * en el dispositivo para no perder lo escrito.
 */
class FormularioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FormularioLocalRepository(application.applicationContext)
    private val remoto = FormularioRemotoRepository()
    private val _uiState = MutableStateFlow(repository.cargarBorrador())
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    fun actualizarNombre(valor: String) = actualizar {
        copy(nombre = valor, nombreError = null, enviado = false, errorEnvio = null)
    }

    fun actualizarCorreo(valor: String) = actualizar {
        copy(correo = valor, correoError = null, enviado = false, errorEnvio = null)
    }

    fun actualizarMensaje(valor: String) = actualizar {
        copy(mensaje = valor, mensajeError = null, enviado = false, errorEnvio = null)
    }

    fun enviar() {
        val actual = _uiState.value
        if (actual.enviando) return

        val nombreError = if (actual.nombre.isBlank()) "Escribe tu nombre." else null
        val correoError = when {
            actual.correo.isBlank() -> "Escribe tu correo electrónico."
            !android.util.Patterns.EMAIL_ADDRESS.matcher(actual.correo.trim()).matches() -> "Ingresa un correo válido."
            else -> null
        }
        val mensajeError = if (actual.mensaje.isBlank()) "Escribe un mensaje." else null
        val valido = nombreError == null && correoError == null && mensajeError == null

        if (!valido) {
            _uiState.value = actual.copy(
                nombreError = nombreError,
                correoError = correoError,
                mensajeError = mensajeError,
                enviado = false,
                errorEnvio = null
            )
            return
        }

        _uiState.value = actual.copy(
            nombreError = null,
            correoError = null,
            mensajeError = null,
            enviando = true,
            enviado = false,
            errorEnvio = null
        )

        repository.guardarBorrador(actual.nombre, actual.correo, actual.mensaje)

        viewModelScope.launch {
            val enviada = remoto.enviar(actual.nombre, actual.correo, actual.mensaje)

            _uiState.value = _uiState.value.copy(
                enviando = false,
                enviado = enviada,
                errorEnvio = if (enviada) {
                    null
                } else {
                    "No se pudo enviar la consulta. Revisa tu conexión e inténtalo de nuevo."
                }
            )
        }
    }

    fun limpiarConfirmacion() = actualizar { copy(enviado = false) }

    private inline fun actualizar(crossinline cambio: FormularioUiState.() -> FormularioUiState) {
        val nuevoEstado = _uiState.value.cambio()
        _uiState.value = nuevoEstado
        repository.guardarBorrador(nuevoEstado.nombre, nuevoEstado.correo, nuevoEstado.mensaje)
    }
}

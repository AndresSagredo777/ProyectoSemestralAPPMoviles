package cl.duoc.mastermartiniapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartiniapp.model.PostreDetalle
import cl.duoc.mastermartiniapp.model.PostreResumen
import cl.duoc.mastermartiniapp.repository.PostresExternosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la lista de postres (API externa). */
sealed interface EstadoPostres {
    data object Cargando : EstadoPostres
    data class Exito(val postres: List<PostreResumen>) : EstadoPostres
    data class Error(val mensaje: String) : EstadoPostres
}

/** Estado del detalle que se abre al tocar un postre. */
sealed interface EstadoDetalle {
    data object Cerrado : EstadoDetalle
    data object Cargando : EstadoDetalle
    data class Listo(val postre: PostreDetalle) : EstadoDetalle
    data class Error(val mensaje: String) : EstadoDetalle
}

data class InspiracionUiState(
    val lista: EstadoPostres = EstadoPostres.Cargando,
    val busqueda: String = "",
    val detalle: EstadoDetalle = EstadoDetalle.Cerrado
) {
    /** Postres que coinciden con la búsqueda (sin distinguir mayúsculas). */
    val postresFiltrados: List<PostreResumen>
        get() = (lista as? EstadoPostres.Exito)?.postres.orEmpty()
            .filter { it.nombre.contains(busqueda.trim(), ignoreCase = true) }
}

class InspiracionViewModel(
    private val repository: PostresExternosRepository = PostresExternosRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(InspiracionUiState())
    val uiState: StateFlow<InspiracionUiState> = _uiState.asStateFlow()

    init {
        cargarPostres()
    }

    fun cargarPostres() {
        _uiState.update { it.copy(lista = EstadoPostres.Cargando) }
        viewModelScope.launch {
            val nuevo = try {
                EstadoPostres.Exito(repository.obtenerPostres())
            } catch (e: Exception) {
                EstadoPostres.Error("No se pudo conectar con TheMealDB. Revisa tu conexión a internet.")
            }
            _uiState.update { it.copy(lista = nuevo) }
        }
    }

    fun onBusquedaChange(texto: String) = _uiState.update { it.copy(busqueda = texto) }

    fun abrirDetalle(id: String) {
        _uiState.update { it.copy(detalle = EstadoDetalle.Cargando) }
        viewModelScope.launch {
            val nuevo = try {
                repository.obtenerDetalle(id)?.let { EstadoDetalle.Listo(it) }
                    ?: EstadoDetalle.Error("No se encontró la receta.")
            } catch (e: Exception) {
                EstadoDetalle.Error("No se pudo cargar la receta.")
            }
            _uiState.update { it.copy(detalle = nuevo) }
        }
    }

    fun cerrarDetalle() = _uiState.update { it.copy(detalle = EstadoDetalle.Cerrado) }
}

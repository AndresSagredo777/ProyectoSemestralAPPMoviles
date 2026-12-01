package cl.duoc.mastermartiniapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartiniapp.model.Video
import cl.duoc.mastermartiniapp.model.VideoSolicitud
import cl.duoc.mastermartiniapp.repository.ErrorServidorException
import cl.duoc.mastermartiniapp.repository.VideosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Lista de videos y operaciones de gestión (agregar, editar, eliminar)
 * contra el backend Spring Boot mediante Retrofit.
 *
 * El repositorio entra por parámetro (con valor por defecto) para poder
 * usar uno falso en las pruebas unitarias.
 */
class VideosViewModel(
    private val repository: VideosRepository = VideosRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(VideosUiState())
    val uiState: StateFlow<VideosUiState> = _uiState.asStateFlow()

    init {
        cargarVideos()
    }

    fun cargarVideos() {
        _uiState.update { it.copy(cargando = true, mensajeError = null) }

        viewModelScope.launch {
            try {
                val videos = repository.obtenerVideos()
                _uiState.update { it.copy(cargando = false, videos = videos, mensajeError = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        videos = emptyList(),
                        mensajeError = "No se pudieron cargar los videos. Revisa que el servidor esté encendido."
                    )
                }
            }
        }
    }

    // ---------- Formulario ----------

    fun abrirNuevo() = _uiState.update { it.copy(formulario = FormularioVideoState()) }

    fun abrirEdicion(video: Video) = _uiState.update {
        it.copy(
            formulario = FormularioVideoState(
                idEditando = video.id,
                titulo = video.titulo,
                descripcion = video.descripcion,
                urlVideo = video.urlVideo,
                urlRecetaPdf = video.urlRecetaPdf.orEmpty()
            )
        )
    }

    fun cerrarFormulario() = _uiState.update { it.copy(formulario = null) }

    fun onTituloChange(valor: String) = editarFormulario { it.copy(titulo = valor, tituloError = null) }

    fun onDescripcionChange(valor: String) =
        editarFormulario { it.copy(descripcion = valor, descripcionError = null) }

    fun onUrlVideoChange(valor: String) = editarFormulario { it.copy(urlVideo = valor, urlVideoError = null) }

    fun onUrlPdfChange(valor: String) =
        editarFormulario { it.copy(urlRecetaPdf = valor, urlRecetaPdfError = null) }

    /** Valida y, si todo está bien, crea o actualiza el video en el backend. */
    fun guardar(categoria: String) {
        val form = _uiState.value.formulario ?: return
        if (form.guardando) return

        val conErrores = form.copy(
            tituloError = ValidadorVideo.validarTitulo(form.titulo),
            descripcionError = ValidadorVideo.validarDescripcion(form.descripcion),
            urlVideoError = ValidadorVideo.validarUrlVideo(form.urlVideo),
            urlRecetaPdfError = ValidadorVideo.validarUrlPdf(form.urlRecetaPdf)
        )
        val hayErrores = listOfNotNull(
            conErrores.tituloError,
            conErrores.descripcionError,
            conErrores.urlVideoError,
            conErrores.urlRecetaPdfError
        ).isNotEmpty()

        if (hayErrores) {
            _uiState.update { it.copy(formulario = conErrores) }
            return
        }

        val solicitud = VideoSolicitud(
            titulo = form.titulo.trim(),
            descripcion = form.descripcion.trim(),
            categoria = categoria,
            urlVideo = form.urlVideo.trim(),
            urlRecetaPdf = form.urlRecetaPdf.trim().ifEmpty { null }
        )

        editarFormulario { it.copy(guardando = true) }

        viewModelScope.launch {
            try {
                val idEditando = form.idEditando
                if (idEditando == null) {
                    val creado = repository.crearVideo(solicitud)
                    _uiState.update {
                        it.copy(
                            videos = it.videos + creado,
                            formulario = null,
                            mensaje = "Video \"${creado.titulo}\" agregado."
                        )
                    }
                } else {
                    val actualizado = repository.actualizarVideo(idEditando, solicitud)
                    _uiState.update { estado ->
                        estado.copy(
                            videos = estado.videos.map { if (it.id == idEditando) actualizado else it },
                            formulario = null,
                            mensaje = "Video \"${actualizado.titulo}\" actualizado."
                        )
                    }
                }
            } catch (e: Exception) {
                editarFormulario { it.copy(guardando = false) }
                _uiState.update { it.copy(mensaje = mensajeDeError(e)) }
            }
        }
    }

    // ---------- Eliminar ----------

    fun pedirEliminar(video: Video) = _uiState.update { it.copy(videoPorEliminar = video) }

    fun cancelarEliminar() = _uiState.update { it.copy(videoPorEliminar = null) }

    fun confirmarEliminar() {
        val video = _uiState.value.videoPorEliminar ?: return
        _uiState.update { it.copy(videoPorEliminar = null) }

        viewModelScope.launch {
            try {
                repository.eliminarVideo(video.id)
                _uiState.update { estado ->
                    estado.copy(
                        videos = estado.videos.filterNot { it.id == video.id },
                        mensaje = "Video \"${video.titulo}\" eliminado."
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = mensajeDeError(e)) }
            }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    private fun editarFormulario(cambio: (FormularioVideoState) -> FormularioVideoState) =
        _uiState.update { estado -> estado.copy(formulario = estado.formulario?.let(cambio)) }

    private fun mensajeDeError(e: Exception): String = when (e) {
        is ErrorServidorException -> e.message ?: "Error del servidor."
        else -> "No se pudo conectar con el servidor. Revisa que el backend esté encendido."
    }
}

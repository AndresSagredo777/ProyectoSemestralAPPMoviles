package cl.duoc.mastermartiniapp.viewmodel

import cl.duoc.mastermartiniapp.model.Video

data class VideosUiState(
    val cargando: Boolean = true,
    val videos: List<Video> = emptyList(),
    val mensajeError: String? = null,
    /** Formulario abierto para agregar o editar; null si está cerrado. */
    val formulario: FormularioVideoState? = null,
    /** Video que espera confirmación para eliminarse. */
    val videoPorEliminar: Video? = null,
    /** Mensaje breve para el Snackbar (éxito o error de una operación). */
    val mensaje: String? = null
)

/** Estado del formulario de agregar/editar video. */
data class FormularioVideoState(
    /** null = video nuevo; con valor = se está editando ese id. */
    val idEditando: Long? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val urlVideo: String = "",
    val urlRecetaPdf: String = "",
    val tituloError: String? = null,
    val descripcionError: String? = null,
    val urlVideoError: String? = null,
    val urlRecetaPdfError: String? = null,
    val guardando: Boolean = false
) {
    val esEdicion: Boolean get() = idEditando != null
}

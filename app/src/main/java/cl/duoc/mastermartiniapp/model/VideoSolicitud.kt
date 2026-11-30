package cl.duoc.mastermartiniapp.model

/**
 * Datos que la app envía al backend para crear o editar un video (POST y PUT).
 * No lleva id: al crear, el backend lo asigna; al editar, va en la URL.
 */
data class VideoSolicitud(
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val urlVideo: String,
    val urlRecetaPdf: String? = null
)

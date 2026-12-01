package cl.duoc.mastermartiniapp.network.dto

/** Cuerpo de POST /api/auth/login. */
data class LoginSolicitud(
    val correo: String,
    val clave: String
)

/** Cuerpo de POST /api/auth/registro. El rol solo lo puede fijar un administrador. */
data class RegistroSolicitud(
    val correo: String,
    val clave: String,
    val nombre: String? = null,
    val rol: String? = null
)

/** Respuesta de login y registro. */
data class TokenRespuesta(
    val token: String,
    val tipo: String,
    val expiraEn: Long,
    val correo: String,
    val rol: String
)

/** Respuesta de GET /api/auth/verificar. */
data class SesionRespuesta(
    val correo: String,
    val rol: String,
    val idCredencial: Long?,
    val idUsuario: Long?,
    val expiraEn: Long
)

/** Perfil devuelto por el servicio de usuarios. */
data class PerfilRespuesta(
    val id: Long,
    val idCredencial: Long?,
    val correo: String,
    val nombre: String,
    val telefono: String?,
    val creadoEn: String?,
    val actualizadoEn: String?
)

/** Cuerpo de PUT /api/usuarios/me. */
data class PerfilSolicitud(
    val nombre: String,
    val telefono: String?
)

/** Cuerpo de POST /api/formulario: los mismos campos que el formulario de la app. */
data class ConsultaSolicitud(
    val nombre: String,
    val correo: String,
    val mensaje: String
)

/** Consulta guardada en el servidor. */
data class ConsultaRespuesta(
    val id: Long,
    val idCredencial: Long?,
    val nombre: String,
    val correo: String,
    val mensaje: String,
    val estado: String,
    val creadoEn: String?
)

/** Error estándar de los servicios ({"mensaje":"...", "campos":{...}}). */
data class ErrorRespuesta(
    val mensaje: String?,
    val campos: Map<String, String>? = null
)

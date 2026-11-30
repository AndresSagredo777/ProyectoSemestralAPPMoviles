package cl.duoc.mastermartiniapp.viewmodel

/**
 * Reglas del formulario para agregar o editar un video.
 * Kotlin puro: se prueba con JUnit sin emulador.
 * Cada función devuelve el mensaje de error, o null si el dato es válido.
 */
object ValidadorVideo {

    const val LARGO_MIN_TITULO = 4
    const val LARGO_MAX_TITULO = 80
    const val LARGO_MIN_DESCRIPCION = 10
    const val LARGO_MAX_DESCRIPCION = 300

    // youtube.com/watch?v=ID, youtu.be/ID o youtube.com/shorts/ID (con o sin https y www)
    private val URL_YOUTUBE = Regex(
        "^(https?://)?(www\\.|m\\.)?(youtube\\.com/(watch\\?v=|shorts/)|youtu\\.be/)[A-Za-z0-9_-]{6,}.*$"
    )

    fun validarTitulo(titulo: String): String? {
        val limpio = titulo.trim()
        return when {
            limpio.isEmpty() -> "Escribe el título del video."
            limpio.length < LARGO_MIN_TITULO -> "Debe tener al menos $LARGO_MIN_TITULO caracteres."
            limpio.length > LARGO_MAX_TITULO -> "Máximo $LARGO_MAX_TITULO caracteres."
            else -> null
        }
    }

    fun validarDescripcion(descripcion: String): String? {
        val limpio = descripcion.trim()
        return when {
            limpio.isEmpty() -> "Escribe una descripción."
            limpio.length < LARGO_MIN_DESCRIPCION -> "Debe tener al menos $LARGO_MIN_DESCRIPCION caracteres."
            limpio.length > LARGO_MAX_DESCRIPCION -> "Máximo $LARGO_MAX_DESCRIPCION caracteres."
            else -> null
        }
    }

    fun validarUrlVideo(url: String): String? {
        val limpio = url.trim()
        return when {
            limpio.isEmpty() -> "Pega el enlace del video."
            !URL_YOUTUBE.matches(limpio) -> "Debe ser un enlace de YouTube. Ej: https://youtu.be/abc123"
            else -> null
        }
    }

    /** El PDF es opcional: vacío es válido; si se escribe, debe terminar en .pdf. */
    fun validarUrlPdf(url: String): String? {
        val limpio = url.trim()
        return when {
            limpio.isEmpty() -> null
            !limpio.lowercase().endsWith(".pdf") -> "Debe terminar en .pdf (o déjalo vacío)."
            !(limpio.startsWith("http://") || limpio.startsWith("https://") || limpio.startsWith("/")) ->
                "Usa un enlace completo (https://...) o una ruta del servidor (/recetas/...)."
            else -> null
        }
    }
}

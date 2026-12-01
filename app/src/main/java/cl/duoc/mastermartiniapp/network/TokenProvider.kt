package cl.duoc.mastermartiniapp.network

/**
 * Guarda el token en memoria para que el interceptor lo pueda leer en cada
 * petición sin tocar el disco. SesionRemota lo mantiene sincronizado con
 * DataStore cuando se inicia o cierra sesión.
 */
object TokenProvider {

    @Volatile
    private var tokenActual: String? = null

    fun actualizar(token: String?) {
        tokenActual = token
    }

    fun token(): String? = tokenActual?.takeIf { it.isNotBlank() }
}

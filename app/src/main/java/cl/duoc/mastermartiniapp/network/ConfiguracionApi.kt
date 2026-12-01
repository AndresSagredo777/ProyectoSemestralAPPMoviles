package cl.duoc.mastermartiniapp.network

/**
 * Direcciones de los cinco microservicios.
 *
 * 10.0.2.2 es la forma en que el emulador de Android ve al equipo anfitrión.
 * - En un teléfono real: usar la IP del equipo en la red local (por ejemplo 192.168.1.20).
 * - En AWS: el DNS del balanceador, con HTTPS (https://api.mastermartini.cl/).
 */
object ConfiguracionApi {

    private const val HOST = "10.0.2.2"

    val catalogo: String get() = "http://$HOST:8081/"
    val videos: String get() = "http://$HOST:8082/"
    val auth: String get() = "http://$HOST:8083/"
    val usuarios: String get() = "http://$HOST:8084/"
    val formulario: String get() = "http://$HOST:8085/"
}

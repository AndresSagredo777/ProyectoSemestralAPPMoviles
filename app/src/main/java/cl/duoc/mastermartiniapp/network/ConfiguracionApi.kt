package cl.duoc.mastermartiniapp.network

import cl.duoc.mastermartiniapp.BuildConfig

/**
 * Direcciones de los cinco microservicios.
 *
 * Modo LAN / USB (por defecto): http://<HOST>:<puerto>/
 *   - apiHost=192.168.x.x  -> red local
 *   - apiHost=127.0.0.1    -> túnel adb reverse por USB
 *   - apiHost=10.0.2.2     -> emulador
 *
 * Modo AWS (apiAlb=true): https://<HOST>/ con un solo balanceador que reparte
 * por ruta (/api/auth, /api/usuarios, /api/categorias, /api/videos, /api/formulario).
 * En local.properties: apiHost=api.tu-dominio.cl y apiAlb=true
 */
object ConfiguracionApi {

    private const val HOST = BuildConfig.API_HOST

    private fun base(puerto: Int): String =
        if (BuildConfig.API_ALB) "https://$HOST/" else "http://$HOST:$puerto/"

    val catalogo: String get() = base(8081)
    val videos: String get() = base(8082)
    val auth: String get() = base(8083)
    val usuarios: String get() = base(8084)
    val formulario: String get() = base(8085)
}
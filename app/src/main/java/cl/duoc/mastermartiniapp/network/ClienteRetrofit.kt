package cl.duoc.mastermartiniapp.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Clientes Retrofit de la app: uno por microservicio.
 *
 * Todos comparten el mismo OkHttpClient, que agrega el token de sesión
 * (InterceptorAutorizacion) y tiene tiempos de espera razonables para que la
 * app no se quede colgada si un servicio no responde.
 */
object ClienteRetrofit {

    private val clienteHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(InterceptorAutorizacion())
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private fun <T> crear(baseUrl: String, servicio: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(servicio)

    /** Videos y PDF de recetas (puerto 8082). */
    val api: ApiService by lazy { crear(ConfiguracionApi.videos, ApiService::class.java) }

    /** Categorías (puerto 8081). Usa el mismo contrato que videos. */
    val apiCatalogo: ApiService by lazy { crear(ConfiguracionApi.catalogo, ApiService::class.java) }

    /** Identidad: login y registro (puerto 8083). */
    val auth: ApiAuthService by lazy { crear(ConfiguracionApi.auth, ApiAuthService::class.java) }

    /** Perfiles de usuario (puerto 8084). */
    val usuarios: ApiUsuariosService by lazy { crear(ConfiguracionApi.usuarios, ApiUsuariosService::class.java) }

    /** Formulario de contacto (puerto 8085). */
    val formulario: ApiFormularioService by lazy { crear(ConfiguracionApi.formulario, ApiFormularioService::class.java) }

    /**
     * Convierte una ruta del backend en URL absoluta.
     * Los PDF de recetas vienen como "/recetas/archivo.pdf" y se sirven desde videos.
     */
    fun resolverUrl(ruta: String): String =
        if (ruta.startsWith("http://") || ruta.startsWith("https://")) ruta
        else ConfiguracionApi.videos + ruta.removePrefix("/")
}

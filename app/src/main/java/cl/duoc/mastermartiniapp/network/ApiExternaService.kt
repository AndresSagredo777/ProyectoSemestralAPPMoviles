package cl.duoc.mastermartiniapp.network

import cl.duoc.mastermartiniapp.model.RespuestaDetallePostre
import cl.duoc.mastermartiniapp.model.RespuestaPostres
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoints de la API pública TheMealDB (no requiere clave). */
interface ApiExternaService {

    /** Lista de recetas de una categoría. Usamos "Dessert" (postres). */
    @GET("filter.php")
    suspend fun obtenerPostres(@Query("c") categoria: String = "Dessert"): RespuestaPostres

    /** Detalle de una receta por su id: ingredientes, instrucciones y país. */
    @GET("lookup.php")
    suspend fun obtenerDetalle(@Query("i") id: String): RespuestaDetallePostre
}

/**
 * Segundo cliente Retrofit, separado del backend propio:
 * apunta a un servicio externo en internet.
 */
object ClienteApiExterna {

    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    val api: ApiExternaService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiExternaService::class.java)
    }
}

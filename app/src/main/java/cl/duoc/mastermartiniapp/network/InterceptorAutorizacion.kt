package cl.duoc.mastermartiniapp.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega `Authorization: Bearer <token>` cuando hay una sesión iniciada.
 * Los servicios públicos (categorías, videos, formulario) ignoran el header,
 * así que se puede mandar siempre sin romper nada.
 */
class InterceptorAutorizacion : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = TokenProvider.token() ?: return chain.proceed(chain.request())

        val peticion = chain.request()
            .newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(peticion)
    }
}

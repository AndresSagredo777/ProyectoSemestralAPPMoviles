package cl.duoc.mastermartiniapp.repository

import cl.duoc.mastermartiniapp.model.PostreDetalle
import cl.duoc.mastermartiniapp.model.PostreResumen
import cl.duoc.mastermartiniapp.network.ApiExternaService
import cl.duoc.mastermartiniapp.network.ClienteApiExterna

/** Obtiene postres de la API externa TheMealDB. */
class PostresExternosRepository(
    private val api: ApiExternaService = ClienteApiExterna.api
) {

    suspend fun obtenerPostres(): List<PostreResumen> =
        api.obtenerPostres().postres.orEmpty().sortedBy { it.nombre }

    /** Devuelve null si la API no encuentra el postre. */
    suspend fun obtenerDetalle(id: String): PostreDetalle? =
        api.obtenerDetalle(id).postres?.firstOrNull()?.let { PostreDetalle.desdeMapa(it) }
}

package cl.duoc.mastermartiniapp

import cl.duoc.mastermartiniapp.model.PostreDetalle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Conversión de la respuesta cruda de la API externa (TheMealDB). */
class PostreDetalleTest {

    @Test
    fun desdeMapa_juntaMedidaEIngrediente_eIgnoraLosVacios() {
        val datos = mapOf(
            "idMeal" to "52768",
            "strMeal" to "Apple Frangipan Tart",
            "strArea" to "British",
            "strIngredient1" to "digestive biscuits",
            "strMeasure1" to "175g",
            "strIngredient2" to "butter",
            "strMeasure2" to " ",
            "strIngredient3" to "",
            "strMeasure3" to "",
            "strIngredient4" to null,
            "strYoutube" to ""
        )

        val postre = PostreDetalle.desdeMapa(datos)

        assertEquals("Apple Frangipan Tart", postre.nombre)
        assertEquals("British", postre.origen)
        assertEquals(listOf("175g digestive biscuits", "butter"), postre.ingredientes)
        assertNull(postre.urlYoutube)
    }

    @Test
    fun desdeMapa_sinPais_usaDesconocido() {
        val postre = PostreDetalle.desdeMapa(mapOf("strMeal" to "Flan"))
        assertEquals("Desconocido", postre.origen)
    }
}

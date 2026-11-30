package cl.duoc.mastermartiniapp

import cl.duoc.mastermartiniapp.viewmodel.ValidadorVideo
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Reglas del formulario de agregar/editar video. */
class ValidadorVideoTest {

    @Test
    fun tituloVacioOCorto_daError() {
        assertNotNull(ValidadorVideo.validarTitulo("   "))
        assertNotNull(ValidadorVideo.validarTitulo("Pan"))
    }

    @Test
    fun tituloCorrecto_esValido() {
        assertNull(ValidadorVideo.validarTitulo("Tarta de coco"))
    }

    @Test
    fun descripcionCorta_daError() {
        assertNotNull(ValidadorVideo.validarDescripcion("Rica"))
    }

    @Test
    fun urlQueNoEsDeYoutube_daError() {
        assertNotNull(ValidadorVideo.validarUrlVideo("https://vimeo.com/12345678"))
        assertNotNull(ValidadorVideo.validarUrlVideo(""))
    }

    @Test
    fun urlsDeYoutube_sonValidas() {
        assertNull(ValidadorVideo.validarUrlVideo("https://www.youtube.com/watch?v=v_WinlHRQt0"))
        assertNull(ValidadorVideo.validarUrlVideo("https://youtu.be/v_WinlHRQt0"))
        assertNull(ValidadorVideo.validarUrlVideo("youtube.com/shorts/abc123XYZ"))
    }

    @Test
    fun pdfVacio_esValidoPorqueEsOpcional() {
        assertNull(ValidadorVideo.validarUrlPdf(""))
    }

    @Test
    fun pdfSinExtensionPdf_daError() {
        assertNotNull(ValidadorVideo.validarUrlPdf("/recetas/receta.docx"))
    }

    @Test
    fun pdfConRutaDelServidorOEnlace_esValido() {
        assertNull(ValidadorVideo.validarUrlPdf("/recetas/receta-chocolate.pdf"))
        assertNull(ValidadorVideo.validarUrlPdf("https://ejemplo.cl/receta.pdf"))
    }
}

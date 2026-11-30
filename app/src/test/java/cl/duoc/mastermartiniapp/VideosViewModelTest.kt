package cl.duoc.mastermartiniapp

import cl.duoc.mastermartiniapp.model.Categoria
import cl.duoc.mastermartiniapp.model.Video
import cl.duoc.mastermartiniapp.model.VideoSolicitud
import cl.duoc.mastermartiniapp.network.ApiService
import cl.duoc.mastermartiniapp.repository.VideosRepository
import cl.duoc.mastermartiniapp.viewmodel.VideosViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/**
 * Pruebas del ViewModel de videos con un backend falso (sin red ni emulador).
 * El ApiService falso guarda los videos en una lista en memoria.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class VideosViewModelTest {

    private class ApiFalsa(var servidorApagado: Boolean = false) : ApiService {
        val videos = mutableListOf(
            Video(1, "Técnica con chocolate", "Trabajo con chocolate", "Chocolatería", "https://youtu.be/abc123")
        )

        private fun revisarServidor() {
            if (servidorApagado) throw IOException("Sin conexión")
        }

        override suspend fun obtenerCategorias(): List<Categoria> = emptyList()

        override suspend fun obtenerVideos(): List<Video> {
            revisarServidor()
            return videos.toList()
        }

        override suspend fun crearVideo(video: VideoSolicitud): Response<Video> {
            revisarServidor()
            val nuevo = Video(
                id = (videos.maxOfOrNull { it.id } ?: 0) + 1,
                titulo = video.titulo,
                descripcion = video.descripcion,
                categoria = video.categoria,
                urlVideo = video.urlVideo,
                urlRecetaPdf = video.urlRecetaPdf
            )
            videos += nuevo
            return Response.success(201, nuevo)
        }

        override suspend fun actualizarVideo(id: Long, video: VideoSolicitud): Response<Video> {
            revisarServidor()
            val indice = videos.indexOfFirst { it.id == id }
            if (indice == -1) return Response.error(404, "".toResponseBody())
            val actualizado = videos[indice].copy(titulo = video.titulo, descripcion = video.descripcion)
            videos[indice] = actualizado
            return Response.success(actualizado)
        }

        override suspend fun eliminarVideo(id: Long): Response<Unit> {
            revisarServidor()
            return if (videos.removeIf { it.id == id }) Response.success(204, Unit)
            else Response.error(404, "".toResponseBody())
        }
    }

    private lateinit var api: ApiFalsa
    private lateinit var viewModel: VideosViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        api = ApiFalsa()
        viewModel = VideosViewModel(VideosRepository(api))
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun llenarFormularioValido() {
        viewModel.abrirNuevo()
        viewModel.onTituloChange("Pan amasado")
        viewModel.onDescripcionChange("Receta de pan amasado chileno")
        viewModel.onUrlVideoChange("https://www.youtube.com/watch?v=xyz98765")
    }

    @Test
    fun alIniciar_cargaLosVideosDelServidor() = runTest {
        assertEquals(1, viewModel.uiState.value.videos.size)
        assertNull(viewModel.uiState.value.mensajeError)
    }

    @Test
    fun formularioVacio_muestraErroresYNoLlamaAlServidor() = runTest {
        viewModel.abrirNuevo()
        viewModel.guardar("Panadería")

        val formulario = viewModel.uiState.value.formulario
        assertNotNull(formulario?.tituloError)
        assertNotNull(formulario?.urlVideoError)
        assertEquals(1, api.videos.size)
    }

    @Test
    fun guardarVideoValido_loAgregaYCierraElFormulario() = runTest {
        llenarFormularioValido()
        viewModel.guardar("Panadería")

        val estado = viewModel.uiState.value
        assertNull(estado.formulario)
        assertEquals(2, estado.videos.size)
        assertEquals("Panadería", estado.videos.last().categoria)
        assertTrue(estado.mensaje!!.contains("agregado"))
    }

    @Test
    fun editarVideo_actualizaElTitulo() = runTest {
        viewModel.abrirEdicion(api.videos.first())
        viewModel.onTituloChange("Chocolate templado")
        viewModel.guardar("Chocolatería")

        assertEquals("Chocolate templado", viewModel.uiState.value.videos.first().titulo)
    }

    @Test
    fun eliminarVideo_loQuitaDeLaLista() = runTest {
        viewModel.pedirEliminar(api.videos.first())
        viewModel.confirmarEliminar()

        assertTrue(viewModel.uiState.value.videos.isEmpty())
        assertTrue(api.videos.isEmpty())
    }

    @Test
    fun servidorApagado_muestraMensajeYMantieneElFormulario() = runTest {
        llenarFormularioValido()
        api.servidorApagado = true
        viewModel.guardar("Panadería")

        val estado = viewModel.uiState.value
        assertNotNull(estado.formulario)
        assertTrue(estado.mensaje!!.contains("backend"))
    }
}

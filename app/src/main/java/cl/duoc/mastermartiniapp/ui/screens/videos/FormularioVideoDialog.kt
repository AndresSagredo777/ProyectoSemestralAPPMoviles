package cl.duoc.mastermartiniapp.ui.screens.videos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartiniapp.R
import cl.duoc.mastermartiniapp.ui.components.CampoValidado
import cl.duoc.mastermartiniapp.viewmodel.FormularioVideoState

/**
 * Formulario para agregar o editar un video (Chef y Administrador).
 * Solo muestra los datos y errores que le entrega VideosViewModel:
 * la validación vive en ValidadorVideo.
 */
@Composable
fun FormularioVideoDialog(
    formulario: FormularioVideoState,
    categoria: String,
    onTituloChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onUrlVideoChange: (String) -> Unit,
    onUrlPdfChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!formulario.guardando) onCancelar() },
        title = {
            Text(if (formulario.esEdicion) "Editar video" else "Agregar video")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Categoría: $categoria",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                CampoValidado(
                    valor = formulario.titulo,
                    onValorChange = onTituloChange,
                    etiqueta = "Título",
                    icono = R.drawable.ic_reproducir,
                    error = formulario.tituloError
                )

                CampoValidado(
                    valor = formulario.descripcion,
                    onValorChange = onDescripcionChange,
                    etiqueta = "Descripción",
                    icono = R.drawable.ic_texto,
                    error = formulario.descripcionError,
                    lineas = 3
                )

                CampoValidado(
                    valor = formulario.urlVideo,
                    onValorChange = onUrlVideoChange,
                    etiqueta = "Enlace de YouTube",
                    icono = R.drawable.ic_enlace,
                    error = formulario.urlVideoError,
                    ayuda = "Ej: https://www.youtube.com/watch?v=...",
                    tipoTeclado = KeyboardType.Uri
                )

                CampoValidado(
                    valor = formulario.urlRecetaPdf,
                    onValorChange = onUrlPdfChange,
                    etiqueta = "PDF de la receta (opcional)",
                    icono = R.drawable.ic_documento,
                    error = formulario.urlRecetaPdfError,
                    ayuda = "Ej: /recetas/receta-chocolate.pdf",
                    tipoTeclado = KeyboardType.Uri,
                    accionTeclado = ImeAction.Done
                )
            }
        },
        confirmButton = {
            Button(onClick = onGuardar, enabled = !formulario.guardando) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (formulario.guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(if (formulario.esEdicion) "Guardar cambios" else "Agregar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !formulario.guardando) {
                Text("Cancelar")
            }
        }
    )
}

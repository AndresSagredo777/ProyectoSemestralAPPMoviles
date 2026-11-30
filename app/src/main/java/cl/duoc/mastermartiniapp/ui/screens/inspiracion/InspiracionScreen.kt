package cl.duoc.mastermartiniapp.ui.screens.inspiracion

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import cl.duoc.mastermartiniapp.R
import cl.duoc.mastermartiniapp.model.PostreDetalle
import cl.duoc.mastermartiniapp.model.PostreResumen
import cl.duoc.mastermartiniapp.viewmodel.EstadoDetalle
import cl.duoc.mastermartiniapp.viewmodel.EstadoPostres
import cl.duoc.mastermartiniapp.viewmodel.InspiracionUiState
import cl.duoc.mastermartiniapp.viewmodel.InspiracionViewModel

/**
 * "Postres del mundo": recetas obtenidas de la API externa TheMealDB.
 * Muestra una grilla con buscador y, al tocar un postre, su receta completa.
 */
@Composable
fun InspiracionScreen(
    onVolver: () -> Unit,
    viewModel: InspiracionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    InspiracionContenido(
        uiState = uiState,
        onVolver = onVolver,
        onBusquedaChange = viewModel::onBusquedaChange,
        onReintentar = viewModel::cargarPostres,
        onAbrirPostre = { viewModel.abrirDetalle(it.id) }
    )

    when (val detalle = uiState.detalle) {
        EstadoDetalle.Cerrado -> Unit
        EstadoDetalle.Cargando -> DialogoCargando(onCerrar = viewModel::cerrarDetalle)
        is EstadoDetalle.Error -> AlertDialog(
            onDismissRequest = viewModel::cerrarDetalle,
            title = { Text("Ups") },
            text = { Text(detalle.mensaje) },
            confirmButton = { TextButton(onClick = viewModel::cerrarDetalle) { Text("Cerrar") } }
        )
        is EstadoDetalle.Listo -> DetallePostreDialog(
            postre = detalle.postre,
            onCerrar = viewModel::cerrarDetalle,
            onVerVideo = { url ->
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (e: ActivityNotFoundException) {
                    // No hay app para abrir el enlace.
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspiracionContenido(
    uiState: InspiracionUiState,
    onVolver: () -> Unit,
    onBusquedaChange: (String) -> Unit,
    onReintentar: () -> Unit,
    onAbrirPostre: (PostreResumen) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Postres del mundo", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            painter = painterResource(R.drawable.ic_volver),
                            contentDescription = "Volver a categorías"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Ideas de postres de otros países, desde la API pública TheMealDB (recetas en inglés).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = onBusquedaChange,
                label = { Text("Buscar postre") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )

            when (val lista = uiState.lista) {
                EstadoPostres.Cargando -> Centro {
                    CircularProgressIndicator()
                    Text("Cargando postres...", modifier = Modifier.padding(top = 12.dp))
                }

                is EstadoPostres.Error -> Centro {
                    Text(
                        text = lista.mensaje,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = onReintentar, modifier = Modifier.padding(top = 12.dp)) {
                        Text("Reintentar")
                    }
                }

                is EstadoPostres.Exito -> {
                    val postres = uiState.postresFiltrados
                    if (postres.isEmpty()) {
                        Centro { Text("No hay postres que coincidan con \"${uiState.busqueda}\".") }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 160.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(postres, key = { it.id }) { postre ->
                                TarjetaPostre(postre = postre, onClick = { onAbrirPostre(postre) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaPostre(postre: PostreResumen, onClick: () -> Unit) {
    // Cada tarjeta aparece con un pequeño zoom la primera vez que se dibuja.
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible.value = true }

    AnimatedVisibility(visible = visible.value, enter = fadeIn() + scaleIn(initialScale = 0.9f)) {
        Card(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                AsyncImage(
                    model = "${postre.imagen}/preview",
                    contentDescription = postre.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
                Text(
                    text = postre.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun DetallePostreDialog(
    postre: PostreDetalle,
    onCerrar: () -> Unit,
    onVerVideo: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(postre.nombre) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = postre.imagen,
                    contentDescription = postre.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Text(
                    text = "Origen: ${postre.origen}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Ingredientes", style = MaterialTheme.typography.titleMedium)
                postre.ingredientes.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                Text("Preparación", style = MaterialTheme.typography.titleMedium)
                Text(postre.instrucciones, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            postre.urlYoutube?.let { url ->
                Button(onClick = { onVerVideo(url) }) { Text("Ver video") }
            }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}

@Composable
private fun DialogoCargando(onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        confirmButton = {},
        text = {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    )
}

@Composable
private fun Centro(contenido: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        contenido()
    }
}

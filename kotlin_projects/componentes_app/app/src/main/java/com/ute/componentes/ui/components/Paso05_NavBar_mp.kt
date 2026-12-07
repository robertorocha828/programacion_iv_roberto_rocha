package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.componentes.model.Aspirante
import com.ute.componentes.model.aspirantesDeMuestra


data class DestinoNavMp(
    val ruta:          String,
    val etiqueta:      String,
    val iconoActivo:   ImageVector,
    val iconoInactivo: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso05_NavBarMpScreen() {
    var destinoActual by remember { mutableStateOf("aspirantes") }
    var aspirantes    by remember { mutableStateOf(aspirantesDeMuestra) }

    val destinos = listOf(
        DestinoNavMp("aspirantes",       "Aspirantes",       Icons.Filled.People,        Icons.Outlined.People),
        DestinoNavMp("preseleccionados", "Preseleccionados", Icons.Filled.Star,          Icons.Outlined.StarBorder),
        DestinoNavMp("perfil",           "Perfil",           Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admisión", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },

        bottomBar = {
            NavigationBar {
                destinos.forEach { destino ->
                    val seleccionado = destinoActual == destino.ruta
                    NavigationBarItem(
                        selected = seleccionado,
                        onClick  = { destinoActual = destino.ruta },
                        icon     = {
                            Icon(
                                imageVector        = if (seleccionado) destino.iconoActivo
                                else destino.iconoInactivo,
                                contentDescription = destino.etiqueta
                            )
                        },
                        label = { Text(destino.etiqueta) }
                    )
                }
            }
        },

        floatingActionButton = {
            if (destinoActual == "aspirantes") {
                FloatingActionButton(onClick = { /* Paso 6 */ }) {
                    Icon(Icons.Default.PersonAdd, "Nuevo aspirante")
                }
            }
        }

    ) { paddingValues ->
        when (destinoActual) {
            "aspirantes" -> PantallaAspirantesContent(
                aspirantes       = aspirantes,
                onPreseleccionar = { id ->
                    aspirantes = aspirantes.map { a ->
                        if (a.id == id) a.copy(preseleccionado = !a.preseleccionado) else a
                    }
                },
                modifier         = Modifier.padding(paddingValues)
            )
            "preseleccionados" -> PantallaPreseleccionadosContent(
                preseleccionados = aspirantes.filter { it.preseleccionado },
                modifier         = Modifier.padding(paddingValues)
            )
            "perfil"    -> PantallaPerfilAspiranteContent(
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}


@Composable
private fun PantallaAspirantesContent(
    aspirantes:       List<Aspirante>,
    onPreseleccionar: (Int) -> Unit,
    modifier:         Modifier = Modifier
) {
    LazyColumn(
        modifier            = modifier,
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(aspirantes, key = { it.id }) { aspirante ->
            TarjetaAspirante(
                aspirante        = aspirante,
                onPreseleccionar = { onPreseleccionar(aspirante.id) }
            )
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun PantallaPreseleccionadosContent(
    preseleccionados: List<Aspirante>,
    modifier:         Modifier = Modifier
) {
    if (preseleccionados.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.StarBorder, null,
                    Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text("Sin preseleccionados aún",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Toca la estrella en un aspirante",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier            = modifier,
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(preseleccionados, key = { it.id }) { aspirante ->
                TarjetaAspirante(aspirante = aspirante)
            }
        }
    }
}

@Composable
fun PantallaPerfilAspiranteContent(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.AccountCircle, null, Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Text("Mi Perfil", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            Text("Roberto Rocha",
                style = MaterialTheme.typography.titleMedium)
            Text("Aspirante a Desarrollo de Software · 9.5 / 10",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso05Mp_Preview() {
    MaterialTheme { Paso05_NavBarMpScreen() }
}
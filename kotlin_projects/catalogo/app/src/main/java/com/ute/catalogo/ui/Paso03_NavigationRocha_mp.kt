package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.ute.catalogo.viewmodel.CarrerasViewModelRochaPaso2

sealed class RutaAdmision(val path: String) {
    object Lista   : RutaAdmision("carreras")
    object Detalle : RutaAdmision("carreras/{id}") {
        // Función helper que genera la ruta con el id real
        fun conId(id: Int) = "carreras/$id"
    }
    object Perfil  : RutaAdmision("perfil")
    object Areas   : RutaAdmision("areas")
}

data class ItemNavAdmision(
    val ruta:          RutaAdmision,
    val etiqueta:      String,
    val iconoActivo:   ImageVector,
    val iconoInactivo: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso03_NavigationRochaMpScreen() {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual     = backStackEntry?.destination?.route

    val itemsNav = listOf(
        ItemNavAdmision(RutaAdmision.Lista,  "Carreras", Icons.Filled.School,        Icons.Outlined.School),
        ItemNavAdmision(RutaAdmision.Perfil, "Perfil",   Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
        ItemNavAdmision(RutaAdmision.Areas,  "Áreas",    Icons.Filled.Category,      Icons.Outlined.Category),
    )

    val rutasConBar = listOf(RutaAdmision.Lista.path, RutaAdmision.Perfil.path, RutaAdmision.Areas.path)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (rutaActual) {
                            RutaAdmision.Lista.path  -> "Catálogo de carreras"
                            RutaAdmision.Perfil.path -> "Perfil"
                            RutaAdmision.Areas.path  -> "Áreas académicas"
                            else                     -> "Detalle"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (rutaActual !in rutasConBar) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, "Volver")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            if (rutaActual in rutasConBar) {
                NavigationBar {
                    itemsNav.forEach { item ->
                        val sel = rutaActual == item.ruta.path
                        NavigationBarItem(
                            selected = sel,
                            onClick  = {
                                navController.navigate(item.ruta.path) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon  = {
                                Icon(if (sel) item.iconoActivo else item.iconoInactivo,
                                    item.etiqueta)
                            },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController    = navController,
            startDestination = RutaAdmision.Lista.path,
            modifier         = Modifier.padding(paddingValues)
        ) {
            composable(RutaAdmision.Lista.path) {

                val vm: CarrerasViewModelRochaPaso2 = viewModel()
                val uiState  by vm.uiState.collectAsStateWithLifecycle()
                val busqueda by vm.busqueda.collectAsStateWithLifecycle()

                ListaCarrerasContent(
                    uiState      = uiState,
                    busqueda     = busqueda,
                    onBusqueda   = { vm.actualizarBusqueda(it) },
                    onRecargar   = { vm.recargar() },
                    onVerDetalle = { id ->
                        // Navegamos pasando el id en la ruta
                        navController.navigate(RutaAdmision.Detalle.conId(id))
                    }
                )
            }

            // ── Ruta: detalle — recibe 'id' como argumento ─────────────────
            composable(
                route     = RutaAdmision.Detalle.path,
                arguments = listOf(
                    navArgument("id") { type = NavType.IntType }
                )
            ) { entrada ->
                // Extraemos el argumento del back stack
                val id = entrada.arguments?.getInt("id") ?: return@composable
                DetalleCarreraSimple(
                    carreraId = id,
                    onVolver  = { navController.popBackStack() }
                )
            }
            // ── Ruta: perfil ───────────────────────────────────────────────
            composable(RutaAdmision.Perfil.path) {
                PantallaPerfilAspirante()
            }
            // ── Ruta: áreas académicas ─────────────────────────────────────
            composable(RutaAdmision.Areas.path) {
                PantallaAreas()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso03Mp_Preview() {
    MaterialTheme { Paso03_NavigationRochaMpScreen() }
}
package com.ute.componentes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ute.componentes.model.Aspirante
import com.ute.componentes.model.aspirantesDeMuestra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso06_DialogosMpScreen() {
    var aspirantes         by remember { mutableStateOf(aspirantesDeMuestra) }
    var busqueda           by remember { mutableStateOf("") }
    var filtro             by remember { mutableStateOf("Todos") }
    var destinoActual      by remember { mutableStateOf("aspirantes") }

    var mostrarNuevo       by remember { mutableStateOf(false) }
    var aspiranteAEliminar by remember { mutableStateOf<Aspirante?>(null) }

    var mensajeSnack       by remember { mutableStateOf<String?>(null) }
    val snackbarHostState  = remember { SnackbarHostState() }

    LaunchedEffect(mensajeSnack) {
        mensajeSnack?.let {
            snackbarHostState.showSnackbar(it)
            mensajeSnack = null
        }
    }

    val aspirantesFiltrados = aspirantes
        .filter { a -> if (filtro == "Preseleccionados") a.preseleccionado else true }
        .filter { a ->
            busqueda.isBlank() ||
                    a.nombre.contains(busqueda, ignoreCase = true) ||
                    a.email.contains(busqueda, ignoreCase = true)
        }

    val destinos = listOf(
        DestinoNavMp("aspirantes",       "Aspirantes",       Icons.Filled.People,        Icons.Outlined.People),
        DestinoNavMp("preseleccionados", "Preseleccionados", Icons.Filled.Star,          Icons.Outlined.StarBorder),
        DestinoNavMp("perfil",           "Perfil",           Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Admisión (${aspirantes.size})", fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = {
                        filtro = if (filtro == "Preseleccionados") "Todos" else "Preseleccionados"
                    }) {
                        Icon(
                            imageVector        = if (filtro == "Preseleccionados")
                                Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Filtrar preseleccionados",
                            tint               = if (filtro == "Preseleccionados")
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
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
                FloatingActionButton(onClick = { mostrarNuevo = true }) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Nuevo aspirante")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        when (destinoActual) {
            "aspirantes" -> ContenidoAspirantes(
                aspirantes       = aspirantesFiltrados,
                busqueda         = busqueda,
                filtro           = filtro,
                onBusqueda       = { busqueda = it },
                onFiltro         = { filtro = it },
                onPreseleccionar = { id ->
                    aspirantes = aspirantes.map { a ->
                        if (a.id == id) a.copy(preseleccionado = !a.preseleccionado) else a
                    }
                },
                onLlamar         = { nombre -> mensajeSnack = "Llamando a $nombre..." },
                onEliminar       = { aspirante -> aspiranteAEliminar = aspirante },
                modifier         = Modifier.padding(paddingValues)
            )
            "preseleccionados" -> PantallaPreseleccionadosContent(
                preseleccionados = aspirantes.filter { it.preseleccionado },
                modifier         = Modifier.padding(paddingValues)
            )
            "perfil" -> PantallaPerfilAspiranteContent(
                modifier = Modifier.padding(paddingValues)
            )
        }
    }

    if (mostrarNuevo) {
        DialogNuevoAspirante(
            onDismiss = { mostrarNuevo = false },
            onGuardar = { nuevo ->
                aspirantes   = aspirantes + nuevo
                mostrarNuevo = false
                mensajeSnack = "${nuevo.nombre} agregado"
            }
        )
    }

    aspiranteAEliminar?.let { aspirante ->
        AlertDialog(
            onDismissRequest = { aspiranteAEliminar = null },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Eliminar aspirante") },
            text  = {
                Text(
                    "¿Seguro que quieres eliminar a ${aspirante.nombre}? " +
                            "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        aspirantes         = aspirantes.filter { it.id != aspirante.id }
                        mensajeSnack       = "${aspirante.nombre} eliminado"
                        aspiranteAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { aspiranteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ContenidoAspirantes(
    aspirantes:       List<Aspirante>,
    busqueda:         String,
    filtro:           String,
    onBusqueda:       (String) -> Unit,
    onFiltro:         (String) -> Unit,
    onPreseleccionar: (Int) -> Unit,
    onLlamar:         (String) -> Unit,
    onEliminar:       (Aspirante) -> Unit,
    modifier:         Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value         = busqueda,
            onValueChange = onBusqueda,
            placeholder   = { Text("Buscar aspirante...") },
            leadingIcon   = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon  = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                    }
                }
            },
            singleLine = true,
            modifier   = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding        = PaddingValues(horizontal = 16.dp)
        ) {
            items(listOf("Todos", "Preseleccionados")) { opcion ->
                FilterChip(
                    selected = filtro == opcion,
                    onClick  = { onFiltro(opcion) },
                    label    = { Text(opcion) },
                    leadingIcon = if (filtro == opcion) {{
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier           = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }} else null
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        if (aspirantes.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier           = Modifier.size(56.dp),
                        tint               = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Sin resultados",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "${aspirantes.size} aspirante(s)",
                        style    = MaterialTheme.typography.labelSmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(aspirantes, key = { it.id }) { aspirante ->
                    TarjetaAspiranteCompleta(
                        aspirante        = aspirante,
                        onPreseleccionar = { onPreseleccionar(aspirante.id) },
                        onLlamar         = { onLlamar(aspirante.nombre) },
                        onEliminar       = { onEliminar(aspirante) }
                    )
                }
                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
private fun TarjetaAspiranteCompleta(
    aspirante:        Aspirante,
    onPreseleccionar: () -> Unit,
    onLlamar:         () -> Unit,
    onEliminar:       () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = aspirante.nombre.first().uppercase(),
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    aspirante.nombre,
                    fontWeight = FontWeight.SemiBold,
                    style      = MaterialTheme.typography.titleSmall
                )
                Text(
                    aspirante.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    detalleCarrera(aspirante),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    aspirante.celular,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onPreseleccionar) {
                Icon(
                    imageVector = if (aspirante.preseleccionado) Icons.Default.Star
                    else Icons.Default.StarBorder,
                    contentDescription = if (aspirante.preseleccionado) "Quitar de preseleccionados"
                    else "Preseleccionar",
                    tint = if (aspirante.preseleccionado) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onLlamar) {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = "Llamar",
                    tint               = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint               = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun DialogNuevoAspirante(
    onDismiss: () -> Unit,
    onGuardar: (Aspirante) -> Unit
) {
    var nombre  by remember { mutableStateOf("") }
    var email   by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var carrera by remember { mutableStateOf("Desarrollo de Software") }

    val nombreValido  = nombre.trim().length >= 2
    val emailValido   = email.contains("@") && email.contains(".")
    val celularValido = celular.trim().length >= 7
    val carreraValida = carrera.trim().length >= 2
    val valido        = nombreValido && emailValido && celularValido && carreraValida

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier            = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Nuevo aspirante",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value           = nombre,
                    onValueChange   = { nombre = it },
                    label           = { Text("Nombre") },
                    leadingIcon     = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError         = nombre.isNotEmpty() && !nombreValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value           = email,
                    onValueChange   = { email = it },
                    label           = { Text("Email") },
                    leadingIcon     = { Icon(Icons.Default.Email, contentDescription = null) },
                    isError         = email.isNotEmpty() && !emailValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction    = ImeAction.Next
                    )
                )

                OutlinedTextField(
                    value           = celular,
                    onValueChange   = { celular = it },
                    label           = { Text("Celular") },
                    leadingIcon     = { Icon(Icons.Default.Phone, contentDescription = null) },
                    isError         = celular.isNotEmpty() && !celularValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction    = ImeAction.Next
                    )
                )

                OutlinedTextField(
                    value           = carrera,
                    onValueChange   = { carrera = it },
                    label           = { Text("Carrera") },
                    leadingIcon     = { Icon(Icons.Default.School, contentDescription = null) },
                    isError         = carrera.isNotEmpty() && !carreraValida,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onGuardar(
                                Aspirante(
                                    id              = System.currentTimeMillis().toInt(),
                                    nombre          = nombre.trim(),
                                    email           = email.trim(),
                                    celular         = celular.trim(),
                                    carrera         = carrera.trim(),
                                    nota            = null,
                                    preseleccionado = false
                                )
                            )
                        },
                        enabled = valido
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso06Mp_Preview() {
    MaterialTheme { Paso06_DialogosMpScreen() }
}
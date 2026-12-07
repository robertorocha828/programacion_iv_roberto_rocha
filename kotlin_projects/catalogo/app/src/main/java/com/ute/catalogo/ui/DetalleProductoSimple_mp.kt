package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.catalogo.model.carrerasDeMuestra

@Composable
fun DetalleCarreraSimple(carreraId: Int, onVolver: () -> Unit) {
    val carrera = carrerasDeMuestra.find { it.id == carreraId }

    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        if (carrera == null) {
            Text("Carrera #$carreraId no encontrada")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(carrera.nombre, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Área: ${carrera.area}")
                Text("Arancel por semestre: $${"%.2f".format(carrera.arancel)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text("Cupos: ${carrera.cupos}")
                Text(if (carrera.abierta) "Inscripciones abiertas" else "Inscripciones cerradas")
                OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ArrowBack, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Volver a la lista")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleCarreraSimple_Preview() {
    MaterialTheme { DetalleCarreraSimple(carreraId = 1, onVolver = {}) }
}
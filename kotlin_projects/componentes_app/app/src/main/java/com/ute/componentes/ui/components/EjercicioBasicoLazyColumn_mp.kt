package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.ute.componentes.model.aspirantesDeMuestra

@Composable
fun EjercicioBasicoLazyColumnMp() {
    val aspirantes = aspirantesDeMuestra

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(aspirantes, key = { it.id }) { aspirante ->
            val esPar = aspirante.id % 2 == 0
            Text(
                text  = "#${aspirante.id} ${aspirante.nombre} → ${if (esPar) "Grupo Par" else "Grupo Impar"}",
                color = if (esPar) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}
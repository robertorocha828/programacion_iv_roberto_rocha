package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

fun calcularCompra(precioProducto: String, cantidad: String, tipoCliente: String): String {

    val precio = precioProducto.toDoubleOrNull()
    val unidades = cantidad.toIntOrNull()
    val tipo = tipoCliente.toIntOrNull()

    return if (precio != null && unidades != null && tipo != null &&
        precio > 0 && unidades > 0
    ) {

        if (tipo !in 1..3) {
            return "Tipo de cliente no válido"
        }

        val subtotal = precio * unidades

        val descuentoCliente = when (tipo) {
            1 -> 0.0
            2 -> 0.05
            3 -> 0.15
            else -> 0.0
        }

        // Descuento adicional si supera $200
        val descuentoAdicional = if (subtotal > 200) 0.05 else 0.0

        // Calcular descuentos
        val descuentoTotal = descuentoCliente + descuentoAdicional

        val valorDescuento = subtotal * descuentoTotal

        // Calcular total final
        val totalFinal = subtotal - valorDescuento

        "Subtotal: $%.2f\nDescuento aplicado: %.0f%%\nTotal a pagar: $%.2f".format(
            subtotal,
            descuentoTotal * 100,
            totalFinal
        )

    } else {
        "Ingrese valores numéricos positivos"
    }
}


@Composable
fun EjercicioDescuento() {

    var precioProducto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var tipoCliente by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Calculadora de descuentos",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = precioProducto,
            onValueChange = { precioProducto = it },
            label = { Text("Precio del producto") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tipoCliente,
            onValueChange = { tipoCliente = it },
            label = { Text("Tipo de cliente (1 = Normal, 2 = Frecuente, 3 = VIP)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                resultado = calcularCompra(
                    precioProducto,
                    cantidad,
                    tipoCliente
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular compra")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
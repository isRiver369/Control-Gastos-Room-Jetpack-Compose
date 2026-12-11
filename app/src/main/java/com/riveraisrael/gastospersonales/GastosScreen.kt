package com.riveraisrael.gastospersonales

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

private val CATEGORIAS = listOf("Comida", "Transporte", "Estudios", "Otros")

private fun formatearMonto(valor: Double): String =
    "$" + "%.2f".format(Locale.US, valor)

// ==================== PANTALLA PRINCIPAL ====================
@Composable
fun GastosScreen(viewModel: GastoViewmodel = viewModel()) {
    val gastos by viewModel.gastos.collectAsStateWithLifecycle()
    val totalPendiente by viewModel.totalPendiete.collectAsStateWithLifecycle()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Control de Gastos", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Pendiente por pagar: ${formatearMonto(totalPendiente)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            FormularioGasto(onAgregar = viewModel::agregar)

            LazyColumn(
                modifier = Modifier.padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(gastos, key = { it.id }) { gasto ->
                    GastoItem(
                        gasto = gasto,
                        onPagadoChange = { viewModel.cambiarPagado(gasto, it) },
                        onEliminar = { viewModel.eliminar(gasto) }
                    )
                }
            }
        }
    }
}

// ==================== FORMULARIO ====================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormularioGasto(onAgregar: (String, Double, String) -> Unit) {
    var descripcion by rememberSaveable { mutableStateOf("") }
    var montoTexto by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf(CATEGORIAS.first()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it; error = null },
            label = { Text("Descripción") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = montoTexto,
            onValueChange = { montoTexto = it; error = null },
            label = { Text("Monto") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CATEGORIAS.forEach { opcion ->
                FilterChip(
                    selected = categoria == opcion,
                    onClick = { categoria = opcion },
                    label = { Text(opcion) }
                )
            }
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                val monto = montoTexto.replace(',', '.').toDoubleOrNull()
                if (descripcion.isBlank()) {
                    error = "La descripción no puede estar vacía"
                } else if (monto == null || monto <= 0.0) {
                    error = "El monto debe ser un número mayor que 0"
                } else {
                    onAgregar(descripcion, monto, categoria)
                    descripcion = ""
                    montoTexto = ""
                    categoria = CATEGORIAS.first()
                    error = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar gasto")
        }
    }
}

// ==================== FILA DE LISTA ====================
@Composable
private fun GastoItem(
    gasto: Gasto,
    onPagadoChange: (Boolean) -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Checkbox(checked = gasto.pagado, onCheckedChange = onPagadoChange)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = gasto.descripcion,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (gasto.pagado) TextDecoration.LineThrough else null
                )
                Text(
                    text = gasto.categoria,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = formatearMonto(gasto.monto),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            TextButton(onClick = onEliminar) {
                Text("X", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
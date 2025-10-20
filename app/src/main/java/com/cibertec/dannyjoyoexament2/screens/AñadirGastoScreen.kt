package com.cibertec.dannyjoyoexament2.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cibertec.dannyjoyoexament2.data.Gastos
import com.cibertec.dannyjoyoexament2.data.categoriasDisponibles
import com.cibertec.dannyjoyoexament2.viewmodel.GastoViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AñadirGastoScreen(
    viewModel: GastoViewModel,
    onGastoAdded: () -> Unit
) {
    var monto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(System.currentTimeMillis()) }
    var categoriaSeleccionada by remember { mutableStateOf<com.cibertec.dannyjoyoexament2.data.Categoria?>(null) }
    var mostrarDialogoError by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val calendar = Calendar.getInstance().apply { timeInMillis = fecha }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            fecha = calendar.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Nuevo Gasto") },
                navigationIcon = {
                    IconButton(onClick = onGastoAdded) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = monto,
                onValueChange = { monto = it },
                label = { Text("Monto S/.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción (Opcional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // 1. Envolvemos el campo de fecha en un Box para asegurar el click
            Box(modifier = Modifier.clickable { datePickerDialog.show() }) {
                OutlinedTextField(
                    value = dateFormat.format(Date(fecha)),
                    onValueChange = {},
                    label = { Text("Fecha") },
                    readOnly = true,
                    // Deshabilitamos las interacciones del TextField para que el click del Box funcione
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Spacer(Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = categoriaSeleccionada?.nombre ?: "Seleccionar Categoría",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    categoriasDisponibles.forEach { categoria ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${categoria.icono} ${categoria.nombre}")
                                    Spacer(Modifier.weight(1f))
                                    Text("Límite: S/${categoria.limiteMensual}", style = MaterialTheme.typography.bodySmall)
                                }
                            },
                            onClick = {
                                categoriaSeleccionada = categoria
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    val montoDouble = monto.toDoubleOrNull()
                    when {
                        montoDouble == null || montoDouble <= 0 -> {
                            mostrarDialogoError = "El monto debe ser mayor a 0."
                        }
                        categoriaSeleccionada == null -> {
                            mostrarDialogoError = "Debe seleccionar una categoría."
                        }
                        else -> {
                            val nuevoGasto = Gastos(
                                monto = montoDouble,
                                descripcion = descripcion,
                                fecha = fecha,
                                categoria = categoriaSeleccionada!!.nombre
                            )
                            viewModel.insertGastoConValidacion(nuevoGasto)
                            onGastoAdded()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("GUARDAR GASTO")
            }
        }
    }

    if (mostrarDialogoError != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoError = null },
            title = { Text("Error de Validación") },
            text = { Text(mostrarDialogoError!!) },
            confirmButton = {
                Button(onClick = { mostrarDialogoError = null }) { Text("Aceptar") }
            }
        )
    }
}
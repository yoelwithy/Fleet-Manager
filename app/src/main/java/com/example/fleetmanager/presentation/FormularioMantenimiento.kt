package com.example.fleetmanager.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fleetmanager.data.MantenimientoEntity
import com.example.fleetmanager.presentation.ImageManager.getTmpFileUri
import com.example.fleetmanager.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioMantenimiento(
    vehiculoPlaca: String,
    onDismiss: () -> Unit,
    onConfirm: (MantenimientoEntity) -> Unit
) {
    var fase by remember { mutableStateOf(1) } // 1: Tipo Servicio, 2: Detalles y Costo

    // Estados para el modelo
    var tipoServicio by remember { mutableStateOf("Aceite") }
    var detalle by remember { mutableStateOf("") }
    var kilometraje by remember { mutableStateOf("") }
    var costo by remember { mutableStateOf("") }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    var showDatePicker by remember { mutableStateOf(false) }

    // Formateador rápido para mostrar la fecha en el input text
    val fechaTexto = datePickerState.selectedDateMillis?.let { milisegundos ->
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(milisegundos))
    } ?: "Seleccionar Fecha"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Mantenimiento") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (fase) {
                    1 -> {
                        Text("Selecciona el tipo de servicio:", style = MaterialTheme.typography.bodyMedium)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Aceite", "Cauchos", "General").forEach { tipo ->
                                CardTipoMantenimientoAlargada(
                                    tipo = tipo,
                                    isSelected = (tipoServicio == tipo),
                                    onClick = { tipoServicio = tipo }
                                )
                            }
                        }
                    }
                    2 -> {
                        Text("Detalles técnicos del trabajo:", style = MaterialTheme.typography.bodyMedium)

                        // Campo Kilometraje
                        if (tipoServicio == "Aceite"){
                            OutlinedTextField(
                                value = kilometraje,
                                onValueChange = { if (it.all { c -> c.isDigit() }) kilometraje = it },
                                label = { Text("Kilometraje Actual (Km)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Campo Costo en Bs
                        OutlinedTextField(
                            value = costo,
                            onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) costo = it },
                            label = { Text("Costo Total (USD)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Campo Fecha (Disparador del DatePicker)
                        OutlinedTextField(
                            value = fechaTexto,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Fecha de ejecución") },
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Calendario")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }
                        )

                        // Campo Notas/Detalles adicionales
                        OutlinedTextField(
                            value = detalle,
                            onValueChange = { detalle = it },
                            label = { Text("Detalles (Repuestos, marcas, piezas...)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fase < 2) {
                        fase++
                    } else {
                        val nuevoMantenimiento = MantenimientoEntity(
                            vehiculoPlaca = vehiculoPlaca,
                            tipoServicio = tipoServicio,
                            detalle = detalle,
                            kilometraje = kilometraje.toIntOrNull() ?: 0,
                            costo = costo.toDoubleOrNull() ?: 0.0,
                            fecha = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        )
                        onConfirm(nuevoMantenimiento)
                    }
                },
                enabled = if (fase == 2) tipoServicio.isNotBlank() && detalle.isNotBlank() && costo.isNotBlank() else true
            ) {
                Text(if (fase < 2) "Continuar" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = { if (fase > 1) fase-- else onDismiss() }) {
                Text(if (fase > 1) "Atrás" else "Cancelar")
            }
        }
    )

    // Componente nativo DatePicker de Material 3
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun CardTipoMantenimientoAlargada(tipo: String, isSelected: Boolean, onClick: () -> Unit) {
    val imageRes = when (tipo) {
        "Aceite" -> R.drawable.aceite_bg
        "Cauchos" -> R.drawable.cauchos_bg
        else -> R.drawable.mantenimiento_bg // Para el tipo General
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
            )
            Text(
                text = when(tipo) {
                    "Aceite" -> "Cambio de Aceite"
                    "Cauchos" -> "Servicio de Cauchos / Alineación"
                    else -> "Mantenimiento General / Mecánica"
                },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
            )
        }
    }
}
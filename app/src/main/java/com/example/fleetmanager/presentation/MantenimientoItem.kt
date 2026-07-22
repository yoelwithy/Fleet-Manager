package com.example.fleetmanager.presentation

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fleetmanager.data.MantenimientoEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.fleetmanager.R
import java.text.DecimalFormat

@Composable
fun MantenimientoItem(
    mantenimiento: MantenimientoEntity,
    isExpanded: Boolean,
    onExpandClick: () -> Unit,
    onUpdateMantenimiento: (MantenimientoEntity) -> Unit // Para guardar los cambios editados en la base de datos
) {
    val kmFormateador = remember { DecimalFormat("#,###") }
    val costoFormateador = remember { DecimalFormat("#,###.##") }
    val fechaFormateada = remember(mantenimiento.fecha) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(mantenimiento.fecha))
    }

    // --- ESTADOS LOCALES PARA EDICIÓN IN-PLACE (Se inicializan con los valores reales) ---
    var isEditingCard by remember(isExpanded) { mutableStateOf(false) } // Se limpia al colapsar
    var editKilometraje by remember(mantenimiento) { mutableStateOf(mantenimiento.kilometraje.toString()) }
    var editCosto by remember(mantenimiento) { mutableStateOf(mantenimiento.costo.toString()) }
    var editDetalle by remember(mantenimiento) { mutableStateOf(mantenimiento.detalle) }

    val esCambioAceite = mantenimiento.tipoServicio == "Aceite"

    val imageRes = when (mantenimiento.tipoServicio) {
        "Aceite" -> R.drawable.aceite_bg
        "Cauchos" -> R.drawable.cauchos_bg
        else -> R.drawable.mantenimiento_bg
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
        ){
            // --- BANNER CON IMAGEN ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    // Habilita expandir al pulsar el banner solo si no se está editando activamente
                    .clickable { if (!isEditingCard) onExpandClick() }
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )

                Text(
                    text = when (mantenimiento.tipoServicio) {
                        "Aceite" -> "Cambio de Aceite"
                        "Cauchos" -> "Servicio de Cauchos"
                        else -> "Mantenimiento General"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                )

                if (!isExpanded) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$${costoFormateador.format(mantenimiento.costo)} USD",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = fechaFormateada,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray
                        )
                    }
                }
            }

            // --- SECCIONES CONDICIONALES (EXPANDIDAS) ---
            if (isExpanded) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = DividerDefaults.Thickness,
                    color = DividerDefaults.color
                )
                // 2. NUEVO BOTÓN EDITAR / GUARDAR (Posicionado arriba de los elementos)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    TextButton(
                        onClick = {
                            if (isEditingCard) {
                                // Guardar cambios directamente
                                val itemActualizado = mantenimiento.copy(
                                    kilometraje = if (esCambioAceite) (editKilometraje.toIntOrNull() ?: 0) else mantenimiento.kilometraje,
                                    costo = editCosto.toDoubleOrNull() ?: 0.0,
                                    detalle = editDetalle.trim()
                                )
                                onUpdateMantenimiento(itemActualizado)
                            }
                            isEditingCard = !isEditingCard
                        }
                    ) {
                        Text(if (isEditingCard) "Guardar 💾" else "Editar ✏️")
                    }
                }

                // FILA DE INFORMACIÓN (Kilometraje y Fecha en paralelo)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. CONDICIONAL: Kilometraje se muestra ÚNICAMENTE si es cambio de aceite
                    if (esCambioAceite) {
                        Surface(
                            tonalElevation = 4.dp,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isEditingCard) {
                                OutlinedTextField(
                                    value = editKilometraje,
                                    onValueChange = { if (it.all { c -> c.isDigit() }) editKilometraje = it },
                                    label = { Text("Km") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.padding(4.dp)
                                )
                            } else {
                                Text(
                                    text = "Km: ${kmFormateador.format(mantenimiento.kilometraje)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }

                    // Contenedor Fecha (Mantiene tu diseño original con Surface)
                    Surface(
                        tonalElevation = 4.dp,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Fecha: $fechaFormateada",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // DETALLES EN LISTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Detalles del trabajo:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    if (isEditingCard) {
                        OutlinedTextField(
                            value = editDetalle,
                            onValueChange = { editDetalle = it },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (mantenimiento.detalle.isBlank()) "Sin detalles adicionales registrados." else mantenimiento.detalle,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                // PIE DE TARJETA (Costo/Precio reactivo y Mostrar Menos)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEditingCard) {
                        OutlinedTextField(
                            value = editCosto,
                            onValueChange = {
                                if (it.count { c -> c == '.' } <= 1 && it.all { c -> c.isDigit() || c == '.' }) editCosto = it
                            },
                            label = { Text("Precio (USD)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(140.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Costo: $${costoFormateador.format(mantenimiento.costo)} USD",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            isEditingCard = false // Resetea el estado de edición por seguridad
                            onExpandClick()
                        }
                    ) {
                        Text("Mostrar menos")
                    }
                }
            }
        }
    }
}
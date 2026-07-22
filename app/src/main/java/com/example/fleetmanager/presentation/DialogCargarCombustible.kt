package com.example.fleetmanager.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun DialogCargarCombustible(
    capacidadMaxima: Float,
    litrosActuales: Float,
    costoPorLitroUsd: Float,
    tasaBcv: Float = 36.5f,
    onDismiss: () -> Unit,
    onConfirmar: (litrosCargados: Float, totalUSD: Float, totalBS: Float) -> Unit
) {
    val maximoCargable = (capacidadMaxima - litrosActuales)
        .coerceAtLeast(0f)
        .roundToInt()
        .toFloat()
    // Forzamos un número entero desde el inicio (ej. 10f)
    var litrosACargar by remember {
        mutableFloatStateOf(maximoCargable.coerceAtLeast(1f).roundToInt().toFloat())
    }
    // Cálculos limpios con enteros
    val totalUSD = litrosACargar * costoPorLitroUsd
    val totalBS = totalUSD * tasaBcv

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Ingresa la gasolina cargada",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "${litrosACargar.toInt()} L",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                // Slider en pasos de 1 en 1 litro exacto
                Slider(
                    value = litrosACargar,
                    onValueChange = { litrosACargar = it.roundToInt().toFloat() },
                    valueRange = 1f..maximoCargable.coerceAtLeast(1f),
                    steps = if (maximoCargable.toInt() > 1) maximoCargable.toInt() - 2 else 0,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("1 L", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("MAX ${maximoCargable.toInt()} L", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                HorizontalDivider(thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.3f))

                // Detalle de Costos
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Cambio BCV: ${String.format("%.2f", tasaBcv)} BS/USD",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total en USD", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = String.format("%.2f $", totalUSD),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total en BS", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = String.format("%.2f BS", totalBS),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(litrosACargar, totalUSD, totalBS) }
            ) {
                Text("Finalizar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
}
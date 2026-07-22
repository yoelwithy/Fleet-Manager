package com.example.fleetmanager.presentation

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.fleetmanager.data.GastoCombustibleEntity
import com.example.fleetmanager.presentation.utils.rememberLocationPermissionLauncher
import com.example.fleetmanager.service.GpsTrackingService
import com.example.fleetmanager.service.isGpsServiceRunning
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CombustibleScreen(
    placaVehiculo: String,
    viewModel: VehiculoViewModel,
    abrirDialogoRecargaDirecto: Boolean = false
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Estado para controlar el Diálogo de Carga de Combustible
    var mostrandoDialogoRecarga by remember { mutableStateOf(abrirDialogoRecargaDirecto) }

    val vehiculoSeleccionadoObj by viewModel.vehiculoSeleccionado.collectAsState()

    // 1. Carga obligatoria del vehículo seleccionado al entrar a la pestaña
    LaunchedEffect(placaVehiculo) {
        viewModel.seleccionarVehiculo(placaVehiculo)
    }

    // 2. Escuchar eventos para mostrar el Snackbar
    LaunchedEffect(Unit) {
        viewModel.eventoSnackbar.collectLatest { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    val configuracionTanque by viewModel.configuracionTanqueActual.collectAsState()
    val gastosCombustible by viewModel.gastosDelVehiculo.collectAsState()
    var mostrandoFormulario by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalGasStation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (configuracionTanque == null && !mostrandoFormulario) {
                // --- PESTAÑA COMBUSTIBLE SIN REGISTRO INICIAL ---
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "banner combustible",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(48.dp))

                        Text(
                            text = "Inicia el registro de tu tanque\npara ver información",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FloatingActionButton(
                        onClick = { mostrandoFormulario = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Iniciar Registro")
                    }
                }
            } else if (mostrandoFormulario) {
                // --- FORMULARIO DE PASOS ANIMADOS ---
                var fase by remember { mutableIntStateOf(1) }
                var capacidadTanque by remember { mutableFloatStateOf(45f) }
                var costoGasolina by remember { mutableStateOf("") }
                var cantidadActualPct by remember { mutableFloatStateOf(50f) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedContent(
                                targetState = fase,
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        slideInHorizontally(animationSpec = tween(400)) { width -> width } + fadeIn(
                                            animationSpec = tween(400)
                                        ) with slideOutHorizontally(animationSpec = tween(400)) { width -> -width } + fadeOut(
                                            animationSpec = tween(400)
                                        )
                                    } else {
                                        slideInHorizontally(animationSpec = tween(400)) { width -> -width } + fadeIn(
                                            animationSpec = tween(400)
                                        ) with slideOutHorizontally(animationSpec = tween(400)) { width -> width } + fadeOut(
                                            animationSpec = tween(400)
                                        )
                                    }
                                },
                                label = "FasesRegistroTanque"
                            ) { targetFase ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 280.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    when (targetFase) {
                                        1 -> {
                                            Text(
                                                text = "¿Cuanta es la capacidad\nde tu tanque? (litros)",
                                                style = MaterialTheme.typography.titleMedium,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = "${capacidadTanque.toInt()} L",
                                                style = MaterialTheme.typography.headlineLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Slider(
                                                value = capacidadTanque,
                                                onValueChange = { capacidadTanque = it },
                                                valueRange = 5f..150f,
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            )
                                        }

                                        2 -> {
                                            Text(
                                                text = "Introduce el coste de gasolina\npor 1 lt",
                                                style = MaterialTheme.typography.titleMedium,
                                                textAlign = TextAlign.Center
                                            )
                                            OutlinedTextField(
                                                value = costoGasolina,
                                                onValueChange = { input ->
                                                    if (input.all { it.isDigit() || it == '.' } && input.count { it == '.' } <= 1) {
                                                        costoGasolina = input
                                                    }
                                                },
                                                label = { Text("Coste por Litro ($)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp)
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                text = "Selecciona la cantidad de\ngasolina actual de tu tanque",
                                                style = MaterialTheme.typography.titleMedium,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = "${cantidadActualPct.toInt()}%",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Slider(
                                                value = cantidadActualPct,
                                                onValueChange = { cantidadActualPct = it },
                                                valueRange = 0f..100f,
                                                steps = 3,
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            )
                                        }

                                        3 -> {
                                            Text(
                                                text = "Este programa realiza una estimación del coste total de gasolina por kilómetro así como el consumo por kilómetro del vehículo.\n\nTodos estos cálculos son hipotéticos y pueden fallar dependiendo de la conexión y del tiempo que se mantenga activa la ubicación GPS.\n\nRecomendamos mantener el botón de GPS en segundo plano activo y también llenar el tanque completo si es posible para cálculos más precisos.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                textAlign = TextAlign.Left,
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (fase > 1) {
                                    TextButton(onClick = { fase-- }) { Text("Atrás") }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                Button(
                                    onClick = {
                                        if (fase < 3) {
                                            fase++
                                        } else {
                                            viewModel.guardarConfiguracionTanque(
                                                placa = placaVehiculo,
                                                capacidadMaxima = capacidadTanque,
                                                costoPorLitro = costoGasolina.toFloatOrNull() ?: 0f,
                                                porcentajeActual = cantidadActualPct
                                            )
                                            mostrandoFormulario = false
                                        }
                                    },
                                    enabled = if (fase == 2) costoGasolina.isNotBlank() && (costoGasolina.toFloatOrNull() ?: 0f) > 0f else true
                                ) {
                                    Text(if (fase < 3) "Continuar" else "Finalizar")
                                }
                            }
                        }
                    }
                }
            } else {
                // --- PANEL PRINCIPAL DE TELEMETRÍA Y TANQUE (CON SCROLL PARA EVITAR SOLAPAMIENTOS) ---
                var gpsActivo by remember(placaVehiculo) {
                    mutableStateOf(
                        isGpsServiceRunning(context) && GpsTrackingService.placaVehiculoRastreado == placaVehiculo
                    )
                }

                LaunchedEffect(placaVehiculo) {
                    gpsActivo = isGpsServiceRunning(context) && GpsTrackingService.placaVehiculoRastreado == placaVehiculo
                }

                val solicitarPermisosGps = rememberLocationPermissionLauncher(
                    onPermissionsGranted = {
                        gpsActivo = true
                        val intent = Intent(context, GpsTrackingService::class.java).apply {
                            action = GpsTrackingService.ACTION_START
                            putExtra("PLACA_VEHICULO", placaVehiculo)
                            putExtra(
                                "NOMBRE_VEHICULO",
                                vehiculoSeleccionadoObj?.nombre?.ifBlank { null }
                                    ?: vehiculoSeleccionadoObj?.modelo
                                    ?: placaVehiculo
                            )
                        }
                        ContextCompat.startForegroundService(context, intent)
                    },
                    onPermissionsDenied = { gpsActivo = false }
                )

                val config = configuracionTanque!!
                val porcentajeRestante = (config.porcentajeActual / 100f).coerceIn(0f, 1f)
                val litrosRestantes = config.capacidadMaxima * porcentajeRestante

                // Validación de espacio disponible para cargar
                val espacioDisponible = config.capacidadMaxima - litrosRestantes
                val puedeCargarGasolina = espacioDisponible >= 1f

                val nivelAnimado by animateFloatAsState(
                    targetValue = porcentajeRestante,
                    animationSpec = tween(durationMillis = 1000),
                    label = "NivelTanqueAnimado"
                )

                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Banner GPS
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tracking de Recorrido",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (gpsActivo) "GPS activo en 2do plano 🟢" else "Enciende para calcular consumo real",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (gpsActivo) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            }

                            Switch(
                                checked = gpsActivo,
                                onCheckedChange = { activado ->
                                    if (activado) {
                                        solicitarPermisosGps()
                                    } else {
                                        gpsActivo = false
                                        val intent = Intent(context, GpsTrackingService::class.java).apply {
                                            action = GpsTrackingService.ACTION_STOP
                                        }
                                        context.startService(intent)
                                    }
                                }
                            )
                        }
                    }

                    // 2. Card Tanque y Métricas
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Barra Animada del Tanque
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(
                                        2.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                        RoundedCornerShape(18.dp)
                                    ),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(nivelAnimado)
                                        .background(
                                            when {
                                                nivelAnimado > 0.4f -> MaterialTheme.colorScheme.primary
                                                nivelAnimado > 0.15f -> Color(0xFFFFA726)
                                                else -> MaterialTheme.colorScheme.error
                                            }
                                        )
                                )
                            }

                            // Métricas
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column {
                                    Text(
                                        "Nivel del Tanque",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "${litrosRestantes.toInt()} L / ${config.capacidadMaxima.toInt()} L (${(porcentajeRestante * 100).toInt()}%)",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = Color.Gray.copy(alpha = 0.3f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            "Costo Est. / km",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Gray
                                        )
                                        Text(
                                            "$0.05 USD",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Column {
                                        Text(
                                            "Consumo / Litro",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Gray
                                        )
                                        Text(
                                            "12.5 km/L",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Botón para desplegar el diálogo de carga
                    Button(
                        onClick = {
                            viewModel.obtenerTasaBcvReal()
                            mostrandoDialogoRecarga = true
                        },
                        enabled = puedeCargarGasolina,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.LocalGasStation, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (puedeCargarGasolina) "Registrar Carga de Gasolina" else "Tanque Lleno ⛽",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // 4. Card con Historial de Últimos 10 Registros de Carga
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 360.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Últimos registros de carga",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (gastosCombustible.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No hay registros recientes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }
                            } else {
                                val ultimosDiezGastos = remember(gastosCombustible) {
                                    gastosCombustible.take(10)
                                }

                                val totalGastadoDiezServicios = remember(ultimosDiezGastos) {
                                    ultimosDiezGastos.sumOf { it.montoPagado.toDouble() }.toFloat()
                                }

                                val totalLitrosDiezServicios = remember(ultimosDiezGastos) {
                                    ultimosDiezGastos.sumOf { it.litrosCargados.toDouble() }.toFloat()
                                }

                                Column(modifier = Modifier.fillMaxSize()) {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(ultimosDiezGastos) { gasto ->
                                            ItemHistorialCombustible(gasto = gasto)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(thickness = 1.dp, color = Color.Gray.copy(alpha = 0.2f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Resumen acumulado al pie de la lista
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Total (${ultimosDiezGastos.size} servicios)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.Gray
                                            )
                                            Text(
                                                text = "${totalLitrosDiezServicios.toInt()} L acumulados",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = String.format("$ %.2f", totalGastadoDiezServicios),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // INVOCACIÓN DEL DIÁLOGO DE CARGA
                if (mostrandoDialogoRecarga && configuracionTanque != null && puedeCargarGasolina) {
                    val litrosActuales = (config.capacidadMaxima * (config.porcentajeActual / 100f))

                    DialogCargarCombustible(
                        capacidadMaxima = config.capacidadMaxima,
                        litrosActuales = litrosActuales,
                        costoPorLitroUsd = config.costoPorLitro,
                        tasaBcv = viewModel.tasaBcvActual,
                        onDismiss = { mostrandoDialogoRecarga = false },
                        onConfirmar = { litrosCargados: Float, totalUSD: Float, totalBS: Float ->
                            val nuevosLitros = (litrosActuales + litrosCargados).coerceAtMost(config.capacidadMaxima)
                            val nuevoPorcentaje = (nuevosLitros / config.capacidadMaxima) * 100f

                            viewModel.guardarConfiguracionTanque(
                                placa = placaVehiculo,
                                capacidadMaxima = config.capacidadMaxima,
                                costoPorLitro = config.costoPorLitro,
                                porcentajeActual = nuevoPorcentaje
                            )
                            viewModel.agregarGastoCombustible(
                                GastoCombustibleEntity(
                                    vehiculoPlaca = placaVehiculo,
                                    fecha = System.currentTimeMillis(),
                                    kilometrajeActual = 0,
                                    litrosCargados = litrosCargados.toDouble(),
                                    montoPagado = totalUSD.toDouble()
                                )
                            )

                            mostrandoDialogoRecarga = false
                        }
                    )
                }
            }
        }
    }
}
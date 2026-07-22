package com.example.fleetmanager.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation.Companion.keyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material3.*
import androidx.compose.ui.unit.dp
import com.example.fleetmanager.data.VehiculoEntity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import coil.compose.AsyncImage
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import com.example.fleetmanager.presentation.ImageManager.getTmpFileUri
import java.text.DecimalFormat

//Funcion de pantalla de Vehiculo
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiculoScreen(
    viewModel: VehiculoViewModel = hiltViewModel(),
    onVehiculoClick: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val vehiculos by viewModel.vehiculosFiltrados.collectAsState(initial = emptyList())
    var vehiculoAEditar by remember { mutableStateOf<VehiculoEntity?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Vehículo")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BarraBusqueda(
                searchQuery = viewModel.searchQuery,
                onSearchChange = { viewModel.searchQuery = it },
                onFilterClick = { showFilterSheet = true },
                criterioOrden = viewModel.criterioOrden,
                onOrdenClick = { viewModel.criterioOrden = if(viewModel.criterioOrden == "Año") "Marca" else "Año" }
            )
            if (vehiculos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontraron vehículos",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .weight(1f)
                ) {
                    items(
                        items = vehiculos,
                        key = { vehiculo -> vehiculo.placa }
                    ) { vehiculo ->
                        VehiculoItem(
                            vehiculo = vehiculo,
                            modifier = Modifier
                                .animateItem()
                                .clickable { vehiculoAEditar = vehiculo },
                            onDelete = { viewModel.eliminarVehiculo(vehiculo) },
                            onClick = { onVehiculoClick(vehiculo.placa) }
                        )
                    }
                }
            }

            if (showFilterSheet) {
                FiltroEstadosSheet(
                    onDismiss = { showFilterSheet = false },
                    estadosActuales = viewModel.estadosFiltrados,
                    onToggleEstado = { estado -> viewModel.toggleEstado(estado) }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Developed by yoelwithy",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        if (showDialog) {
            FormularioVehiculo(
                onDismiss = { showDialog = false },
                onConfirm = { nuevoVehiculo -> viewModel.agregarVehiculo(nuevoVehiculo)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun BarraBusqueda(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    criterioOrden: String,
    onOrdenClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        // Fila de Búsqueda y Filtro
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Buscar placa, nombre, modelo...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            IconButton(onClick = onFilterClick) {
                Icon(Icons.Default.FilterList, contentDescription = "Filtrar")
            }
        }

        // Fila de Ordenamiento (Reactivo)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ordenar por: ", style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onOrdenClick) {
                Text(criterioOrden, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltroEstadosSheet(
    onDismiss: () -> Unit,
    estadosActuales: Set<String>,
    onToggleEstado: (String) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Filtrar por estado", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            // Recorremos los estados disponibles
            EstadoVehiculo.entries.forEach { estado ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleEstado(estado.label) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = estadosActuales.contains(estado.label),
                        onCheckedChange = { onToggleEstado(estado.label) }
                    )
                    Text(estado.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiculoItem(vehiculo: VehiculoEntity,
                 modifier: Modifier = Modifier,
                 onDelete: () -> Unit,
                 onClick: () -> Unit
) {
    val tipoObj = TipoVehiculo.fromString(vehiculo.tipo)
    val primeraFoto = vehiculo.fotos.split(",").firstOrNull { it.isNotEmpty() }
    var isImageLoading by remember { mutableStateOf(primeraFoto != null) }

    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { totalDistance -> totalDistance * 0.4f }
    )

    val kilometrajeLimpio = vehiculo.kilometraje.ifBlank { "0" }.toIntOrNull() ?: 0
    val kmFormateado = DecimalFormat("#,###").format(kilometrajeLimpio)

    LaunchedEffect(dismissState.settledValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val alpha = dismissState.progress.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Red.copy(alpha = alpha))
                    .shadow(4.dp)
                    .clickable { onClick() },
                contentAlignment = androidx.compose.ui.Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = Color.White.copy(alpha = alpha),
                    modifier = Modifier.padding(end = 24.dp)
                )
            }
        },
        content = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF2C2C2C))
            ){
                if(primeraFoto != null){
                    val file = ImageManager.loadBitmapFromPath(primeraFoto)
                    if (file != null) {
                        AsyncImage(
                            model = file,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.Center,
                            filterQuality = FilterQuality.High,
                            onLoading = { isImageLoading = true },
                            onSuccess = { isImageLoading = false },
                            onError = { isImageLoading = false }
                        )
                    }
                }else {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = tipoObj.imageResId),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                }
                if (isImageLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.85f),
                                    Color.Transparent
                                ),
                                startY = 300f, // Ajusta este valor según necesites la altura
                                endY = 0f
                            )
                        )
                )
                Text(
                    text = vehiculo.nombre ?: "Sin nombre",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart) // <--- ESTO lo pega arriba a la izquierda
                        .padding(17.dp)
                )
                Column(
                    modifier = Modifier
                        .align(androidx.compose.ui.Alignment.BottomStart)
                        .padding(16.dp)
                ){
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Placa: ${vehiculo.placa}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text("Modelo: ${vehiculo.modelo}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Año: ${vehiculo.anio}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                        Text("Km: $kmFormateado", style = MaterialTheme.typography.bodySmall, color = Color.White)
                        Text("Estado: ${vehiculo.estado}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioVehiculo(onDismiss: () -> Unit, onConfirm: (VehiculoEntity) -> Unit) {
    var fase by remember { mutableStateOf(1) } // 1: Placa, 2: Tipo, 3: Detalles

    // Estados de datos
    var placa by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Sedan") }
    var estado by remember { mutableStateOf("Activo") }
    val camposFase3Validos by remember {
        derivedStateOf {
            nombre.isNotBlank() && modelo.isNotBlank() && anio.length == 4
        }
    }

    // Estado para controlar el error visual de la placa
    var mostrarErrorPlaca by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registro de unidad") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when (fase) {
                    1 -> {
                        Text("Comencemos con la placa:")
                        OutlinedTextField(
                            value = placa,
                            onValueChange = {
                                placa = it.take(7).uppercase()
                                if (it.isNotBlank()) mostrarErrorPlaca = false
                                if(it.length <= 6) mostrarErrorPlaca = true
                            },
                            label = { Text("Placa") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PlacaVisualTransformation(),
                            isError = mostrarErrorPlaca,
                            supportingText = {
                                if (mostrarErrorPlaca) {
                                    Text("La placa es obligatoria para continuar ⚠️", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        )
                    }
                    2 -> {
                        Text("Selecciona el tipo de vehículo:")
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TipoVehiculo.opciones.forEach { opcion ->
                                CardTipoAlargada(
                                    tipo = opcion,
                                    isSelected = (tipo == opcion),
                                    onClick = { tipo = opcion }
                                )
                            }
                        }
                    }
                    3 -> {
                        Text("Ingresa los detalles:")
                        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, isError = nombre.isBlank() && nombre.isNotEmpty(), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = modelo, onValueChange = { modelo = it }, label = { Text("Modelo") }, isError = modelo.isBlank() && modelo.isNotEmpty(), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            value = anio,
                            onValueChange = { newValue ->
                                if (newValue.all { it.isDigit() } && newValue.length <= 4) {
                                    anio = newValue
                                }
                            },
                            label = { Text("Año") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = androidx.compose.ui.text.input.ImeAction.Done
                            ),
                            singleLine = true
                        )
                        DropdownEstado(estado) { estado = it }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fase == 1) {
                        // VALIDACIÓN ESTRICTA EN LA FASE 1
                        if (placa.trim().isBlank()) {
                            mostrarErrorPlaca = true
                        } else {
                            fase++
                        }
                    } else if (fase < 3) {
                        fase++
                    } else {
                        onConfirm(VehiculoEntity(placa.trim(), modelo, anio, tipo, nombre, estado))
                    }
                },
                enabled =  when (fase) {
                    1 -> placa.isNotBlank() && placa.length >= 6
                    2 -> true
                    3 -> camposFase3Validos
                    else -> true
                }
            ) {
                Text(if (fase < 3) "Continuar" else "Registrar")
            }
        },
        dismissButton = {
            // Añadimos botón opcional para regresar de fase si se equivoca
            if (fase > 1) {
                TextButton(onClick = { fase-- }) {
                    Text("Atrás")
                }
            }
        }
    )
}

@Composable
fun CardTipoAlargada(tipo: String, isSelected: Boolean, onClick: () -> Unit) {
    val tipoObj = TipoVehiculo.fromString(tipo)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp) // Un poco más alta para mayor impacto
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF424242),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = tipoObj.imageResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
            )
            Text(
                text = tipo,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownEstado(estadoActual: String, onEstadoSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = estadoActual,
            onValueChange = {},
            readOnly = true,
            label = { Text("Estado") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            EstadoVehiculo.entries.forEach { estado ->
                DropdownMenuItem(
                    text = { Text(estado.label) },
                    onClick = { onEstadoSelected(estado.label); expanded = false }
                )
            }
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // Pausa de 1 segundo
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1000)
        onTimeout()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Fleet Manager",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground // Asegura contraste automático
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Developed by yoelwithy",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f) // Un poco más tenue
            )
        }
    }
}



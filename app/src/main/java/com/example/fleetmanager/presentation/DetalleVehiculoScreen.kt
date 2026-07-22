package com.example.fleetmanager.presentation

import android.R.attr.onClick
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlin.collections.emptyList
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleVehiculoScreen(
    placa: String,
    viewModel: VehiculoViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    // 1. Carga inicial
    LaunchedEffect(placa) {
        viewModel.seleccionarVehiculo(placa)
    }

    val vehiculo by viewModel.vehiculoSeleccionado.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Información", "Mantenimiento", "Combustible")

    // 2. Estados generales
    val context = LocalContext.current
    var isEditing by remember { mutableStateOf(false) }

    // 3. Estados de edición de texto
    var nombre by remember(vehiculo) { mutableStateOf(vehiculo?.nombre ?: "") }
    var modelo by remember(vehiculo) { mutableStateOf(vehiculo?.modelo ?: "") }
    var kilometraje by remember(vehiculo) { mutableStateOf(vehiculo?.kilometraje ?: "") }
    var anio by remember(vehiculo) { mutableStateOf(vehiculo?.anio ?: "") }
    var estado by remember(vehiculo) { mutableStateOf(vehiculo?.estado ?: "") }

    var fotosTemporales by remember(vehiculo) {
        mutableStateOf(vehiculo?.fotos?.split(",")?.filter { it.isNotEmpty() } ?: emptyList())
    }

    var showDialogOrigen by remember { mutableStateOf(false) }
    var tempUri by remember { mutableStateOf<Uri?>(null) }
    var fotoSeleccionadaPantallaCompleta by remember { mutableStateOf<String?>(null) }
    var showFormularioMantenimiento by remember { mutableStateOf(false) }

    val costoFormateadorFlotante = DecimalFormat("#,###.##")
    val mantenimientosGlobales by viewModel.mantenimientosDelVehiculo.collectAsState(initial = emptyList())
    val totalInvertidoFlotante = remember(mantenimientosGlobales) {
        mantenimientosGlobales.sumOf { it.costo }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope() // Necesario para lanzar el snackbar de forma asíncrona

    // --- LAUNCHERS MODIFICADOS: Disparan el Toast inmediatamente tras la carga exitosa ---
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            val path = ImageManager.saveImageFromUri(context, it)
            fotosTemporales = fotosTemporales + path
            // El toast se muestra justo al añadir con éxito a la lista temporal
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Imagen cargada con éxito ✅",
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempUri != null) {
            val path = ImageManager.saveImageFromUri(context, tempUri!!)
            fotosTemporales = fotosTemporales + path
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Imagen cargada con éxito ✅",
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = vehiculo?.nombre ?: "Vehículo $placa") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total invertido",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                                Text(
                                    text = "En esta sección",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = "$${costoFormateadorFlotante.format(totalInvertidoFlotante)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                        }
                    }
                    FloatingActionButton(
                        onClick = { showFormularioMantenimiento = true },
                        shape = RoundedCornerShape(16.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir Mantenimiento",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { snackbarData ->
                // 1. Usamos un Box para poder centrar el componente en la pantalla
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center // Alinea la pastilla exactamente en el centro horizontal
                ) {
                    Snackbar(
                        snackbarData = snackbarData,
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .padding(bottom = 32.dp)
                            .widthIn(max = 255.dp)
                            .wrapContentWidth()
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .navigationBarsPadding()
                            .imePadding()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Vehículo: ${vehiculo?.nombre ?: ""}",
                            style = MaterialTheme.typography.titleLarge
                        )

                        // --- Selector de Fotos Limpio y Sincronizado ---
                        SelectorFotos(
                            fotosRutas = fotosTemporales,
                            isEditing = isEditing,
                            onFotoClick = { ruta ->
                                fotoSeleccionadaPantallaCompleta = ruta
                            },
                            onAddFoto = {
                                if (fotosTemporales.size < 3) {
                                    isEditing = true
                                    showDialogOrigen = true
                                }
                            },
                            onRemoveFoto = { rutaAEliminar ->
                                // Condición estricta basada en el estado: el botón de borrado en la UI responde a isEditing
                                if (isEditing) {
                                    fotosTemporales = fotosTemporales.filter { it != rutaAEliminar }
                                    // Eliminado el bloque de Toast de advertencia que estaba aquí
                                }
                            },
                            onMoveFoto = { from, to ->
                                if (isEditing) {
                                    fotosTemporales = fotosTemporales.move(from, to)
                                }
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditableField(
                                label = "Placa",
                                value = vehiculo?.placa ?: "",
                                isEditing = false,
                                onValueChange = {},
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    if (isEditing && vehiculo != null) {
                                        // Sincronización final masiva en Room
                                        val vehiculoActualizado = vehiculo!!.copy(
                                            nombre = nombre,
                                            modelo = modelo,
                                            kilometraje = kilometraje,
                                            anio = anio,
                                            estado = estado,
                                            fotos = fotosTemporales.joinToString(",")
                                        )
                                        viewModel.actualizarVehiculo(vehiculoActualizado)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                message = "Cambios guardados con éxito ✅",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                    isEditing = !isEditing
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 16.dp)
                            ) {
                                Text(if (isEditing) "Guardar" else "Editar")
                            }
                        }

                        if (isEditing) {
                            EditableField(
                                label = "Nombre de la unidad",
                                value = nombre,
                                isEditing = true,
                                onValueChange = { nombre = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    EditableField(
                                        label = "Año",
                                        value = anio,
                                        isEditing = isEditing,
                                        onValueChange = { anio = it },
                                        modifier = Modifier.weight(1f),
                                        keyboardType = KeyboardType.Number
                                    )
                                    EditableField(
                                        label = "Marca / Modelo",
                                        value = modelo,
                                        isEditing = isEditing,
                                        onValueChange = { modelo = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    if (isEditing) {
                                        var menuEstadoExpandido by remember { mutableStateOf(false) }
                                        ExposedDropdownMenuBox(
                                            expanded = menuEstadoExpandido,
                                            // 1. SOLUCIÓN: Cambiamos 'onDismissRequest' por 'onExpandedChange' que es el obligatorio
                                            onExpandedChange = {
                                                menuEstadoExpandido = !menuEstadoExpandido
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            OutlinedTextField(
                                                value = estado,
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Estado") },
                                                trailingIcon = {
                                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                                        expanded = menuEstadoExpandido
                                                    )
                                                },
                                                modifier = Modifier
                                                    .menuAnchor()
                                                    .fillMaxWidth(),
                                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                            )
                                            ExposedDropdownMenu(
                                                expanded = menuEstadoExpandido,
                                                onDismissRequest = {
                                                    menuEstadoExpandido = false
                                                } // Este sí lleva onDismissRequest
                                            ) {
                                                EstadoVehiculo.entries.forEach { entrada ->
                                                    DropdownMenuItem(
                                                        text = { Text(entrada.label) },
                                                        onClick = {
                                                            estado = entrada.label
                                                            menuEstadoExpandido = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        EditableField(
                                            label = "Estado",
                                            value = estado,
                                            isEditing = false,
                                            onValueChange = {},
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    EditableField(
                                        label = "Km",
                                        value = kilometraje,
                                        isEditing = isEditing,
                                        onValueChange = { kilometraje = it },
                                        modifier = Modifier.weight(1f),
                                        keyboardType = KeyboardType.Number
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> MantenimientoList(
                    viewModel = viewModel,
                    onMantenimientoGuardado = { mensaje ->
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = mensaje,
                                duration = SnackbarDuration.Short
                            )
                        }
                    },
                    onMantenimientoEliminado = { mensaje ->
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = mensaje,
                                duration = SnackbarDuration.Short
                            )
                        }
                    }

                )

                2 -> CombustibleScreen(placa, viewModel)
            }
        }

        // --- DIÁLOGOS DE RENDERIZADO GLOBAL ---

        fotoSeleccionadaPantallaCompleta?.let { ruta ->
            FullImageDialog(
                imagePath = ruta,
                onDismiss = { fotoSeleccionadaPantallaCompleta = null })
        }

        if (showDialogOrigen) {
            AlertDialog(
                onDismissRequest = { showDialogOrigen = false },
                title = { Text("Añadir foto del vehículo") },
                text = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    showDialogOrigen = false
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                modifier = Modifier.size(56.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Galería",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text("Galería", style = MaterialTheme.typography.bodyMedium)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    showDialogOrigen = false
                                    val uri = ImageManager.getTmpFileUri(context)
                                    tempUri = uri
                                    cameraLauncher.launch(uri)
                                },
                                modifier = Modifier.size(56.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Cámara",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text("Cámara", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDialogOrigen = false }) { Text("Cancelar") }
                }
            )
        }

        if (showFormularioMantenimiento) {
            FormularioMantenimiento(
                vehiculoPlaca = placa,
                onDismiss = { showFormularioMantenimiento = false },
                onConfirm = { nuevoMantenimiento ->
                    viewModel.agregarMantenimiento(nuevoMantenimiento)
                    showFormularioMantenimiento = false
                }
            )
        }
    }
}

enum class FiltroMantenimiento {
    TODOS, ACEITE, CAUCHOS, GENERAL, RECIENTE, ESTE_MES, ESTA_SEMANA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MantenimientoList(
    viewModel: VehiculoViewModel,
    onMantenimientoGuardado: (String) -> Unit,
    onMantenimientoEliminado: (String) -> Unit
) {
    val mantenimientos by viewModel.mantenimientosDelVehiculo.collectAsState(initial = emptyList())
    var idTarjetaExpandida by remember { mutableStateOf<Long?>(null) } // Si es null, todas están cerradas

    var filtroActivo by remember { mutableStateOf(FiltroMantenimiento.TODOS) }
    var menuExpandido by remember { mutableStateOf(false) }

    val mantenimientosFiltrados = remember(mantenimientos, filtroActivo) {
        val ahora = System.currentTimeMillis()
        val unaSemanaMilis = 7 * 24 * 60 * 60 * 1000L
        val unMesMilis = 30 * 24 * 60 * 60 * 1000L

        when (filtroActivo) {
            FiltroMantenimiento.TODOS -> mantenimientos
            FiltroMantenimiento.ACEITE -> mantenimientos.filter { it.tipoServicio == "Aceite" }
            FiltroMantenimiento.CAUCHOS -> mantenimientos.filter { it.tipoServicio == "Cauchos" }
            FiltroMantenimiento.GENERAL -> mantenimientos.filter { it.tipoServicio != "Aceite" && it.tipoServicio != "Cauchos" }
            FiltroMantenimiento.RECIENTE -> mantenimientos.sortedByDescending { it.fecha }
            FiltroMantenimiento.ESTE_MES -> mantenimientos.filter { (ahora - it.fecha) <= unMesMilis }
            FiltroMantenimiento.ESTA_SEMANA -> mantenimientos.filter { (ahora - it.fecha) <= unaSemanaMilis }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historial Técnico",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box {
                OutlinedButton(onClick = { menuExpandido = true }) {
                    Icon(
                        Icons.Default.Menu,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (filtroActivo) {
                            FiltroMantenimiento.TODOS -> "Todos"
                            FiltroMantenimiento.ACEITE -> "Solo Aceite"
                            FiltroMantenimiento.CAUCHOS -> "Solo Cauchos"
                            FiltroMantenimiento.GENERAL -> "Solo General"
                            FiltroMantenimiento.RECIENTE -> "Más Reciente"
                            FiltroMantenimiento.ESTE_MES -> "Últimos 30 días"
                            FiltroMantenimiento.ESTA_SEMANA -> "Últimos 7 días"
                        }
                    )
                }

                DropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }) {
                    DropdownMenuItem(
                        text = { Text("Mostrar Todos") },
                        onClick = {
                            filtroActivo = FiltroMantenimiento.TODOS; menuExpandido = false
                        })
                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                    DropdownMenuItem(
                        text = { Text("Filtrar: Cambios de Aceite") },
                        onClick = {
                            filtroActivo = FiltroMantenimiento.ACEITE; menuExpandido = false
                        })
                    DropdownMenuItem(
                        text = { Text("Filtrar: Servicio de Cauchos") },
                        onClick = {
                            filtroActivo = FiltroMantenimiento.CAUCHOS; menuExpandido = false
                        })
                    DropdownMenuItem(
                        text = { Text("Filtrar: Mantenimiento General") },
                        onClick = {
                            filtroActivo = FiltroMantenimiento.GENERAL; menuExpandido = false
                        })
                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                    DropdownMenuItem(
                        text = { Text("Ordenar: Último realizado") },
                        onClick = {
                            filtroActivo = FiltroMantenimiento.RECIENTE; menuExpandido = false
                        })
                    DropdownMenuItem(
                        text = { Text("Fecha: Último Mes") },
                        onClick = {
                            filtroActivo = FiltroMantenimiento.ESTE_MES; menuExpandido = false
                        })
                    DropdownMenuItem(
                        text = { Text("Fecha: Última Semana") },
                        onClick = {
                            filtroActivo = FiltroMantenimiento.ESTA_SEMANA; menuExpandido = false
                        })
                }
            }
        }

        if (mantenimientosFiltrados.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay registros que coincidan con el filtro", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(
                    top = 8.dp,
                    start = 0.dp,
                    end = 0.dp,
                    bottom = 88.dp
                )
            ) {
                items(items = mantenimientosFiltrados, key = { it.id }) { mantenimiento ->

                    val dismissState = rememberSwipeToDismissBoxState()

                    // Corrección: Usamos settledValue de forma definitiva al soltar el dedo
                    LaunchedEffect(dismissState.settledValue) {
                        if (dismissState.settledValue == SwipeToDismissBoxValue.EndToStart) {
                            viewModel.eliminarMantenimiento(mantenimiento)
                            onMantenimientoEliminado("Mantenimiento eliminado")
                        }
                    }

                    // Se evalúa la dirección del gesto de forma externa e impecable
                    val estaDeslizandoActivamente = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
                    val cruzoUmbralMover = dismissState.progress >= 0.5f
                    val mostrarRojoSolido = estaDeslizandoActivamente && cruzoUmbralMover

                    val colorFondoAnimado by animateColorAsState(
                        targetValue = if (mostrarRojoSolido) MaterialTheme.colorScheme.error else Color.Transparent,
                        label = "colorFondoEliminar"
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colorFondoAnimado),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                if (mostrarRojoSolido) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar Registro",
                                        tint = Color.White,
                                        modifier = Modifier.padding(end = 24.dp)
                                    )
                                }
                            }
                        }
                    ) {
                        Box(modifier = Modifier.animateItem()) {
                            MantenimientoItem(
                                mantenimiento = mantenimiento,
                                isExpanded = idTarjetaExpandida == mantenimiento.id,
                                onExpandClick = {
                                    idTarjetaExpandida =
                                        if (idTarjetaExpandida == mantenimiento.id) null else mantenimiento.id
                                },
                                onUpdateMantenimiento = { mantenimientoActualizado ->
                                    viewModel.actualizarMantenimiento(mantenimientoActualizado)
                                    onMantenimientoGuardado("Cambios guardados con éxito ✅")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GastoCombustibleList(viewModel: VehiculoViewModel) {
    val gastos by viewModel.gastosDelVehiculo.collectAsState()
    Text("Lista de gastos de combustible: ${gastos.size}")
}
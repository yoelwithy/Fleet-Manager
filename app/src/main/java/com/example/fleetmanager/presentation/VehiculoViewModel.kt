package com.example.fleetmanager.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleetmanager.data.GastoCombustibleEntity
import com.example.fleetmanager.data.MantenimientoEntity
import com.example.fleetmanager.data.VehiculoEntity
import com.example.fleetmanager.data.ConfiguracionTanqueEntity
import com.example.fleetmanager.data.DolarApiClient
import com.example.fleetmanager.domain.VehiculoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext


@HiltViewModel
class VehiculoViewModel @Inject constructor(
    private val repository: VehiculoRepository
) : ViewModel() {
    // Aquí convertimos el flujo de datos en un estado que la UI puede observar
    var searchQuery by mutableStateOf("")
    var estadosFiltrados by mutableStateOf(EstadoVehiculo.entries.map { it.label }.toSet())
    var criterioOrden by mutableStateOf("Año") // "Marca" o "Año"

    private val _eventoSackbar = MutableSharedFlow<String>()
    val eventoSnackbar = _eventoSackbar.asSharedFlow()

    val vehiculos: StateFlow<List<VehiculoEntity>> = repository.obtenerVehiculos("")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun agregarVehiculo(vehiculo: VehiculoEntity) {
        viewModelScope.launch {
            repository.agregarVehiculo(vehiculo)
        }
    }
    fun eliminarVehiculo(vehiculo: VehiculoEntity) {
        viewModelScope.launch {
            repository.eliminarVehiculo(vehiculo)
        }
    }
    fun actualizarVehiculo(vehiculo: VehiculoEntity) {
        viewModelScope.launch {
            repository.agregarVehiculo(vehiculo) // Room interpreta esto como un update si el ID (placa) ya existe
        }
    }

    val vehiculosFiltrados = combine(
        vehiculos,
        snapshotFlow { searchQuery },
        snapshotFlow { estadosFiltrados },
        snapshotFlow { criterioOrden }
    ) { lista, query, filtros, orden ->
        lista.filter { v ->
            (v.placa.contains(query, ignoreCase = true) ||
                    (v.nombre?.contains(query, ignoreCase = true) == true) ||
                    v.modelo.contains(query, ignoreCase = true)) &&
                    filtros.contains(v.estado)
        }.sortedWith(
            if (orden == "Marca") compareBy { it.modelo }
            else compareByDescending { it.anio.toIntOrNull() ?: 0 }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleEstado(estado: String) {
        estadosFiltrados = if (estadosFiltrados.contains(estado)) {
            estadosFiltrados - estado // Quita el estado
        } else {
            estadosFiltrados + estado // Añade el estado
        }
    }

    init {
        viewModelScope.launch {
            repository.agregarVehiculo(
                VehiculoEntity("AAA-000", "Toyota", "2000","Sedan", nombre = "Yaris")
            )
        }
    }
    private val _placaSeleccionada = MutableStateFlow<String?>(null)
    val placaVehiculoSeleccionada: StateFlow<String?> = _placaSeleccionada.asStateFlow()


    //Tanque configuraciones

    @OptIn(ExperimentalCoroutinesApi::class)
    val configuracionTanqueActual: StateFlow<ConfiguracionTanqueEntity?> = _placaSeleccionada
        .flatMapLatest { placa ->
            if (placa != null) {
                repository.obtenerConfiguracionTanque(placa)
            } else {
                flowOf(null)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun guardarConfiguracionTanque(
        placa: String,
        capacidadMaxima: Float,
        costoPorLitro: Float,
        porcentajeActual: Float
    ) {
        _placaSeleccionada.value = placa

        viewModelScope.launch(Dispatchers.IO) {
            val nuevaConfiguracion = ConfiguracionTanqueEntity(
                vehiculoPlaca = placa,
                capacidadMaxima = capacidadMaxima,
                costoPorLitro = costoPorLitro,
                porcentajeActual = porcentajeActual
            )
            repository.guardarConfiguracionTanque(nuevaConfiguracion)

            _eventoSackbar.emit("Tanque agregado correctamente ⛽")
        }
    }

    // Historial de mantenimientos del vehículo actual
    val mantenimientosDelVehiculo = _placaSeleccionada.flatMapLatest { placa ->
        if (placa != null) repository.obtenerMantenimientos(placa)
        else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Registro de gastos de combustible del vehículo actual
    val gastosDelVehiculo = _placaSeleccionada.flatMapLatest { placa ->
        if (placa != null) repository.obtenerGastosCombustible(placa)
        else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Método para cargar datos al entrar a la pantalla de detalles
    fun seleccionarVehiculo(placa: String) {
        _placaSeleccionada.value = placa
    }

    val vehiculoSeleccionado = _placaSeleccionada.flatMapLatest { placa ->
        if (placa != null) {
            // Obtenemos el flujo de todos los vehículos y filtramos el que coincide con la placa
            repository.obtenerVehiculos(placa).map { lista ->
                lista.find { it.placa == placa }
            }
        } else {
            flowOf(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun agregarFotoAlVehiculo(context: android.content.Context, placa: String, nuevaRutaFoto: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Tomamos el valor actual directamente del StateFlow en memoria
            val vehiculoActual = vehiculoSeleccionado.value

            if (vehiculoActual != null) {
                // 2. Unimos las fotos existentes con la nueva de forma limpia
                val listaFotos = vehiculoActual.fotos.split(",").filter { it.isNotEmpty() }.toMutableList()
                listaFotos.add(nuevaRutaFoto)

                // 3. Copiamos y actualizamos en Room
                val vehiculoActualizado = vehiculoActual.copy(fotos = listaFotos.joinToString(","))
                repository.agregarVehiculo(vehiculoActualizado)

                // 4. FEEDBACK REAL: Cuando Room termina de guardar, lanzamos el Toast en el Main Thread
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(
                        context,
                        "Imagen cargada con éxito ✅",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    var tasaBcvActual by mutableFloatStateOf(36.5f) // Valor por defecto
        private set

    fun obtenerTasaBcvReal() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val respuesta = DolarApiClient.api.getDolarOficial()
                if (respuesta.promedio > 0f) {
                    withContext(Dispatchers.Main) {
                        tasaBcvActual = respuesta.promedio
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // En caso de estar sin internet o un fallo en la API,
                // mantiene el valor por defecto en fallback de forma transparente
            }
        }
    }

    // Métodos para agregar datos desde la UI
    fun agregarMantenimiento(mantenimiento: MantenimientoEntity) {
        viewModelScope.launch { repository.agregarMantenimiento(mantenimiento) }
    }

    fun eliminarMantenimiento(mantenimiento: MantenimientoEntity) {
        viewModelScope.launch { repository.eliminarMantenimiento(mantenimiento) }
    }

    fun actualizarMantenimiento(mantenimiento: MantenimientoEntity) {
        viewModelScope.launch { repository.actualizarMantenimiento(mantenimiento) }
    }

    fun agregarGastoCombustible(gasto: GastoCombustibleEntity) {
        viewModelScope.launch { repository.agregarGastoCombustible(gasto) }
    }

    fun eliminarGastoCombustible(gasto: GastoCombustibleEntity) {
        viewModelScope.launch { repository.eliminarGastoCombustible(gasto) }
    }

    fun actualizarGastoCombustible(gasto: GastoCombustibleEntity) {
        viewModelScope.launch { repository.actualizarGastoCombustible(gasto) }
    }

}
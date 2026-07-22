package com.example.fleetmanager.service

import android.app.ActivityManager
import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.*
import androidx.core.app.NotificationCompat
import com.example.fleetmanager.MainActivity
import com.example.fleetmanager.R
import com.example.fleetmanager.data.EstacionesCoro
import com.google.android.gms.location.*
import android.media.RingtoneManager

class GpsTrackingService : Service() {

    companion object {
        const val CHANNEL_ID = "gps_tracking_channel"

        const val ALERT_CHANNEL_ID = "gps_alert_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        var placaVehiculoRastreado: String? = null
            private set
    }

    fun isRunning(context: Context): Boolean {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (GpsTrackingService::class.java.name == service.service.className) {
                return true
            }
        }
        return false
    }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private var ultimaUbicacion: Location? = null
    private var distanciaTotalRecorridaMetros = 0f

    // Control de tiempo en Estación de Servicio
    private var handlerEstacion = Handler(Looper.getMainLooper())
    private var runnableEstacion: Runnable? = null
    private var estaEnEstacionActualmente = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        crearCanalDeNotificacion()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        configurarLectorGps()
    }

    private var vehiculoActivoPlaca: String? = null
    private var vehiculoActivoNombre: String? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                vehiculoActivoPlaca = intent.getStringExtra("PLACA_VEHICULO")
                vehiculoActivoNombre = intent.getStringExtra("NOMBRE_VEHICULO") ?: vehiculoActivoPlaca ?: "Vehículo"
                placaVehiculoRastreado = vehiculoActivoPlaca

                val tituloNotificacion = "Telemetría activa ⛽ ($vehiculoActivoNombre)"
                val textoNotificacion = "Calculando recorrido y consumo para $vehiculoActivoPlaca..."
                val notification = construirNotificacion(tituloNotificacion, textoNotificacion)
                startForeground(NOTIFICATION_ID, notification)
                iniciarLecturaGps()
            }
            ACTION_STOP -> {
                placaVehiculoRastreado = null
                detenerLecturaGps()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun configurarLectorGps() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (location in result.locations) {
                    procesarNuevaUbicacion(location)
                }
            }
        }
    }

    private fun procesarNuevaUbicacion(nuevaUbicacion: Location) {
        ultimaUbicacion?.let { anterior ->
            val distancia = anterior.distanceTo(nuevaUbicacion)
            if (distancia > 3f) {
                distanciaTotalRecorridaMetros += distancia
            }
        }
        ultimaUbicacion = nuevaUbicacion

        // Radio ampliado a 150 metros para asegurar detección en estaciones reales de Coro
        val radioDeteccionMetros = 120f

        // 2. Verificar proximidad a Estaciones de Servicio en Coro
        val estacionCercana = EstacionesCoro.lista.find { estacion ->
            val resultadoDistancia = FloatArray(1)
            Location.distanceBetween(
                nuevaUbicacion.latitude, nuevaUbicacion.longitude,
                estacion.latitud, estacion.longitud,
                resultadoDistancia
            )
            resultadoDistancia[0] <= radioDeteccionMetros
        }

        if (estacionCercana != null && nuevaUbicacion.speed < 2.8f) {
            if (!estaEnEstacionActualmente) {
                estaEnEstacionActualmente = true
                iniciarTemporizador2Minutos(estacionCercana.nombre)
            }
        } else {
            estaEnEstacionActualmente = false
            cancelarTemporizadorEstacion()
        }

    }

    private fun iniciarTemporizador2Minutos(nombreEstacion: String) {
        cancelarTemporizadorEstacion()
        runnableEstacion = Runnable {
            lanzarNotificacionSurtido(nombreEstacion)
        }
        // 4 minutos = 240,000 milisegundos (puedes bajarlo a 30000ms para probarlo en el emulador)
        handlerEstacion.postDelayed(runnableEstacion!!, 50_000L)
    }

    private fun cancelarTemporizadorEstacion() {
        runnableEstacion?.let { handlerEstacion.removeCallbacks(it) }
    }

    private fun lanzarNotificacionSurtido(nombreEstacion: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpenIntent = PendingIntent.getActivity(
            this, 0, openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val sonidoUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificacionPrompt = NotificationCompat.Builder(this, ALERT_CHANNEL_ID) // Usa ALERT_CHANNEL_ID
            .setContentTitle("¿Llenaste el tanque en $nombreEstacion? ⛽")
            .setContentText("Detectamos una parada de +2 min. Toca para registrar tu recarga.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(sonidoUri) // Activa el tono
            .setVibrate(longArrayOf(0, 500, 200, 500)) // Activa la vibración
            .setContentIntent(pendingOpenIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2002, notificacionPrompt)
    }

    @Suppress("MissingPermission")
    private fun iniciarLecturaGps() {
        try {
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 4000L
            ).setMinUpdateIntervalMillis(2000L).build()

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun detenerLecturaGps() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
        cancelarTemporizadorEstacion()
    }

    private fun construirNotificacion(titulo: String, texto: String): Notification {
        // PendingIntent para abrir la app al tocar el cuerpo de la notificación
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpenIntent = PendingIntent.getActivity(
            this, 0, openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // PendingIntent para el botón de detener
        val stopIntent = Intent(this, GpsTrackingService::class.java).apply {
            action = ACTION_STOP
        }
        val pendingStopIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingOpenIntent) // <-- Al tocar la notificación abre la app
            .setOngoing(true)
            .addAction(0, "Detener GPS", pendingStopIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun crearCanalDeNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 1. Canal silencioso para el servicio en 2do plano (Tracking)
            val channelSilencioso = NotificationChannel(
                CHANNEL_ID,
                "Seguimiento GPS de Flota",
                NotificationManager.IMPORTANCE_LOW // LOW para que no suene ni estorbe
            )

            // 2. Canal ruidoso de alta prioridad para la recarga de gasolina
            val channelAlertas = NotificationChannel(
                ALERT_CHANNEL_ID,
                "Alertas de Combustible",
                NotificationManager.IMPORTANCE_HIGH // HIGH para que suene y salga en pantalla
            ).apply {
                description = "Avisos al detenerse en una estación de servicio"
            }

            notificationManager.createNotificationChannel(channelSilencioso)
            notificationManager.createNotificationChannel(channelAlertas)
        }
    }
}

fun isGpsServiceRunning(context: Context): Boolean {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    @Suppress("DEPRECATION")
    for (service in manager.getRunningServices(Int.MAX_VALUE)) {
        if (GpsTrackingService::class.java.name == service.service.className) {
            return true
        }
    }
    return false
}
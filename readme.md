# 🚗 Fleet Manager — Android App

**Fleet Manager** es mi primer proyecto realizado en kotlin y utilizando Jetpack Compose, para ello utilice
diversas librerías y herramientas de google como Room para las base de datos locales y hilt para la inyeccion 
de dependencias (mas adelante estan detalladas todas las herramientas). La verdad ha sido toda una aventura
este primer desarrollo de app, he intentado sobre todo cubrir aspectos fundamentales que me interesaran para llevar a cabo 
esta app. En Fleet Manager puedes registrar diversos vehículos por placa, modelo, alias y capacidad de tanque, 
una vez registrados puedes administrar tanto la cantidad de combustible que agregas (con un panel en vivo) como los mantenimientos que 
realizas a traves de diferentes pestañas, he agregado un modulo de tracking en segundo plano que te ayuda a tener un aproximado (Solo estimacion)
de cuanto es tu consumo por kilometro y ademas la app detecta los puntos de estaciones de servicio de la ciudad (Coro, edo falcon) y genera
una notificacion para que recuerdes registrar tu carga de combustible, lamentablemente esta funcionalidad solo esta disponible para mi localidad
ya que agregue los puntos de E/S de coro a nivel de hardcode para no tener que meterme de lleno con el geofencing de google.


---

## Características Principales

* **Gestión de Vehículos:** Registro, edición y control individual por vehículo (placa, modelo, alias, capacidad de tanque).
* **Tracking GPS en Segundo Plano:** Servicio de primer plano (`ForegroundService`) para rastrear distancia recorrida y estimación de consumo de combustible.
* **Control de Combustible:**
    * Diálogo interactivo con slider adaptativo según la capacidad disponible del tanque.
    * Conversión automática a Bolívares (BS) usando la Tasa Oficial del Banco Central de Venezuela (BCV).
* **Historial de Cargas:** Registro detallado de los últimos 10 mantenimientos/cargas de combustible con cálculo acumulado de gastos en USD.
* **Notificaciones Interactivas:** Notificación permanente del servicio GPS con acceso directo a la vista de recarga.

---

## 🛠️ Tecnologías y Librerías Utilizadas

* **Lenguaje:** Kotlin
* **UI:** Jetpack Compose (Material Design 3)
* **Arquitectura:** MVVM (Model-View-ViewModel) 
* **Librerías:** Local: Room Database (Coroutines + Flow)
* **Networking:** Retrofit2 + Moshi (Integración con DolarApi, unicamente para hacer un GET)
* **Servicios de Ubicación:** Google Play Services Fused Location Provider Client
* **Inyección de Dependencias / Asincronía:** Kotlin Coroutines + StateFlow

---

## 📱 Capturas de Pantalla

---

## 💻 Autor

Desarrollado por **Nino** — Apasionado por el desarrollo móvil y software architecture.
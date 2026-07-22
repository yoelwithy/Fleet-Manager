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

<img  height="450" alt="app_1" src="https://github.com/user-attachments/assets/a7955ec0-f125-4f88-85db-ef5d20687b6a" />
<img  height="450" alt="app_10" src="https://github.com/user-attachments/assets/bf440495-e062-4ed3-87e2-c91144ec9f45" />
<img  height="450" alt="app_9" src="https://github.com/user-attachments/assets/a05ac6ac-4e55-42fc-9afa-a999681a4a05" />
<img  height="450" alt="app_8" src="https://github.com/user-attachments/assets/40c76f69-d065-4be8-94e7-b549231e5882" />
<img  height="450" alt="app_7" src="https://github.com/user-attachments/assets/5df5d7a9-3470-4531-b79d-c220105be4d1" />
<img  height="450" alt="app_6" src="https://github.com/user-attachments/assets/51a7dcee-5e17-4697-8421-afed2eef4663" />
<img  height="450" alt="app_5" src="https://github.com/user-attachments/assets/ecd6398f-4d94-496f-a72f-45c06ff2409c" />
<img  height="450" alt="app_4" src="https://github.com/user-attachments/assets/a83d6d2b-38de-46ca-8066-8e3ec8144670" />
<img  height="450" alt="app_3" src="https://github.com/user-attachments/assets/1bd78a10-a574-4c0b-8bf2-458b58c312fb" />
<img  height="450" alt="app_2" src="https://github.com/user-attachments/assets/78f29336-2fd0-4d5c-9ddb-fa736b3b10f9" />
<img  height="450" alt="app_15" src="https://github.com/user-attachments/assets/3363c857-b91d-412e-9c7f-a19fac447cc9" />
<img  height="450" alt="app_14" src="https://github.com/user-attachments/assets/8d2592a9-c14d-460f-9a8b-3458e9fee430" />
<img height="450" alt="app_13" src="https://github.com/user-attachments/assets/ae841ed0-98da-4242-863f-0a16cafc5ae9" />
<img  height="450" alt="app_12" src="https://github.com/user-attachments/assets/929b7065-3c64-4c35-87ca-5c786c3332b2" />
<img  height="450" alt="app_11" src="https://github.com/user-attachments/assets/dd9b23ca-3768-4cf4-a64b-5fe440fbc93e" />

**Sketches en Excalidraw para tener una referencia de lo que queria**
<img  height="636" alt="sketches" src="https://github.com/user-attachments/assets/e4c9c95c-ac01-4a93-9b99-2e78d3a9ea8e" />


---

## 💻 Autor

Desarrollado por Yoelwithy — Apasionado por el desarrollo móvil y software.

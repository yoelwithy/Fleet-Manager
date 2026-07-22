package com.example.fleetmanager.presentation

enum class EstadoVehiculo(val label: String) {
    TALLER("Taller"),
    TRABAJANDO("Trabajando"),
    DEPOSITO("Depósito"),
    ACTIVO("Activo"),
    INACTIVO("Inactivo");

    companion object {
        fun fromString(nombre: String?) = values().find { it.label == nombre } ?: INACTIVO
    }
}
package com.example.fleetmanager.data

data class EstacionServicio(
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val radioMetros: Float = 60f // Radio de alcance en metros
)

object EstacionesCoro {
    val lista = listOf(
        EstacionServicio("E/S PDVSA Trebol Perdigon", 11.420608, -69.650831),
        EstacionServicio("E/S Manaure", 11.41182596594235, -69.66597507507916),
        EstacionServicio("E/S El Empor", 11.389283, -69.666581),
        EstacionServicio("E/S PDV El Oasis", 11.412784, -69.665070),
        EstacionServicio("E/S PDV Los Médanos", 11.414393, -69.666400),
        EstacionServicio("E/ PDV Lara", 11.423555994288453, -69.66959614406794)

    )
}
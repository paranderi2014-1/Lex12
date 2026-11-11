package com.example.data.model

data class CsjExpediente(
    val id: String,
    val numeroExpediente: String,
    val caratula: String,
    val juzgado: String,
    val secretaria: String,
    val fuero: String, // "Civil y Comercial", "Laboral", "Penal", "Niñez y Adolescencia"
    val estadoProcesal: String, // "En trámite", "Autos para Sentencia", "Etapa Probatoria", "Intimación y Embargo", "Traslado de Excepciones"
    val ultimaResolucion: String,
    val fechaUltimaActuacion: String,
    val diasParaVencimientoPlazo: Int? = null,
    val alertaPlazo: String? = null,
    val analisisIaRecomendado: String
)

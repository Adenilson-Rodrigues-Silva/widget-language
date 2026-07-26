package com.englshwidget.workers

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WordEntry(
    val palavra: String,
    val classe_gramatical: String,
    val pronuncia: String,
    @SerialName("significado_portugues") val significadoPT: String? = null,
    @SerialName("significado_ingles") val significadoEN: String? = null,
    val exemplo: String
)

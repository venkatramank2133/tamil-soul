package com.example.data

import kotlinx.serialization.Serializable

@Serializable
data class EmergencyMessage(
    val id: String,
    val text: String,
    val timestampMillis: Long
)

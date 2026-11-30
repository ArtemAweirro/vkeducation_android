package com.practicum.vkeducation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ListAppDestination

@Serializable
data class AppDetailsDestination(
    val appId: String
)

package com.practicum.vkeducation.domain.repository

import com.practicum.vkeducation.domain.appdetails.AppDetails
import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun toggleWishlist(id: String)
    suspend fun fetchAppDetails(id: String)
}

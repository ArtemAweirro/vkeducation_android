package com.practicum.vkeducation.data.repository

import com.practicum.vkeducation.data.dao.AppDetailsDao
import com.practicum.vkeducation.data.datasource.AppListLocalDataSource
import com.practicum.vkeducation.data.mapper.parseCategory
import com.practicum.vkeducation.data.mapper.toDomain
import com.practicum.vkeducation.data.mapper.toEntity
import com.practicum.vkeducation.data.network.ApiService
import com.practicum.vkeducation.domain.appdetails.AppDetails
import com.practicum.vkeducation.domain.appdetails.Category
import com.practicum.vkeducation.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppDetailsRepositoryImpl @Inject constructor(
    private val appDetailsDao: AppDetailsDao,
    private val apiService: ApiService,
    private val localDataSource: AppListLocalDataSource,
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppDetails> {
        return appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map { it.toDomain() }
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }

    override suspend fun fetchAppDetails(id: String) {
        val existingEntity = appDetailsDao.getAppDetails(id).firstOrNull()
        val isInWishlist = existingEntity?.isInWishlist ?: false

        runCatching {
            apiService.getAppDetails(id)
        }.onSuccess { dto ->
            appDetailsDao.insertAppDetails(dto.toEntity(isInWishlist = isInWishlist))
        }.onFailure {
            if (existingEntity == null) {
                val fallback = createFallbackDetails(id, isInWishlist)
                appDetailsDao.insertAppDetails(fallback.toEntity())
            }
        }
    }

    private fun createFallbackDetails(id: String, isInWishlist: Boolean): AppDetails {
        val localApp = localDataSource.getAppList().firstOrNull { it.id == id }
        val name = localApp?.name ?: "Приложение $id"
        val description = localApp?.description ?: "Подробное описание приложения $id"
        val iconUrl = localApp?.iconUrl ?: "https://static.rustore.ru/imgproxy/APsbtHxkVa4MZ0DXjnIkSwFQ_KVIcqHK9o3gHY6pvOQ/preset:web_app_icon_62/plain/https://static.rustore.ru/apk/393868735/content/ICON/3f605e3e-f5b3-434c-af4d-77bc5f38820e.png@webp"
        val categoryStr = localApp?.category ?: "APP"
        val category = parseCategory(categoryStr)

        val developer = when {
            name.contains("VK") -> "VK"
            name.contains("Mail.ru") -> "Mail.ru"
            else -> "VK Play"
        }

        return AppDetails(
            id = id,
            name = name,
            developer = developer,
            category = category,
            ageRating = if (category == Category.GAME) 12 else 0,
            size = 45.5f,
            screenshotUrlList = listOf(
                "https://static.rustore.ru/imgproxy/-y8kd-4B6MQ-1OKbAbnoAIMZAzvoMMG9dSiHMpFaTBc/preset:web_scr_lnd_335/plain/https://static.rustore.ru/apk/393868735/content/SCREENSHOT/dfd33017-e90d-4990-aa8c-6f159d546788.jpg@webp",
                "https://static.rustore.ru/imgproxy/dZCvNtRKKFpzOmGlTxLszUPmwi661IhXynYZGsJQvLw/preset:web_scr_lnd_335/plain/https://static.rustore.ru/apk/393868735/content/SCREENSHOT/60ec4cbc-dcf6-4e69-aa6f-cc2da7de1af6.jpg@webp",
                "https://static.rustore.ru/imgproxy/g5whSI1uNqaL2TUO7TFfM8M63vXpWXNCm2vlX4Ahvc4/preset:web_scr_lnd_335/plain/https://static.rustore.ru/apk/393868735/content/SCREENSHOT/c2dde8bc-c4ab-482a-80a5-2789149f598d.jpg@webp"
            ),
            iconUrl = iconUrl,
            description = description,
            isInWishlist = isInWishlist,
        )
    }
}

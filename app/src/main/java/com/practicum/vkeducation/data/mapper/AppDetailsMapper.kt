package com.practicum.vkeducation.data.mapper

import com.practicum.vkeducation.data.dto.AppDetailsDto
import com.practicum.vkeducation.data.entity.AppDetailsEntity
import com.practicum.vkeducation.domain.appdetails.AppDetails
import com.practicum.vkeducation.domain.appdetails.Category

fun AppDetailsEntity.toDomain(): AppDetails {
    return AppDetails(
        id = id,
        name = name,
        developer = developer,
        category = parseCategory(category),
        ageRating = ageRating,
        size = size,
        iconUrl = iconUrl,
        screenshotUrlList = screenshotUrlList,
        description = description,
        isInWishlist = isInWishlist,
    )
}

fun AppDetails.toEntity(): AppDetailsEntity {
    return AppDetailsEntity(
        id = id,
        name = name,
        developer = developer,
        category = category.name,
        ageRating = ageRating,
        size = size,
        iconUrl = iconUrl,
        screenshotUrlList = screenshotUrlList ?: emptyList(),
        description = description,
        isInWishlist = isInWishlist,
    )
}

fun AppDetailsDto.toDomain(isInWishlist: Boolean = false): AppDetails {
    return AppDetails(
        id = id,
        name = name,
        developer = developer,
        category = parseCategory(category),
        ageRating = ageRating,
        size = size,
        iconUrl = iconUrl,
        screenshotUrlList = screenshotUrlList,
        description = description,
        isInWishlist = isInWishlist,
    )
}

fun AppDetailsDto.toEntity(isInWishlist: Boolean = false): AppDetailsEntity {
    return AppDetailsEntity(
        id = id,
        name = name,
        developer = developer,
        category = category,
        ageRating = ageRating,
        size = size,
        iconUrl = iconUrl,
        screenshotUrlList = screenshotUrlList ?: emptyList(),
        description = description,
        isInWishlist = isInWishlist,
    )
}

fun parseCategory(categoryName: String): Category {
    runCatching { Category.valueOf(categoryName.uppercase()) }.getOrNull()?.let { return it }

    return when (categoryName.trim()) {
        "Приложения" -> Category.APP
        "Игры" -> Category.GAME
        "Производительность" -> Category.PRODUCTIVITY
        "Социальные сети" -> Category.SOCIAL
        "Образование" -> Category.EDUCATION
        "Развлечения" -> Category.ENTERTAINMENT
        "Музыка" -> Category.MUSIC
        "Видео" -> Category.VIDEO
        "Фотография" -> Category.PHOTOGRAPHY
        "Здоровье и фитнес", "Здоровье" -> Category.HEALTH
        "Спорт" -> Category.SPORTS
        "Новости" -> Category.NEWS
        "Книги" -> Category.BOOKS
        "Бизнес" -> Category.BUSINESS
        "Финансы" -> Category.FINANCE
        "Путешествия" -> Category.TRAVEL
        "Карты" -> Category.MAPS
        "Еда и напитки", "Еда" -> Category.FOOD
        "Покупки" -> Category.SHOPPING
        "Утилиты" -> Category.UTILITIES
        else -> Category.APP
    }
}

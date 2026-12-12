package com.practicum.vkeducation.data.mapper

import com.practicum.vkeducation.data.dto.AppSummaryDto
import com.practicum.vkeducation.domain.appdetails.AppSummary

fun AppSummaryDto.toDomain(): AppSummary {
    return AppSummary(
        id = id,
        name = name,
        iconUrl = iconUrl,
        description = description,
        category = parseCategory(category)
    )
}

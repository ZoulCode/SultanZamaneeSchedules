package com.sultanzamanee.schedules.data.mapper

import com.sultanzamanee.schedules.data.local.EventEntity
import com.sultanzamanee.schedules.data.local.ScheduleEntity
import com.sultanzamanee.schedules.domain.model.EventCategory
import com.sultanzamanee.schedules.domain.model.Schedule
import com.sultanzamanee.schedules.domain.model.ScheduleEvent

fun ScheduleEntity.toDomain() = Schedule(id = id, name = name)

fun EventEntity.toDomain() = ScheduleEvent(
    id = id,
    scheduleId = scheduleId,
    title = title,
    daysMask = daysMask,
    startMinutes = startMinutes,
    endMinutes = endMinutes,
    category = EventCategory.fromKey(category),
    reminderMinutes = reminderMinutes
)

fun ScheduleEvent.toEntity() = EventEntity(
    id = id,
    scheduleId = scheduleId,
    title = title,
    daysMask = daysMask,
    startMinutes = startMinutes,
    endMinutes = endMinutes,
    category = category.key,
    reminderMinutes = reminderMinutes
)

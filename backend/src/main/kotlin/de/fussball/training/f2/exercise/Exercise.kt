package de.fussball.training.f2.exercise

import java.util.UUID

data class Exercise(
    val id: UUID,
    val title: String,
    val description: String?,
    val setup: String?,
    val coaching: String?,
    val durationMinutes: Int?,
    val category: ExerciseCategory,
    val tags: List<String> = emptyList()
)
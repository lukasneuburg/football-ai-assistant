package de.fussball.training.f2.training

import de.fussball.training.f2.exercise.Exercise
import java.time.LocalDate
import java.util.UUID

data class TrainingDetails(
    val id: UUID,
    val date: LocalDate,
    val title: String?,
    val notes: String?,
    val exercises: List<TrainingExerciseDetails>
)

data class TrainingExerciseDetails(
    val position: Int,
    val notes: String?,
    val exercise: Exercise
)
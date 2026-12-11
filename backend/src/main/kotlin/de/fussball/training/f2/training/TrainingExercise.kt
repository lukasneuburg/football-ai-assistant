package de.fussball.training.f2.training

import de.fussball.training.f2.exercise.Exercise
import java.util.UUID

data class TrainingExercise(
    val trainingId: UUID,
    val exerciseId: UUID,
    val position: Int,
    val notes: String?,
    val exercise: Exercise? = null
)
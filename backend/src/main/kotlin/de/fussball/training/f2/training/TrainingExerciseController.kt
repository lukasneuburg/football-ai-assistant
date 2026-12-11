package de.fussball.training.f2.training

import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/trainings/{trainingId}/exercises")
class TrainingExerciseController(
    private val service: TrainingExerciseService
) {

    @GetMapping
    fun findExercises(
        @PathVariable trainingId: UUID
    ): List<TrainingExercise> =
        service.findByTrainingId(trainingId)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun addExercise(
        @PathVariable trainingId: UUID,
        @Valid @RequestBody request: AddExerciseRequest
    ): TrainingExercise =
        service.addExercise(
            trainingId = trainingId,
            exerciseId = request.exerciseId,
            position = request.position,
            notes = request.notes
        )

    @PutMapping("/{exerciseId}")
    fun updateExercise(
        @PathVariable trainingId: UUID,
        @PathVariable exerciseId: UUID,
        @Valid @RequestBody request: UpdateTrainingExerciseRequest
    ): TrainingExercise =
        service.moveExercise(
            trainingId = trainingId,
            exerciseId = exerciseId,
            newPosition = request.position,
            notes = request.notes
        )

    @DeleteMapping("/{exerciseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeExercise(
        @PathVariable trainingId: UUID,
        @PathVariable exerciseId: UUID
    ) {
        service.removeExercise(trainingId, exerciseId)
    }
}

data class AddExerciseRequest(
    @field:NotNull
    val exerciseId: UUID,

    @field:Min(1)
    val position: Int,

    val notes: String? = null
)

data class UpdateTrainingExerciseRequest(
    @field:Min(1)
    val position: Int,

    val notes: String? = null
)
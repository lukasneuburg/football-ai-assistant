package de.fussball.training.f2.training

import de.fussball.training.f2.exercise.ExerciseService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class TrainingExerciseService(
    private val trainingService: TrainingService,
    private val exerciseService: ExerciseService,
    private val repository: TrainingExerciseRepository
) {

    fun findByTrainingId(trainingId: UUID): List<TrainingExercise> {
        trainingService.findById(trainingId)
        return repository.findByTrainingId(trainingId)
    }

    @Transactional
    fun addExercise(
        trainingId: UUID,
        exerciseId: UUID,
        position: Int,
        notes: String?
    ): TrainingExercise {

        trainingService.findById(trainingId)
        exerciseService.findById(exerciseId)

        val count = repository.countByTrainingId(trainingId)

        require(position in 1..(count + 1)) {
            "Position must be between 1 and ${count + 1}"
        }

        repository.shiftPositionsUp(trainingId, position)

        return repository.save(
            TrainingExercise(
                trainingId = trainingId,
                exerciseId = exerciseId,
                position = position,
                notes = notes
            )
        )
    }

    @Transactional
    fun moveExercise(
        trainingId: UUID,
        exerciseId: UUID,
        newPosition: Int,
        notes: String?
    ): TrainingExercise {

        trainingService.findById(trainingId)
        exerciseService.findById(exerciseId)

        val currentPosition =
            repository.findPosition(trainingId, exerciseId)
                ?: throw TrainingNotFoundException(exerciseId)

        val count = repository.countByTrainingId(trainingId)

        require(newPosition in 1..count) {
            "Position must be between 1 and $count"
        }

        if (currentPosition < newPosition) {
            repository.shiftPositionsDown(
                trainingId,
                currentPosition,
                newPosition
            )
        } else if (currentPosition > newPosition) {
            repository.shiftPositionsUp(
                trainingId,
                newPosition,
                currentPosition
            )
        }

        repository.updatePosition(
            trainingId,
            exerciseId,
            newPosition
        )

        return repository.findByTrainingId(trainingId)
            .first { it.exerciseId == exerciseId }
    }

    @Transactional
    fun removeExercise(
        trainingId: UUID,
        exerciseId: UUID
    ) {
        trainingService.findById(trainingId)

        val currentPosition =
            repository.findPosition(trainingId, exerciseId)
                ?: return

        repository.delete(trainingId, exerciseId)

        repository.shiftPositionsDown(
            trainingId,
            currentPosition
        )
    }
}
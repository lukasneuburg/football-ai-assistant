package de.fussball.training.f2.training

import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

@Service
class TrainingService(
    private val repository: TrainingRepository,
    private val trainingExerciseRepository: TrainingExerciseRepository
) {

    fun findAll(): List<Training> =
        repository.findAll()

    fun findById(id: UUID): Training =
        repository.findById(id)
            ?: throw TrainingNotFoundException(id)

    fun create(
        date: LocalDate,
        title: String?,
        notes: String?
    ): Training {
        val training = Training(
            id = UUID.randomUUID(),
            date = date,
            title = title,
            notes = notes
        )

        return repository.save(training)
    }

    fun update(
        id: UUID,
        date: LocalDate,
        title: String?,
        notes: String?
    ): Training {
        findById(id)

        return repository.update(
            Training(
                id = id,
                date = date,
                title = title,
                notes = notes
            )
        )
    }

    fun delete(id: UUID) {
        findById(id)
        repository.delete(id)
    }

    fun findDetailsById(id: UUID): TrainingDetails {
        val training = findById(id)

        val exercises = trainingExerciseRepository
            .findByTrainingId(id)
            .map {
                TrainingExerciseDetails(
                    position = it.position,
                    notes = it.notes,
                    exercise = it.exercise!!
                )
            }

        return TrainingDetails(
            id = training.id,
            date = training.date,
            title = training.title,
            notes = training.notes,
            exercises = exercises
        )
    }
}

class TrainingNotFoundException(
    id: UUID
) : RuntimeException("Training not found: $id")
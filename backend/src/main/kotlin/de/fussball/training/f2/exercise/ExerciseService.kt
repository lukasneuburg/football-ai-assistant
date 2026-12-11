package de.fussball.training.f2.exercise

import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ExerciseService(
    private val repository: ExerciseRepository
) {

    fun search(
        search: String?,
        tag: String?,
        category: String?
    ): List<Exercise> =
        repository.search(search, tag, category)

    fun save(exercise: Exercise): Exercise =
        repository.save(exercise)

    fun update(exercise: Exercise): Exercise =
        repository.update(exercise)

    fun findAll(): List<Exercise> =
        repository.findAll()

    fun findById(id: UUID): Exercise =
        repository.findById(id)
            ?: throw ExerciseNotFoundException(id)

    fun create(
        title: String,
        description: String?,
        setup: String?,
        coaching: String?,
        durationMinutes: Int?,
        category: ExerciseCategory,
        tags: List<String>
    ): Exercise {
        val exercise = Exercise(
            id = UUID.randomUUID(),
            title = title,
            description = description,
            setup = setup,
            coaching = coaching,
            durationMinutes = durationMinutes,
            category = category,
            tags = tags
        )

        return repository.save(exercise)
    }

    fun update(
        id: UUID,
        title: String,
        description: String?,
        setup: String?,
        coaching: String?,
        durationMinutes: Int?,
        category: ExerciseCategory,
        tags: List<String>
    ): Exercise {
        findById(id)

        return repository.update(
            Exercise(
                id = id,
                title = title,
                description = description,
                setup = setup,
                coaching = coaching,
                durationMinutes = durationMinutes,
                category = category,
                tags = tags
            )
        )
    }

    fun delete(id: UUID) {
        findById(id)
        repository.delete(id)
    }
}

class ExerciseNotFoundException(
    id: UUID
) : RuntimeException("Exercise not found: $id")
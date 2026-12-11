package de.fussball.training.f2.exercise

import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/exercises")
class ExerciseController(
    private val service: ExerciseService
) {

    @GetMapping
    fun find(
        @RequestParam(required = false) search: String?,
        @RequestParam(required = false) tag: String?,
        @RequestParam(required = false) category: String?
    ): List<Exercise> =
        service.search(search, tag, category)

    @GetMapping("/{id}")
    fun findById(
        @PathVariable id: UUID
    ): Exercise? =
        service.findById(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: CreateExerciseRequest
    ): Exercise =
        service.create(
            title = request.title,
            description = request.description,
            setup = request.setup,
            coaching = request.coaching,
            durationMinutes = request.durationMinutes,
            category = request.category,
            tags = request.tags
        )

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateExerciseRequest
    ): Exercise =
        service.update(
            id = id,
            title = request.title,
            description = request.description,
            setup = request.setup,
            coaching = request.coaching,
            durationMinutes = request.durationMinutes,
            category = request.category,
            tags = request.tags
        )

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable id: UUID
    ) {
        service.delete(id)
    }
}

data class CreateExerciseRequest(
    @field:NotBlank
    val title: String,

    val description: String? = null,

    val setup: String? = null,

    val coaching: String? = null,

    @field:Min(1)
    val durationMinutes: Int? = null,

    @field:NotNull
    val category: ExerciseCategory,

    val tags: List<String> = emptyList()
)

data class UpdateExerciseRequest(
    @field:NotBlank
    val title: String,

    val description: String? = null,

    val setup: String? = null,

    val coaching: String? = null,

    @field:Min(1)
    val durationMinutes: Int? = null,

    @field:NotNull
    val category: ExerciseCategory,

    val tags: List<String> = emptyList()
)
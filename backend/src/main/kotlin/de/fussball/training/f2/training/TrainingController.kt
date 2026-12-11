package de.fussball.training.f2.training

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/trainings")
class TrainingController(
    private val service: TrainingService
) {

    @GetMapping
    fun findAll(): List<Training> =
        service.findAll()

    @GetMapping("/{id}")
    fun findById(
        @PathVariable id: UUID
    ): TrainingDetails =
        service.findDetailsById(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: CreateTrainingRequest
    ): Training =
        service.create(
            date = request.date,
            title = request.title,
            notes = request.notes
        )

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateTrainingRequest
    ): Training =
        service.update(
            id = id,
            date = request.date,
            title = request.title,
            notes = request.notes
        )

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable id: UUID
    ) {
        service.delete(id)
    }
}

data class CreateTrainingRequest(
    @field:NotNull
    val date: LocalDate,

    val title: String? = null,

    val notes: String? = null
)

data class UpdateTrainingRequest(
    @field:NotNull
    val date: LocalDate,

    val title: String? = null,

    val notes: String? = null
)
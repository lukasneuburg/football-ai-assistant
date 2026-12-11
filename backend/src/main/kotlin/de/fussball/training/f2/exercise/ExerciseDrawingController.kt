package de.fussball.training.f2.exercise

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/exercises/{exerciseId}/drawing")
class ExerciseDrawingController(
    private val repository: ExerciseDrawingRepository
) {

    @GetMapping
    fun getDrawing(
        @PathVariable exerciseId: UUID
    ): ResponseEntity<ExerciseDrawing> {

        val drawing = repository.findByExerciseId(exerciseId)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(drawing)
    }

    @PutMapping
    fun saveDrawing(
        @PathVariable exerciseId: UUID,
        @RequestBody request: ExerciseDrawingRequest
    ): ResponseEntity<Void> {

        repository.save(
            exerciseId = exerciseId,
            drawingJson = request.drawingJson
        )

        return ResponseEntity.noContent().build()
    }

    @DeleteMapping
    fun deleteDrawing(
        @PathVariable exerciseId: UUID
    ): ResponseEntity<Void> {

        repository.delete(exerciseId)

        return ResponseEntity.noContent().build()
    }
}
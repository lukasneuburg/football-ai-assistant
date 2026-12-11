package de.fussball.training.f2.training

import de.fussball.training.f2.exercise.ExerciseNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class TrainingExceptionHandler {

    @ExceptionHandler(TrainingNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(
        exception: TrainingNotFoundException
    ): Map<String, String> =
        mapOf(
            "error" to "NOT_FOUND",
            "message" to (exception.message ?: "Training not found")
        )

    @ExceptionHandler(ExerciseNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleExerciseNotFound(
        exception: ExerciseNotFoundException
    ): Map<String, String> =
        mapOf(
            "error" to "NOT_FOUND",
            "message" to (exception.message ?: "Exercise not found")
        )
}
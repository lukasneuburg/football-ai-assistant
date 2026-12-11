package de.fussball.training.f2.exercise

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ExerciseDrawingRepository(
    private val jdbcTemplate: JdbcTemplate
) {

    fun findByExerciseId(exerciseId: UUID): ExerciseDrawing? {
        return jdbcTemplate.query(
            """
            SELECT exercise_id, drawing_json
            FROM exercise_drawing
            WHERE exercise_id = ?
            """.trimIndent(),
            { rs, _ ->
                ExerciseDrawing(
                    exerciseId = UUID.fromString(rs.getString("exercise_id")),
                    drawingJson = rs.getString("drawing_json")
                )
            },
            exerciseId.toString()
        ).firstOrNull()
    }

    fun save(exerciseId: UUID, drawingJson: String) {
        jdbcTemplate.update(
            """
            INSERT INTO exercise_drawing (
                exercise_id,
                drawing_json
            )
            VALUES (?, ?)
            ON CONFLICT(exercise_id)
            DO UPDATE SET drawing_json = excluded.drawing_json
            """.trimIndent(),
            exerciseId.toString(),
            drawingJson
        )
    }

    fun delete(exerciseId: UUID) {
        jdbcTemplate.update(
            """
            DELETE FROM exercise_drawing
            WHERE exercise_id = ?
            """.trimIndent(),
            exerciseId.toString()
        )
    }
}
package de.fussball.training.f2.training

import de.fussball.training.f2.exercise.Exercise
import de.fussball.training.f2.exercise.ExerciseCategory
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

@Repository
class TrainingExerciseRepository(
    private val jdbcTemplate: JdbcTemplate
) {

    fun findByTrainingId(trainingId: UUID): List<TrainingExercise> =
        jdbcTemplate.query(
            """
            SELECT
                te.training_id,
                te.exercise_id,
                te.position,
                te.notes,
                e.title,
                e.description,
                e.setup,
                e.coaching,
                e.duration_minutes,
                e.category
            FROM training_exercise te
            JOIN exercise e ON e.id = te.exercise_id
            WHERE te.training_id = ?
            ORDER BY te.position
            """.trimIndent(),
            { rs, _ -> rs.toTrainingExercise() },
            trainingId.toString()
        )

    fun save(
        trainingExercise: TrainingExercise
    ): TrainingExercise {

        jdbcTemplate.update(
            """
            INSERT INTO training_exercise (
                training_id,
                exercise_id,
                position,
                notes
            )
            VALUES (?, ?, ?, ?)
            """.trimIndent(),
            trainingExercise.trainingId.toString(),
            trainingExercise.exerciseId.toString(),
            trainingExercise.position,
            trainingExercise.notes
        )

        return trainingExercise
    }

    fun delete(
        trainingId: UUID,
        exerciseId: UUID
    ) {
        jdbcTemplate.update(
            """
            DELETE FROM training_exercise
            WHERE training_id = ?
              AND exercise_id = ?
            """.trimIndent(),
            trainingId.toString(),
            exerciseId.toString()
        )
    }

    private fun ResultSet.toTrainingExercise(): TrainingExercise =
        TrainingExercise(
            trainingId = UUID.fromString(getString("training_id")),
            exerciseId = UUID.fromString(getString("exercise_id")),
            position = getInt("position"),
            notes = getString("notes"),
            exercise = Exercise(
                id = UUID.fromString(getString("exercise_id")),
                title = getString("title"),
                description = getString("description"),
                setup = getString("setup"),
                coaching = getString("coaching"),
                durationMinutes = getInt("duration_minutes").let {
                    if (wasNull()) null else it
                },
                category = ExerciseCategory.valueOf(
                    getString("category")
                )
            )
        )

    fun findPosition(
        trainingId: UUID,
        exerciseId: UUID
    ): Int? =
        jdbcTemplate.query(
            """
        SELECT position
        FROM training_exercise
        WHERE training_id = ?
          AND exercise_id = ?
        """.trimIndent(),
            { rs, _ -> rs.getInt("position") },
            trainingId.toString(),
            exerciseId.toString()
        ).firstOrNull()

    fun countByTrainingId(trainingId: UUID): Int =
        jdbcTemplate.queryForObject(
            """
        SELECT COUNT(*)
        FROM training_exercise
        WHERE training_id = ?
        """.trimIndent(),
            Int::class.java,
            trainingId.toString()
        ) ?: 0

    fun shiftPositionsUp(
        trainingId: UUID,
        fromPosition: Int
    ) {
        jdbcTemplate.update(
            """
        UPDATE training_exercise
        SET position = position + 1
        WHERE training_id = ?
          AND position >= ?
        """.trimIndent(),
            trainingId.toString(),
            fromPosition
        )
    }

    fun shiftPositionsDown(
        trainingId: UUID,
        fromPosition: Int
    ) {
        jdbcTemplate.update(
            """
        UPDATE training_exercise
        SET position = position - 1
        WHERE training_id = ?
          AND position > ?
        """.trimIndent(),
            trainingId.toString(),
            fromPosition
        )
    }

    fun updatePosition(
        trainingId: UUID,
        exerciseId: UUID,
        position: Int
    ) {
        jdbcTemplate.update(
            """
        UPDATE training_exercise
        SET position = ?
        WHERE training_id = ?
          AND exercise_id = ?
        """.trimIndent(),
            position,
            trainingId.toString(),
            exerciseId.toString()
        )
    }

    fun shiftPositionsDown(
        trainingId: UUID,
        fromPosition: Int,
        toPosition: Int
    ) {
        jdbcTemplate.update(
            """
        UPDATE training_exercise
        SET position = position - 1
        WHERE training_id = ?
          AND position > ?
          AND position <= ?
        """.trimIndent(),
            trainingId.toString(),
            fromPosition,
            toPosition
        )
    }

    fun shiftPositionsUp(
        trainingId: UUID,
        fromPosition: Int,
        toPosition: Int
    ) {
        jdbcTemplate.update(
            """
        UPDATE training_exercise
        SET position = position + 1
        WHERE training_id = ?
          AND position >= ?
          AND position < ?
        """.trimIndent(),
            trainingId.toString(),
            fromPosition,
            toPosition
        )
    }
}
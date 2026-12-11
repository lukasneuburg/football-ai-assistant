package de.fussball.training.f2.exercise

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

@Repository
class ExerciseRepository(
    private val jdbcTemplate: JdbcTemplate
) {

    fun findAll(): List<Exercise> =
        jdbcTemplate.query(
            """
            SELECT
                id,
                title,
                description,
                setup,
                coaching,
                duration_minutes,
                category
            FROM exercise
            ORDER BY title
            """.trimIndent()
        ) { rs, _ -> rs.toExercise() }

    fun findById(id: UUID): Exercise? =
        jdbcTemplate.query(
            """
            SELECT
                id,
                title,
                description,
                setup,
                coaching,
                duration_minutes,
                category
            FROM exercise
            WHERE id = ?
            """.trimIndent(),
            { rs, _ -> rs.toExercise() },
            id.toString()
        ).firstOrNull()

    fun save(exercise: Exercise): Exercise {
        jdbcTemplate.update(
            """
            INSERT INTO exercise (
                id,
                title,
                description,
                setup,
                coaching,
                duration_minutes,
                category
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
            exercise.id.toString(),
            exercise.title,
            exercise.description,
            exercise.setup,
            exercise.coaching,
            exercise.durationMinutes,
            exercise.category.name
        )

        saveTags(exercise.id, exercise.tags)

        return exercise
    }

    fun update(exercise: Exercise): Exercise {
        jdbcTemplate.update(
            """
            UPDATE exercise
            SET
                title = ?,
                description = ?,
                setup = ?,
                coaching = ?,
                duration_minutes = ?,
                category = ?
            WHERE id = ?
            """.trimIndent(),
            exercise.title,
            exercise.description,
            exercise.setup,
            exercise.coaching,
            exercise.durationMinutes,
            exercise.category.name,
            exercise.id.toString()
        )

        replaceTags(exercise.id, exercise.tags)

        return exercise
    }

    fun delete(id: UUID) {
        jdbcTemplate.update(
            "DELETE FROM exercise WHERE id = ?",
            id.toString()
        )
    }

    fun search(
        search: String?,
        tag: String?,
        category: String?
    ): List<Exercise> {
        val conditions = mutableListOf<String>()
        val parameters = mutableListOf<Any>()

        if (!search.isNullOrBlank()) {
            conditions += """
                (
                    LOWER(e.title) LIKE ?
                    OR LOWER(e.description) LIKE ?
                    OR LOWER(t.name) LIKE ?
                )
            """.trimIndent()

            val searchTerm = "%${search.trim().lowercase()}%"

            parameters += searchTerm
            parameters += searchTerm
            parameters += searchTerm
        }

        if (!tag.isNullOrBlank()) {
            conditions += "LOWER(t.name) = ?"
            parameters += tag.trim().lowercase()
        }

        if (!category.isNullOrBlank()) {
            conditions += "LOWER(e.category) = ?"
            parameters += category.trim().lowercase()
        }

        val where = if (conditions.isEmpty()) {
            ""
        } else {
            "WHERE ${conditions.joinToString(" AND ")}"
        }

        return jdbcTemplate.query(
            """
            SELECT DISTINCT
                e.id,
                e.title,
                e.description,
                e.setup,
                e.coaching,
                e.duration_minutes,
                e.category
            FROM exercise e
            LEFT JOIN exercise_tag et
                ON et.exercise_id = e.id
            LEFT JOIN tag t
                ON t.id = et.tag_id
            $where
            ORDER BY e.title
            """.trimIndent(),
            { ps ->
                parameters.forEachIndexed { index, parameter ->
                    ps.setObject(index + 1, parameter)
                }
            }
        ) { rs, _ ->
            rs.toExercise()
        }
    }

    private fun saveTags(
        exerciseId: UUID,
        tags: List<String>
    ) {
        tags
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .forEach { tagName ->

                val tagId = findOrCreateTag(tagName)

                jdbcTemplate.update(
                    """
                    INSERT INTO exercise_tag (
                        exercise_id,
                        tag_id
                    )
                    VALUES (?, ?)
                    """.trimIndent(),
                    exerciseId.toString(),
                    tagId.toString()
                )
            }
    }

    private fun findOrCreateTag(name: String): UUID {
        val existingId = jdbcTemplate.query(
            """
            SELECT id
            FROM tag
            WHERE name = ?
            """.trimIndent(),
            { rs, _ ->
                UUID.fromString(rs.getString("id"))
            },
            name
        ).firstOrNull()

        if (existingId != null) {
            return existingId
        }

        val id = UUID.randomUUID()

        jdbcTemplate.update(
            """
            INSERT INTO tag (
                id,
                name
            )
            VALUES (?, ?)
            """.trimIndent(),
            id.toString(),
            name
        )

        return id
    }

    private fun replaceTags(
        exerciseId: UUID,
        tags: List<String>
    ) {
        jdbcTemplate.update(
            """
            DELETE FROM exercise_tag
            WHERE exercise_id = ?
            """.trimIndent(),
            exerciseId.toString()
        )

        saveTags(exerciseId, tags)
    }

    private fun ResultSet.toExercise(): Exercise =
        Exercise(
            id = UUID.fromString(getString("id")),
            title = getString("title"),
            description = getString("description"),
            setup = getString("setup"),
            coaching = getString("coaching"),
            durationMinutes = getInt("duration_minutes").let {
                if (wasNull()) null else it
            },
            category = ExerciseCategory.valueOf(getString("category")),
            tags = findTags(UUID.fromString(getString("id")))
        )

    private fun findTags(exerciseId: UUID): List<String> =
        jdbcTemplate.query(
            """
            SELECT t.name
            FROM tag t
            JOIN exercise_tag et
                ON et.tag_id = t.id
            WHERE et.exercise_id = ?
            ORDER BY t.name
            """.trimIndent(),
            { ps ->
                ps.setString(1, exerciseId.toString())
            }
        ) { rs, _ ->
            rs.getString("name")
        }
}
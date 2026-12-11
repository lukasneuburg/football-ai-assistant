package de.fussball.training.f2.training

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.LocalDate
import java.util.UUID

@Repository
class TrainingRepository(
    private val jdbcTemplate: JdbcTemplate
) {

    fun findAll(): List<Training> =
        jdbcTemplate.query(
            """
            SELECT id, date, title, notes
            FROM training
            ORDER BY date DESC
            """.trimIndent()
        ) { rs, _ -> rs.toTraining() }

    fun findById(id: UUID): Training? =
        jdbcTemplate.query(
            """
            SELECT id, date, title, notes
            FROM training
            WHERE id = ?
            """.trimIndent(),
            { rs, _ -> rs.toTraining() },
            id.toString()
        ).firstOrNull()

    fun save(training: Training): Training {
        jdbcTemplate.update(
            """
            INSERT INTO training (id, date, title, notes)
            VALUES (?, ?, ?, ?)
            """.trimIndent(),
            training.id.toString(),
            training.date.toString(),
            training.title,
            training.notes
        )

        return training
    }

    fun update(training: Training): Training {
        jdbcTemplate.update(
            """
            UPDATE training
            SET date = ?, title = ?, notes = ?
            WHERE id = ?
            """.trimIndent(),
            training.date.toString(),
            training.title,
            training.notes,
            training.id.toString()
        )

        return training
    }

    fun delete(id: UUID) {
        jdbcTemplate.update(
            "DELETE FROM training WHERE id = ?",
            id.toString()
        )
    }

    private fun ResultSet.toTraining(): Training =
        Training(
            id = UUID.fromString(getString("id")),
            date = LocalDate.parse(getString("date")),
            title = getString("title"),
            notes = getString("notes")
        )
}
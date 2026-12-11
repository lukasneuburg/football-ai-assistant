package de.fussball.training.f2.tag

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class TagRepository(
    private val jdbcTemplate: JdbcTemplate
) {

    fun findAll(): List<Tag> =
        jdbcTemplate.query(
            """
            SELECT id, name
            FROM tag
            ORDER BY name
            """.trimIndent()
        ) { rs, _ ->
            Tag(
                id = UUID.fromString(rs.getString("id")),
                name = rs.getString("name")
            )
        }
}
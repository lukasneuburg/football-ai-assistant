package de.fussball.training.f2.training

import java.time.LocalDate
import java.util.UUID

data class Training(
    val id: UUID,
    val date: LocalDate,
    val title: String?,
    val notes: String?
)
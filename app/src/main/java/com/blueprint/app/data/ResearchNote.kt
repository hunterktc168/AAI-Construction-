package com.blueprint.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "research_notes",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["projectId"])],
)
data class ResearchNote(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val query: String,
    val snippetsJson: String,
    val urlsJson: String,
    val createdAt: Long = System.currentTimeMillis(),
)

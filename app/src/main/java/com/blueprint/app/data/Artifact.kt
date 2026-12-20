package com.blueprint.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "artifacts",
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
data class Artifact(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val type: String,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis(),
)

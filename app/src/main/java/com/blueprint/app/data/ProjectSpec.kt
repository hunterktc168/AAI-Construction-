package com.blueprint.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_specs",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ProjectSpec(
    @PrimaryKey val projectId: String,
    val lotWidth: Double,
    val lotDepth: Double,
    val buildingType: String,
    val stories: Int,
    val targetSqFt: Int,
    val style: String,
    val roofType: String,
    val foundationType: String,
    val exteriorMaterial: String,
    val roofingMaterial: String,
    val flooring: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

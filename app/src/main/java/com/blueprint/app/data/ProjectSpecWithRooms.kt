package com.blueprint.app.data

import androidx.room.Embedded
import androidx.room.Relation

data class ProjectSpecWithRooms(
    @Embedded val spec: ProjectSpec,
    @Relation(
        parentColumn = "projectId",
        entityColumn = "projectId",
    )
    val rooms: List<Room>,
)

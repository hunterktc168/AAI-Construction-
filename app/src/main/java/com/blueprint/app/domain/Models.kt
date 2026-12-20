package com.blueprint.app.domain

enum class ArtifactType(val storageValue: String) {
    BLUEPRINT_PDF("BLUEPRINT_PDF"),
    MATERIALS_CSV("MATERIALS_CSV"),
    RENDER_PNG("RENDER_PNG"),
}

data class RoomSpec(
    val name: String,
    val width: Float,
    val depth: Float,
)

data class ProjectSpec(
    val lotWidth: Float,
    val lotDepth: Float,
    val buildingType: String,
    val stories: Int,
    val targetSqFt: Int,
    val style: String,
    val roofType: String,
    val foundationType: String,
    val exteriorMaterial: String,
    val roofingMaterial: String,
    val flooring: String,
    val rooms: List<RoomSpec>,
)

data class PlanRoom(
    val name: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

data class WallSegment(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val isExterior: Boolean,
)

data class Opening(
    val x: Float,
    val y: Float,
    val width: Float,
    val kind: OpeningKind,
    val isHorizontal: Boolean,
)

enum class OpeningKind {
    DOOR,
    WINDOW,
}

data class RoofFootprint(
    val x: Float,
    val y: Float,
    val width: Float,
    val depth: Float,
    val overhang: Float,
)

data class PlanModel(
    val rooms: List<PlanRoom>,
    val walls: List<WallSegment>,
    val openings: List<Opening>,
    val roofFootprint: RoofFootprint,
)

data class MaterialLine(
    val category: String,
    val item: String,
    val quantity: Double,
    val unit: String,
)

package com.blueprint.app.domain

object SpecOptions {
    val buildingTypes = listOf("house", "garage", "shed", "villa", "deck")
    val stories = listOf(1, 2, 3)
    val styles = listOf("modern", "traditional", "craftsman", "cabin", "industrial")
    val roofTypes = listOf("gable", "hip", "shed", "flat")
    val foundationTypes = listOf("slab", "crawlspace", "basement")
    val exteriorMaterials = listOf("brick", "siding", "stucco", "wood")
    val roofingMaterials = listOf("shingle", "metal", "tile")
    val flooringOptions = listOf("wood", "tile", "carpet", "concrete")

    fun displayLabel(value: String): String =
        value.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

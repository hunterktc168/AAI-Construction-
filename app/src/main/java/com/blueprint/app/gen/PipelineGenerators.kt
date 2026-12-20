package com.blueprint.app.gen

import com.blueprint.app.domain.MaterialLine
import com.blueprint.app.domain.PlanModel
import com.blueprint.app.domain.ProjectSpec

interface ArchitectureGenerator {
    fun generate(spec: ProjectSpec): PlanModel
}

interface MaterialsCalculator {
    fun calculate(spec: ProjectSpec, plan: PlanModel): List<MaterialLine>
}

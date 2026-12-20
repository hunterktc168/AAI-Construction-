package com.blueprint.app.render

import com.blueprint.app.domain.PlanModel
import com.blueprint.app.domain.ProjectSpec
import java.io.File

interface BlueprintRenderer {
    fun exportPdf(spec: ProjectSpec, plan: PlanModel, outputFile: File): Result<File>
}

interface ThreeDRenderer {
    fun exportPng(spec: ProjectSpec, plan: PlanModel, outputFile: File): Result<File>
}

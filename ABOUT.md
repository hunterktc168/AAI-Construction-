# About

Single-user local Android app. Takes a personal construction project from ideation → AI-guided intake → architecture → blueprints → materials list → 3D render. Research is an on-demand side module.

## In scope

Intake chat, project spec, architecture generation, floor plan blueprints, materials list, 3D render, web research.

## Out of scope (do not add)

Multi-user, cloud sync, auth, budgets, progress tracking, approvals, field reporting, CAD import/export, code-jurisdiction compliance, structural engineering.

## Data model

- **Project** — `id`, `name`, `createdAt`, `updatedAt`
- **ProjectSpec** — `lotWidth`, `lotDepth`, `buildingType`, `stories`, `targetSqFt`, `style`, `roofType`, `foundationType`, `exteriorMaterial`, `roofingMaterial`, `flooring`, `rooms[]`
- **Room** — `name`, `width`, `depth`
- **PlanModel** (derived, cached) — rooms with x/y/w/h, wall segments, openings, roof footprint
- **Artifact** — `type` (`BLUEPRINT_PDF` / `MATERIALS_CSV` / `RENDER_PNG`), `filePath`, `projectId`, `createdAt`
- **ResearchNote** — `query`, `snippets`, `urls`, `projectId`, `createdAt`

## Screens

1. Project List
2. Intake Chat (Gemini + inline dropdowns)
3. Architecture Review (floor plan preview + tweak)
4. Blueprints (view/export PDF)
5. Materials (table/export CSV)
6. 3D (render + save PNG)
7. Research (You.com search + saved notes)

## Pipeline

```
Intake chat → ProjectSpec → Architecture gen → PlanModel
                                   │
                    ┌──────────────┼──────────────┐
                    ▼              ▼              ▼
                Blueprints    Materials        3D render
                 (PDF)         (CSV)           (PNG)
```

Research callable from any screen.

## Package layout

```
com.blueprint.app
  data/         Room entities, DAOs, database
  domain/       Spec, PlanModel, generators
  gen/          ArchitectureGenerator, MaterialsCalculator
  render/       BlueprintRenderer, ThreeDRenderer
  ui/           Compose screens + ViewModels
  research/     YouComClient
  ai/           GeminiClient
  di/           Manual DI (no Hilt needed)
```

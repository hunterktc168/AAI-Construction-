package com.blueprint.app.ui.intake

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Foundation
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.blueprint.app.data.Project
import com.blueprint.app.domain.SpecOptions
import com.blueprint.app.ui.components.TechnicalBadge
import com.blueprint.app.ui.components.draftingGridBackground
import com.example.R
import java.util.Locale

@Composable
fun IntakeScreen(
    activeProject: Project?,
    onSelectProjectClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IntakeViewModel = viewModel(factory = IntakeViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val savedSnackbarMessage = stringResource(R.string.intake_spec_saved_snackbar)

    LaunchedEffect(activeProject?.id) {
        viewModel.bindProject(activeProject?.id)
    }

    LaunchedEffect(uiState.showSavedSnackbar) {
        if (uiState.showSavedSnackbar) {
            viewModel.onSavedSnackbarShown()
            snackbarHostState.showSnackbar(savedSnackbarMessage)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (activeProject != null && !uiState.isLoading) {
                SaveSpecBottomBar(
                    isDirty = uiState.isDirty,
                    isSaving = uiState.isSaving,
                    onRevert = viewModel::revertChanges,
                    onSave = viewModel::saveSpec,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .draftingGridBackground()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
            ) {
                IntakeHeader(
                    hasProject = activeProject != null,
                    hasSavedSpec = uiState.hasSavedSpec,
                    isDirty = uiState.isDirty,
                )

                when {
                    activeProject == null -> {
                        NoProjectForIntakeCard(
                            onSelectProjectClick = onSelectProjectClick,
                            modifier = Modifier.padding(20.dp),
                        )
                    }

                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    else -> {
                        IntakeFormBody(
                            activeProject = activeProject,
                            uiState = uiState,
                            onSwitchProject = onSelectProjectClick,
                            viewModel = viewModel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntakeHeader(
    hasProject: Boolean,
    hasSavedSpec: Boolean,
    isDirty: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.intake_form_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.intake_form_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (hasProject) {
                    val (labelRes, container, content, border) = when {
                        isDirty -> Quad(
                            R.string.intake_unsaved_badge,
                            MaterialTheme.colorScheme.tertiaryContainer,
                            MaterialTheme.colorScheme.onTertiaryContainer,
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                        )
                        hasSavedSpec -> Quad(
                            R.string.intake_saved_badge,
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.onSecondaryContainer,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                        )
                        else -> Quad(
                            R.string.intake_draft_badge,
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                    TechnicalBadge(
                        label = stringResource(labelRes).uppercase(Locale.US),
                        containerColor = container,
                        contentColor = content,
                        borderColor = border,
                        modifier = Modifier.testTag("intake_status_badge"),
                    )
                } else {
                    TechnicalBadge(
                        label = "STAGE 01",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun IntakeFormBody(
    activeProject: Project,
    uiState: IntakeUiState,
    onSwitchProject: () -> Unit,
    viewModel: IntakeViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .testTag("intake_form_scroll"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Active project banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.active_project_label).uppercase(Locale.US),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = activeProject.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    onClick = onSwitchProject,
                    modifier = Modifier.testTag("intake_switch_project_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.nav_projects))
                }
            }
        }

        // Validation summary banner
        uiState.validationSummary?.let { summary ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("intake_validation_banner"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }

        // Site & Dimensions
        val lotAreaBadge = uiState.computedLotAreaSqFt?.let { area ->
            stringResource(R.string.intake_lot_area_badge, IntakeViewModel.formatNumber(area))
                .uppercase(Locale.US)
        }
        SpecSectionCard(
            title = stringResource(R.string.intake_section_site),
            icon = Icons.Outlined.Straighten,
            trailingBadge = lotAreaBadge,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SpecNumericField(
                    label = stringResource(R.string.intake_lot_width_label),
                    value = uiState.lotWidth,
                    onValueChange = viewModel::onLotWidthChange,
                    suffix = "ft",
                    errorText = uiState.lotWidthError,
                    allowDecimal = true,
                    testTag = "intake_lot_width_input",
                    modifier = Modifier.weight(1f),
                )
                SpecNumericField(
                    label = stringResource(R.string.intake_lot_depth_label),
                    value = uiState.lotDepth,
                    onValueChange = viewModel::onLotDepthChange,
                    suffix = "ft",
                    errorText = uiState.lotDepthError,
                    allowDecimal = true,
                    testTag = "intake_lot_depth_input",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            SpecNumericField(
                label = stringResource(R.string.intake_target_sqft_label),
                value = uiState.targetSqFt,
                onValueChange = viewModel::onTargetSqFtChange,
                suffix = "sq ft",
                errorText = uiState.targetSqFtError,
                allowDecimal = false,
                testTag = "intake_target_sqft_input",
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Structure & Style
        SpecSectionCard(
            title = stringResource(R.string.intake_section_structure),
            icon = Icons.Outlined.Foundation,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SpecDropdownField(
                        label = stringResource(R.string.intake_building_type_label),
                        selectedValue = uiState.buildingType,
                        options = SpecOptions.buildingTypes,
                        displayLabel = SpecOptions::displayLabel,
                        onSelect = viewModel::onBuildingTypeChange,
                        testTag = "intake_building_type_dropdown",
                        modifier = Modifier.weight(1f),
                    )
                    SpecDropdownField(
                        label = stringResource(R.string.intake_stories_label),
                        selectedValue = uiState.stories,
                        options = SpecOptions.stories,
                        displayLabel = { it.toString() },
                        onSelect = viewModel::onStoriesChange,
                        testTag = "intake_stories_dropdown",
                        modifier = Modifier.weight(0.75f),
                    )
                }
                SpecDropdownField(
                    label = stringResource(R.string.intake_style_label),
                    selectedValue = uiState.style,
                    options = SpecOptions.styles,
                    displayLabel = SpecOptions::displayLabel,
                    onSelect = viewModel::onStyleChange,
                    testTag = "intake_style_dropdown",
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SpecDropdownField(
                        label = stringResource(R.string.intake_roof_type_label),
                        selectedValue = uiState.roofType,
                        options = SpecOptions.roofTypes,
                        displayLabel = SpecOptions::displayLabel,
                        onSelect = viewModel::onRoofTypeChange,
                        testTag = "intake_roof_type_dropdown",
                        modifier = Modifier.weight(1f),
                    )
                    SpecDropdownField(
                        label = stringResource(R.string.intake_foundation_type_label),
                        selectedValue = uiState.foundationType,
                        options = SpecOptions.foundationTypes,
                        displayLabel = SpecOptions::displayLabel,
                        onSelect = viewModel::onFoundationTypeChange,
                        testTag = "intake_foundation_type_dropdown",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Materials & Finishes
        SpecSectionCard(
            title = stringResource(R.string.intake_section_materials),
            icon = Icons.Outlined.Layers,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SpecDropdownField(
                    label = stringResource(R.string.intake_exterior_material_label),
                    selectedValue = uiState.exteriorMaterial,
                    options = SpecOptions.exteriorMaterials,
                    displayLabel = SpecOptions::displayLabel,
                    onSelect = viewModel::onExteriorMaterialChange,
                    testTag = "intake_exterior_material_dropdown",
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SpecDropdownField(
                        label = stringResource(R.string.intake_roofing_material_label),
                        selectedValue = uiState.roofingMaterial,
                        options = SpecOptions.roofingMaterials,
                        displayLabel = SpecOptions::displayLabel,
                        onSelect = viewModel::onRoofingMaterialChange,
                        testTag = "intake_roofing_material_dropdown",
                        modifier = Modifier.weight(1f),
                    )
                    SpecDropdownField(
                        label = stringResource(R.string.intake_flooring_label),
                        selectedValue = uiState.flooring,
                        options = SpecOptions.flooringOptions,
                        displayLabel = SpecOptions::displayLabel,
                        onSelect = viewModel::onFlooringChange,
                        testTag = "intake_flooring_dropdown",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Dynamic Rooms list
        val roomsBadge = when (uiState.rooms.size) {
            0 -> stringResource(R.string.intake_rooms_count_zero)
            1 -> stringResource(R.string.intake_rooms_count_one)
            else -> stringResource(R.string.intake_rooms_count_many, uiState.rooms.size)
        }.uppercase(Locale.US)

        SpecSectionCard(
            title = stringResource(R.string.intake_section_rooms),
            icon = Icons.Outlined.GridView,
            trailingBadge = roomsBadge,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (uiState.rooms.isEmpty()) {
                    Text(
                        text = stringResource(R.string.intake_rooms_empty_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    if (uiState.totalRoomsAreaSqFt > 0.0) {
                        Text(
                            text = stringResource(
                                R.string.intake_rooms_total_area,
                                IntakeViewModel.formatNumber(uiState.totalRoomsAreaSqFt),
                            ).uppercase(Locale.US),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    uiState.rooms.forEachIndexed { index, room ->
                        key(room.id) {
                            RoomEditorCard(
                                index = index,
                                room = room,
                                onNameChange = { viewModel.onRoomNameChange(room.id, it) },
                                onWidthChange = { viewModel.onRoomWidthChange(room.id, it) },
                                onDepthChange = { viewModel.onRoomDepthChange(room.id, it) },
                                onRemove = { viewModel.removeRoom(room.id) },
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = viewModel::addRoom,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("intake_add_room_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.intake_add_room),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SaveSpecBottomBar(
    isDirty: Boolean,
    isSaving: Boolean,
    onRevert: () -> Unit,
    onSave: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isDirty) {
                    TextButton(
                        onClick = onRevert,
                        enabled = !isSaving,
                        modifier = Modifier.testTag("intake_revert_button"),
                    ) {
                        Text(stringResource(R.string.intake_revert))
                    }
                }
                Button(
                    onClick = onSave,
                    enabled = !isSaving,
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("intake_save_spec_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.intake_saving_spec))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.intake_save_spec))
                    }
                }
            }
        }
    }
}

@Composable
private fun NoProjectForIntakeCard(
    onSelectProjectClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.intake_no_project_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.intake_no_project_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onSelectProjectClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("intake_go_to_projects_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.FolderOpen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.select_project_cta))
            }
        }
    }
}

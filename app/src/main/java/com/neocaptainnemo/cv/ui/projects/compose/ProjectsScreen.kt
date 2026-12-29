package com.neocaptainnemo.cv.ui.projects.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.model.Filter
import com.neocaptainnemo.cv.core.model.Project
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.EmptyState
import com.neocaptainnemo.cv.ui.compose.ErrorState
import com.neocaptainnemo.cv.ui.compose.LoadingState
import com.neocaptainnemo.cv.ui.projects.ProjectsUiState
import com.neocaptainnemo.cv.ui.projects.ProjectsViewModel

typealias ProjectItemClicked = (project: Project) -> Unit

private val MinGridCellSize = 160.dp

@Composable
fun ProjectsScreen(
    onProjectClicked: ProjectItemClicked,
    viewModel: ProjectsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProjectsContent(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onProjectClicked = { project ->
            viewModel.onProjectClicked()
            onProjectClicked(project)
        },
        onRetry = viewModel::retry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsContent(
    uiState: ProjectsUiState,
    onFilterSelected: (Filter) -> Unit,
    onProjectClicked: ProjectItemClicked,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(text = stringResource(id = R.string.projects))
            },
            actions = {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_filters),
                            contentDescription = stringResource(id = R.string.action_filters)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        val onSelect: (Filter) -> Unit = { filter ->
                            onFilterSelected(filter)
                            menuExpanded = false
                        }

                        FilterMenuItem(
                            titleRes = R.string.action_all,
                            selected = uiState.selectedFilter == Filter.ALL,
                            filter = Filter.ALL,
                            onFilterSelected = onSelect
                        )
                        FilterMenuItem(
                            titleRes = R.string.action_android,
                            selected = uiState.selectedFilter == Filter.ANDROID,
                            filter = Filter.ANDROID,
                            onFilterSelected = onSelect
                        )
                        FilterMenuItem(
                            titleRes = R.string.action_ios,
                            selected = uiState.selectedFilter == Filter.IOS,
                            filter = Filter.IOS,
                            onFilterSelected = onSelect
                        )
                    }
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> LoadingState()
                uiState.isError -> ErrorState(onRetry = onRetry)
                uiState.isEmpty -> EmptyState()
                else -> {
                    val halfMargin = dimensionResource(id = R.dimen.app_half_margin)
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = MinGridCellSize),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(halfMargin),
                        horizontalArrangement = Arrangement.spacedBy(halfMargin),
                        verticalArrangement = Arrangement.spacedBy(halfMargin)
                    ) {
                        items(
                            items = uiState.projects,
                            key = { it.id }
                        ) { project ->
                            ProjectItem(
                                project = project,
                                onItemClicked = onProjectClicked
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProjectsContent() {
    CvTheme {
        ProjectsContent(
            uiState = ProjectsUiState(
                isLoading = false,
                projects = listOf(
                    Project(name = "Android App", platform = Project.PLATFORM_ANDROID),
                    Project(name = "iOS App", platform = Project.PLATFORM_IOS)
                )
            ),
            onFilterSelected = {},
            onProjectClicked = {},
            onRetry = {}
        )
    }
}

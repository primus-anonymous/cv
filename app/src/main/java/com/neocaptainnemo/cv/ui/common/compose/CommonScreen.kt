package com.neocaptainnemo.cv.ui.common.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.ui.common.CommonUiState
import com.neocaptainnemo.cv.ui.common.CommonViewModel
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.EmptyState
import com.neocaptainnemo.cv.ui.compose.ErrorState
import com.neocaptainnemo.cv.ui.compose.LoadingState

@Composable
fun CommonScreen(viewModel: CommonViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CommonContent(
        uiState = uiState,
        onRetry = viewModel::retry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonContent(uiState: CommonUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(text = stringResource(id = R.string.action_common))
            }
        )

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> LoadingState()
                uiState.isError -> ErrorState(onRetry = onRetry)
                uiState.isEmpty -> EmptyState()
                else -> {
                    val halfMargin = dimensionResource(id = R.dimen.app_half_margin)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(halfMargin),
                        verticalArrangement = Arrangement.spacedBy(halfMargin)
                    ) {
                        itemsIndexed(
                            items = uiState.sections,
                            key = { index, item -> "${index}_${item.title.orEmpty()}" }
                        ) { _, item ->
                            CommonSectionItem(
                                title = item.title.orEmpty(),
                                description = item.description.orEmpty()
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
private fun PreviewCommonContent() {
    CvTheme {
        CommonContent(
            uiState = CommonUiState(
                isLoading = false,
                sections = listOf(
                    CommonSection(
                        title = "Experience",
                        description = "<b>Senior Android Developer</b><br/>" +
                            "Building modern mobile apps."
                    )
                )
            ),
            onRetry = {}
        )
    }
}

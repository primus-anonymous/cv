package com.neocaptainnemo.cv.ui.projects.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.ErrorState
import com.neocaptainnemo.cv.ui.compose.LoadingState
import com.neocaptainnemo.cv.ui.compose.UrlImage
import com.neocaptainnemo.cv.ui.projects.ProjectDetailsUiState
import com.neocaptainnemo.cv.ui.projects.ProjectDetailsViewModel
import com.neocaptainnemo.cv.ui.util.openUrl
import com.neocaptainnemo.cv.ui.util.shareText

private val CoverImageHeight = 220.dp
private val LogoSize = 112.dp
private val AppBarAppearanceThreshold = 64.dp
private val FabBottomClearance = 88.dp

@Composable
fun ProjectDetailsScreen(
    onBackClicked: () -> Unit,
    viewModel: ProjectDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val projectLabel = stringResource(id = R.string.project)
    val codeLabel = stringResource(id = R.string.code)

    ProjectDetailsContent(
        uiState = uiState,
        onBackClicked = onBackClicked,
        onSourceCodeClicked = {
            context.openUrl(uiState.gitHubUrl)
            viewModel.onSourceCodeClicked()
        },
        onStoreClicked = {
            context.openUrl(uiState.storeUrl)
            viewModel.onStoreClicked()
        },
        onShareClicked = {
            val shareText = uiState.formatShareText(
                projectLabel = projectLabel,
                codeLabel = codeLabel
            )
            viewModel.onShareClicked()
            context.shareText(shareText)
        },
        onRetry = viewModel::retry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailsContent(
    uiState: ProjectDetailsUiState,
    onBackClicked: () -> Unit,
    onSourceCodeClicked: () -> Unit,
    onStoreClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val thresholdPx = with(LocalDensity.current) { AppBarAppearanceThreshold.toPx() }

    val topBarAlpha by remember(thresholdPx) {
        derivedStateOf {
            (scrollState.value / thresholdPx).coerceIn(0f, 1f)
        }
    }

    var isFabVisible by remember { mutableStateOf(true) }
    LaunchedEffect(scrollState) {
        var previousScroll = scrollState.value
        snapshotFlow { scrollState.value }.collect { currentScroll ->
            isFabVisible = currentScroll <= previousScroll || currentScroll == 0
            previousScroll = currentScroll
        }
    }

    val defaultMargin = dimensionResource(id = R.dimen.app_default_margin)
    val halfMargin = dimensionResource(id = R.dimen.app_half_margin)
    val smallMargin = dimensionResource(id = R.dimen.app_small_margin)

    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> LoadingState()
            uiState.isError -> ErrorState(onRetry = onRetry)
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .windowInsetsPadding(
                            WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal)
                        )
                ) {
                    ProjectDetailsHeader(
                        coverPic = uiState.coverPic,
                        webPic = uiState.webPic,
                        projectName = uiState.projectName,
                        company = uiState.company
                    )

                    if (uiState.hasDescription) {
                        SectionDescription(html = uiState.description)
                    }

                    if (uiState.hasDuties) {
                        SectionTitle(titleRes = R.string.duties)
                        SectionDescription(html = uiState.duties)
                    }

                    if (uiState.hasStack) {
                        SectionTitle(titleRes = R.string.stack)
                        SectionDescription(html = uiState.stack)
                    }

                    if (uiState.hasGitHub) {
                        SectionTitle(titleRes = R.string.source_code)
                        Text(
                            text = uiState.gitHubUrl,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier
                                .clickable(onClick = onSourceCodeClicked)
                                .padding(
                                    horizontal = defaultMargin,
                                    vertical = smallMargin
                                )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(
                            if (uiState.hasStore) FabBottomClearance else defaultMargin + halfMargin
                        )
                    )
                    Spacer(
                        modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !uiState.isLoading && !uiState.isError && uiState.hasStore && isFabVisible,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(defaultMargin)
        ) {
            FloatingActionButton(onClick = onStoreClicked) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_store),
                    contentDescription = stringResource(id = R.string.project)
                )
            }
        }

        val iconContainerColor = MaterialTheme.colorScheme.surface.copy(
            alpha = (1f - topBarAlpha) * 0.65f
        )

        TopAppBar(
            title = {
                if (topBarAlpha >= 1f) {
                    Text(
                        text = uiState.projectName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBackClicked,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = iconContainerColor
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = stringResource(id = R.string.action_back)
                    )
                }
            },
            actions = {
                if (!uiState.isLoading && !uiState.isError) {
                    IconButton(
                        onClick = onShareClicked,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = iconContainerColor
                        )
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_share),
                            contentDescription = stringResource(id = R.string.action_share)
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = topBarAlpha),
                scrolledContainerColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun ProjectDetailsHeader(
    coverPic: String,
    webPic: String,
    projectName: String,
    company: String
) {
    val defaultMargin = dimensionResource(id = R.dimen.app_default_margin)
    val halfMargin = dimensionResource(id = R.dimen.app_half_margin)
    val smallMargin = dimensionResource(id = R.dimen.app_small_margin)

    Box(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            UrlImage(
                url = coverPic,
                contentDescription = projectName.ifBlank { null },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CoverImageHeight)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = defaultMargin)
            ) {
                Text(
                    text = projectName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = defaultMargin, end = halfMargin, bottom = halfMargin)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(LogoSize)
                ) {
                    Spacer(modifier = Modifier.height(LogoSize / 2 + smallMargin))
                    if (company.isNotBlank()) {
                        Text(
                            text = company,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = halfMargin)
                        )
                    }
                }
            }
        }

        Surface(
            shape = CircleShape,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = CoverImageHeight - LogoSize / 2,
                    end = defaultMargin
                )
                .size(LogoSize)
        ) {
            UrlImage(
                url = webPic,
                contentDescription = projectName.ifBlank { null },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProjectDetailsContent() {
    CvTheme {
        ProjectDetailsContent(
            uiState = ProjectDetailsUiState(
                isLoading = false,
                projectName = "CV App",
                company = "Personal",
                description = "Interactive <b>mobile developer</b> CV app backed by Firebase.",
                duties = "Architecture, Jetpack Compose UI, CI/CD",
                stack = "Kotlin, Jetpack Compose, Hilt, Firebase",
                gitHubUrl = "https://github.com/example/cv",
                storeUrl = "https://play.google.com/store/apps/details?id=com.neocaptainnemo.cv"
            ),
            onBackClicked = {},
            onSourceCodeClicked = {},
            onStoreClicked = {},
            onShareClicked = {},
            onRetry = {}
        )
    }
}

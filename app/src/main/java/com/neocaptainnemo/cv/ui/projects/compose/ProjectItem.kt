package com.neocaptainnemo.cv.ui.projects.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.model.Project
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.UrlImage

private val ProjectCardImageHeight = 190.dp
private val ProjectCardHeight = 250.dp

@Composable
fun ProjectItem(
    project: Project,
    onItemClicked: ProjectItemClicked,
    modifier: Modifier = Modifier
) {
    val defaultMargin = dimensionResource(id = R.dimen.app_default_margin)
    val halfMargin = dimensionResource(id = R.dimen.app_half_margin)

    ElevatedCard(
        onClick = { onItemClicked(project) },
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.app_default_corner)),
        modifier = modifier
            .fillMaxWidth()
            .height(ProjectCardHeight)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ProjectCardImageHeight)
            ) {
                UrlImage(
                    url = project.webPic.orEmpty(),
                    contentDescription = project.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(defaultMargin)
                )

                Icon(
                    painter = painterResource(
                        id = if (project.platform == Project.PLATFORM_ANDROID) {
                            R.drawable.ic_android
                        } else {
                            R.drawable.ic_apple
                        }
                    ),
                    contentDescription = project.platform,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(halfMargin)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = halfMargin,
                        vertical = dimensionResource(id = R.dimen.app_small_margin)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = project.name.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(widthDp = 200)
@Composable
private fun PreviewProjectItem() {
    CvTheme {
        ProjectItem(
            project = Project(
                platform = Project.PLATFORM_ANDROID,
                webPic = "",
                name = "Project Name"
            ),
            onItemClicked = {}
        )
    }
}

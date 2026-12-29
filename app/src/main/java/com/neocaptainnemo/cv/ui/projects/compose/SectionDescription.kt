package com.neocaptainnemo.cv.ui.projects.compose

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.rememberHtmlAnnotatedString

@Composable
fun SectionDescription(html: String, modifier: Modifier = Modifier) {
    Text(
        text = rememberHtmlAnnotatedString(html),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(
            horizontal = dimensionResource(id = R.dimen.app_default_margin),
            vertical = dimensionResource(id = R.dimen.app_small_margin)
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewSectionDescription() {
    CvTheme {
        SectionDescription(html = "This is an example <b>HTML</b> description.")
    }
}

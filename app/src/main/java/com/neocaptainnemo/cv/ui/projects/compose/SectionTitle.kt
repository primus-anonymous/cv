package com.neocaptainnemo.cv.ui.projects.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme

@Composable
fun SectionTitle(@StringRes titleRes: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(id = titleRes),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(
            horizontal = dimensionResource(id = R.dimen.app_default_margin),
            vertical = dimensionResource(id = R.dimen.app_small_margin)
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewSectionTitle() {
    CvTheme {
        SectionTitle(titleRes = R.string.source_code)
    }
}

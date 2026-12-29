package com.neocaptainnemo.cv.ui.common.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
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
fun CommonSectionItem(title: String, description: String, modifier: Modifier = Modifier) {
    ElevatedCard(
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.app_default_corner)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(dimensionResource(id = R.dimen.app_default_margin))) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = rememberHtmlAnnotatedString(description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = dimensionResource(id = R.dimen.app_half_margin))
            )
        }
    }
}

@Preview
@Composable
private fun PreviewCommonSectionItem() {
    CvTheme {
        CommonSectionItem(
            title = "This is quite a title",
            description = "<b>Android</b> and <i>iOS</i> mobile development experience."
        )
    }
}

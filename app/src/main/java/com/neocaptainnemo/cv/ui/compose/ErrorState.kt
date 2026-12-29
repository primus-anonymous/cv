package com.neocaptainnemo.cv.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.neocaptainnemo.cv.R

@Composable
fun ErrorState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val defaultMargin = dimensionResource(id = R.dimen.app_default_margin)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(defaultMargin),
        verticalArrangement = Arrangement.spacedBy(
            space = defaultMargin,
            alignment = Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.error_loading_data),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) {
            Text(text = stringResource(id = R.string.action_retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewErrorState() {
    CvTheme {
        ErrorState(onRetry = {})
    }
}

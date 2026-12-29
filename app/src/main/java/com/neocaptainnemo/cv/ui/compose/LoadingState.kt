package com.neocaptainnemo.cv.ui.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview

const val LOADING_STATE_TAG = "LoadingState_indicator"

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.testTag(LOADING_STATE_TAG))
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLoadingState() {
    CvTheme {
        LoadingState()
    }
}

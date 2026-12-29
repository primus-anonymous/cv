package com.neocaptainnemo.cv.ui.projects.compose

import androidx.annotation.StringRes
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.model.Filter
import com.neocaptainnemo.cv.ui.compose.CvTheme

@Composable
fun FilterMenuItem(
    @StringRes titleRes: Int,
    selected: Boolean,
    filter: Filter,
    onFilterSelected: (Filter) -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownMenuItem(
        text = { Text(text = stringResource(id = titleRes)) },
        trailingIcon = {
            RadioButton(
                selected = selected,
                onClick = null
            )
        },
        onClick = { onFilterSelected(filter) },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewFilterMenuItem() {
    CvTheme {
        FilterMenuItem(
            titleRes = R.string.action_all,
            selected = true,
            filter = Filter.ALL,
            onFilterSelected = {}
        )
    }
}

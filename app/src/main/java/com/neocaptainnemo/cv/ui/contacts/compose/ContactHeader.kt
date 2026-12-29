package com.neocaptainnemo.cv.ui.contacts.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.UrlImage
import com.neocaptainnemo.cv.ui.contacts.ContactsHeader

private val HeaderImageHeight = 200.dp

const val CONTACTS_HEADER_SEMANTICS_NAME = "ContactHeader_SEMANTICS_NAME"
const val CONTACTS_HEADER_SEMANTICS_PROF = "ContactHeader_SEMANTICS_PROF"

@Composable
fun ContactHeader(header: ContactsHeader, modifier: Modifier = Modifier) {
    val defaultMargin = dimensionResource(id = R.dimen.app_default_margin)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HeaderImageHeight)
    ) {
        UrlImage(
            url = header.image,
            contentDescription = header.name.ifBlank { null },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(defaultMargin)
        ) {
            Text(
                text = header.name,
                modifier = Modifier.semantics { testTag = CONTACTS_HEADER_SEMANTICS_NAME },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Text(
                text = header.profession,
                modifier = Modifier
                    .padding(top = dimensionResource(id = R.dimen.app_small_margin))
                    .semantics { testTag = CONTACTS_HEADER_SEMANTICS_PROF },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewContactHeader() {
    CvTheme {
        ContactHeader(
            ContactsHeader(
                image = "",
                name = "Name",
                profession = "Mobile Developer"
            )
        )
    }
}

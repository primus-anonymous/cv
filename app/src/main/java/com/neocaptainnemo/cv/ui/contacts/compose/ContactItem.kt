package com.neocaptainnemo.cv.ui.contacts.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.contacts.ContactSection
import com.neocaptainnemo.cv.ui.contacts.ContactType

typealias ContactItemClicked = (contact: ContactSection) -> Unit

const val CONTACTS_ITEM_SEMANTICS_ROW = "ContactItem_row_"

@Composable
fun ContactItem(
    contact: ContactSection,
    onItemClicked: ContactItemClicked,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .semantics { testTag = "$CONTACTS_ITEM_SEMANTICS_ROW${contact.value}" }
            .clickable { onItemClicked(contact) }
            .padding(
                horizontal = dimensionResource(id = R.dimen.app_default_margin),
                vertical = dimensionResource(id = R.dimen.app_half_margin)
            )
    ) {
        Icon(
            painter = painterResource(id = contact.img),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column(
            modifier = Modifier.padding(start = dimensionResource(id = R.dimen.app_default_margin))
        ) {
            Text(
                text = stringResource(id = contact.title),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(id = contact.subTitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewContactItem() {
    CvTheme {
        ContactItem(
            contact = ContactSection(
                type = ContactType.CV,
                title = R.string.title_cv,
                subTitle = R.string.tap_to_save_cv,
                img = R.drawable.ic_cv,
                value = "https://example.com/cv.pdf"
            ),
            onItemClicked = {}
        )
    }
}

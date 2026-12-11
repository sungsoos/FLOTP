package com.flotp.app.ui.locale

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.flotp.app.R

@Composable
fun LanguagePickerDialog(
  selectedTag: String?,
  onSelectLanguage: (String?) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.language_dialog_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 420.dp),
      ) {
        item(key = "match_system") {
          LanguageOptionRow(
            label = stringResource(R.string.language_match_system),
            selected = selectedTag == null,
            onClick = { onSelectLanguage(null) },
          )
          HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        }
        items(
          items = AppLanguages.supported,
          key = { it.tag },
        ) { option ->
          LanguageOptionRow(
            label = option.nativeName,
            selected = selectedTag.equals(option.tag, ignoreCase = true),
            onClick = { onSelectLanguage(option.tag) },
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.dismiss))
      }
    },
  )
}

@Composable
private fun LanguageOptionRow(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RadioButton(
      selected = selected,
      onClick = onClick,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
    )
  }
}

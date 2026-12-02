package dev.pots.mobile.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A single-line input with its label above the box, so the label stays readable while typing.
 * For a screen reader the box is named by its label and says its error.
 *
 * @param error message shown under the field; the field is drawn in the error colour when not null.
 * @param prefix fixed text inside the box before the value, such as a currency symbol.
 * @param testTag identifies the input box to UI tests, which cannot find an empty box by its text.
 */
@Composable
fun PotsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    prefix: String? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String? = null,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            // A screen reader gets the label from the box itself, so it is not read twice.
            modifier = Modifier.semantics { hideFromAccessibility() },
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                    .semantics {
                        contentDescription = label
                        if (error != null) error(error)
                    },
            enabled = enabled,
            isError = error != null,
            singleLine = true,
            prefix = prefix?.let { { Text(text = it, style = MaterialTheme.typography.bodyLarge) } },
            textStyle = MaterialTheme.typography.bodyLarge,
            keyboardOptions = keyboardOptions,
            shape = MaterialTheme.shapes.small,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    cursorColor = MaterialTheme.colorScheme.onBackground,
                ),
        )
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                // The box already carries the message for a screen reader.
                modifier = Modifier.padding(top = 4.dp).semantics { hideFromAccessibility() },
            )
        }
    }
}

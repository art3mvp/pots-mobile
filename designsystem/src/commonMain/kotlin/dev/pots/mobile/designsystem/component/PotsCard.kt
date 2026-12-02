package dev.pots.mobile.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val CardPadding = 16.dp

/**
 * A flat container that groups related content, such as one pot in a list.
 *
 * @param onClick makes the whole card clickable when not null.
 */
@Composable
fun PotsCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors =
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        )
    val body: @Composable ColumnScope.() -> Unit = {
        Column(modifier = Modifier.padding(CardPadding), content = content)
    }
    if (onClick == null) {
        Card(modifier = modifier, shape = MaterialTheme.shapes.medium, colors = colors, content = body)
    } else {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = colors,
            content = body,
        )
    }
}

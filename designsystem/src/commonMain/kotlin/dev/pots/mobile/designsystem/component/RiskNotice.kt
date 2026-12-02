package dev.pots.mobile.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** The risk warning shown under every action that invests money. */
@Composable
fun RiskNotice(modifier: Modifier = Modifier) {
    Text(
        text = "Investing involves risk. The value of your investments can go down as well as up.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

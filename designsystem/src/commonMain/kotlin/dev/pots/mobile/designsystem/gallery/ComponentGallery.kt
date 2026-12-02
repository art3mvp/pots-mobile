package dev.pots.mobile.designsystem.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.pots.mobile.designsystem.component.PotsCard
import dev.pots.mobile.designsystem.component.PotsChoiceCard
import dev.pots.mobile.designsystem.component.PotsPrimaryButton
import dev.pots.mobile.designsystem.component.PotsProgressBar
import dev.pots.mobile.designsystem.component.PotsSecondaryButton
import dev.pots.mobile.designsystem.component.PotsTextButton
import dev.pots.mobile.designsystem.component.PotsTextField
import dev.pots.mobile.designsystem.component.RiskNotice

/** Every component of the design system on one page, used to review the look and in screenshot tests. */
@Composable
fun ComponentGallery(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Invest for what matters", style = MaterialTheme.typography.headlineLarge)
        Text(
            text = "Set a goal, choose how to invest and watch your pot grow.",
            style = MaterialTheme.typography.bodyLarge,
        )
        PotsCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = "House deposit", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "£12,480.00",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
            PotsProgressBar(progress = 0.62f, modifier = Modifier.padding(top = 12.dp))
            Text(
                text = "62% of £20,000.00",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        PotsTextField(value = "250.00", onValueChange = {}, label = "Amount", prefix = "£")
        PotsTextField(value = "", onValueChange = {}, label = "Pot name", error = "Enter a name for your pot")
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PotsChoiceCard(
                title = "Balanced",
                description = "A mix of shares and bonds.",
                selected = true,
                onSelect = {},
            )
            PotsChoiceCard(title = "Cautious", description = null, selected = false, onSelect = {})
        }
        PotsPrimaryButton(text = "Invest", onClick = {}, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PotsSecondaryButton(text = "Add money", onClick = {})
            PotsTextButton(text = "Learn more", onClick = {})
        }
        PotsPrimaryButton(text = "Continue", onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth())
        RiskNotice()
    }
}

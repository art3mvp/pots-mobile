package dev.pots.mobile.ui

import androidx.compose.ui.Modifier

/**
 * Makes the test tags below this point visible to UI tests that run outside the app, such as the
 * end-to-end flows. Android has to be asked for that; on iOS a tag already is an accessibility
 * identifier.
 */
internal expect fun Modifier.testTagsAsIds(): Modifier

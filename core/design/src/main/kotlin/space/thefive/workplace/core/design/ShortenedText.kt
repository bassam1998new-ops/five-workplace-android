package space.thefive.workplace.core.design

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics

internal val ShortenedText = SemanticsPropertyKey<Unit>("ShortenedText")

/** Marks a preview line that ends in an ellipsis on purpose. The part tests fail on any other text that does not fit. */
internal fun Modifier.shortenedText(): Modifier = semantics { this[ShortenedText] = Unit }

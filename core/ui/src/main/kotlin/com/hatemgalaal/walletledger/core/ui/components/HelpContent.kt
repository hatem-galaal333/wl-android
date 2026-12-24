package com.hatemgalaal.walletledger.core.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable

/**
 * Help content of one screen (FR-HLP-2). Each feature module owns its own strings (FR-HLP-3).
 * Each section is a list of string resources shown as bullet lines.
 */
@Immutable
data class HelpContent(
    @param:StringRes val screenTitle: Int,
    val whatItShows: List<Int>,
    val howToUse: List<Int>,
    val colorsAndStates: List<Int> = emptyList(),
    /** Optional line shown first, e.g. that the screen is still a preview. */
    @param:StringRes val note: Int? = null,
)

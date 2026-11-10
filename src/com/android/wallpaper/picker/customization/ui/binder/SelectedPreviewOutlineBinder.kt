// SPDX-FileCopyrightText: The halogenOS Project
// SPDX-License-Identifier: Apache-2.0
package com.android.wallpaper.picker.customization.ui.binder

import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.view.View
import androidx.cardview.widget.CardView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.android.wallpaper.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** Draws the outline around the preview card that shows the selected page in the handheld row. */
object SelectedPreviewOutlineBinder {

    private const val OPAQUE = 255
    private const val TRANSPARENT = 0

    /**
     * @param outline view placed by the motion scene on the preview card that shows the selected
     *   page, with the bounds of that card
     * @param card one of the preview cards in the row, which all have the same size
     * @param isShown whether the outline is drawn, which is while the previews can be selected
     */
    fun bind(
        outline: View,
        card: CardView,
        color: Flow<Int>,
        isShown: Flow<Boolean>,
        lifecycleOwner: LifecycleOwner,
    ) {
        val strokeWidth =
            outline.resources.getDimensionPixelSize(R.dimen.selected_preview_outline_width)
        val gap = outline.resources.getDimensionPixelSize(R.dimen.selected_preview_outline_gap)
        val stroke = GradientDrawable()
        // The stroke is drawn outside the bounds of the outline view, with the gap between the card
        // and the stroke.
        outline.foreground = InsetDrawable(stroke, -(gap + strokeWidth))
        card.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            // GradientDrawable rounds the middle line of the stroke.
            stroke.cornerRadius = card.radius + gap + strokeWidth / 2f
        }
        ColorUpdateBinder.bind(
            setColor = { stroke.setStroke(strokeWidth, it) },
            color = color,
            lifecycleOwner = lifecycleOwner,
        )
        lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                isShown.collect { stroke.alpha = if (it) OPAQUE else TRANSPARENT }
            }
        }
    }
}

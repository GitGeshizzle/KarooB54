package io.github.gitgeshizzle.karoob54.data

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import io.github.gitgeshizzle.karoob54.R
import io.hammerhead.karooext.models.ViewConfig

/**
 * Shared look of our graphical fields: no Karoo header (its two-line field names took half a
 * small field), a small B54 icon in the corner instead, text colour from the day/night theme
 * and horizontal alignment from the user's field config.
 */
class FieldStyle(context: Context, private val config: ViewConfig) {

    val textColor: Int = if (
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    ) Color.WHITE else Color.BLACK

    /** Horizontal gravity matching the Karoo field alignment. */
    val horizontal: Int = when (config.alignment) {
        ViewConfig.Alignment.LEFT -> Gravity.START
        ViewConfig.Alignment.CENTER -> Gravity.CENTER_HORIZONTAL
        ViewConfig.Alignment.RIGHT -> Gravity.END
    }

    /** Show the icon in the corner opposite the text (start corner unless left-aligned). */
    fun applyIcon(views: RemoteViews) {
        val leftAligned = config.alignment == ViewConfig.Alignment.LEFT
        views.setViewVisibility(R.id.field_icon_start, if (leftAligned) View.GONE else View.VISIBLE)
        views.setViewVisibility(R.id.field_icon_end, if (leftAligned) View.VISIBLE else View.GONE)
    }

    companion object {
        /** [value] followed by a smaller [unit], e.g. "12.1V"; null / dash -> bare dash. */
        fun withUnit(value: String?, unit: String): CharSequence {
            if (value == null || value == LightMode.DASH) return LightMode.DASH
            return SpannableString(value + unit).apply {
                setSpan(RelativeSizeSpan(UNIT_SCALE), value.length, value.length + unit.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        /** "H:MM" runtime with a smaller "h" unit, e.g. "4:50h"; null -> bare dash. */
        fun runtimeWithUnit(minutes: Int?): CharSequence =
            withUnit(minutes?.let(LightReadingsFormat::runtime), "h")

        private const val UNIT_SCALE = 0.5f
    }
}

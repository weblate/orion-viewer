package universe.constellation.orion.viewer.dialog

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.ViewCompat
import androidx.core.widget.TextViewCompat
import universe.constellation.orion.viewer.R
import universe.constellation.orion.viewer.TapZoneColors
import kotlin.math.ceil
import kotlin.math.roundToInt

/** The default 3x3 tap map, with adjacent zones for the same action joined. */
internal class TapHelpView(context: Context, private val scene: View) : ViewGroup(context) {
    private val density = resources.displayMetrics.density
    private fun dp(value: Int) = (value * density).roundToInt()

    private val palette = TapZoneColors(this)
    private val nextPaint = Paint().apply { color = palette.nextOverlay }
    private val divider = Paint().apply {
        color = palette.accent
        strokeWidth = density
    }
    private val menuBackground = GradientDrawable().apply {
        setColor(palette.accent)
        val radius = dp(12).toFloat()
        setCornerRadii(floatArrayOf(radius, radius, 0f, 0f, 0f, 0f, 0f, 0f))
    }

    private val title = label(R.string.tap_guide_title, 20)
    private val settings = label(R.string.tap_guide_settings, 13, bold = false)
    private val previous = label(R.string.action_prev_page, 16)
    private val menu = label(R.string.tap_guide_menu, 16).apply {
        setTextColor(palette.base)
    }
    private val next = label(R.string.action_next_page, 16)
    private val close = label(R.string.tap_guide_close, 14, bold = false).apply {
        setPadding(dp(8), dp(8), dp(8), dp(8))
        icon(R.drawable.tap_to_close, palette.text, inline = true, sizeDp = 18)
        ViewCompat.setBackground(this, rounded(palette.base, 24).apply { setStroke(dp(1), palette.border) })
    }

    init {
        id = R.id.tap_table
        setBackgroundColor(palette.guideBackground)
    }

    private fun label(res: Int, size: Int, bold: Boolean = true) = AppCompatTextView(context).apply {
        setText(res)
        textSize = size.toFloat()
        setTextColor(palette.text)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        gravity = Gravity.CENTER
        includeFontPadding = false
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(this, 11, size, 1, TypedValue.COMPLEX_UNIT_SP)
        addView(this)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun AppCompatTextView.icon(res: Int, color: Int, inline: Boolean, sizeDp: Int = if (inline) 23 else 29) {
        val icon = DrawableCompat.wrap(requireNotNull(AppCompatResources.getDrawable(context, res))).mutate()
        DrawableCompat.setTint(icon, color)
        val size = dp(sizeDp)
        icon.setBounds(0, 0, size, size)
        compoundDrawablePadding = dp(6)
        if (inline) setCompoundDrawables(icon, null, null, null)
        else setCompoundDrawables(null, icon, null, null)
    }

    private var compact: Boolean? = null

    private fun AppCompatTextView.measureLabel(widthSpec: Int, heightSpec: Int) {
        measure(widthSpec, heightSpec)
        // A wrapped TextView keeps the full available width, leaving its icon far from the centered text.
        val lines = layout ?: return
        if (lines.lineCount < 2 || compoundDrawables[0] == null) return
        val longest = (0 until lines.lineCount).maxOf { lines.getLineWidth(it) }
        val width = compoundPaddingLeft + ceil(longest).toInt() + compoundPaddingRight
        if (width < measuredWidth) measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), heightSpec)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(w, h)
        val row = (h - paddingTop - paddingBottom) / 3
        val inline = row < dp(144)
        if (inline != compact) {
            compact = inline
            previous.icon(R.drawable.new_back, palette.accent, inline)
            next.icon(R.drawable.new_forward, palette.text, inline)
            menu.icon(R.drawable.new_outline, palette.base, false)
        }
        fun limit(size: Int) = MeasureSpec.makeMeasureSpec(size.coerceAtLeast(0), MeasureSpec.AT_MOST)
        val full = limit(w - paddingLeft - paddingRight - dp(24))
        title.measure(full, limit(row / 4))
        settings.measure(full, limit(row / 4))
        close.measureLabel(full, limit(row / 2))
        val labelWidth = limit(2 * (w - paddingLeft - paddingRight) / 3 - dp(12))
        previous.measureLabel(labelWidth, limit(row - title.measuredHeight - settings.measuredHeight - dp(12)))
        next.measureLabel(labelWidth, limit(row - close.measuredHeight - dp(8)))
        menu.measure(limit((w - paddingLeft - paddingRight) / 3 - dp(8)), limit(row - dp(8)))
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        // The guide also covers Orion’s status bar. Only the page accepts navigation taps.
        val w = scene.width
        val h = scene.height
        menuBackground.setBounds(w / 3, scene.top + h / 3, 2 * w / 3, scene.top + 2 * h / 3)
        val center = menuBackground.bounds
        val margin = minOf(dp(20), (height - paddingTop - paddingBottom) / 36)
        val mid = (width + paddingLeft - paddingRight) / 2
        fun View.place(cx: Int, cy: Int) {
            val l = cx - measuredWidth / 2
            val t = cy - measuredHeight / 2
            layout(l, t, l + measuredWidth, t + measuredHeight)
        }
        title.place(mid, paddingTop + margin + title.measuredHeight / 2)
        settings.place(mid, title.bottom + dp(3) + settings.measuredHeight / 2)
        close.place(mid, height - paddingBottom - margin - close.measuredHeight / 2)
        previous.place(center.left, (settings.bottom + center.top) / 2)
        menu.place(center.centerX(), center.centerY())
        next.place(center.right, (center.bottom + close.top) / 2)
    }

    override fun onDraw(canvas: Canvas) {
        val center = menuBackground.bounds
        val x1 = center.left.toFloat()
        val x2 = center.right.toFloat()
        val y1 = center.top.toFloat()
        val y2 = center.bottom.toFloat()
        canvas.drawRect(x2, y1, width.toFloat(), y2, nextPaint)
        canvas.drawRect(x1, y2, width.toFloat(), height.toFloat(), nextPaint)
        menuBackground.draw(canvas)
        canvas.drawLine(x2, y1, width.toFloat(), y1, divider)
        canvas.drawLine(x1, y2, x1, height.toFloat(), divider)
    }
}

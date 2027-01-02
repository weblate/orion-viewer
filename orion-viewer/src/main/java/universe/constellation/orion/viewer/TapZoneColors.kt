package universe.constellation.orion.viewer

import android.graphics.Color
import android.util.TypedValue
import android.view.View
import androidx.core.graphics.ColorUtils
import com.google.android.material.color.MaterialColors

/** Shared by the first-use guide and the tap zone editor. */
internal class TapZoneColors(view: View) {
    private val panel = MaterialColors.getColor(view, R.attr.newMenuBackground)
    private val tint = MaterialColors.getColor(view, R.attr.newMenuTint)
    private val dark = ColorUtils.calculateLuminance(panel) < ColorUtils.calculateLuminance(tint)
    private val ink = TypedValue().let {
        view.context.theme.resolveAttribute(R.attr.readerMonochrome, it, true) && it.data != 0
    }

    val text = if (ink) Color.BLACK else if (dark) Color.WHITE else 0xff172c42.toInt()
    val accent = MaterialColors.getColor(view, R.attr.colorAccent, tint)
    val base = if (ink) Color.WHITE else MaterialColors.layer(panel, if (dark) 0xff17212b.toInt() else Color.WHITE, .8f)
    val nextOverlay = if (ink) 0xffeeeeee.toInt() else ColorUtils.setAlphaComponent(accent, 54)
    val border = if (ink) Color.BLACK else ColorUtils.setAlphaComponent(text, 100)
    val guideBackground = if (ink) base else ColorUtils.setAlphaComponent(base, 250)
}

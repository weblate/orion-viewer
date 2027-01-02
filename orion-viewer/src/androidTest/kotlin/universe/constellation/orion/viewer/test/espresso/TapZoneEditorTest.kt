package universe.constellation.orion.viewer.test.espresso

import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.children
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import universe.constellation.orion.viewer.R
import universe.constellation.orion.viewer.prefs.OrionTapActivity

class TapZoneEditorTest {
    @Test
    fun allNineZonesFillTheGridAndShowBothActions() {
        ActivityScenario.launch(OrionTapActivity::class.java).use { scenario ->
            onView(withId(R.id.tap_table)).check(matches(isDisplayed()))
            scenario.onActivity { activity ->
                val grid = activity.findViewById<ViewGroup>(R.id.tap_table)
                val width = grid.width - grid.paddingLeft - grid.paddingRight
                val height = grid.height - grid.paddingTop - grid.paddingBottom
                assertEquals(3, grid.childCount)
                for (child in grid.children) {
                    val row = child as ViewGroup
                    assertEquals(3, row.childCount)
                    for (cell in row.children) {
                        val params = cell.layoutParams as ViewGroup.MarginLayoutParams
                        assertEquals(width / 3f, (cell.width + params.leftMargin + params.rightMargin).toFloat(), 1f)
                        assertEquals(height / 3f, (cell.height + params.topMargin + params.bottomMargin).toFloat(), 1f)
                        assertTrue(cell.isClickable && cell.isLongClickable)
                        val tap = cell.findViewById<TextView>(R.id.shortClick)
                        val hold = cell.findViewById<TextView>(R.id.longClick)
                        assertTrue(tap.text.isNotEmpty() && hold.text.isNotEmpty())
                        assertTrue(tap.height > 0 && hold.height > 0 && tap.bottom <= hold.top)
                    }
                }
            }
        }
    }
}

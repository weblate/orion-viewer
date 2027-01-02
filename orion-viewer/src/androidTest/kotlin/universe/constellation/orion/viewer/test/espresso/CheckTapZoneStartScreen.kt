package universe.constellation.orion.viewer.test.espresso

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.children
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import universe.constellation.orion.viewer.R
import universe.constellation.orion.viewer.dialog.TapHelpFragment
import universe.constellation.orion.viewer.prefs.GlobalOptions
import universe.constellation.orion.viewer.test.framework.BaseTestWithActivity
import universe.constellation.orion.viewer.test.framework.BookDescription
import universe.constellation.orion.viewer.test.framework.createTestViewerIntent
import universe.constellation.orion.viewer.test.framework.onActivity

class NoBookNoStartTapScreen : BaseTestWithActivity(createTestViewerIntent {
    putExtra(GlobalOptions.SHOW_TAP_HELP, true)
}) {
    @Test
    fun testStartScreenAbsent() {
        onView(withId(R.id.tap_table)).check(doesNotExist())
        assertTrue(globalOptions.isShowTapHelp)
    }

    @Test
    fun bookOpenedWhileStoppedShowsHelpOnResume() {
        val scenario = activityScenarioRule.scenario
        scenario.moveToState(Lifecycle.State.CREATED)
        onActivity { it.processIntentAndCheckPermission(BookDescription.SICP.toOpenIntent()) }
        Espresso.onIdle()
        onActivity {
            assertNotNull(it.controller)
            assertNull(it.supportFragmentManager.findFragmentByTag(TapHelpFragment.TAG))
        }
        assertTrue(globalOptions.isShowTapHelp)
        scenario.moveToState(Lifecycle.State.RESUMED)
        onView(withId(R.id.tap_table)).check(matches(isDisplayed()))
        pressBack()
        assertFalse(globalOptions.isShowTapHelp)
    }
}

class TapHelpLifecycleTest : BaseTestWithActivity(BookDescription.SICP.toOpenIntent {
    putExtra(GlobalOptions.SHOW_TAP_HELP, true)
}) {
    @Test
    fun recreationRestoresOnlyOneGuide() {
        onView(withId(R.id.tap_table)).check(matches(isDisplayed()))
        activityScenarioRule.scenario.recreate()
        onView(withId(R.id.tap_table)).check(matches(isDisplayed()))
        onActivity {
            assertNotNull(it.controller)
            assertEquals(1, it.supportFragmentManager.fragments.count { fragment -> fragment is TapHelpFragment })
        }
        pressBack()
        onView(withId(R.id.tap_table)).check(doesNotExist())
        assertFalse(globalOptions.isShowTapHelp)
    }

    @Test
    fun nextBookShowsHelpUntilAcknowledged() {
        onView(withId(R.id.tap_table)).check(matches(isDisplayed()))
        // Tear down the guide before the test activity clears its preferences.
        onActivity {
            val manager = it.supportFragmentManager
            val guide = requireNotNull(manager.findFragmentByTag(TapHelpFragment.TAG))
            manager.beginTransaction().remove(guide).commitNow()
        }
        assertTrue(globalOptions.isShowTapHelp)

        onActivity { it.processIntentAndCheckPermission(BookDescription.MD_SPEC.toOpenIntent()) }
        onView(withId(R.id.tap_table)).check(matches(isDisplayed())).perform(click())
        assertFalse(globalOptions.isShowTapHelp)

        onActivity { it.processIntentAndCheckPermission(BookDescription.SICP.toOpenIntent()) }
        onView(withId(R.id.tap_table)).check(doesNotExist())
        onActivity { assertEquals(BookDescription.SICP.asPath(), it.controller?.document?.filePath) }
    }
}

class BookWithStartTapScreen :
    BaseViewerActivityTest(
        BookDescription.SICP,
        BookDescription.SICP.toOpenIntent {
            putExtra(GlobalOptions.SHOW_TAP_HELP, true)
        }) {

    @Test
    fun testStartScreen() {
        onView(withId(R.id.tap_table)).check(matches(isDisplayed()))
        assertTrue(globalOptions.isShowTapHelp)
        checkSizeAndPosition()

        onView(withId(R.id.tap_table)).perform(click())
        onView(withId(R.id.tap_table)).check(doesNotExist())
        assertFalse(globalOptions.isShowTapHelp)
    }

    private fun checkSizeAndPosition() {
        onActivity { activity ->
            val fragment = activity.supportFragmentManager.findFragmentByTag(TapHelpFragment.TAG)!!
            val guide = fragment.requireView() as ViewGroup
            val scene = activity.view
            val fullScene = activity.findViewById<View>(R.id.orion_full_scene)
            assertEquals(fullScene.width, guide.width)
            assertEquals(fullScene.height, guide.height)
            assertEquals(fullScene.top, guide.top)
            assertEquals(fullScene.left, guide.left)

            fun screenX(view: View): Int {
                val position = IntArray(2)
                view.getLocationOnScreen(position)
                return position[0]
            }

            fun label(res: Int) = guide.children.filterIsInstance<TextView>().single { it.text == activity.getString(res) }
            fun checkCenter(res: Int, expected: Int) {
                val view = label(res)
                assertEquals(screenX(scene) + expected.toDouble(), screenX(view) + view.width / 2.0, 1.0)
            }

            checkCenter(R.string.action_prev_page, scene.width / 3)
            checkCenter(R.string.tap_guide_menu, scene.width / 2)
            checkCenter(R.string.action_next_page, 2 * scene.width / 3)
            assertTrue(label(R.string.tap_guide_settings).textSize < label(R.string.tap_guide_title).textSize)
        }
    }
}

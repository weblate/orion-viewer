package universe.constellation.orion.viewer.test.espresso

import android.app.Dialog
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import universe.constellation.orion.viewer.FallbackDialogs
import universe.constellation.orion.viewer.OrionViewerActivity
import universe.constellation.orion.viewer.test.framework.BaseTestWithActivity
import universe.constellation.orion.viewer.test.framework.BookDescription
import universe.constellation.orion.viewer.test.framework.onActivity

class ViewerDialogLifecycleTest : BaseTestWithActivity(BookDescription.SICP.toOpenIntent()) {
    @Test
    fun closingViewerDismissesSelection() = checkDismissed { activity ->
        activity.selectionAutomata.startTextSelection(isSingleWord = true, translate = false)
        activity.selectionAutomata.dialog
    }

    @Test
    fun closingViewerDismissesFallbackDialog() = checkDismissed { activity ->
        FallbackDialogs().createBadIntentFallbackDialog(activity, null, activity.intent).apply { show() }
    }

    private fun checkDismissed(show: (OrionViewerActivity) -> Dialog) {
        Espresso.onIdle()
        val dialog = onActivity { show(it).also { window -> assertTrue(window.isShowing) } }
        activityScenarioRule.scenario.moveToState(Lifecycle.State.DESTROYED)
        assertFalse(dialog.isShowing)
    }
}

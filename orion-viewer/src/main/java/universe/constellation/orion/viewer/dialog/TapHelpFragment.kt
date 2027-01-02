package universe.constellation.orion.viewer.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import universe.constellation.orion.viewer.OrionViewerActivity
import universe.constellation.orion.viewer.analytics.TAP_HELP_DIALOG
import universe.constellation.orion.viewer.prefs.GlobalOptions

class TapHelpFragment : Fragment() {

    companion object {
        const val TAG = "TAP_HELP"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val reader = requireActivity() as OrionViewerActivity
        return TapHelpView(reader, reader.view)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val reader = requireActivity() as OrionViewerActivity
        fun acknowledge() {
            reader.globalOptions.saveBooleanProperty(GlobalOptions.SHOW_TAP_HELP, false)
            parentFragmentManager.beginTransaction().remove(this).commit()
        }
        view.setOnClickListener { acknowledge() }
        reader.onBackPressedDispatcher.addCallback(viewLifecycleOwner) { acknowledge() }
        reader.analytics.dialog(TAP_HELP_DIALOG, true)
    }

    override fun onDestroyView() {
        (activity as? OrionViewerActivity)?.analytics?.dialog(TAP_HELP_DIALOG, false)
        super.onDestroyView()
    }
}

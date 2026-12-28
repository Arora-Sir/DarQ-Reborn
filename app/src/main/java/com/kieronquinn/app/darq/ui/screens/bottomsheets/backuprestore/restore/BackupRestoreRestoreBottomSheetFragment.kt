package com.kieronquinn.app.darq.ui.screens.bottomsheets.backuprestore.restore

import android.os.Bundle
import com.kieronquinn.app.darq.utils.Toasts
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.kieronquinn.app.darq.R
import com.kieronquinn.app.darq.components.settings.RestoreGroup
import com.kieronquinn.app.darq.databinding.FragmentBottomSheetRestoreBinding
import com.kieronquinn.app.darq.ui.base.BaseBottomSheetFragment
import com.kieronquinn.app.darq.ui.screens.container.ContainerSharedViewModel
import com.kieronquinn.app.darq.utils.extensions.navGraphViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class BackupRestoreRestoreBottomSheetFragment: BaseBottomSheetFragment<FragmentBottomSheetRestoreBinding>(FragmentBottomSheetRestoreBinding::inflate) {

    private val viewModel by viewModel<BackupRestoreRestoreViewModel>()
    private val arguments by navArgs<BackupRestoreRestoreBottomSheetFragmentArgs>()
    private val sharedViewModel by navGraphViewModel<ContainerSharedViewModel>(R.id.nav_graph_main)

    override val cancelable = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding){
            ViewCompat.setOnApplyWindowInsetsListener(root){ view, insets ->
                val bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
                val extraPadding = resources.getDimension(R.dimen.padding_8).toInt()
                view.updatePadding(bottom = bottomInset + extraPadding)
                insets
            }
        }
        setupChooser()
        lifecycleScope.launchWhenResumed {
            viewModel.state.collect {
                //A restore that is already running after a rotation shows its progress, not the tick boxes
                if (it !is BackupRestoreRestoreViewModel.State.Idle) showRestoring()
                if (it is BackupRestoreRestoreViewModel.State.Complete) handleComplete(it.result)
            }
        }
    }

    private fun setupChooser() = with(binding){
        val boxes = mapOf(
            fragmentRestoreApps to RestoreGroup.APPS,
            fragmentRestoreAppearance to RestoreGroup.APPEARANCE,
            fragmentRestoreLanguage to RestoreGroup.LANGUAGE,
            fragmentRestoreOther to RestoreGroup.OTHER
        )
        isCancelable = true
        boxes.keys.forEach { box ->
            box.setOnCheckedChangeListener { _, _ -> fragmentRestoreConfirm.isEnabled = boxes.keys.any { it.isChecked } }
        }
        fragmentRestoreCancel.setOnClickListener { dismiss() }
        fragmentRestoreConfirm.setOnClickListener {
            viewModel.setOutputUri(arguments.uri, boxes.filterKeys { it.isChecked }.values.toSet())
        }
    }

    private fun showRestoring() = with(binding){
        isCancelable = false
        fragmentRestoreTitle.setText(R.string.item_backup_restore_restore_running)
        fragmentRestoreChoose.visibility = View.GONE
        fragmentRestoreProgress.visibility = View.VISIBLE
    }

    private fun handleComplete(result: BackupRestoreRestoreViewModel.Result){
        when(result){
            BackupRestoreRestoreViewModel.Result.SUCCESS -> {
                Toasts.show(requireContext(), R.string.item_backup_restore_restore_success, long = true)
                sharedViewModel.onRestoreSuccess()
            }
            BackupRestoreRestoreViewModel.Result.FAILED -> {
                Toasts.show(requireContext(), R.string.item_backup_restore_restore_failed, long = true)
            }
        }
    }

}
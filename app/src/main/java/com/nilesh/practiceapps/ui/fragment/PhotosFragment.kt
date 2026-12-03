package com.nilesh.practiceapps.ui.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.core.view.MenuItemCompat
import androidx.core.view.forEach
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.color.MaterialColors
import com.nilesh.practiceapps.R
import com.nilesh.practiceapps.databinding.FragmentPhotosBinding
import com.nilesh.practiceapps.network.ResponseStatus
import com.nilesh.practiceapps.ui.adapter.PhotoAdapter
import com.nilesh.practiceapps.ui.theme.ThemeMode
import com.nilesh.practiceapps.ui.theme.ThemeViewModel
import com.nilesh.practiceapps.utils.CommonUtils
import com.nilesh.practiceapps.viewmodel.PhotoDetailsListViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * The XML-based screen of the app (Photos): layout inflated from XML with ViewBinding, RecyclerView,
 * SwipeRefreshLayout and a collapsing Material toolbar. The other screens are Jetpack Compose.
 * It is hosted inside the Compose navigation with AndroidFragment (see AppNavigation).
 */
@AndroidEntryPoint
class PhotosFragment : Fragment(R.layout.fragment_photos) {

    // Activity scope so the list survives switching tabs (the fragment itself is removed when you leave it).
    private val viewModel: PhotoDetailsListViewModel by activityViewModels()
    private val themeViewModel: ThemeViewModel by activityViewModels()

    private var binding: FragmentPhotosBinding? = null
    private val adapter = PhotoAdapter()
    private var loading = false
    private var offline = false
    private var ascending: Boolean? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentPhotosBinding.bind(view).also { binding = it }

        // GESTURE NAV: the app bar uses fitsSystemWindows for the status bar. Bottom is handled by the Compose host
        // (tab bar, or Modifier.aboveNavigationBar() in the rail layout); see ui/theme/SystemInsets.kt.

        val spans = (resources.configuration.screenWidthDp / 360).coerceAtLeast(1)
        b.recycler.layoutManager = GridLayoutManager(requireContext(), spans)
        b.recycler.adapter = adapter

        val iconTint = ColorStateList.valueOf(
            MaterialColors.getColor(b.toolbar, com.google.android.material.R.attr.colorOnSurfaceVariant)
        )
        b.toolbar.inflateMenu(R.menu.menu_photos)
        b.toolbar.menu.forEach { MenuItemCompat.setIconTintList(it, iconTint) }
        b.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_sort -> showSortMenu(b.toolbar.findViewById(R.id.action_sort))
                R.id.action_theme -> showThemeMenu(b.toolbar.findViewById(R.id.action_theme))
            }
            true
        }

        b.swipeRefresh.setColorSchemeColors(MaterialColors.getColor(b.root, androidx.appcompat.R.attr.colorPrimary))
        b.swipeRefresh.setProgressBackgroundColorSchemeColor(
            MaterialColors.getColor(b.root, com.google.android.material.R.attr.colorSurfaceContainerHigh)
        )
        b.swipeRefresh.setOnRefreshListener { load() }
        b.stateAction.setOnClickListener { load() }

        viewModel.photoDetailsListLiveData.observe(viewLifecycleOwner) {
            adapter.submitList(it.toList())
            render()
        }
        viewModel.loaderLiveData.observe(viewLifecycleOwner) {
            loading = false
            render()
        }

        if (viewModel.photoDetailsListLiveData.value == null) load() else render()
    }

    private fun load() {
        if (CommonUtils.isConnected(requireContext())) {
            offline = false
            loading = true
            viewModel.callUsersApi(0, 40)
        } else {
            offline = true
            loading = false
        }
        render()
    }

    private fun render() {
        val b = binding ?: return
        val empty = adapter.currentList.isEmpty()
        b.swipeRefresh.isRefreshing = loading && !empty
        b.progress.isVisible = loading && empty
        b.recycler.isVisible = !empty
        val state = when {
            !empty || (loading && empty) -> null
            offline -> Triple(R.drawable.ic_cloud_off, R.string.offline_title, R.string.offline_message)
            viewModel.loaderLiveData.value?.responseStatus == ResponseStatus.API_ERROR ->
                Triple(R.drawable.ic_error, R.string.error_title, R.string.error_message)
            else -> Triple(R.drawable.ic_photos, R.string.empty_title, R.string.empty_message)
        }
        b.stateView.isVisible = state != null
        state?.let { (icon, title, message) ->
            b.stateIcon.setImageResource(icon)
            b.stateTitle.setText(title)
            b.stateMessage.setText(message)
        }
    }

    private fun showSortMenu(anchor: View) = showChoiceMenu(
        anchor,
        listOf(
            Choice(R.string.sort_ascending, ascending == true) { ascending = true; viewModel.orderPhotoDetailsList(true) },
            Choice(R.string.sort_descending, ascending == false) { ascending = false; viewModel.orderPhotoDetailsList(false) },
        ),
    )

    private fun showThemeMenu(anchor: View) {
        val current = themeViewModel.mode.value
        showChoiceMenu(
            anchor,
            listOf(
                Choice(R.string.theme_system, current == ThemeMode.SYSTEM) { themeViewModel.setMode(ThemeMode.SYSTEM) },
                Choice(R.string.theme_light, current == ThemeMode.LIGHT) { themeViewModel.setMode(ThemeMode.LIGHT) },
                Choice(R.string.theme_dark, current == ThemeMode.DARK) { themeViewModel.setMode(ThemeMode.DARK) },
            ),
        )
    }

    private class Choice(val label: Int, val selected: Boolean, val onPick: () -> Unit)

    private fun showChoiceMenu(anchor: View, choices: List<Choice>) {
        PopupMenu(requireContext(), anchor).apply {
            choices.forEachIndexed { i, c ->
                menu.add(0, i, i, c.label).apply { isCheckable = true; isChecked = c.selected }
            }
            menu.setGroupCheckable(0, true, true)
            setOnMenuItemClickListener { choices[it.itemId].onPick(); true }
        }.show()
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}

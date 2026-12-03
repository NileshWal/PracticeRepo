package com.nilesh.practiceapps.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nilesh.practiceapps.R
import com.nilesh.practiceapps.ui.theme.ThemeMode
import com.nilesh.practiceapps.ui.theme.ThemeViewModel

/** App bar action that opens a menu to choose System default, Light or Dark. */
@Composable
fun ThemeMenuButton(viewModel: ThemeViewModel = hiltViewModel()) {
    val mode by viewModel.mode.collectAsState()
    var expanded by rememberSaveable { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        Icon(painterResource(R.drawable.ic_contrast), contentDescription = stringResource(R.string.theme_title))
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        ThemeItem(R.string.theme_system, mode == ThemeMode.SYSTEM) { expanded = false; viewModel.setMode(ThemeMode.SYSTEM) }
        ThemeItem(R.string.theme_light, mode == ThemeMode.LIGHT) { expanded = false; viewModel.setMode(ThemeMode.LIGHT) }
        ThemeItem(R.string.theme_dark, mode == ThemeMode.DARK) { expanded = false; viewModel.setMode(ThemeMode.DARK) }
    }
}

@Composable
private fun ThemeItem(label: Int, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(label)) },
        onClick = onClick,
        trailingIcon = {
            if (selected) {
                Icon(painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(18.dp))
            }
        },
    )
}

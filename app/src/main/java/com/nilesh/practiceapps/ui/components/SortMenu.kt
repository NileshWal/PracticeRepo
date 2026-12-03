package com.nilesh.practiceapps.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nilesh.practiceapps.R

/** App bar action that opens a small menu to pick ascending or descending order. */
@Composable
fun SortMenuButton(ascending: Boolean?, onSelect: (ascending: Boolean) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        Icon(painterResource(R.drawable.ic_sort), contentDescription = stringResource(R.string.sort))
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        SortItem(R.string.sort_ascending, selected = ascending == true) {
            expanded = false
            onSelect(true)
        }
        SortItem(R.string.sort_descending, selected = ascending == false) {
            expanded = false
            onSelect(false)
        }
    }
}

@Composable
private fun SortItem(label: Int, selected: Boolean, onClick: () -> Unit) {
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

package com.nilesh.practiceapps.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nilesh.practiceapps.R
import com.nilesh.practiceapps.database.model.UserRecordsListDetails
import com.nilesh.practiceapps.network.ResponseStatus
import com.nilesh.practiceapps.ui.components.AppSearchField
import com.nilesh.practiceapps.ui.components.IconLine
import com.nilesh.practiceapps.ui.components.InfoPill
import com.nilesh.practiceapps.ui.components.SkeletonCard
import com.nilesh.practiceapps.ui.components.SortMenuButton
import com.nilesh.practiceapps.ui.components.StateMessage
import com.nilesh.practiceapps.ui.components.ThemeMenuButton
import com.nilesh.practiceapps.utils.CommonUtils
import com.nilesh.practiceapps.viewmodel.UserRecordsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleScreen(
    onOpenMap: (UserRecordsListDetails) -> Unit,
    viewModel: UserRecordsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val people = viewModel.userRecordsSnapshotStateList
    val loader by viewModel.loaderLiveData.observeAsState()
    var loading by rememberSaveable { mutableStateOf(people.isEmpty()) }
    var offline by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var ascending by rememberSaveable { mutableStateOf<Boolean?>(null) }

    fun load() {
        if (CommonUtils.isConnected(context)) {
            offline = false
            loading = true
            viewModel.callUserRecordsApi(0, 20)
        } else {
            offline = true
            loading = false
        }
    }

    LaunchedEffect(Unit) { if (people.isEmpty()) load() }
    LaunchedEffect(loader) { if (loader != null) loading = false }

    val visible by remember(query) {
        derivedStateOf {
            val q = query.trim()
            if (q.isEmpty()) people.toList()
            else people.filter { person ->
                listOf(person.firstName, person.lastName, person.job, person.city, person.country)
                    .any { it?.contains(q, ignoreCase = true) == true }
            }
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.people_title)) },
                actions = {
                    ThemeMenuButton()
                    SortMenuButton(ascending) {
                        ascending = it
                        viewModel.orderUserList(it)
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            if (people.isNotEmpty()) {
                AppSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(R.string.search_people),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            PullToRefreshBox(
                isRefreshing = loading && people.isNotEmpty(),
                onRefresh = ::load,
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    people.isEmpty() && loading -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 340.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        userScrollEnabled = false,
                    ) { items(5) { SkeletonCard() } }

                    people.isEmpty() && offline -> StateMessage(
                        icon = R.drawable.ic_cloud_off,
                        title = stringResource(R.string.offline_title),
                        message = stringResource(R.string.offline_message),
                        actionLabel = stringResource(R.string.retry),
                        onAction = ::load,
                    )

                    people.isEmpty() && loader?.responseStatus == ResponseStatus.API_ERROR -> StateMessage(
                        icon = R.drawable.ic_error,
                        title = stringResource(R.string.error_title),
                        message = stringResource(R.string.error_message),
                        actionLabel = stringResource(R.string.retry),
                        onAction = ::load,
                    )

                    people.isEmpty() -> StateMessage(
                        icon = R.drawable.ic_people,
                        title = stringResource(R.string.empty_title),
                        message = stringResource(R.string.empty_message),
                        actionLabel = stringResource(R.string.retry),
                        onAction = ::load,
                    )

                    visible.isEmpty() -> StateMessage(
                        icon = R.drawable.ic_search,
                        title = stringResource(R.string.no_results_title),
                        message = stringResource(R.string.no_results_message, query.trim()),
                    )

                    else -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 340.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        itemsIndexed(visible) { index, person ->
                            PersonCard(person = person, colorIndex = index, onClick = { onOpenMap(person) })
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonCard(person: UserRecordsListDetails, colorIndex: Int, onClick: () -> Unit) {
    val fullName = listOfNotNull(person.firstName, person.lastName).joinToString(" ")
        .ifBlank { stringResource(R.string.unknown_person) }
    val address = listOf(person.street, person.city, person.state, person.country, person.zipcode)
        .filter { !it.isNullOrBlank() }
        .joinToString(", ")
    val gender = when (person.gender?.lowercase()) {
        "male" -> stringResource(R.string.gender_male)
        "female" -> stringResource(R.string.gender_female)
        null, "" -> null
        else -> stringResource(R.string.gender_other)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(name = fullName, colorIndex = colorIndex)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp),
                ) {
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!person.job.isNullOrBlank()) {
                        Text(
                            text = person.job.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.ic_place),
                    contentDescription = stringResource(R.string.view_on_map),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                gender?.let { InfoPill(it) }
                if (!person.dateOfBirth.isNullOrBlank()) {
                    InfoPill(stringResource(R.string.born_on, person.dateOfBirth.orEmpty()))
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!person.email.isNullOrBlank()) IconLine(R.drawable.ic_email, person.email.orEmpty(), maxLines = 1)
                if (!person.phone.isNullOrBlank()) IconLine(R.drawable.ic_phone, person.phone.orEmpty(), maxLines = 1)
                if (address.isNotBlank()) IconLine(R.drawable.ic_place, address)
            }
        }
    }
}

@Composable
private fun Avatar(name: String, colorIndex: Int) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (colorIndex % 3) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
        else -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
    val initials = name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(container, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            color = content,
        )
    }
}

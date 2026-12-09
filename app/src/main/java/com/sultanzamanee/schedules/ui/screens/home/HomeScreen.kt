@file:OptIn(ExperimentalMaterial3Api::class)

package com.sultanzamanee.schedules.ui.screens.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sultanzamanee.schedules.R
import com.sultanzamanee.schedules.domain.model.Schedule
import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import com.sultanzamanee.schedules.ui.components.ConfirmDialog
import com.sultanzamanee.schedules.ui.components.EmptyState
import com.sultanzamanee.schedules.ui.components.EventCard
import com.sultanzamanee.schedules.ui.components.LanguageDialog
import com.sultanzamanee.schedules.ui.components.NameDialog
import com.sultanzamanee.schedules.ui.components.SchedulesPane
import com.sultanzamanee.schedules.ui.components.currentLocale
import com.sultanzamanee.schedules.ui.viewmodel.AppViewModelProvider
import com.sultanzamanee.schedules.ui.viewmodel.HomeUiState
import com.sultanzamanee.schedules.ui.viewmodel.HomeViewModel
import com.sultanzamanee.schedules.util.PermissionUtils
import com.sultanzamanee.schedules.util.WeekDays
import com.sultanzamanee.schedules.util.localizedName
import kotlinx.coroutines.launch
import java.time.LocalDate

private sealed interface HomeDialog {
    data object Create : HomeDialog
    data class Rename(val schedule: Schedule) : HomeDialog
    data class DeleteSchedule(val schedule: Schedule) : HomeDialog
    data class DeleteEvent(val event: ScheduleEvent) : HomeDialog
    data object Language : HomeDialog
}

@Composable
fun HomeScreen(
    onAddEvent: (scheduleId: Long, day: Int) -> Unit,
    onEditEvent: (scheduleId: Long, eventId: Long, day: Int) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<HomeDialog?>(null) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp // tablets / large foldables: two-pane layout
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight()
                ) {
                    SchedulesPane(
                        schedules = state.schedules,
                        activeId = state.active?.id,
                        onSelect = viewModel::selectSchedule,
                        onNew = { dialog = HomeDialog.Create },
                        onRename = { dialog = HomeDialog.Rename(it) },
                        onDelete = { dialog = HomeDialog.DeleteSchedule(it) },
                        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)
                    )
                }
                VerticalDivider()
                ScheduleContent(
                    modifier = Modifier.weight(1f),
                    state = state,
                    events = events,
                    showMenu = false,
                    onMenu = {},
                    onNewSchedule = { dialog = HomeDialog.Create },
                    onLanguage = { dialog = HomeDialog.Language },
                    onAddEvent = onAddEvent,
                    onEditEvent = onEditEvent,
                    onDeleteEvent = { dialog = HomeDialog.DeleteEvent(it) }
                )
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        SchedulesPane(
                            schedules = state.schedules,
                            activeId = state.active?.id,
                            onSelect = {
                                viewModel.selectSchedule(it)
                                scope.launch { drawerState.close() }
                            },
                            onNew = {
                                dialog = HomeDialog.Create
                                scope.launch { drawerState.close() }
                            },
                            onRename = { dialog = HomeDialog.Rename(it) },
                            onDelete = { dialog = HomeDialog.DeleteSchedule(it) }
                        )
                    }
                }
            ) {
                ScheduleContent(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    events = events,
                    showMenu = true,
                    onMenu = { scope.launch { drawerState.open() } },
                    onNewSchedule = { dialog = HomeDialog.Create },
                    onLanguage = { dialog = HomeDialog.Language },
                    onAddEvent = onAddEvent,
                    onEditEvent = onEditEvent,
                    onDeleteEvent = { dialog = HomeDialog.DeleteEvent(it) }
                )
            }
        }
    }

    when (val d = dialog) {
        null -> Unit
        HomeDialog.Create -> NameDialog(
            title = stringResource(R.string.new_schedule),
            label = stringResource(R.string.schedule_name),
            initial = "",
            confirmLabel = stringResource(R.string.create),
            onConfirm = { viewModel.createSchedule(it); dialog = null },
            onDismiss = { dialog = null }
        )
        is HomeDialog.Rename -> NameDialog(
            title = stringResource(R.string.rename_schedule),
            label = stringResource(R.string.schedule_name),
            initial = d.schedule.name,
            confirmLabel = stringResource(R.string.save),
            onConfirm = { viewModel.renameSchedule(d.schedule.id, it); dialog = null },
            onDismiss = { dialog = null }
        )
        is HomeDialog.DeleteSchedule -> ConfirmDialog(
            title = stringResource(R.string.delete_schedule_title),
            message = stringResource(R.string.delete_schedule_message, d.schedule.name),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = { viewModel.deleteSchedule(d.schedule.id); dialog = null },
            onDismiss = { dialog = null }
        )
        is HomeDialog.DeleteEvent -> ConfirmDialog(
            title = stringResource(R.string.delete_event_title),
            message = stringResource(R.string.delete_event_message, d.event.title),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = { viewModel.deleteEvent(d.event.id); dialog = null },
            onDismiss = { dialog = null }
        )
        HomeDialog.Language -> LanguageDialog(onDismiss = { dialog = null })
    }
}

@Composable
private fun ScheduleContent(
    modifier: Modifier,
    state: HomeUiState,
    events: List<ScheduleEvent>,
    showMenu: Boolean,
    onMenu: () -> Unit,
    onNewSchedule: () -> Unit,
    onLanguage: () -> Unit,
    onAddEvent: (Long, Int) -> Unit,
    onEditEvent: (Long, Long, Int) -> Unit,
    onDeleteEvent: (ScheduleEvent) -> Unit
) {
    val active = state.active
    val days = WeekDays.ordered
    val locale = currentLocale()
    val pagerState = rememberPagerState(initialPage = days.indexOf(LocalDate.now().dayOfWeek).coerceAtLeast(0)) { days.size }
    val scope = rememberCoroutineScope()
    var overflowOpen by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.app_logo),
                            contentDescription = stringResource(R.string.logo_desc),
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = active?.name ?: stringResource(R.string.app_name),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (showMenu) {
                        IconButton(onClick = onMenu) {
                            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.schedules_title))
                        }
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { overflowOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = overflowOpen, onDismissRequest = { overflowOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.language)) },
                                onClick = { overflowOpen = false; onLanguage() }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (active != null) {
                ExtendedFloatingActionButton(
                    onClick = { onAddEvent(active.id, days[pagerState.currentPage].value) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.add_event)) }
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                state.loading -> Unit
                active == null -> EmptyState(
                    title = stringResource(R.string.no_schedules_title),
                    body = stringResource(R.string.no_schedules_body),
                    logoSize = 120.dp,
                    action = {
                        Button(onClick = onNewSchedule) { Text(stringResource(R.string.create_schedule)) }
                    }
                )
                else -> Column(Modifier.fillMaxSize()) {
                    ReminderPermissionBanners(hasReminders = events.any { it.hasReminder })
                    ScrollableTabRow(
                        selectedTabIndex = pagerState.currentPage,
                        edgePadding = 12.dp,
                        containerColor = MaterialTheme.colorScheme.background
                    ) {
                        days.forEachIndexed { index, day ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                                text = { Text(day.localizedName(locale)) }
                            )
                        }
                    }
                    HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                        val dayEvents = remember(events, page) {
                            events.filter { it.occursOn(days[page]) }.sortedBy { it.startMinutes }
                        }
                        DayPage(
                            events = dayEvents,
                            onClick = { onEditEvent(active.id, it.id, days[page].value) },
                            onDelete = onDeleteEvent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayPage(
    events: List<ScheduleEvent>,
    onClick: (ScheduleEvent) -> Unit,
    onDelete: (ScheduleEvent) -> Unit
) {
    if (events.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.no_events_title),
            body = stringResource(R.string.no_events_body),
            logoSize = 72.dp
        )
        return
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(events, key = { it.id }) { event ->
                EventCard(
                    event = event,
                    onClick = { onClick(event) },
                    onDelete = { onDelete(event) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun ReminderPermissionBanners(hasReminders: Boolean) {
    val context = LocalContext.current
    var notificationsOk by remember { mutableStateOf(true) }
    var exactOk by remember { mutableStateOf(true) }
    var alreadyAsked by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        notificationsOk = PermissionUtils.areNotificationsEnabled(context)
        exactOk = PermissionUtils.canScheduleExactAlarms(context)
        onPauseOrDispose { }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsOk = PermissionUtils.areNotificationsEnabled(context)
    }

    if (!hasReminders) return
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (!notificationsOk) {
            PermissionBanner(stringResource(R.string.permission_notifications_body)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !alreadyAsked) {
                    alreadyAsked = true
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    context.startActivity(PermissionUtils.notificationSettingsIntent(context))
                }
            }
        }
        if (!exactOk) {
            PermissionBanner(stringResource(R.string.permission_alarm_body)) {
                PermissionUtils.exactAlarmSettingsIntent(context)?.let { context.startActivity(it) }
            }
        }
    }
}

@Composable
private fun PermissionBanner(text: String, onGrant: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onGrant) { Text(stringResource(R.string.permission_grant)) }
        }
    }
}

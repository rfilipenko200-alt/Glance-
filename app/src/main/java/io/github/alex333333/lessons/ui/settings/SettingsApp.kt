package io.github.alex333333.lessons.ui.settings

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import io.github.alex333333.lessons.core.Config
import io.github.alex333333.lessons.data.ConfigRepository
import java.time.LocalDate

/** Applies a change to the stored config (and redraws the widget). */
internal typealias ConfigUpdate = (transform: (Config) -> Config) -> Unit

internal enum class SettingsTab(val label: String, val subtitle: String) {
    Bells("ЗВОНКИ", "ТАК ВИДЖЕТ ВЫГЛЯДИТ СЕЙЧАС"),
    Week("НЕДЕЛЯ", "ПРЕДМЕТЫ ПО ДНЯМ НЕДЕЛИ"),
    Changes("ЗАМЕНЫ", "ОТМЕНЫ, ЗАМЕНЫ, КАНИКУЛЫ"),
    Look("ВИД", "ТЕМА И ШРИФТ"),
}

@Composable
fun SettingsApp() {
    SettingsTheme {
        val context = LocalContext.current
        val repository = remember(context) { ConfigRepository.get(context) }
        val config by repository.config.collectAsState(initial = null)
        val update: ConfigUpdate = repository::launchUpdate
        // The day whose one-day change is open; the editor replaces the whole screen.
        var editingDay by rememberSaveable { mutableStateOf<LocalDate?>(null) }
        // Keeps the tabs' scroll and picks while the editor is open.
        val tabsState = rememberSaveableStateHolder()
        val focusManager = LocalFocusManager.current
        val screen = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()

        val light = config?.light == true
        val view = LocalView.current
        SideEffect {
            Palette.light = light
            (view.context as? Activity)?.window?.let { window ->
                val bars = WindowCompat.getInsetsController(window, view)
                bars.isAppearanceLightStatusBars = light
                bars.isAppearanceLightNavigationBars = light
            }
        }
        var section by rememberSaveable { mutableStateOf(Section.Today) }
        // Settings: null is the list, otherwise one of its pages.
        var page by rememberSaveable { mutableStateOf<SettingsTab?>(null) }
        var widgets by rememberSaveable { mutableStateOf(false) }
        fun back() {
            focusManager.clearFocus()
            page = null
            widgets = false
        }
        fun open(tab: SettingsTab) {
            section = Section.Settings
            widgets = false
            page = tab
        }
        BackHandler(enabled = editingDay == null && section == Section.Settings && (page != null || widgets)) { back() }

        Box(
            Modifier
                .fillMaxSize()
                .background(Palette.Background),
        ) {
            // Blank until the stored config arrives, so defaults never flash.
            val current = config
            val day = editingDay
            when {
                current == null -> Unit
                day != null -> ChangeDayEditor(current, day, update, onClose = { editingDay = null }, modifier = screen)
                else -> Column(screen) {
                    Box(Modifier.weight(1f)) {
                        val key = "${section.name}-${page?.name}-$widgets"
                        tabsState.SaveableStateProvider(key) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                when (section) {
                                    Section.Today -> TodayScreen(current, onSetup = { open(SettingsTab.Bells) })
                                    Section.Week -> WeekScreen(current)
                                    Section.Homework -> HomeworkScreen(current)
                                    Section.Settings -> {
                                        val tab = page
                                        if (tab == null && !widgets) {
                                            SettingsHome(current, onOpen = ::open, onWidgets = { widgets = true })
                                        } else {
                                            PageHeader(tab?.title ?: "Виджеты", ::back)
                                            when (tab) {
                                                SettingsTab.Bells -> BellsTab(current, update)
                                                SettingsTab.Week -> ScheduleTab(current, update, onAddBells = { open(SettingsTab.Bells) })
                                                SettingsTab.Changes -> ChangesTab(current, update, onEditDay = { editingDay = it })
                                                SettingsTab.Look -> LookTab(current, update)
                                                null -> WidgetsPage()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (section != Section.Settings) NextBar(current)
                    BottomBar(section) {
                        back()
                        section = it
                    }
                }
            }
        }
    }
}

@Composable
private fun PageHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CircleChevronButton(forward = false, description = "Назад", onClick = onBack)
        Text(title, style = heading(20.sp))
    }
}

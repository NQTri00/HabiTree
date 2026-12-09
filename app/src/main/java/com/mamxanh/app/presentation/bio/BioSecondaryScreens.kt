package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.feature.tasks.presentation.component.TaskCalendar
import com.mamxanh.app.feature.tasks.presentation.component.TaskCalendarDay
import com.mamxanh.app.feature.tasks.presentation.component.TaskCalendarStatus
import com.mamxanh.app.feature.tasks.presentation.navigation.InsightsRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.RestRouteContent
import com.mamxanh.app.feature.tasks.presentation.ui.insights.InsightTaskLink
import com.mamxanh.app.feature.tasks.presentation.ui.insights.InsightsReminderDraft
import com.mamxanh.app.feature.tasks.presentation.ui.insights.TaskInsightsDisplay
import com.mamxanh.app.feature.tasks.presentation.ui.rest.RestScreenState
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

internal fun bioDates(
    date: String,
    count: Int,
): List<String> {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val c = Calendar.getInstance()
    try {
        c.time =
            format.parse(date)!!
    } catch (
        _: Exception,
    ) {
    }
    c.add(Calendar.DATE, 1 - count)
    return (0 until count).map { format.format(c.time).also { c.add(Calendar.DATE, 1) } }
}

private fun calendarStatus(record: String?): TaskCalendarStatus =
    when (record) {
        "SUCCESS" -> TaskCalendarStatus.Completed
        "REST" -> TaskCalendarStatus.Rest
        "PROTECTED" -> TaskCalendarStatus.Protected
        "MISSED" -> TaskCalendarStatus.Missed
        else -> TaskCalendarStatus.Unrecorded
    }

@Composable
private fun LiveCalendar(
    date: String,
    count: Int,
    dayStates: Map<String, String>,
) {
    TaskCalendar(bioDates(date, count).map { TaskCalendarDay(it, calendarStatus(dayStates[it])) })
}

@Composable
private fun BioCalendar(
    world: BioWorld,
    count: Int,
    recordOverride: JSONArray? = null,
) {
    val records = recordOverride ?: world.data.optJSONArray("days")
    val byDate = records?.objects()?.associateBy { it.s("date") }.orEmpty()
    val days =
        bioDates(world.date, count).mapIndexed { index, date ->
            val record = byDate[date]?.s("state")
            val status =
                when {
                    record != null -> calendarStatus(record)
                    records != null -> TaskCalendarStatus.Unrecorded
                    index % 7 == 3 -> TaskCalendarStatus.Rest
                    index % 9 == 5 -> TaskCalendarStatus.Protected
                    index % 3 != 1 -> TaskCalendarStatus.Completed
                    else -> TaskCalendarStatus.Missed
                }
            TaskCalendarDay(date, status)
        }
    TaskCalendar(days)
}

internal fun previewRestRouteContent(
    world: BioWorld,
    ui: BioController,
): RestRouteContent =
    RestRouteContent(
        state =
            RestScreenState(
                tomorrow = world.data.s("tomorrow", "2026-11-18"),
                scheduledDays = world.state.a("rest").strings(),
                tickets = world.state.i("tickets"),
                canBuy = world.coins >= 250,
            ),
        onSchedule = {},
        onBuy = { ui.show("ticket") },
        onProtect = {},
        calendar = { BioCalendar(world, 30) },
        controls = null,
    )

internal fun liveRestRouteContent(
    date: String,
    live: LiveRest,
): RestRouteContent {
    val schedule = live.state.schedule
    return RestRouteContent(
        state =
            RestScreenState(
                tomorrow = schedule?.tomorrow.orEmpty(),
                scheduledDays =
                    schedule
                        ?.days
                        ?.filterValues { it == "REST" }
                        ?.keys
                        ?.toList()
                        .orEmpty(),
                tickets = schedule?.tickets ?: 0,
                canBuy = schedule?.canBuyTicket == true,
            ),
        onSchedule = live::schedule,
        onBuy = live::requestTicket,
        onProtect = live::protect,
        calendar = { LiveCalendar(date, 30, schedule?.days.orEmpty()) },
        controls = live.controls(schedule?.tomorrow.orEmpty()),
    )
}

@Composable
internal fun previewInsightsRouteContent(
    world: BioWorld,
    ui: BioController,
    argument: String,
): InsightsRouteContent {
    val task = world.task(argument)
    val id = task?.s("id").orEmpty()
    val insight =
        if (task == null) {
            null
        } else {
            world.data.a("insights").objects().firstOrNull {
                it.s("taskId") == id
            } ?: json(
                "longest" to 7,
                "rate" to 72,
                "focusMinutes" to 125,
                "commonHour" to "19:00",
                "suggestion" to AppText.text(TextKey.CopyDieuChinhSangNgayThuong939cdd),
            )
        }
    val display =
        if (task == null || insight == null) {
            null
        } else {
            val reminder = world.state.o("reminders").o(id)
            TaskInsightsDisplay(
                id = id,
                title = task.s("title"),
                streak = task.i("streak"),
                longest = insight.i("longest"),
                rate = if (insight.has("rate")) insight.i("rate") else null,
                focusMinutes = insight.i("focusMinutes"),
                commonHour = insight.s("commonHour", AppText.text(TextKey.CopyChuaDuDuLieu414142)),
                suggestion = insight.s("suggestion"),
                minute = reminder.s("minute", "09:00"),
                mode = reminder.s("mode", "OFF"),
                followUp = reminder.b("followUp"),
            )
        }
    val period = ui.preview.insightDays
    var minute by rememberSaveable(id) { mutableStateOf(display?.minute.orEmpty()) }
    var mode by rememberSaveable(id) { mutableStateOf(display?.mode.orEmpty()) }
    var followUp by rememberSaveable(id) { mutableStateOf(display?.followUp == true) }
    return InsightsRouteContent(
        task = display,
        tasks = if (display == null) world.tasks.map { InsightTaskLink(it.s("id"), it.s("title")) } else emptyList(),
        period = period,
        onPeriod = { ui.preview.insightDays = it },
        onAddTask = { ui.go("task-new") },
        onTask = { ui.go("insights", it) },
        onAdjust = { ui.show("adjust", id) },
        onSaveReminder = { _, _, _ -> },
        onSettings = { ui.go("settings") },
        calendar = { BioCalendar(world, period.toInt(), insight?.optJSONArray("days")) },
        reminderDraft = display?.let { InsightsReminderDraft(minute, mode, followUp) },
        editReminder = {
            minute = it.minute
            mode = it.mode
            followUp = it.followUp
        },
    )
}

internal fun liveInsightsRouteContent(
    date: String,
    id: String,
    live: LiveInsights,
): InsightsRouteContent {
    val snapshot = live.state.snapshotsById[id] ?: live.state.snapshot
    val detail =
        snapshot.detail
            ?.takeIf { it.task.id == id }
    val loading = id !in live.state.loadedIds && detail == null
    val display =
        detail?.let {
            TaskInsightsDisplay(
                it.task.id,
                it.task.title,
                it.streak,
                it.longest,
                it.rate,
                it.focusMinutes,
                it.commonHour,
                it.suggestion,
                it.minute,
                it.mode,
                it.followUp,
            )
        }
    return InsightsRouteContent(
        task = display,
        tasks =
            snapshot.tasks
                .map { InsightTaskLink(it.id, it.title) },
        period = live.period,
        onPeriod = live::setPeriod,
        onAddTask = live::addTask,
        onTask = live::openTask,
        onAdjust = { live.requestAdjustment(id) },
        onSaveReminder = { minute, mode, follow -> live.saveReminder(id, InsightsReminderDraft(minute, mode, follow)) },
        onSettings = live::openSettings,
        calendar = { LiveCalendar(date, live.period.toInt(), detail?.days.orEmpty()) },
        reminderDraft = display?.let { live.state.reminders[id] ?: InsightsReminderDraft(it.minute, it.mode, it.followUp) },
        editReminder = { live.editReminder(id, it) },
        busy = live.state.busy,
        loading = loading,
    )
}

@Preview(name = "Calendar with varied statuses", widthDp = 335, showBackground = true)
@Preview(name = "Calendar at large text", widthDp = 280, fontScale = 1.5f, showBackground = true)
@Composable
private fun BioCalendarPreview() {
    val world = rememberBioPreviewWorld()
    BioTheme(world, "1") { BioCalendar(world, count = 14) }
}

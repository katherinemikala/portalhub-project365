package com.portal.calendar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.time.LocalDate
import java.time.ZoneId

enum class DailyBoard(val key: String, val label: String, val heading: String) {
    WORKOUTS("workouts", "Workouts", "Today's Workouts"),
    SCHOOL("school", "School", "Today's Assignments"),
    CHORES("chores", "Chores", "Today's Chores");

    fun render(ctx: Context, tab: ListsTab, source: String, inbox: Map<String, List<EventInstance>>) {
        when {
            source.startsWith("list:") -> {
                val listId = source.removePrefix("list:")
                val lists = JSONArray(FamilyLists.json(ctx))
                val list = (0 until lists.length()).asSequence().map(lists::getJSONObject)
                    .firstOrNull { it.optString("id") == listId }
                tab.renderDaily(list?.getJSONArray("items") ?: JSONArray(),
                    if (list == null) "This shared list is unavailable" else "Nothing here yet") {
                    tab.toggleListItem(listId, it)
                }
            }
            source.startsWith("inbox:") -> {
                val items = JSONArray()
                val url = source.removePrefix("inbox:")
                val zone = ZoneId.systemDefault()
                val today = LocalDate.now(zone)
                val done = Data.readObject(ctx, COMPLETIONS)
                for (event in eventsOn(inbox[url].orEmpty(), today, zone)) {
                    val id = completionKey(url, event)
                    items.put(JSONObject().put("id", id).put("text", event.title)
                        .put("description", event.description.orEmpty()).put("done", done.optBoolean(id)))
                }
                tab.renderDaily(items, if (url in inbox) "Nothing scheduled today"
                    else "Waiting for this inbox calendar to sync") { item ->
                    val id = item.getString("id")
                    Data.mutateObject(ctx, COMPLETIONS) { saved ->
                        if (saved.optBoolean(id)) saved.remove(id) else saved.put(id, true)
                    }
                    App.instance.notifyDataChanged()
                }
            }
            else -> tab.renderDaily(JSONArray(), "Choose a source in Settings → Project 365") {}
        }
    }

    private fun completionKey(url: String, event: EventInstance): String {
        val identity = JSONArray().put(url).put(event.uid)
        if (event.recurring || event.uid.isEmpty()) identity.put(event.occurrenceStart)
        if (event.uid.isEmpty()) identity.put(event.title).put(event.end).put(event.description)
        return MessageDigest.getInstance("SHA-256").digest(identity.toString().toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    companion object {
        internal fun eventsOn(events: List<EventInstance>, date: LocalDate, zone: ZoneId): List<EventInstance> {
            val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            return events.filter { it.overlaps(start, end) }
        }

        const val SOURCES = "daily_boards"
        const val COMPLETIONS = "daily_board_done.json"
    }
}

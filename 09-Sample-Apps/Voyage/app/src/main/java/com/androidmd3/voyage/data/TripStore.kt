package com.androidmd3.voyage.data

import android.content.Context
import androidx.core.content.edit
import com.androidmd3.voyage.data.model.ChecklistItem
import com.androidmd3.voyage.data.model.ItineraryCategory
import com.androidmd3.voyage.data.model.ItineraryItem
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripDay
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * 行程本地持久化。
 *
 * 用平台自带的 `org.json`，不引入 Room / DataStore / kotlinx.serialization。
 * 失败（损坏、老版本）时返回 null，由 Repository 回退到内置示例数据，不崩。
 */
class TripStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): List<Trip>? {
        val raw = prefs.getString(KEY_TRIPS, null) ?: return null
        return runCatching { decode(raw) }.getOrNull()
    }

    fun save(trips: List<Trip>) {
        prefs.edit { putString(KEY_TRIPS, encode(trips)) }
    }

    fun reset() {
        prefs.edit { remove(KEY_TRIPS) }
    }

    private fun encode(trips: List<Trip>): String {
        val root = JSONObject()
        root.put("version", VERSION)
        val array = JSONArray()
        trips.forEach { trip -> array.put(trip.toJson()) }
        root.put("trips", array)
        return root.toString()
    }

    private fun decode(raw: String): List<Trip> {
        val root = JSONObject(raw)
        val array = root.optJSONArray("trips") ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                array.optJSONObject(index)?.toTrip()?.let(::add)
            }
        }
    }

    private fun Trip.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("destinationId", destinationId)
        put("start", startDate.toString())
        put("end", endDate.toString())
        put("travelers", travelers)
        put("notes", notes)
        put("favorite", favorite)
        put("days", JSONArray().apply {
            days.forEach { day ->
                put(JSONObject().apply {
                    put("date", day.date.toString())
                    put("items", JSONArray().apply {
                        day.items.forEach { item ->
                            put(JSONObject().apply {
                                put("id", item.id)
                                put("time", item.time)
                                put("title", item.title)
                                put("category", item.category.name)
                                put("note", item.note)
                                put("done", item.done)
                            })
                        }
                    })
                })
            }
        })
        put("checklist", JSONArray().apply {
            checklist.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("text", item.text)
                    put("done", item.done)
                })
            }
        })
    }

    private fun JSONObject.toTrip(): Trip? {
        val id = optString("id").takeIf { it.isNotBlank() } ?: return null
        val start = runCatching { LocalDate.parse(optString("start")) }.getOrNull() ?: return null
        val end = runCatching { LocalDate.parse(optString("end")) }.getOrNull() ?: start
        return Trip(
            id = id,
            title = optString("title", "未命名行程"),
            destinationId = optString("destinationId"),
            startDate = start,
            endDate = end,
            travelers = optInt("travelers", 1).coerceAtLeast(1),
            notes = optString("notes"),
            favorite = optBoolean("favorite", false),
            days = optJSONArray("days").toTripDays(),
            checklist = optJSONArray("checklist").toChecklist(),
        )
    }

    private fun JSONArray?.toTripDays(): List<TripDay> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val day = optJSONObject(index) ?: continue
                val date = runCatching { LocalDate.parse(day.optString("date")) }.getOrNull() ?: continue
                add(TripDay(date = date, items = day.optJSONArray("items").toItems()))
            }
        }
    }

    private fun JSONArray?.toItems(): List<ItineraryItem> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val item = optJSONObject(index) ?: continue
                add(
                    ItineraryItem(
                        id = item.optString("id"),
                        time = item.optString("time"),
                        title = item.optString("title"),
                        category = runCatching {
                            ItineraryCategory.valueOf(item.optString("category"))
                        }.getOrDefault(ItineraryCategory.Note),
                        note = item.optString("note"),
                        done = item.optBoolean("done", false),
                    )
                )
            }
        }
    }

    private fun JSONArray?.toChecklist(): List<ChecklistItem> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val item = optJSONObject(index) ?: continue
                add(
                    ChecklistItem(
                        id = item.optString("id"),
                        text = item.optString("text"),
                        done = item.optBoolean("done", false),
                    )
                )
            }
        }
    }

    private companion object {
        const val PREFS = "voyage_trips"
        const val KEY_TRIPS = "trips_json"
        const val VERSION = 1
    }
}

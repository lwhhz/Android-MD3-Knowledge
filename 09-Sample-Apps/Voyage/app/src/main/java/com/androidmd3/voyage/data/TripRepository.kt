package com.androidmd3.voyage.data

import android.content.Context
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripFilter
import com.androidmd3.voyage.data.model.TripSort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

sealed interface TripsLoadState {
    data object Loading : TripsLoadState
    data object Content : TripsLoadState
    data class Error(val message: String) : TripsLoadState
}

data class TripsState(
    val load: TripsLoadState = TripsLoadState.Loading,
    val trips: List<Trip> = emptyList(),
)

/**
 * 行程仓库：唯一数据源。
 *
 * 首次加载模拟 450ms 延迟；设置页可打开「模拟加载失败」稳定复现错误态。
 * 所有写操作先改内存 StateFlow，再异步落 SharedPreferences。
 */
class TripRepository(
    context: Context,
    private val store: TripStore = TripStore(context.applicationContext),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(TripsState())
    val state: StateFlow<TripsState> = _state.asStateFlow()

    private var simulateFailure: Boolean = false
    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        loadJob = scope.launch {
            _state.update { it.copy(load = TripsLoadState.Loading) }
            delay(450)
            if (simulateFailure) {
                _state.update { it.copy(load = TripsLoadState.Error("示例数据加载失败：设置里的「模拟加载失败」正开着。")) }
                return@launch
            }
            val saved = withContext(Dispatchers.IO) { store.load() }
            _state.value = TripsState(
                load = TripsLoadState.Content,
                trips = saved ?: SampleData.trips(),
            )
        }
    }

    fun setSimulateFailure(enabled: Boolean) {
        if (simulateFailure == enabled) return
        simulateFailure = enabled
        refresh()
    }

    fun findTrip(id: String): Trip? = _state.value.trips.firstOrNull { it.id == id }

    fun saveTrip(trip: Trip) {
        updateTrips { trips ->
            val index = trips.indexOfFirst { it.id == trip.id }
            if (index >= 0) trips.toMutableList().apply { set(index, trip) } else listOf(trip) + trips
        }
    }

    fun deleteTrip(id: String): Trip? {
        val removed = findTrip(id) ?: return null
        updateTrips { trips -> trips.filterNot { it.id == id } }
        return removed
    }

    fun toggleFavorite(id: String) = updateTrip(id) { it.copy(favorite = !it.favorite) }

    fun toggleItemDone(tripId: String, itemId: String) = updateTrip(tripId) { trip ->
        trip.copy(
            days = trip.days.map { day ->
                day.copy(items = day.items.map { item ->
                    if (item.id == itemId) item.copy(done = !item.done) else item
                })
            }
        )
    }

    fun deleteItem(tripId: String, itemId: String) = updateTrip(tripId) { trip ->
        trip.copy(days = trip.days.map { day -> day.copy(items = day.items.filterNot { it.id == itemId }) })
    }

    fun addItem(tripId: String, date: LocalDate, item: com.androidmd3.voyage.data.model.ItineraryItem) =
        updateTrip(tripId) { trip ->
            val dayExists = trip.days.any { it.date == date }
            val days = if (dayExists) {
                trip.days.map { day -> if (day.date == date) day.copy(items = day.items + item) else day }
            } else {
                (trip.days + com.androidmd3.voyage.data.model.TripDay(date, listOf(item))).sortedBy { it.date }
            }
            trip.copy(days = days)
        }

    fun toggleChecklistItem(tripId: String, itemId: String) = updateTrip(tripId) { trip ->
        trip.copy(checklist = trip.checklist.map { item ->
            if (item.id == itemId) item.copy(done = !item.done) else item
        })
    }

    fun addChecklistItem(tripId: String, text: String) = updateTrip(tripId) { trip ->
        trip.copy(checklist = trip.checklist + com.androidmd3.voyage.data.model.ChecklistItem(
            id = "check-${System.currentTimeMillis()}",
            text = text,
        ))
    }

    fun updateNotes(tripId: String, notes: String) = updateTrip(tripId) { it.copy(notes = notes) }

    fun resetToSample() {
        scope.launch {
            withContext(Dispatchers.IO) { store.reset() }
            _state.value = TripsState(TripsLoadState.Content, SampleData.trips())
        }
    }

    private fun updateTrip(id: String, transform: (Trip) -> Trip) {
        updateTrips { trips -> trips.map { if (it.id == id) transform(it) else it } }
    }

    private fun updateTrips(transform: (List<Trip>) -> List<Trip>) {
        val next = transform(_state.value.trips)
        _state.update { it.copy(trips = next) }
        scope.launch { withContext(Dispatchers.IO) { store.save(next) } }
    }
}

/** 纯函数：筛选 + 排序，供列表页与单测共用。 */
fun filterAndSortTrips(
    trips: List<Trip>,
    filter: TripFilter,
    sort: TripSort,
    query: String = "",
    today: LocalDate = LocalDate.now(),
): List<Trip> {
    val filtered = trips.filter { trip ->
        val matchesFilter = when (filter) {
            TripFilter.All -> true
            TripFilter.Upcoming -> trip.status(today) == com.androidmd3.voyage.data.model.TripStatus.Upcoming
            TripFilter.Ongoing -> trip.status(today) == com.androidmd3.voyage.data.model.TripStatus.Ongoing
            TripFilter.Past -> trip.status(today) == com.androidmd3.voyage.data.model.TripStatus.Past
        }
        val matchesQuery = query.isBlank() || trip.title.contains(query, ignoreCase = true)
        matchesFilter && matchesQuery
    }
    return when (sort) {
        TripSort.StartDate -> filtered.sortedBy { it.startDate }
        TripSort.Title -> filtered.sortedBy { it.title }
        TripSort.Progress -> filtered.sortedByDescending { it.progress }
    }
}

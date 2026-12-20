package com.androidmd3.voyage.ui.screen.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidmd3.voyage.data.TripRepository
import com.androidmd3.voyage.data.TripsLoadState
import com.androidmd3.voyage.data.model.ItineraryItem
import com.androidmd3.voyage.data.model.Trip
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class TripDetailUiState(
    val load: TripsLoadState = TripsLoadState.Loading,
    val trip: Trip? = null,
)

class TripDetailViewModel(
    private val repository: TripRepository,
    private val tripId: String,
) : ViewModel() {

    val state: StateFlow<TripDetailUiState> = repository.state
        .map { tripsState ->
            TripDetailUiState(
                load = tripsState.load,
                trip = tripsState.trips.firstOrNull { it.id == tripId },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TripDetailUiState(),
        )

    fun retry() = repository.refresh()

    fun toggleFavorite() = repository.toggleFavorite(tripId)

    fun toggleItem(itemId: String) = repository.toggleItemDone(tripId, itemId)

    fun toggleChecklistItem(itemId: String) = repository.toggleChecklistItem(tripId, itemId)

    fun addChecklistItem(text: String) = repository.addChecklistItem(tripId, text)

    fun addItem(date: LocalDate, item: ItineraryItem) = repository.addItem(tripId, date, item)

    fun saveNotes(notes: String) = repository.updateNotes(tripId, notes)

    fun deleteTrip(): Trip? {
        val trip = state.value.trip
        repository.deleteTrip(tripId)
        return trip
    }

    /** 返回删除前的完整行程快照，供撤销恢复。 */
    fun deleteItem(itemId: String): Trip? {
        val before = state.value.trip ?: return null
        repository.deleteItem(tripId, itemId)
        return before
    }

    fun restore(trip: Trip) = repository.saveTrip(trip)
}

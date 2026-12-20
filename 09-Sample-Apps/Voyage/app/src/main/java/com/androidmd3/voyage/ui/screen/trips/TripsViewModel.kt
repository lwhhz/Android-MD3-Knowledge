package com.androidmd3.voyage.ui.screen.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidmd3.voyage.data.TripRepository
import com.androidmd3.voyage.data.TripsLoadState
import com.androidmd3.voyage.data.filterAndSortTrips
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripFilter
import com.androidmd3.voyage.data.model.TripSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TripsUiState(
    val load: TripsLoadState = TripsLoadState.Loading,
    val trips: List<Trip> = emptyList(),
    val filter: TripFilter = TripFilter.All,
    val sort: TripSort = TripSort.StartDate,
) {
    val isEmpty: Boolean get() = load is TripsLoadState.Content && trips.isEmpty()
}

class TripsViewModel(private val repository: TripRepository) : ViewModel() {

    private val filter = MutableStateFlow(TripFilter.All)
    private val sort = MutableStateFlow(TripSort.StartDate)

    val state: StateFlow<TripsUiState> = combine(
        repository.state,
        filter,
        sort,
    ) { tripsState, currentFilter, currentSort ->
        TripsUiState(
            load = tripsState.load,
            trips = filterAndSortTrips(tripsState.trips, currentFilter, currentSort),
            filter = currentFilter,
            sort = currentSort,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TripsUiState(),
    )

    fun setFilter(value: TripFilter) {
        filter.value = value
    }

    fun setSort(value: TripSort) {
        sort.value = value
    }

    fun retry() = repository.refresh()
}

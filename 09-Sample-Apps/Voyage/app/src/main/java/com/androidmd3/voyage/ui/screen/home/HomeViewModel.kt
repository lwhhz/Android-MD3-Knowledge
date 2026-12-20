package com.androidmd3.voyage.ui.screen.home

import androidx.lifecycle.ViewModel
import com.androidmd3.voyage.data.TripRepository
import com.androidmd3.voyage.data.TripsState
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(private val repository: TripRepository) : ViewModel() {
    val state: StateFlow<TripsState> = repository.state

    fun retry() = repository.refresh()
}

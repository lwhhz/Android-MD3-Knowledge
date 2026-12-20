package com.androidmd3.voyage.ui.screen.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidmd3.voyage.data.SampleData
import com.androidmd3.voyage.data.model.Destination
import com.androidmd3.voyage.data.model.filterTags
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DiscoverUiState(
    val query: String = "",
    val selectedTags: Set<String> = emptySet(),
    val results: List<Destination> = SampleData.destinations,
    val allTags: List<String> = emptyList(),
) {
    val isEmpty: Boolean get() = results.isEmpty()
}

class DiscoverViewModel : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedTags = MutableStateFlow<Set<String>>(emptySet())

    private val allTags = SampleData.destinations
        .flatMap { it.filterTags }
        .distinct()
        .sorted()

    val state: StateFlow<DiscoverUiState> = combine(query, selectedTags) { currentQuery, tags ->
        val normalized = currentQuery.trim()
        val results = SampleData.destinations.filter { destination ->
            val haystack = buildString {
                append(destination.name)
                append(' ')
                append(destination.region)
                append(' ')
                append(destination.summary)
                append(' ')
                append(destination.filterTags.joinToString(" "))
            }
            val matchesQuery = normalized.isBlank() || haystack.contains(normalized, ignoreCase = true)
            val matchesTags = tags.isEmpty() || tags.all { it in destination.filterTags }
            matchesQuery && matchesTags
        }
        DiscoverUiState(
            query = currentQuery,
            selectedTags = tags,
            results = results,
            allTags = allTags,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiscoverUiState(allTags = allTags),
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun toggleTag(tag: String) {
        selectedTags.value = selectedTags.value.toMutableSet().apply {
            if (!add(tag)) remove(tag)
        }
    }

    fun clearFilters() {
        query.value = ""
        selectedTags.value = emptySet()
    }
}

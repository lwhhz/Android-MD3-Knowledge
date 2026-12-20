package com.androidmd3.voyage.ui.screen.spec

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidmd3.voyage.ui.spec.SpecCatalog
import com.androidmd3.voyage.ui.spec.SpecCategory
import com.androidmd3.voyage.ui.spec.SpecEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SpecCatalogUiState(
    val query: String = "",
    val category: SpecCategory? = null,
    val groups: List<Pair<SpecCategory, List<SpecEntry>>> = emptyList(),
    val total: Int = SpecCatalog.all.size,
    val deep: Int = SpecCatalog.deepCount,
    val brief: Int = SpecCatalog.briefCount,
    val listed: Int = SpecCatalog.listedCount,
    val resultCount: Int = SpecCatalog.all.size,
)

class SpecCatalogViewModel : ViewModel() {

    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<SpecCategory?>(null)

    val state: StateFlow<SpecCatalogUiState> = combine(query, category) { currentQuery, currentCategory ->
        val normalized = currentQuery.trim()
        val filtered = SpecCatalog.all.filter { entry ->
            val matchesQuery = normalized.isBlank() ||
                entry.searchable.contains(normalized, ignoreCase = true)
            val matchesCategory = currentCategory == null || entry.category == currentCategory
            matchesQuery && matchesCategory
        }
        val groups = SpecCategory.entries.mapNotNull { cat ->
            filtered.filter { it.category == cat }.takeIf { it.isNotEmpty() }?.let { cat to it }
        }
        SpecCatalogUiState(
            query = currentQuery,
            category = currentCategory,
            groups = groups,
            resultCount = filtered.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SpecCatalogUiState(
            groups = SpecCategory.entries.map { cat ->
                cat to SpecCatalog.all.filter { it.category == cat }
            },
        ),
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: SpecCategory?) {
        category.value = value
    }
}

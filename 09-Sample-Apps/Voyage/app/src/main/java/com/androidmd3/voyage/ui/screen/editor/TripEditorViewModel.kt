package com.androidmd3.voyage.ui.screen.editor

import androidx.lifecycle.ViewModel
import com.androidmd3.voyage.data.DateUtils
import com.androidmd3.voyage.data.SampleData
import com.androidmd3.voyage.data.TripRepository
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

data class EditorForm(
    val title: String,
    val destinationId: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val travelers: Int,
    val notes: String,
)

class TripEditorViewModel(
    private val repository: TripRepository,
    private val tripId: String?,
) : ViewModel() {

    private val original: Trip? = tripId?.let(repository::findTrip)

    val initialForm: EditorForm = original?.let {
        EditorForm(
            title = it.title,
            destinationId = it.destinationId,
            startDate = it.startDate,
            endDate = it.endDate,
            travelers = it.travelers,
            notes = it.notes,
        )
    } ?: EditorForm(
        title = "",
        destinationId = SampleData.destinations.first().id,
        startDate = LocalDate.now().plusDays(7),
        endDate = LocalDate.now().plusDays(10),
        travelers = 2,
        notes = "",
    )

    private val _form = MutableStateFlow(initialForm)
    val form: StateFlow<EditorForm> = _form.asStateFlow()

    val isEditing: Boolean = original != null
    val destinations = SampleData.destinations

    val isDirty: Boolean get() = _form.value != initialForm

    val titleError: Boolean get() = _form.value.title.isBlank()

    fun setTitle(value: String) = update { it.copy(title = value) }

    fun setDestination(id: String) = update { it.copy(destinationId = id) }

    fun setDates(start: LocalDate, end: LocalDate) = update {
        it.copy(startDate = start, endDate = if (end.isBefore(start)) start else end)
    }

    fun setTravelers(count: Int) = update { it.copy(travelers = count.coerceIn(1, 12)) }

    fun setNotes(value: String) = update { it.copy(notes = value) }

    fun save(): Boolean {
        val form = _form.value
        if (form.title.isBlank()) return false
        val days = DateUtils.dateRange(form.startDate, form.endDate).map { date ->
            original?.days?.firstOrNull { it.date == date }?.copy(date = date)
                ?: TripDay(date = date, items = emptyList())
        }
        val trip = Trip(
            id = original?.id ?: "trip-${System.currentTimeMillis()}",
            title = form.title.trim(),
            destinationId = form.destinationId,
            startDate = form.startDate,
            endDate = form.endDate,
            travelers = form.travelers,
            notes = form.notes.trim(),
            days = days,
            checklist = original?.checklist ?: emptyList(),
            favorite = original?.favorite ?: false,
        )
        repository.saveTrip(trip)
        return true
    }

    private fun update(transform: (EditorForm) -> EditorForm) {
        _form.value = transform(_form.value)
    }
}

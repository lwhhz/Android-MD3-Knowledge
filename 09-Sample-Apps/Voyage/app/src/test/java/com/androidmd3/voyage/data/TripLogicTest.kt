package com.androidmd3.voyage.data

import com.androidmd3.voyage.data.model.ChecklistItem
import com.androidmd3.voyage.data.model.ItineraryCategory
import com.androidmd3.voyage.data.model.ItineraryItem
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripDay
import com.androidmd3.voyage.data.model.TripFilter
import com.androidmd3.voyage.data.model.TripSort
import com.androidmd3.voyage.data.model.TripStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class TripLogicTest {

    private val today = LocalDate.of(2026, 12, 10)

    private fun trip(
        id: String,
        title: String,
        startOffset: Long,
        length: Int,
        done: Int,
        total: Int,
    ): Trip {
        val start = today.plusDays(startOffset)
        val items = (0 until total).map { index ->
            ItineraryItem(
                id = "$id-item-$index",
                time = "09:00",
                title = "Item $index",
                category = ItineraryCategory.Sight,
                done = index < done,
            )
        }
        return Trip(
            id = id,
            title = title,
            destinationId = "kyoto",
            startDate = start,
            endDate = start.plusDays((length - 1).toLong()),
            travelers = 2,
            days = listOf(TripDay(start, items)),
            checklist = listOf(ChecklistItem("c-$id", "护照")),
        )
    }

    @Test
    fun status_upcomingOngoingPast() {
        val upcoming = trip("u", "Upcoming", 3, 2, 0, 2)
        val ongoing = trip("o", "Ongoing", -1, 3, 0, 2)
        val past = trip("p", "Past", -10, 2, 0, 2)

        assertEquals(TripStatus.Upcoming, upcoming.status(today))
        assertEquals(TripStatus.Ongoing, ongoing.status(today))
        assertEquals(TripStatus.Past, past.status(today))
    }

    @Test
    fun dayCount_isInclusive() {
        val value = trip("d", "Days", 0, 5, 0, 0)
        assertEquals(5, value.dayCount)
    }

    @Test
    fun progress_usesDoneOverTotal() {
        val value = trip("p", "Progress", 0, 2, 3, 4)
        assertEquals(0.75f, value.progress, 0.0001f)
    }

    @Test
    fun progress_emptyItinerary_isZero() {
        val value = trip("e", "Empty", 0, 2, 0, 0)
        assertEquals(0f, value.progress, 0.0001f)
    }

    @Test
    fun filter_upcomingOngoingPast() {
        val trips = listOf(
            trip("u", "Upcoming", 3, 2, 0, 2),
            trip("o", "Ongoing", -1, 3, 0, 2),
            trip("p", "Past", -10, 2, 0, 2),
        )

        assertEquals(listOf("u"), filterAndSortTrips(trips, TripFilter.Upcoming, TripSort.StartDate, today = today).map { it.id })
        assertEquals(listOf("o"), filterAndSortTrips(trips, TripFilter.Ongoing, TripSort.StartDate, today = today).map { it.id })
        assertEquals(listOf("p"), filterAndSortTrips(trips, TripFilter.Past, TripSort.StartDate, today = today).map { it.id })
    }

    @Test
    fun sort_byStartDateTitleAndProgress() {
        val trips = listOf(
            trip("b", "Beta", 5, 2, 1, 4),
            trip("a", "Alpha", -1, 2, 4, 4),
            trip("c", "Charlie", 1, 2, 2, 4),
        )

        assertEquals(
            listOf("a", "c", "b"),
            filterAndSortTrips(trips, TripFilter.All, TripSort.StartDate, today = today).map { it.id },
        )
        assertEquals(
            listOf("a", "b", "c"),
            filterAndSortTrips(trips, TripFilter.All, TripSort.Title, today = today).map { it.id },
        )
        assertEquals(
            listOf("a", "c", "b"),
            filterAndSortTrips(trips, TripFilter.All, TripSort.Progress, today = today).map { it.id },
        )
    }

    @Test
    fun query_matchesTitleIgnoringCase() {
        val trips = listOf(
            trip("a", "Kyoto Autumn", 1, 2, 0, 2),
            trip("b", "Lisbon Weekend", 1, 2, 0, 2),
        )
        val result = filterAndSortTrips(trips, TripFilter.All, TripSort.StartDate, query = "kyoto", today = today)
        assertEquals(listOf("a"), result.map { it.id })
    }
}

package com.androidmd3.voyage.ui.spec

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecCatalogTest {

    private val expectedIds = setOf(
        "app-bars", "badges", "bottom-sheets", "button-groups", "buttons", "cards",
        "carousel", "checkbox", "chips", "date-pickers", "dialogs", "divider",
        "extended-fab", "fab-menu", "floating-action-button", "icon-buttons",
        "lists", "loading-indicator", "menus", "navigation-bar", "navigation-drawer",
        "navigation-rail", "progress-indicators", "radio-button", "scroll-fields",
        "search", "segmented-button", "side-sheets", "sliders", "snackbar",
        "split-button", "switch", "tabs", "text-fields", "time-pickers",
        "toolbars", "tooltips",
    )

    @Test
    fun catalog_hasExactly37UniqueComponents() {
        val all = SpecCatalog.all
        assertEquals(37, all.size)
        assertEquals(37, all.map { it.id }.toSet().size)
        assertEquals(expectedIds, all.map { it.id }.toSet())
    }

    @Test
    fun coverage_is18Deep8Brief11Listed() {
        assertEquals(18, SpecCatalog.deepCount)
        assertEquals(8, SpecCatalog.briefCount)
        assertEquals(11, SpecCatalog.listedCount)
    }

    @Test
    fun everyEntry_hasSourceAndCheckedDate() {
        SpecCatalog.all.forEach { entry ->
            assertTrue("${entry.id} 缺少来源", entry.sources.isNotEmpty())
            assertTrue(
                "${entry.id} 的核验日期为空",
                entry.sources.all { it.checkedDate.isNotBlank() && it.url.startsWith("https://") },
            )
            assertTrue("${entry.id} 的搜索文本为空", entry.searchable.isNotBlank())
        }
    }

    @Test
    fun deepEntries_haveDemoSpecsAndUsedInRoute() {
        SpecCatalog.all.filter { it.coverage == SpecCoverage.Deep }.forEach { entry ->
            assertTrue("${entry.id} 缺少 demoKey", !entry.demoKey.isNullOrBlank())
            assertTrue("${entry.id} 缺少规格行", entry.specs.isNotEmpty())
            assertTrue("${entry.id} 缺少 Do", entry.dos.isNotEmpty())
            assertTrue("${entry.id} 缺少 Don't", entry.donts.isNotEmpty())
            assertTrue("${entry.id} 缺少无障碍要点", entry.a11y.isNotEmpty())
            assertTrue("${entry.id} 缺少范例入口", !entry.usedInRoute.isNullOrBlank())
        }
    }

    @Test
    fun briefEntries_haveSpecs() {
        SpecCatalog.all.filter { it.coverage == SpecCoverage.Brief }.forEach { entry ->
            assertTrue("${entry.id} 缺少规格行", entry.specs.isNotEmpty())
        }
    }

    @Test
    fun composeUnavailable_isOnlySideSheets() {
        val unavailable = SpecCatalog.all.filter { it.status == SpecStatus.ComposeUnavailable }
        assertEquals(listOf("side-sheets"), unavailable.map { it.id })
        assertEquals(SpecApiStatus.NotApplicable, unavailable.single().apiStatus)
    }

    @Test
    fun notRecommended_containsDrawerAndSegmentedButton() {
        val ids = SpecCatalog.all
            .filter { it.status == SpecStatus.NotRecommended }
            .map { it.id }
            .toSet()
        assertTrue(ids.containsAll(setOf("navigation-drawer", "segmented-button")))
    }

    @Test
    fun deepPageLink_resolvesForEveryEntryWithOne() {
        SpecCatalog.all.forEach { entry ->
            if (entry.usedInRoute != null) {
                assertTrue(
                    "${entry.id} 的范例入口应指向已存在的页面",
                    entry.usedInRoute in setOf(
                        "home", "trips", "discover", "spec", "trip_new", "trip/trip-kyoto",
                    ),
                )
            }
        }
    }
}

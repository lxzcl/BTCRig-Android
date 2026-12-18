package com.btcrig.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModernUtilsTest {
    @Test
    fun floatingRankUsesThePersonalRowWithoutRenumberingModels() {
        val model = RankUiRow(1, "SM8650", "140 MH/s")
        val mine = model.copy(rate = "150 MH/s", personal = true)
        val board = RankUi("all", rows = listOf(mine, model), personalRanking = true)
        assertEquals(mine, board.me)
        assertEquals(listOf(1, 1), board.rows.map { it.rank })
        assertEquals(null, board.copy(rows = listOf(model)).me)
        assertEquals(model, RankUi("all", modelRank = model).me)
    }

    @Test
    fun personalAndOfficialRowsUseTheSameMedals() {
        listOf("🥇", "🥈", "🥉", "#4").forEachIndexed { index, prefix ->
            val row = RankUiRow(index + 1, "SM8650", "140 MH/s")
            assertEquals("$prefix SM8650", row.rankedName)
            assertEquals(row.rankedName, row.copy(personal = true).rankedName)
        }
    }

    @Test
    fun allUsesFastestBackendEvenWhenRecommendationPrefersCpu() {
        assertEquals("cpu_gpu" to 108.0, rankScore("all", 100.0, 0.0, 108.0))
        assertEquals("gpu" to 105.0, rankScore("all", 100.0, 105.0, 0.0))
        assertEquals("cpu" to 100.0, rankScore("all", 100.0, 100.0, 100.0))
        assertEquals("gpu" to 90.0, rankScore("gpu", 100.0, 90.0, 108.0))
    }

    @Test
    fun updateComparisonHandlesTagsAndPatchVersions() {
        assertTrue(updateStateFor("0.3.0", "v0.3.1", "url").available)
        assertFalse(updateStateFor("0.3.1", "v0.3.1", "url").available)
        assertFalse(updateStateFor("0.3.1", "v0.3", "url").available)
    }

    @Test
    fun logAndHashrateTextStayReadable() {
        assertEquals("error", cleanLog("\u001B[31merror\u001B[0m"))
        assertEquals("52.47 MH/s", formatHashrate(52_470_000.0))
    }
}

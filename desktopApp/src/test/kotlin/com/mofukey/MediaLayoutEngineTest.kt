package com.mofukey

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MediaLayoutEngineTest {
    private fun item(index: Int, type: MediaType = MediaType.Image, width: Int = 1200, height: Int = 800) =
        MediaItem(
            id = "media-$index",
            type = type,
            width = width,
            height = height,
            sourceKey = "post_$index",
        )

    @Test
    fun countsFollowCoolapkSplitGridRules() {
        val expectedVisible = mapOf(
            1 to 1, 2 to 2, 3 to 3, 4 to 4, 5 to 5, 6 to 6, 7 to 7, 8 to 8, 9 to 9,
            10 to 9, 15 to 9, 20 to 9, 30 to 9,
        )
        expectedVisible.forEach { (total, visible) ->
            val items = List(total) { item(it) }
            val layout = MediaLayoutEngine.layout(items)
            assertEquals(visible, layout.cells.size, "visible for $total")
            assertEquals(total, layout.totalCount)
            assertEquals(MediaLayoutEngine.remainingCount(total), layout.remainingCount)
        }
    }

    @Test
    fun onlyNinthCellCarriesOverflowAndShowsRemainingCount() {
        listOf(10 to 1, 15 to 6, 20 to 11, 30 to 21).forEach { (total, remaining) ->
            val layout = MediaLayoutEngine.layout(List(total) { item(it) })
            assertEquals(remaining, layout.cells[8].overflowCount)
            assertEquals(0, layout.cells.take(8).sumOf { it.overflowCount })
            assertEquals(total - 9, layout.remainingCount)
        }
    }

    @Test
    fun orderingAndGridPositionStayStableForMixedMedia() {
        val types = listOf(
            MediaType.Image,
            MediaType.Video,
            MediaType.Image,
            MediaType.Image,
            MediaType.Video,
            MediaType.Gif,
            MediaType.Image,
            MediaType.Image,
            MediaType.Image,
            MediaType.Video,
        )
        val items = types.mapIndexed { index, type -> item(index, type) }
        val layout = MediaLayoutEngine.layout(items)
        assertEquals(items.map { it.id }.take(9), layout.cells.map { it.item.id })
        assertEquals(types.take(9), layout.cells.map { it.item.type })
        assertEquals(listOf(0, 1, 2), layout.cells.take(3).map { it.column })
        assertEquals(2, layout.cells[8].row)
        assertEquals(2, layout.cells[8].column)
        assertEquals(1, layout.cells[8].overflowCount)
    }

    @Test
    fun lastRowKeepsNaturalItemsWithoutFillingEmptySlots() {
        val layout = MediaLayoutEngine.layout(List(5) { item(it) })
        assertEquals(listOf(0, 1, 2, 3, 4), layout.cells.map { it.row * 3 + it.column })
        assertEquals(2, layout.cells.count { it.row == 1 })
    }

    @Test
    fun singleMediaUsesSourceRatioWithinHeightLimit() {
        val tall = MediaLayoutEngine.layout(listOf(item(0, width = 600, height = 4000)))
        assertEquals(MediaLayoutMode.Single, tall.mode)
        assertEquals(1f / 1.8f, tall.singleAspectRatio)
        val wide = MediaLayoutEngine.layout(listOf(item(0, width = 4000, height = 600)))
        assertEquals(16f / 9f, wide.singleAspectRatio)
        val regular = MediaLayoutEngine.layout(listOf(item(0, width = 1200, height = 800)))
        assertEquals(1.5f, regular.singleAspectRatio)
    }

    @Test
    fun videoAndGifRemainInTheSameSingleAndGridPipeline() {
        val singleVideo = MediaLayoutEngine.layout(listOf(item(0, type = MediaType.Video, width = 1920, height = 1080)))
        assertEquals(MediaLayoutMode.Single, singleVideo.mode)
        assertEquals(MediaType.Video, singleVideo.cells.single().item.type)
        val mixed = MediaLayoutEngine.layout(
            listOf(
                item(0, MediaType.Image),
                item(1, MediaType.Gif),
                item(2, MediaType.Video),
            ),
        )
        assertTrue(mixed.cells.any { it.item.type == MediaType.Gif })
        assertTrue(mixed.cells.any { it.item.type == MediaType.Video })
    }
}

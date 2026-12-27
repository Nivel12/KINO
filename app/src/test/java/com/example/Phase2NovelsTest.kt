package com.example

import com.example.data.model.NovelBookmark
import com.example.data.model.NovelCatalog
import com.example.data.model.NovelGenre
import com.example.data.model.ReadingProgress
import com.example.ui.state.KinoViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2NovelsTest {

    @Test
    fun catalogHasTrendingNovelsAndMultiChapterContent() {
        assertTrue(NovelCatalog.novels.size >= 4)
        assertTrue(NovelCatalog.novels.any { it.isTrending })
        NovelCatalog.novels.forEach { novel ->
            assertTrue("${novel.id} should have chapters", novel.chapters.isNotEmpty())
            novel.chapters.forEach { ch ->
                assertTrue("${ch.id} should have paragraphs", ch.paragraphs.isNotEmpty())
            }
            assertTrue(novel.toOfflineBundleText().contains(novel.title))
        }
    }

    @Test
    fun novelFilterMatchesGenreAuthorAndTitle() {
        val all = NovelCatalog.novels
        assertEquals(all.size, KinoViewModel.filterNovels(all, "", NovelGenre.ALL).size)

        val sciFi = KinoViewModel.filterNovels(all, "", NovelGenre.SCI_FI)
        assertTrue(sciFi.isNotEmpty())
        assertTrue(sciFi.all { NovelGenre.SCI_FI in it.genres })

        val byAuthor = KinoViewModel.filterNovels(all, "amina hassan", NovelGenre.ALL)
        assertEquals(1, byAuthor.size)
        assertEquals("lamu_lantern_keeper", byAuthor.first().id)

        val byTitle = KinoViewModel.filterNovels(all, "kilimanjaro", NovelGenre.SCI_FI)
        assertEquals(1, byTitle.size)
        assertEquals("orbiting_kilimanjaro", byTitle.first().id)
    }

    @Test
    fun readingProgressClampsBoundsAndComputesFraction() {
        val clampedHigh = ReadingProgress(
            novelId = "lamu_lantern_keeper",
            chapterIndex = 99,
            scrollOffset = 2,
            chapterCount = 3,
            updatedAtMs = 1L,
        )
        assertEquals(2, clampedHigh.safeChapterIndex)
        assertEquals(1f, clampedHigh.progressFraction, 0.001f)

        val firstChapter = ReadingProgress(
            novelId = "lamu_lantern_keeper",
            chapterIndex = 0,
            scrollOffset = 0,
            chapterCount = 4,
            updatedAtMs = 1L,
        )
        assertEquals(0.25f, firstChapter.progressFraction, 0.001f)
    }

    @Test
    fun bookmarkIdIsDeterministicPerNovelAndChapter() {
        val id1 = NovelBookmark.idFor("lamu_lantern_keeper", 1)
        val id2 = NovelBookmark.idFor("lamu_lantern_keeper", 2)
        assertEquals("lamu_lantern_keeper_ch_1", id1)
        assertTrue(id1 != id2)
        assertNotNull(NovelCatalog.findById("lamu_lantern_keeper"))
    }

    @Test
    fun catalogIncludesMultipleLongNovelsWithTwentyPlusChapters() {
        val longReads = NovelCatalog.novels.filter { it.chapterCount >= 20 }
        assertTrue("Expected at least 4 novels with 20+ chapters", longReads.size >= 4)
        longReads.forEach { novel ->
            assertTrue("${novel.id} should be flagged as long read", novel.isLongRead)
            assertTrue(
                "${novel.id} chapters should be numbered sequentially starting at 1",
                novel.chapters.map { it.number } == (1..novel.chapterCount).toList(),
            )
            assertTrue(
                "${novel.id} chapter IDs should be unique",
                novel.chapters.map { it.id }.distinct().size == novel.chapterCount,
            )
            assertTrue(
                "${novel.id} reading time should format in hours",
                novel.formattedReadingTime.contains("h"),
            )
        }
    }

    @Test
    fun movieCatalogIncludesFullLengthFeatures() {
        val features = com.example.data.model.MovieCatalog.films.filter { it.durationMs >= 60 * 60_000L }
        assertTrue("Expected at least 5 full-length feature films", features.size >= 5)
        features.forEach { film ->
            assertTrue("${film.id} must use HTTPS stream URL", film.videoUrl.startsWith("https://"))
        }
    }
}

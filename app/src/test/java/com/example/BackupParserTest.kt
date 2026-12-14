package com.jbuilds.bingemode

import com.jbuilds.bingemode.data.backup.BackupParser
import com.jbuilds.bingemode.data.model.Setting
import com.jbuilds.bingemode.data.model.Show
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupParserTest {
    @Test
    fun missingOrNullLibraryCannotBeRestoredAsAnEmptyLibrary() {
        listOf("""{"version":2}""", """{"version":2,"shows":null}""").forEach { json ->
            assertTrue(runCatching { BackupParser.parse(json) }.isFailure)
        }
    }

    @Test
    fun explicitEmptyLibraryAndLegacyArraysAreSupported() {
        assertTrue(BackupParser.parse("""{"version":2,"shows":[]}""").shows.isEmpty())
        val legacy = BackupParser.parse("""[{"title":"Sample Series","episode":3}]""")
        assertEquals("Sample Series", legacy.shows.single().title)
        assertEquals(3, legacy.shows.single().episode)
        assertTrue(legacy.settings.isEmpty())
    }

    @Test
    fun backupRoundTripKeepsProgressAndPreferencesAndExcludesTmdbKey() {
        val shows = listOf(Show(title = "Sample Series", episode = 3))
        val preferences = listOf(Setting("use_24h_clock", "false"))
        val json = BackupParser.serialize(shows, preferences + Setting("tmdb_key", "example-key"))
        assertFalse(json.contains("example-key"))
        val restored = BackupParser.parse(json)
        assertEquals(shows, restored.shows)
        assertEquals(preferences, restored.settings)
        assertTrue(
            BackupParser.parse(
                """{"version":2,"shows":[],"settings":[{"key":"tmdb_key","value":"example-key"}]}"""
            ).settings.isEmpty()
        )
    }
}

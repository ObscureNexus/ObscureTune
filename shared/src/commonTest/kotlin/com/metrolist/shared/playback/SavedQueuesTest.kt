package com.metrolist.shared.playback

import kotlin.test.Test
import kotlin.test.assertEquals

class SavedQueuesTest {
    @Test
    fun songRoundTripKeepsWhatPlaybackNeeds() {
        val saved = SavedQueueSong("id", "Title", "thumb", emptyList(), 123L, true, "ATV")
        val song = saved.toSongItem()
        assertEquals("id", song.id)
        assertEquals("Title", song.title)
        assertEquals(123L, song.duration)
        assertEquals(true, song.isExplicit)
        assertEquals("ATV", song.musicVideoType)
    }
}

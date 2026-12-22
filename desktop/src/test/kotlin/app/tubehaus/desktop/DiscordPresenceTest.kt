package app.tubehaus.desktop

import app.tubehaus.engine.Details
import app.tubehaus.engine.Song
import app.tubehaus.engine.Video
import app.tubehaus.data.Settings
import app.tubehaus.ui.PlayerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DiscordPresenceTest {
    @Test
    fun discordRpcDefaultsOff() {
        assertEquals(false, Settings().discordRpc)
    }

    @Test
    fun watchingVideoUsesResolvedTitleAndChannel() {
        val activity = discordActivity(
            PlayerState(playing = true),
            Video("id", "fallback title", "fallback channel"),
            null,
            Details(title = "resolved title", author = "resolved channel"),
        )

        assertEquals(3, activity?.type)
        assertEquals("resolved title", activity?.details)
        assertEquals("resolved channel", activity?.state)
        assertEquals("https://i.ytimg.com/vi/id/maxresdefault.jpg", activity?.largeImage)
    }

    @Test
    fun listeningMusicUsesSongMetadataAndPausedState() {
        val activity = discordActivity(
            PlayerState(playing = false),
            Video("id", "video title", "video channel"),
            Song("id", "song title", "artist"),
            null,
        )

        assertEquals(2, activity?.type)
        assertEquals("song title", activity?.details)
        assertEquals("artist • Paused", activity?.state)
        assertEquals("https://i.ytimg.com/vi/id/maxresdefault.jpg", activity?.largeImage)
    }

    @Test
    fun musicUsesAlbumArtWhenAvailable() {
        val activity = discordActivity(
            PlayerState(playing = true),
            Video("id", "video title", "video channel"),
            Song("id", "song title", "artist", art = "https://example.com/album.jpg"),
            null,
        )

        assertEquals("https://example.com/album.jpg", activity?.largeImage)
    }

    @Test
    fun noLoadedMediaClearsPresence() {
        assertNull(discordActivity(PlayerState(playing = true), null, null, null))
    }
}
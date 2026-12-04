package com.joaohouto.clusterlauncher.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClusterTokensTest {

    @Test
    fun formatsTimeUnderAndOverOneHour() {
        assertEquals("00:00", ClusterTokens.formatMediaTime(0))
        assertEquals("04:09", ClusterTokens.formatMediaTime(249))
        assertEquals("59:59", ClusterTokens.formatMediaTime(3599))
        assertEquals("1:00:00", ClusterTokens.formatMediaTime(3600))
        assertEquals("1:29:04", ClusterTokens.formatMediaTime(5344))
        assertEquals("0:27:51", ClusterTokens.formatMediaTime(1671, forceHours = true))
    }

    @Test
    fun detectsUnknownArtistAndResolvesFolderFallback() {
        assertTrue(ClusterTokens.isUnknownArtist("Artista Desconhecido"))
        assertTrue(ClusterTokens.isUnknownArtist("Unknown Artist"))
        assertTrue(ClusterTokens.isUnknownArtist("<unknown>"))
        assertTrue(ClusterTokens.isUnknownArtist("  "))
        assertFalse(ClusterTokens.isUnknownArtist("Pink Floyd"))

        val (known, isKnownFallback) = ClusterTokens.resolveDisplayArtist("Daft Punk", "/storage/Music/Electro")
        assertEquals("Daft Punk", known)
        assertFalse(isKnownFallback)

        val (fallback, isFallback) = ClusterTokens.resolveDisplayArtist("Artista Desconhecido", "/storage/Music/Rock Clássico")
        assertEquals("Rock Clássico", fallback)
        assertTrue(isFallback)

        val (empty, isEmptyFallback) = ClusterTokens.resolveDisplayArtist("Artista Desconhecido", "")
        assertNull(empty)
        assertTrue(isEmptyFallback)
    }

    @Test
    fun deduplicatesArtistFallbackAndAlbumWhenEqual() {
        val (deduped, isPureFallback) = ClusterTokens.formatArtistAndAlbum(
            artist = "Artista Desconhecido",
            album = "Music",
            folderPath = "/storage/emulated/0/Music"
        )
        assertEquals("Music", deduped)
        assertTrue(isPureFallback)

        val (combined, isCombinedFallback) = ClusterTokens.formatArtistAndAlbum(
            artist = "Pink Floyd",
            album = "The Wall",
            folderPath = "/storage/emulated/0/Music"
        )
        assertEquals("Pink Floyd • The Wall", combined)
        assertFalse(isCombinedFallback)

        val (sameArtistAlbum, _) = ClusterTokens.formatArtistAndAlbum(
            artist = "Metallica",
            album = "metallica",
            folderPath = "/storage/emulated/0/Rock"
        )
        assertEquals("Metallica", sameArtistAlbum)
    }
}

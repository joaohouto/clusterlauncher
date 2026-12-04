package com.joaohouto.clusterlauncher.data.scanner

import com.joaohouto.clusterlauncher.data.model.Track
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoExtensionDetectionTest {

    @Test
    fun detectsSupportedVideoExtensions() {
        assertTrue(Track.isVideoPath("/storage/emulated/0/Videos/clip.mp4"))
        assertTrue(Track.isVideoPath("/mnt/usb/Videoclipes/Show.MKV"))
        assertTrue(Track.isVideoPath("/storage/USB/Live/music.webm"))
        assertTrue(Track.isVideoPath("file:///storage/emulated/0/Clips/test.mov"))
        assertTrue(Track.isVideoPath("clip.m4v"))
        assertTrue(Track.isVideoPath("clip.avi"))
        assertTrue(Track.isVideoPath("clip.3gp"))
    }

    @Test
    fun rejectsAudioAndInvalidPathsAsVideo() {
        assertFalse(Track.isVideoPath("/storage/emulated/0/Music/song.mp3"))
        assertFalse(Track.isVideoPath("/storage/emulated/0/Music/song.flac"))
        assertFalse(Track.isVideoPath("/storage/emulated/0/Music/song.m4a"))
        assertFalse(Track.isVideoPath("/storage/emulated/0/Music/cover.jpg"))
        assertFalse(Track.isVideoPath("content://media/external/audio/media/42"))
        assertFalse(Track.isVideoPath(""))
        assertFalse(Track.isVideoPath(null))
    }

    @Test
    fun ignoresDcimAndScreenshotsVideoPaths() {
        assertTrue(StorageScanner.isIgnoredVideoPath("/storage/emulated/0/DCIM/Camera/VID_001.mp4"))
        assertTrue(StorageScanner.isIgnoredVideoPath("/storage/emulated/0/Pictures/Screenshots/rec.mp4"))
        assertTrue(StorageScanner.isIgnoredVideoPath("DCIM/Camera/"))
        assertTrue(StorageScanner.isIgnoredVideoPath("Pictures/screenshots/"))
    }

    @Test
    fun allowsUserVideoFolders() {
        assertFalse(StorageScanner.isIgnoredVideoPath("/storage/emulated/0/Videos/Rock/clip.mp4"))
        assertFalse(StorageScanner.isIgnoredVideoPath("/mnt/usb_storage/Videoclipes/show.mkv"))
        assertFalse(StorageScanner.isIgnoredVideoPath("/storage/emulated/0/Movies/Clips/live.mp4"))
    }
}

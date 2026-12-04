package com.joaohouto.clusterlauncher.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FolderCoverDiscoveryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createDummyImage(dir: File, name: String, sizeBytes: Int = 2048): File {
        val file = File(dir, name)
        file.writeBytes(ByteArray(sizeBytes) { 1 })
        return file
    }

    @Test
    fun findsCoverJpgCaseInsensitively() {
        val dir = tempFolder.newFolder("rock")
        val cover = createDummyImage(dir, "Cover.JPG")

        val found = AudioArtExtractor.findFolderCoverFile(dir)
        assertEquals(cover.absolutePath, found?.absolutePath)
    }

    @Test
    fun prioritizesCoverOverFolderAndAlbum() {
        val dir = tempFolder.newFolder("jazz")
        createDummyImage(dir, "album.png")
        createDummyImage(dir, "folder.jpg")
        val cover = createDummyImage(dir, "cover.webp")

        val found = AudioArtExtractor.findFolderCoverFile(dir)
        assertEquals(cover.absolutePath, found?.absolutePath)
    }

    @Test
    fun fallsBackToFolderAndThumbWhenCoverMissing() {
        val dir = tempFolder.newFolder("clips")
        val thumb = createDummyImage(dir, "thumb.png")

        val found = AudioArtExtractor.findFolderCoverFile(dir)
        assertEquals(thumb.absolutePath, found?.absolutePath)
    }

    @Test
    fun ignoresTinyFilesAndUnrelatedImages() {
        val dir = tempFolder.newFolder("empty_art")
        createDummyImage(dir, "cover.jpg", sizeBytes = 100)
        createDummyImage(dir, "photo_random.jpg", sizeBytes = 4096)

        assertNull(AudioArtExtractor.findFolderCoverFile(dir))
    }

    @Test
    fun returnsNullForMissingDirectory() {
        assertNull(AudioArtExtractor.findFolderCoverPath("/non/existent/cluster/folder"))
    }
}

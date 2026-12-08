package com.jarves.mh.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ChatTranscriptFilesTest {
    @get:Rule val temp = TemporaryFolder()

    @Test
    fun deletesOnlyTheSelectedTranscriptAndTemporaryFile() {
        val project = temp.newFolder("project")
        val transcript = File(project, "chat.json").apply { writeText("chat") }
        val temporary = File(project, ".chat.json.tmp").apply { writeText("chat") }
        val other = File(project, "other.json").apply { writeText("other") }
        val legacy = temp.newFile("project.json")

        deleteChatTranscriptFiles(temp.root, "project", "chat")

        assertFalse(transcript.exists())
        assertFalse(temporary.exists())
        assertTrue(other.exists())
        assertTrue(legacy.exists())
    }

    @Test
    fun deletingMigratedMainChatAlsoRemovesLegacyTranscript() {
        val project = temp.newFolder("project")
        val transcript = File(project, "main.json").apply { writeText("chat") }
        val legacy = temp.newFile("project.json")
        val otherProject = temp.newFile("other.json")

        deleteChatTranscriptFiles(temp.root, "project", "main")

        assertFalse(transcript.exists())
        assertFalse(legacy.exists())
        assertTrue(otherProject.exists())
    }

    @Test(expected = IllegalStateException::class)
    fun reportsFailedTranscriptDeletion() {
        val project = temp.newFolder("project")
        val transcript = File(project, "chat.json").apply { mkdir() }
        File(transcript, "child").writeText("cannot delete non-empty directory")

        deleteChatTranscriptFiles(temp.root, "project", "chat")
    }
}

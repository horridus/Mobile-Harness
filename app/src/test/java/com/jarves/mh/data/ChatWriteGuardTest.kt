package com.jarves.mh.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class ChatWriteGuardTest {
    @Test
    fun deletedChatRejectsQueuedWritesWithoutAffectingOtherChatsOrProjects() {
        val guard = ChatWriteGuard()
        val writes = mutableListOf<String>()
        guard.write("project", "chat") { writes += "before" }
        guard.delete("project", "chat") { writes += "deleted" }
        guard.write("project", "chat") { writes += "stale" }
        guard.write("project", "other") { writes += "other chat" }
        guard.write("other", "chat") { writes += "other project" }

        assertEquals(listOf("before", "deleted", "other chat", "other project"), writes)
    }

    @Test
    fun failedDeletionDoesNotBlockLaterWrites() {
        val guard = ChatWriteGuard()
        try {
            guard.delete("project", "chat") { error("delete failed") }
        } catch (_: IllegalStateException) {
        }
        var written = false
        guard.write("project", "chat") { written = true }

        assertTrue(written)
    }

    @Test
    fun deletionWaitsForAnInFlightWriteAndBlocksLaterWrites() {
        val guard = ChatWriteGuard()
        val started = CountDownLatch(1)
        val release = CountDownLatch(1)
        val events = mutableListOf<String>()
        val writer = thread {
            guard.write("project", "chat") {
                started.countDown()
                check(release.await(5, TimeUnit.SECONDS))
                events += "write"
            }
        }
        assertTrue(started.await(5, TimeUnit.SECONDS))
        val deleter = thread { guard.delete("project", "chat") { events += "delete" } }
        release.countDown()
        writer.join()
        deleter.join()
        guard.write("project", "chat") { events += "stale" }

        assertEquals(listOf("write", "delete"), events)
    }
}

package com.jarves.mh.data

internal class ChatWriteGuard {
    private val deleted = mutableSetOf<Pair<String, String>>()

    @Synchronized
    fun write(projectId: String, chatId: String, action: () -> Unit) {
        if ((projectId to chatId) !in deleted) action()
    }

    @Synchronized
    fun delete(projectId: String, chatId: String, action: () -> Unit) {
        action()
        deleted.add(projectId to chatId)
    }
}

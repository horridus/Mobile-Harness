package com.jarves.mh.data

import java.io.File

internal fun deleteChatTranscriptFiles(chatsDir: File, projectId: String, chatId: String) {
    val projectDir = File(chatsDir, projectId)
    val files = buildList {
        if (chatId == "main") add(File(chatsDir, "$projectId.json"))
        add(File(projectDir, ".$chatId.json.tmp"))
        add(File(projectDir, "$chatId.json"))
    }
    files.forEach { file ->
        check(!file.exists() || file.delete()) { "Could not delete chat transcript: ${file.name}" }
    }
}

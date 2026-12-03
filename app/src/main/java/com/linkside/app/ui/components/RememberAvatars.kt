package com.linkside.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import com.linkside.app.data.repository.LinksideRepository

/** Batch-loads avatar URLs (userId → URL) for Linkside users; empty until loaded or on failure. */
@Composable
fun rememberAvatars(repository: LinksideRepository, userIds: List<String?>): Map<String, String> {
    val ids = remember(userIds) { userIds.filterNotNull().filter { it.isNotBlank() }.distinct().sorted() }
    val avatars by produceState(initialValue = emptyMap<String, String>(), ids) {
        value = runCatching { repository.fetchAvatars(ids) }.getOrDefault(emptyMap())
    }
    return avatars
}

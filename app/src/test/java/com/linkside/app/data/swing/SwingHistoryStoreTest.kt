package com.linkside.app.data.swing

import com.linkside.app.data.model.SavedSwingAnalysis
import com.linkside.app.data.model.SwingAnalysisResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class SwingHistoryStoreTest {

    @Test
    fun keyIsPerUser() {
        assertEquals("savedSwings_u1", SwingHistoryStore.key("u1"))
        assertEquals("savedSwings_unknown", SwingHistoryStore.key(null))
    }

    @Test
    fun saveLoadDeleteArePerUserAndCapAtFifty() {
        val context = RuntimeEnvironment.getApplication()
        val store = SwingHistoryStore(context)
        val first = saved("a", 2_000)
        val second = saved("b", 3_000)
        store.save(first, "u1")
        store.save(second, "u1")
        store.save(saved("other", 9_000), "u2")
        assertEquals(listOf("b", "a"), store.load("u1").map { it.id })
        assertEquals(listOf("other"), store.load("u2").map { it.id })
        store.delete("b", "u1")
        assertEquals(listOf("a"), store.load("u1").map { it.id })
        assertEquals(1, store.load("u2").size)

        repeat(55) { index ->
            store.save(saved("n$index", 10_000L + index), "cap")
        }
        val capped = store.load("cap")
        assertEquals(50, capped.size)
        assertTrue(capped.none { it.id == "n0" })
        assertTrue(capped.any { it.id == "n54" })
    }

    private fun saved(id: String, date: Long) = SavedSwingAnalysis(
        id = id,
        date = date,
        result = SwingAnalysisResult(summary = "Keep the club in front", confidence = "high"),
    )
}

package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class StudyFlashcard(
    val id: String = UUID.randomUUID().toString(),
    val grade: Int = 8,
    val topic: String,
    val frontText: String,
    val backText: String
)

data class FlashcardDeck(
    val id: String = UUID.randomUUID().toString(),
    val grade: Int = 8,
    val topic: String,
    val summary: String,
    val cards: List<StudyFlashcard>
)

/**
 * Penyimpanan lokal dek Kartu Belajar (Flashcard) & Ringkasan Materi Bahasa Indonesia SMP.
 */
object FlashcardStore {
    const val PREFS_NAME = "siadmin_flashcard_prefs"
    const val KEY_DECKS = "decks_json"

    fun loadAll(context: Context): List<FlashcardDeck> {
        val raw = prefs(context).getString(KEY_DECKS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decodeDeck(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, deck: FlashcardDeck) {
        val list = loadAll(context).toMutableList()
        val idx = list.indexOfFirst { it.id == deck.id }
        if (idx >= 0) list[idx] = deck else list.add(0, deck)
        persist(context, list)
    }

    fun delete(context: Context, id: String) {
        persist(context, loadAll(context).filterNot { it.id == id })
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<FlashcardDeck>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("grade", d.grade)
                    put("topic", d.topic)
                    put("summary", d.summary)
                    put("cards", JSONArray().apply {
                        d.cards.forEach { c ->
                            put(JSONObject().apply {
                                put("id", c.id)
                                put("grade", c.grade)
                                put("topic", c.topic)
                                put("front", c.frontText)
                                put("back", c.backText)
                            })
                        }
                    })
                }
            )
        }
        prefs(context).edit().putString(KEY_DECKS, arr.toString()).apply()
    }

    private fun decodeDeck(o: JSONObject?): FlashcardDeck? {
        if (o == null) return null
        val arr = o.optJSONArray("cards") ?: JSONArray()
        val cards = (0 until arr.length()).mapNotNull { i ->
            val co = arr.optJSONObject(i) ?: return@mapNotNull null
            StudyFlashcard(
                id = co.optString("id").ifBlank { UUID.randomUUID().toString() },
                grade = co.optInt("grade", o.optInt("grade", 8)),
                topic = co.optString("topic", o.optString("topic")),
                frontText = co.optString("front"),
                backText = co.optString("back")
            )
        }
        return FlashcardDeck(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            grade = o.optInt("grade", 8),
            topic = o.optString("topic", "Materi Bahasa Indonesia"),
            summary = o.optString("summary"),
            cards = cards
        )
    }
}

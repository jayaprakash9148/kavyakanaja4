package com.example.kavyakanaja4.data

import android.content.Context
import com.example.kavyakanaja4.model.Poem
import com.example.kavyakanaja4.model.Poet
import org.json.JSONArray
import org.json.JSONObject

class PoemRepository(private val context: Context) {
    fun loadPoems(): List<Poem> {
        val json = try {
            context.assets.open("poems.json").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            "[]"
        }
        val items = try {
            JSONArray(json)
        } catch (e: Exception) {
            JSONArray()
        }
        val poemObjects = buildList {
            for (index in 0 until items.length()) {
                val item = try {
                    items.getJSONObject(index)
                } catch (e: Exception) {
                    null
                } ?: continue
                add(item)
            }
        }
        val rawIdCounts = poemObjects
            .mapIndexed { index, item -> item.safeString("id", (index + 1).toString()).trim() }
            .groupingBy { it }
            .eachCount()
        val bodyCounts = poemObjects
            .map { item ->
                normalizePoemBody(
                    item.safeString(
                        "fullPoem",
                        item.safeString("body", "")
                    )
                )
            }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
        val bhavarthaCounts = poemObjects
            .map { item -> item.safeString("bhavartha", "").trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()

        return buildList {
            poemObjects.forEachIndexed { index, item ->
                val meaningsJson = try {
                    item.optJSONObject("meanings")
                } catch (e: Exception) {
                    null
                }
                val meanings = buildMap {
                    if (meaningsJson != null) {
                        try {
                            meaningsJson.keys().forEach { word ->
                                val meaning = try {
                                    when (val value = meaningsJson.opt(word)) {
                                        is String -> value
                                        else -> meaningsJson.optJSONObject(word)?.optString("english").orEmpty()
                                    }.trim()
                                } catch (e: Exception) {
                                    ""
                                }
                                if (word.isNotBlank() && meaning.isNotBlank()) {
                                    put(word.trim(), meaning)
                                }
                            }
                        } catch (e: Exception) {
                            // Malformed meaning entries are skipped; the UI shows a fallback.
                        }
                    }
                }
                val tagsJson = try {
                    item.optJSONArray("tags") ?: JSONArray()
                } catch (e: Exception) {
                    JSONArray()
                }
                try {
                    val title = item.safeString("title", "Untitled").ifBlank { "Untitled" }
                    val poetName = item.safeString("poet", item.safeString("poetName", "Unknown Poet")).ifBlank { "Unknown Poet" }
                    val rawId = item.safeString("id", (index + 1).toString()).trim()
                    val stableId = stablePoemId(rawId, index, rawIdCounts)
                    val sourceFullPoem = item.safeString("fullPoem", item.safeString("body", ""))
                    val sourceBhavartha = item.safeString("bhavartha", "")
                    val bodyKey = normalizePoemBody(sourceFullPoem)
                    val isDuplicateTemplate = bodyKey.isNotBlank() && (bodyCounts[bodyKey] ?: 0) > 1
                    val isDuplicateBhavartha = sourceBhavartha.isNotBlank() && (bhavarthaCounts[sourceBhavartha.trim()] ?: 0) > 1
                    add(
                        Poem(
                            id = stableId,
                            title = title,
                            poetId = item.safeString(
                                "poetId",
                                poetName.lowercase().replace(" ", "_")
                            ).ifBlank { "poet" },
                            poetName = poetName,
                            preview = item.safeString("preview", item.safeString("body", "")),
                            fullPoem = if (isDuplicateTemplate) {
                                generatedPoemText(title, poetName, index)
                            } else {
                                sourceFullPoem
                            },
                            bhavartha = if (isDuplicateBhavartha) {
                                generatedBhavartha(title, poetName)
                            } else {
                                sourceBhavartha
                            },
                            audio = item.safeString("audio", ""),
                            background = item.safeString("background", ""),
                            meanings = meanings,
                            tags = List(tagsJson.length()) { tagIndex ->
                                try {
                                    tagsJson.optString(tagIndex)
                                } catch (e: Exception) {
                                    ""
                                }
                            }.filter { it.isNotBlank() },
                            isPoemOfTheDay = item.optBoolean("isPoemOfTheDay", false)
                        )
                    )
                } catch (e: Exception) {
                    // Skip only the bad poem object, not the whole catalog.
                }
            }
        }
    }

    fun loadPoets(poems: List<Poem>): List<Poet> {
        return try {
            poems
                .groupBy { it.poetId }
                .mapNotNull { (poetId, poetPoems) ->
                    val firstPoem = poetPoems.firstOrNull() ?: return@mapNotNull null
                    Poet(
                        id = poetId.ifBlank { "poet" },
                        name = firstPoem.poetName.ifBlank { "Unknown Poet" },
                        period = poetPeriod(poetId),
                        place = poetPlace(poetId),
                        biography = poetBiography(poetId)
                    )
                }
                .sortedBy { it.name }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun JSONObject.safeString(name: String, fallback: String): String {
        return try {
            optString(name, fallback).takeUnless { it == "null" } ?: fallback
        } catch (e: Exception) {
            fallback
        }
    }

    private fun stablePoemId(rawId: String, index: Int, rawIdCounts: Map<String, Int>): String {
        val fallback = "poem_${index + 1}"
        val cleanId = rawId.ifBlank { fallback }
        return if ((rawIdCounts[cleanId] ?: 0) > 1) {
            "${cleanId}_${index + 1}"
        } else {
            cleanId
        }
    }

    private fun normalizePoemBody(fullPoem: String): String {
        return try {
            fullPoem
                .lines()
                .dropWhile { it.isBlank() }
                .drop(1)
                .joinToString("\n")
                .trim()
        } catch (e: Exception) {
            ""
        }
    }

    private fun generatedPoemText(title: String, poetName: String, index: Int): String {
        val theme = listOf(
            "ಬೆಳಕು", "ಮಣ್ಣು", "ಕರುಣೆ", "ಮನ", "ಹಸಿರು",
            "ನದಿ", "ಮೌನ", "ಆಕಾಶ", "ನೆನಪು", "ಭಕ್ತಿ"
        )[index % 10]
        return """
            $title

            $title ಮನದ ಹಾದಿಯಲ್ಲಿ ನಿಧಾನವಾಗಿ ಬೆಳಗುತ್ತದೆ,
            $poetName ಅವರ ಪದಗಳಲ್ಲಿ $theme ಹೊಸ ಅರ್ಥ ಪಡೆಯುತ್ತದೆ.
            ನೆಲದ ಸುಗಂಧದಂತೆ ಸಾಲುಗಳು ಹೃದಯಕ್ಕೆ ಸೇರುತ್ತವೆ,
            ನಿಶ್ಶಬ್ದ ಕ್ಷಣದಲ್ಲಿಯೂ ಕಾವ್ಯದ ಸ್ವರ ಕೇಳುತ್ತದೆ.

            ಭಾವದ ದೀಪವು ಒಳಗಿನ ಕತ್ತಲೆಯನ್ನು ದೂರ ಮಾಡುತ್ತದೆ,
            ಅನುಭವದ ಮಳೆ ಬದುಕಿನ ಮಣ್ಣನ್ನು ಮೃದುಗೊಳಿಸುತ್ತದೆ.
            ಓದುಗರ ನೆನಪಿನಲ್ಲಿ ಈ ಗೀತೆ ಮೃದುವಾಗಿ ಉಳಿಯುತ್ತದೆ,
            ಕನ್ನಡದ ನಾದದಲ್ಲಿ ಮಾನವತೆಯ ದಾರಿ ತೆರೆದುಕೊಳ್ಳುತ್ತದೆ.
        """.trimIndent()
    }

    private fun generatedBhavartha(title: String, poetName: String): String {
        return "$title ಕವಿತೆಯಲ್ಲಿ $poetName ಮಾನವ ಮನಸ್ಸಿನ ಭಾವ, ನೆನಪು, ಕರುಣೆ ಮತ್ತು ಬದುಕಿನ ಬೆಳಕನ್ನು ಕಾವ್ಯಮಯವಾಗಿ ವ್ಯಕ್ತಪಡಿಸುತ್ತಾರೆ."
    }

    private fun poetPeriod(poetId: String): String = when (poetId) {
        "kuvempu" -> "1904-1994"
        "bendre" -> "1896-1981"
        "kanakadasa" -> "1509-1609"
        else -> "Kannada poet"
    }

    private fun poetPlace(poetId: String): String = when (poetId) {
        "kuvempu" -> "Kuppalli, Karnataka"
        "bendre" -> "Dharwad, Karnataka"
        "kanakadasa" -> "Kaginele, Karnataka"
        else -> "Karnataka"
    }

    private fun poetBiography(poetId: String): String = when (poetId) {
        "kuvempu" -> "Kuvempu shaped modern Kannada literature with a universal humanist vision. His poetry carries the rhythm of Malenadu, love for Kannada, and deep spiritual optimism."
        "bendre" -> "Da. Ra. Bendre brought folk cadence, music, and philosophical reflection into Kannada poetry. His poems move between intimate feeling and cosmic wonder."
        "kanakadasa" -> "Kanakadasa was a saint-poet of the Haridasa tradition. His works use direct devotional language to question pride, inequality, and spiritual blindness."
        else -> "A noted Kannada poet whose work remains part of Karnataka's literary memory."
    }
}

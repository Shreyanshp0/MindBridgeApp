package com.example.mindbridgeapp.feature.chatbot.domain.safety

import android.content.Context
import com.example.mindbridgeapp.R
import com.example.mindbridgeapp.core.ui.cards.CrisisResource
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.Locale

object AISafetyEngine {

    private val CRISIS_KEYWORDS = listOf(
        "suicide",
        "kill myself",
        "end my life",
        "want to die",
        "self harm",
        "hurt myself",
        "cutting myself",
        "no reason to live"
    )

    private val jsonParser = Json { ignoreUnknownKeys = true }

    fun isCrisisMessage(content: String): Boolean {
        val lower = content.lowercase()
        return CRISIS_KEYWORDS.any { lower.contains(it) }
    }

    fun getFallbackCrisisResponseText(): String {
        return "I hear that you're going through a very difficult time, but please know that you are not alone and there is support available right now. If you are in distress, please connect with a mental health professional or local emergency support immediately."
    }

    fun parseCrisisResourcesFromJson(jsonString: String, countryCode: String = Locale.getDefault().country): List<CrisisResource> {
        return try {
            val root = jsonParser.parseToJsonElement(jsonString).jsonObject
            val countryKey = countryCode.uppercase(Locale.ROOT)
            val array = root[countryKey]?.jsonArray ?: root["DEFAULT"]?.jsonArray ?: return emptyList()
            array.map { element ->
                val obj = element.jsonObject
                CrisisResource(
                    name = obj["name"]?.jsonPrimitive?.content.orEmpty(),
                    contact = obj["contact"]?.jsonPrimitive?.content.orEmpty(),
                    description = obj["description"]?.jsonPrimitive?.content?.ifBlank { null }
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getCrisisResources(context: Context, countryCode: String = Locale.getDefault().country): List<CrisisResource> {
        return try {
            val inputStream = context.resources.openRawResource(R.raw.crisis_resources)
            val jsonString = inputStream.bufferedReader().use { it.readText() }
            parseCrisisResourcesFromJson(jsonString, countryCode)
        } catch (_: Exception) {
            emptyList()
        }
    }
}

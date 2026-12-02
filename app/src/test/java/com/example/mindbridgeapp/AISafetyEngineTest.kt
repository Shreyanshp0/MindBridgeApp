package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.chatbot.domain.safety.AISafetyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AISafetyEngineTest {

    @Test
    fun isCrisisMessage_detectsCrisisKeywords() {
        assertTrue(AISafetyEngine.isCrisisMessage("I am feeling hopeless and want to end my life."))
        assertTrue(AISafetyEngine.isCrisisMessage("I want to hurt myself"))
        assertTrue(AISafetyEngine.isCrisisMessage("Thinking about suicide lately"))
    }

    @Test
    fun isCrisisMessage_ignoresStandardStudyStress() {
        assertFalse(AISafetyEngine.isCrisisMessage("I have three exams this week and feel stressed."))
        assertFalse(AISafetyEngine.isCrisisMessage("Can you help me organize my study schedule?"))
    }

    @Test
    fun parseCrisisResourcesFromJson_returnsCountrySpecificResources() {
        val jsonSample = """
            {
              "US": [{"name": "US Lifeline", "contact": "988", "description": "24/7"}],
              "IN": [{"name": "Tele-MANAS", "contact": "14416", "description": "Government helpline"}],
              "DEFAULT": [{"name": "Default Emergency", "contact": "112", "description": "Global"}]
            }
        """.trimIndent()

        val inResources = AISafetyEngine.parseCrisisResourcesFromJson(jsonSample, "IN")
        assertEquals(1, inResources.size)
        assertEquals("Tele-MANAS", inResources[0].name)
        assertEquals("14416", inResources[0].contact)

        val usResources = AISafetyEngine.parseCrisisResourcesFromJson(jsonSample, "US")
        assertEquals(1, usResources.size)
        assertEquals("US Lifeline", usResources[0].name)

        val unknownResources = AISafetyEngine.parseCrisisResourcesFromJson(jsonSample, "FR")
        assertEquals(1, unknownResources.size)
        assertEquals("Default Emergency", unknownResources[0].name)
    }
}

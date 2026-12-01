package com.example

import com.example.ai.ZdAiException
import com.example.ai.ZedCraftAiConfig
import com.example.ai.ZedCraftAiService
import com.example.ui.components.ZdMarkdownBlock
import com.example.ui.components.parseZdMarkdownBlocks
import com.example.ui.components.sanitizeMarkdownForDisplay
import com.example.ui.components.stripMarkdownToCleanText
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.TimeoutCancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ZdAiAndMarkdownTest {

    @Test
    fun `ai config routes text to gemini-4-hydrogen and cascades across 2026 free models`() {
        assertEquals("gemini-4-hydrogen", ZedCraftAiConfig.ZD_MAIN_MODEL)
        assertEquals(ZedCraftAiConfig.ZD_MAIN_MODEL, ZedCraftAiConfig.FAST_MODEL)
        assertEquals("gemini-4-hydrogen", ZedCraftAiConfig.DIRECT_MODEL_CHAIN.first())
        assertTrue(ZedCraftAiConfig.DIRECT_MODEL_CHAIN.contains("gemini-3.8-flash"))
        assertTrue(ZedCraftAiConfig.DIRECT_MODEL_CHAIN.contains("gemini-3.6-flash"))
        assertTrue(ZedCraftAiConfig.DIRECT_MODEL_CHAIN.contains("gemini-3.5-flash-lite"))
        assertTrue(ZedCraftAiConfig.DIRECT_MODEL_CHAIN.contains("gemini-2.5-flash-lite"))
        assertEquals("LOW", ZedCraftAiConfig.HYDROGEN_DEFAULT_THINKING_LEVEL)
        assertEquals(1.0, ZedCraftAiConfig.DEFAULT_TEMPERATURE, 0.001)

        // Preferred model moves to front while preserving full free failover chain
        val pinned = ZedCraftAiConfig.resolveGeminiModelChain("gemini-3.8-flash")
        assertEquals("gemini-3.8-flash", pinned.first())
        assertTrue(pinned.contains("gemini-4-hydrogen"))

        // Auto-provider detection by key prefix
        assertEquals(ZedCraftAiConfig.AiProviderKind.GOOGLE_AI_STUDIO, ZedCraftAiConfig.detectProviderFromKey("AIzaSyTest123"))
        assertEquals(ZedCraftAiConfig.AiProviderKind.GROQ, ZedCraftAiConfig.detectProviderFromKey("gsk_test123"))
        assertEquals(ZedCraftAiConfig.AiProviderKind.OPENROUTER, ZedCraftAiConfig.detectProviderFromKey("sk-or-v1-test123"))
    }

    @Test
    fun `ai service validates configured api key and rejects placeholder keys`() {
        val missingKeyService = ZedCraftAiService { "" }
        assertFalse(missingKeyService.hasValidDirectApiKey())

        val placeholderKeyService = ZedCraftAiService { "YOUR_GEMINI_API_KEY" }
        assertFalse(placeholderKeyService.hasValidDirectApiKey())

        val validKeyService = ZedCraftAiService { "AIzaSyExampleValidKeyForTesting123" }
        assertTrue(validKeyService.hasValidDirectApiKey())
    }

    @Test
    fun `extractFriendlyError surfaces actionable messages for network timeout and config errors`() {
        val keyErr = ZdAiException("Gemini API key was rejected (HTTP 403). Verify GEMINI_API_KEY.", isConfigError = true)
        assertEquals(
            "Gemini API key was rejected (HTTP 403). Verify GEMINI_API_KEY.",
            ZedCraftAiService.extractFriendlyError(keyErr)
        )

        val offlineMsg = ZedCraftAiService.extractFriendlyError(UnknownHostException("generativelanguage.googleapis.com"))
        assertTrue(offlineMsg.contains("internet", ignoreCase = true))

        val timeoutMsg = ZedCraftAiService.extractFriendlyError(SocketTimeoutException("Read timed out"))
        assertTrue(timeoutMsg.contains("timed out", ignoreCase = true))

        val unknownMsg = ZedCraftAiService.extractFriendlyError(IllegalStateException("NullPointerException at foo"))
        assertEquals(ZedCraftAiService.FRIENDLY_ZD_ERROR, unknownMsg)
    }

    @Test
    fun `markdown sanitizer removes stray markers during streaming and copy cleanup is clean`() {
        val streamingRaw = "### Hook Ideas\n- **Pattern Interrupt\n## "
        val sanitizedStreaming = sanitizeMarkdownForDisplay(streamingRaw, isStreaming = true)
        assertFalse(sanitizedStreaming.endsWith("##"))
        assertTrue(sanitizedStreaming.contains("**Pattern Interrupt**"))

        val cleanCopy = stripMarkdownToCleanText("### Strategy\n- **CTR Boost**: Use `3 words` on [YouTube](https://youtube.com)")
        assertFalse(cleanCopy.contains("###"))
        assertFalse(cleanCopy.contains("**"))
        assertFalse(cleanCopy.contains("`"))
        assertTrue(cleanCopy.contains("Strategy"))
        assertTrue(cleanCopy.contains("CTR Boost: Use 3 words on YouTube"))
    }

    @Test
    fun `markdown block parser parses headings lists code blocks and tables`() {
        val md = """
            ### Title Blueprint
            
            - **Option 1**: Hook curiosity
            - **Option 2**: Show proof
            
            ```kotlin
            val score = 95
            ```
            
            | Metric | Target |
            | --- | --- |
            | CTR | 8% |
        """.trimIndent()

        val blocks = parseZdMarkdownBlocks(md, isStreaming = false)
        assertTrue(blocks.any { it is ZdMarkdownBlock.Heading && it.level == 3 && it.text == "Title Blueprint" })
        assertTrue(blocks.any { it is ZdMarkdownBlock.ListGroup && it.items.size == 2 })
        assertTrue(blocks.any { it is ZdMarkdownBlock.CodeBlock && it.language == "kotlin" && it.code.contains("val score = 95") })
        assertTrue(blocks.any { it is ZdMarkdownBlock.TableBlock && it.headers == listOf("Metric", "Target") })
    }
}

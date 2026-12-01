package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiConnectionTestResult
import com.example.ai.ZedCraftAiConfig
import com.example.ui.theme.ZedTheme
import com.example.ui.components.ZedCard as Card
import com.example.ui.components.ZedIconButton as IconButton
import com.example.ui.components.ZedOutlinedButton as OutlinedButton

/**
 * Interactive 2026 Free AI Engine & Model Switcher card.
 * Supports:
 *  - Google AI Studio Free-Tier models (`AIza...`): Gemini 4 Hydrogen, 3.8 Flash, 3.6 Flash, 3.5/2.5 Flash-Lite
 *  - Groq Cloud Free Tier (`gsk_...`): Llama 3.3 70B
 *  - OpenRouter Free Router (`sk-or-...`): openrouter/free
 */
@Composable
fun ZedAiEngineSetupCard(
    isAiKeyConfigured: Boolean,
    hasCustomAiKey: Boolean,
    selectedModelId: String,
    activeModelName: String,
    activeProviderLabel: String,
    isTestingConnection: Boolean,
    connectionTestResult: AiConnectionTestResult?,
    onSelectModel: (String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearCustomKey: () -> Unit,
    onTestConnection: () -> Unit,
    modifier: Modifier = Modifier,
    compactHeader: Boolean = false
) {
    val colors = ZedTheme.colors
    val context = LocalContext.current
    var keyDraft by remember { mutableStateOf("") }
    var revealKey by remember { mutableStateOf(false) }

    val cardShape = RoundedCornerShape(22.dp)
    val statusColor = when {
        connectionTestResult?.isOnline == true -> colors.success
        isAiKeyConfigured -> colors.success
        else -> colors.warning
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .zedBorderBeam(shape = cardShape, width = 1.3.dp, durationMs = 5200, beamColor = statusColor),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = colors.card),
        border = BorderStroke(1.dp, colors.borderStrong.copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier
                .zedSpotlight(statusColor, radiusFraction = 0.85f, alpha = if (colors.isDark) 0.12f else 0.06f)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ZedMeshSquircleBadge(
                        preset = ZedMeshPreset.CYAN_MAGENTA,
                        icon = Icons.Default.AutoAwesome,
                        contentDescription = "2026 Free AI Engine",
                        size = if (compactHeader) 38.dp else 44.dp,
                        iconSize = if (compactHeader) 19.dp else 21.dp,
                        cornerRadius = 13.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        ZedEyebrow(text = "2026 FREE AI ENGINE", color = statusColor)
                        Text(
                            text = if (isAiKeyConfigured) activeProviderLabel else "Activate Free 2026 AI",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isAiKeyConfigured) "READY" else "KEY NEEDED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isAiKeyConfigured) {
                    "Active model: $activeModelName. Auto-cascades across all free Google AI Studio 2026 models (Gemini 4 Hydrogen, 3.8 Flash, 3.6 Flash, 3.5 & 2.5 Flash-Lite)."
                } else {
                    "Paste your free Google AI Studio key (AIza...), Groq free key (gsk_...), or OpenRouter key (sk-or-...) below. Free $0 tier — no credit card required."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2026 Free Model Selector Strip
            ZedEyebrow(text = "SELECT 2026 FREE MODEL", color = colors.textMuted)
            Spacer(modifier = Modifier.height(7.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ZedCraftAiConfig.FREE_2026_MODEL_OPTIONS, key = { it.id }) { opt ->
                    val isSelected = selectedModelId == opt.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectModel(opt.id) }
                            .testTag("ai_model_chip_${opt.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) colors.accentPrimary.copy(alpha = 0.18f) else colors.elevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.3.dp else 1.dp,
                            color = if (isSelected) colors.accentPrimary else colors.border
                        )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = opt.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) colors.accentPrimary else colors.textMuted,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // API Key Paste Field
            OutlinedTextField(
                value = keyDraft,
                onValueChange = { keyDraft = it },
                placeholder = {
                    Text(
                        text = if (hasCustomAiKey) "Saved custom key active • paste to replace..." else "Paste free API key (AIza... / gsk_... / sk-or-...)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = colors.accentPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { revealKey = !revealKey }) {
                        Icon(
                            imageVector = if (revealKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle key visibility",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_api_key_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accentPrimary,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = colors.elevated,
                    unfocusedContainerColor = colors.elevated
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Aurora Pill CTA + Live Test Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ZedAuroraPillButton(
                    text = if (keyDraft.isNotBlank()) "Save & Test AI" else "Test Live AI",
                    onClick = {
                        if (keyDraft.isNotBlank()) {
                            onSaveApiKey(keyDraft)
                            keyDraft = ""
                            ZedToast.makeText(context, "AI key saved! Testing connection...", ZedToast.LENGTH_SHORT).show()
                        } else {
                            onTestConnection()
                        }
                    },
                    enabled = !isTestingConnection,
                    isLoading = isTestingConnection,
                    style = ZedAuroraPillStyle.CRIMSON_GLOW,
                    trailingIcon = Icons.Default.Bolt,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_save_or_test_button")
                )

                if (hasCustomAiKey) {
                    OutlinedButton(
                        onClick = {
                            onClearCustomKey()
                            ZedToast.makeText(context, "Cleared custom AI key", ZedToast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, colors.borderStrong),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        Text("Reset", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1-Tap Free Key Links (Google AI Studio / Groq / OpenRouter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ZedCraftAiConfig.AiProviderKind.entries.forEach { provider ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(provider.getKeyUrl)))
                                }
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = colors.elevated,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = when (provider) {
                                    ZedCraftAiConfig.AiProviderKind.GOOGLE_AI_STUDIO -> "AI Studio"
                                    ZedCraftAiConfig.AiProviderKind.GROQ -> "Groq Free"
                                    ZedCraftAiConfig.AiProviderKind.OPENROUTER -> "OpenRouter"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = colors.accentPrimary,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }

            // Live Test Result Feedback
            if (isTestingConnection) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = colors.accentPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pinging 2026 free AI models...",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            } else if (connectionTestResult != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val resColor = if (connectionTestResult.isOnline) colors.success else colors.error
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = resColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, resColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = resColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = connectionTestResult.message,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

package com.music.bitchord.ui.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.ui.components.PillSegmentedControl
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.util.Locale

private data class EditableLyricRow(
    val text: String,
    val timeMs: Long?,
)

private val LRC_TAG_REGEX = Regex("""^\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?]\s*(.*)$""")

private fun parseEditableRows(raw: String): List<EditableLyricRow> =
    raw.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { line ->
            val match = LRC_TAG_REGEX.matchEntire(line)
            if (match != null) {
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val fracStr = match.groupValues[3]
                val ms = when (fracStr.length) {
                    1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                    3 -> fracStr.toLongOrNull() ?: 0L
                    else -> 0L
                }
                EditableLyricRow(
                    text = match.groupValues[4].trim(),
                    timeMs = min * 60_000L + sec * 1_000L + ms,
                )
            } else {
                EditableLyricRow(text = line, timeMs = null)
            }
        }
        .filter { it.text.isNotEmpty() }

private fun buildLrcFromRows(rows: List<EditableLyricRow>): String =
    rows.joinToString("\n") { row ->
        val ts = row.timeMs
        if (ts != null && ts >= 0L) {
            "${formatLrcTag(ts)}${row.text}"
        } else {
            row.text
        }
    }

private fun formatLrcTag(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSec = safe / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    val cs = (safe % 1000L) / 10L
    return String.format(Locale.ROOT, "[%02d:%02d.%02d]", min, sec, cs)
}

private fun formatClockMs(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSec = safe / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    val tenth = (safe % 1000L) / 100L
    return String.format(Locale.ROOT, "%d:%02d.%d", min, sec, tenth)
}

/**
 * Material 3 Expressive custom lyrics & live timestamp sync editor for local/downloaded tracks.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun LyricsEditorSheet(
    hazeState: HazeState,
    initialLyrics: List<LyricLine>?,
    isPlaying: Boolean,
    positionMsProvider: () -> Long,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSave: (String) -> Unit,
    onClearCustom: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val haptics = rememberHaptics()
    val scheme = MaterialTheme.colorScheme
    val initialText = remember(initialLyrics) {
        initialLyrics.orEmpty().joinToString("\n") { line ->
            if (line.timeMs > 0L) "${formatLrcTag(line.timeMs)}${line.text}" else line.text
        }
    }

    var mode by remember { mutableIntStateOf(0) } // 0 = Write/Paste, 1 = Live Sync
    var rawText by remember { mutableStateOf(initialText) }
    val syncRows = remember { mutableStateListOf<EditableLyricRow>() }
    var activeIndex by remember { mutableIntStateOf(0) }
    var clockMs by remember { mutableLongStateOf(positionMsProvider()) }

    LaunchedEffect(mode) {
        if (mode == 1) {
            val parsed = parseEditableRows(rawText)
            syncRows.clear()
            syncRows.addAll(parsed)
            activeIndex = syncRows.indexOfFirst { it.timeMs == null }.let { if (it >= 0) it else 0 }
        } else if (syncRows.isNotEmpty()) {
            rawText = buildLrcFromRows(syncRows)
        }
    }

    LaunchedEffect(mode, isPlaying) {
        while (mode == 1) {
            clockMs = positionMsProvider()
            delay(50L)
        }
    }

    PlayerDrawer(
        hazeState = hazeState,
        title = "Editor de letras",
        onDismiss = onDismiss,
    ) {
        if (onClearCustom != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap)
                        onClearCustom()
                        onDismiss()
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Restablecer letras")
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        PillSegmentedControl(
            options = listOf("Escribir / Pegar", "Sincronizar"),
            selectedIndex = mode,
            onSelect = { mode = it },
        )

        Spacer(Modifier.height(14.dp))

        if (mode == 0) {
            Text(
                text = "Pega tus letras línea por línea o en formato LRC [00:12.50], luego cambia a «Sincronizar» para marcar cada línea con la canción.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = {
                    Text(
                        text = "Primera línea de la canción...\nSegunda línea...",
                        color = scheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = scheme.primary,
                    unfocusedBorderColor = scheme.outlineVariant,
                    focusedTextColor = scheme.onSurface,
                    unfocusedTextColor = scheme.onSurface,
                    focusedContainerColor = scheme.surfaceContainerLowest,
                    unfocusedContainerColor = scheme.surfaceContainerLowest,
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        haptics.play(Haptic.Select)
                        mode = 1
                    },
                    enabled = rawText.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sincronizar")
                }
                Button(
                    onClick = {
                        haptics.play(Haptic.ToggleOn)
                        onSave(rawText)
                        onDismiss()
                    },
                    enabled = rawText.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Guardar")
                }
            }
        } else {
            // Live sync mode
            if (syncRows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(scheme.surfaceContainerLowest),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Primero escribe o pega las letras",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                // Playback control bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(scheme.surfaceContainerLowest)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatClockMs(clockMs),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = scheme.primary,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                haptics.play(Haptic.Tap)
                                onSeekTo((positionMsProvider() - 3_000L).coerceAtLeast(0L))
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = scheme.secondaryContainer,
                                contentColor = scheme.onSecondaryContainer,
                            ),
                        ) {
                            Icon(Icons.Rounded.FastRewind, contentDescription = "-3s")
                        }
                        FilledTonalIconButton(
                            onClick = {
                                haptics.play(Haptic.Tap)
                                onTogglePlayPause()
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = scheme.primary,
                                contentColor = scheme.onPrimary,
                            ),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap)
                                activeIndex = (activeIndex - 1).coerceAtLeast(0)
                            },
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Línea anterior", tint = scheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                val listState = rememberLazyListState()
                LaunchedEffect(activeIndex) {
                    if (activeIndex in syncRows.indices) {
                        listState.animateScrollToItem((activeIndex - 1).coerceAtLeast(0))
                    }
                }

                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 210.dp),
                ) {
                    itemsIndexed(syncRows) { index, row ->
                        val isCurrent = index == activeIndex
                        val bg by animateColorAsState(
                            targetValue = if (isCurrent) scheme.primaryContainer else scheme.surfaceContainerLowest,
                            label = "syncRowBg",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .clickable {
                                    haptics.play(Haptic.Select)
                                    activeIndex = index
                                    row.timeMs?.let(onSeekTo)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = row.timeMs?.let(::formatLrcTag) ?: "[--:--.--]",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                color = if (isCurrent) scheme.onPrimaryContainer else scheme.primary,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = row.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isCurrent) scheme.onPrimaryContainer else scheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            if (activeIndex in syncRows.indices) {
                                haptics.play(Haptic.ToggleOn)
                                val now = positionMsProvider()
                                syncRows[activeIndex] = syncRows[activeIndex].copy(timeMs = now)
                                if (activeIndex < syncRows.lastIndex) {
                                    activeIndex += 1
                                }
                            }
                        },
                        modifier = Modifier.weight(1.4f),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary,
                        ),
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Marcar línea")
                    }
                    FilledTonalButton(
                        onClick = {
                            haptics.play(Haptic.ToggleOn)
                            val compiled = buildLrcFromRows(syncRows)
                            rawText = compiled
                            onSave(compiled)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

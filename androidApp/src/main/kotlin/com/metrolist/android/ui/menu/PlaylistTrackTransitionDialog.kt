package com.metrolist.android.ui.menu

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.playlist_mix_crossfade_disabled
import com.metrolist.shared.generated.resources.playlist_transition_duration
import com.metrolist.shared.generated.resources.playlist_transition_editor_title
import com.metrolist.shared.generated.resources.playlist_transition_incoming_gain
import com.metrolist.shared.generated.resources.playlist_transition_midpoint
import com.metrolist.shared.generated.resources.playlist_transition_outgoing_gain
import com.metrolist.shared.generated.resources.playlist_transition_use_playlist_default
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playback.PlaylistTrackTransitionSettings
import com.metrolist.shared.settings.Settings
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun PlaylistTrackTransitionDialog(
    playlistId: String,
    outgoingSong: SongItem,
    incomingSong: SongItem,
    onDismiss: () -> Unit,
) {
    val settings = Settings.shared
    val saved =
        remember(playlistId, outgoingSong.id, incomingSong.id) {
            settings.playlistTrackTransitionSettings(playlistId, outgoingSong.id, incomingSong.id)
        }
    val defaultDuration =
        remember(playlistId) {
            (settings.playlistCrossfadeSettings(playlistId)?.durationSeconds ?: settings.crossfadeDuration)
                .coerceIn(1f, 15f)
        }
    var durationSeconds by remember(playlistId, outgoingSong.id, incomingSong.id) {
        mutableFloatStateOf(saved?.durationSeconds ?: defaultDuration)
    }
    var midpointProgress by remember(playlistId, outgoingSong.id, incomingSong.id) {
        mutableFloatStateOf(saved?.midpointProgress ?: 0.5f)
    }
    var outgoingMidpointGain by remember(playlistId, outgoingSong.id, incomingSong.id) {
        mutableFloatStateOf(saved?.outgoingMidpointGain ?: 0.5f)
    }
    var incomingMidpointGain by remember(playlistId, outgoingSong.id, incomingSong.id) {
        mutableFloatStateOf(saved?.incomingMidpointGain ?: 0.5f)
    }
    val outgoingColor = MaterialTheme.colorScheme.tertiary
    val incomingColor = MaterialTheme.colorScheme.primary
    val guideColor = MaterialTheme.colorScheme.outlineVariant

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.playlist_transition_editor_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${outgoingSong.title} → ${incomingSong.title}",
                    style = MaterialTheme.typography.titleSmall,
                )
                if (!settings.crossfadeEnabled) {
                    Text(
                        text = stringResource(Res.string.playlist_mix_crossfade_disabled),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Canvas(Modifier.fillMaxWidth().height(104.dp)) {
                    val midpoint = midpointProgress.coerceIn(0.1f, 0.9f)
                    val xMidpoint = size.width * midpoint
                    drawLine(
                        color = guideColor,
                        start = Offset(0f, size.height - 1.dp.toPx()),
                        end = Offset(size.width, size.height - 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        color = guideColor.copy(alpha = 0.6f),
                        start = Offset(xMidpoint, 0f),
                        end = Offset(xMidpoint, size.height),
                        strokeWidth = 1.dp.toPx(),
                    )

                    fun curvePath(
                        start: Float,
                        middle: Float,
                        end: Float,
                    ): Path =
                        Path().apply {
                            for (step in 0..64) {
                                val progress = step / 64f
                                val gain =
                                    if (progress <= midpoint) {
                                        start + (middle - start) * (progress / midpoint)
                                    } else {
                                        middle + (end - middle) * ((progress - midpoint) / (1f - midpoint))
                                    }
                                val point = Offset(progress * size.width, (1f - gain) * size.height)
                                if (step == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                            }
                        }

                    drawPath(
                        path = curvePath(1f, outgoingMidpointGain, 0f),
                        color = outgoingColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawPath(
                        path = curvePath(0f, incomingMidpointGain, 1f),
                        color = incomingColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                Text(
                    stringResource(Res.string.playlist_transition_duration) +
                        ": ${durationSeconds.roundToInt()} s",
                )
                Slider(
                    value = durationSeconds,
                    onValueChange = { durationSeconds = it },
                    valueRange = 1f..15f,
                    steps = 13,
                )
                Text(
                    stringResource(Res.string.playlist_transition_midpoint) +
                        ": ${(midpointProgress * 100f).roundToInt()}%",
                )
                Slider(
                    value = midpointProgress,
                    onValueChange = { midpointProgress = it },
                    valueRange = 0.1f..0.9f,
                    steps = 15,
                )
                Text(
                    stringResource(Res.string.playlist_transition_outgoing_gain) +
                        ": ${(outgoingMidpointGain * 100f).roundToInt()}%",
                )
                Slider(
                    value = outgoingMidpointGain,
                    onValueChange = { outgoingMidpointGain = it },
                    valueRange = 0f..1f,
                    steps = 19,
                )
                Text(
                    stringResource(Res.string.playlist_transition_incoming_gain) +
                        ": ${(incomingMidpointGain * 100f).roundToInt()}%",
                )
                Slider(
                    value = incomingMidpointGain,
                    onValueChange = { incomingMidpointGain = it },
                    valueRange = 0f..1f,
                    steps = 19,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    settings.setPlaylistTrackTransitionSettings(
                        playlistId = playlistId,
                        outgoingSongId = outgoingSong.id,
                        incomingSongId = incomingSong.id,
                        value =
                            PlaylistTrackTransitionSettings(
                                durationSeconds = durationSeconds.roundToInt().toFloat(),
                                midpointProgress = midpointProgress,
                                outgoingMidpointGain = outgoingMidpointGain,
                                incomingMidpointGain = incomingMidpointGain,
                            ),
                    )
                    onDismiss()
                },
            ) {
                Text(stringResource(Res.string.save))
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        settings.setPlaylistTrackTransitionSettings(
                            playlistId = playlistId,
                            outgoingSongId = outgoingSong.id,
                            incomingSongId = incomingSong.id,
                            value = null,
                        )
                        onDismiss()
                    },
                ) {
                    Text(stringResource(Res.string.playlist_transition_use_playlist_default))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        },
    )
}

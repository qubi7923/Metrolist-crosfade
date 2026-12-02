package com.metrolist.android.ui.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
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
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaylistTrackTransitionDialog(
    playlistId: String,
    outgoingSong: SongItem,
    incomingSong: SongItem,
    onDismiss: () -> Unit,
) {
    val settings = Settings.shared
    val saved = remember(playlistId, outgoingSong.id, incomingSong.id) {
        settings.playlistTrackTransitionSettings(playlistId, outgoingSong.id, incomingSong.id)
    }
    val defaultDuration = remember(playlistId) {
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.playlist_transition_editor_title)) },
        text = {
            Column {
                Text("${outgoingSong.title} → ${incomingSong.title}")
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
                        value = PlaylistTrackTransitionSettings(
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

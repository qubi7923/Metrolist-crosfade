package com.metrolist.shared.playback

import kotlin.test.Test
import kotlin.test.assertEquals

class PlaylistTrackTransitionTest {
    @Test
    fun manualCurvesStartAndEndAtTheExpectedGains() {
        val settings = PlaylistTrackTransitionSettings(
            durationSeconds = 6f,
            midpointProgress = 0.5f,
            outgoingMidpointGain = 0.3f,
            incomingMidpointGain = 0.8f,
        )

        assertEquals(1f to 0f, playbackTrackTransitionGains(0f, settings))
        assertEquals(0f to 1f, playbackTrackTransitionGains(1f, settings))
    }

    @Test
    fun manualCurvesUseIndependentMidpointLevels() {
        val settings = PlaylistTrackTransitionSettings(
            midpointProgress = 0.5f,
            outgoingMidpointGain = 0.25f,
            incomingMidpointGain = 0.75f,
        )

        assertEquals(0.25f to 0.75f, playbackTrackTransitionGains(0.5f, settings))
    }

    @Test
    fun manualCurvesAllowMovingTheMidpointEarlierOrLater() {
        val settings = PlaylistTrackTransitionSettings(
            midpointProgress = 0.25f,
            outgoingMidpointGain = 0.2f,
            incomingMidpointGain = 0.8f,
        )

        val atMidpoint = playbackTrackTransitionGains(0.25f, settings)
        assertEquals(0.2f, atMidpoint.first, 0.0001f)
        assertEquals(0.8f, atMidpoint.second, 0.0001f)

        val afterMidpoint = playbackTrackTransitionGains(0.625f, settings)
        assertEquals(0.1f, afterMidpoint.first, 0.0001f)
        assertEquals(0.9f, afterMidpoint.second, 0.0001f)
    }
}

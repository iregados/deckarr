package com.iregados.deckarr.feature.settings

import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.domain.dto.SonarrSettings
import com.iregados.deckarr.core.domain.util.TorrentClientOption
import com.iregados.deckarr.feature.settings.util.normalized
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServiceConfigurationStateTest {
    @Test
    fun isTestedForReturnsFalseWhenTestedConfigIsNull() {
        val config = RadarrSettings("http://localhost:7878", "key")
        val state = ServiceConfigurationState(savedConfig = config, testedConfig = null)

        assertFalse(state.isTestedFor(config))
    }

    @Test
    fun isTestedForReturnsTrueWhenTestedConfigMatchesAndNotTesting() {
        val tested = RadarrSettings("http://localhost:7878", "key")
        val state = ServiceConfigurationState(
            savedConfig = RadarrSettings("", ""),
            testedConfig = tested,
            isTesting = false,
        )

        assertTrue(state.isTestedFor(RadarrSettings("  http://localhost:7878 ", " key ").normalized()))
    }

    @Test
    fun isTestedForReturnsFalseWhenTestingIsInProgress() {
        val config = SonarrSettings("http://localhost:8989", "key")
        val state = ServiceConfigurationState(
            savedConfig = config,
            testedConfig = config,
            isTesting = true,
        )

        assertFalse(state.isTestedFor(config))
    }

    @Test
    fun isTestedForReturnsFalseWhenUrlOrApiKeyChangesAfterTest() {
        val tested = RadarrSettings("http://localhost:7878", "key")
        val state = ServiceConfigurationState(
            savedConfig = RadarrSettings("", ""),
            testedConfig = tested,
        )

        assertFalse(state.isTestedFor(tested.copy(connectionAddress = "http://wrong:7878")))
        assertFalse(state.isTestedFor(tested.copy(apiKey = "other-key")))
    }

    @Test
    fun isTestedForReturnsFalseWhenDownloadsFieldChangesAfterTest() {
        val tested = DownloadsSettings(
            selectedClient = TorrentClientOption.QBitTorrent,
            connectionAddress = "http://localhost:8080",
            username = "admin",
            password = "secret",
        )
        val state = ServiceConfigurationState(
            savedConfig = tested,
            testedConfig = tested,
        )

        assertFalse(state.isTestedFor(tested.copy(selectedClient = TorrentClientOption.Transmission)))
        assertFalse(state.isTestedFor(tested.copy(connectionAddress = "http://localhost:9091")))
        assertFalse(state.isTestedFor(tested.copy(username = "other")))
        assertFalse(state.isTestedFor(tested.copy(password = "changed")))
    }

    @Test
    fun normalizedTrimsAddressAndUsernameWhilePreservingPasswordWhitespace() {
        val radarr = RadarrSettings("  http://radarr:7878  ", "  abc  ").normalized()
        assertEquals(RadarrSettings("http://radarr:7878", "abc"), radarr)

        val sonarr = SonarrSettings("  http://sonarr:8989 ", " def ").normalized()
        assertEquals(SonarrSettings("http://sonarr:8989", "def"), sonarr)

        val downloads = DownloadsSettings(
            selectedClient = TorrentClientOption.Transmission,
            connectionAddress = " http://localhost:9091 ",
            username = " user ",
            password = " pass with spaces ",
        ).normalized()
        assertEquals(
            DownloadsSettings(
                selectedClient = TorrentClientOption.Transmission,
                connectionAddress = "http://localhost:9091",
                username = "user",
                password = " pass with spaces ",
            ),
            downloads,
        )
    }
}

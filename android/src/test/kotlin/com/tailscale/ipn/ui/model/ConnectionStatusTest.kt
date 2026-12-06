// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.model

import com.tailscale.ipn.ui.model.ConnectionStatus.Companion.compute
import com.tailscale.ipn.ui.model.Ipn.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionStatusTest {

  private val official = "https://controlplane.tailscale.com"
  private val custom = "https://headscale.example.com"

  @Test
  fun noStateOrMissingStateIsInitializing() {
    assertEquals(ConnectionPhase.INITIALIZING, compute(null, null, null, false).phase)
    assertEquals(ConnectionPhase.INITIALIZING, compute(State.NoState, null, null, false).phase)
  }

  @Test
  fun startingMapsToConnectingOrTunnel() {
    val connecting = compute(State.Starting, custom, null, false)
    assertEquals(ConnectionPhase.CONNECTING, connecting.phase)
    assertEquals("headscale.example.com", connecting.serverHost)
    assertTrue(connecting.isCustomServer)

    val tunnel = compute(State.Starting, official, null, true)
    assertEquals(ConnectionPhase.ESTABLISHING_TUNNEL, tunnel.phase)
    assertFalse(tunnel.isCustomServer)
  }

  @Test
  fun needsLoginReportsBrowserWait() {
    val noBrowser = compute(State.NeedsLogin, custom, null, false)
    assertEquals(ConnectionPhase.NEEDS_LOGIN, noBrowser.phase)
    assertFalse(noBrowser.waitingForBrowser)

    val browser = compute(State.NeedsLogin, custom, "https://login.example.com", false)
    assertTrue(browser.waitingForBrowser)
  }

  @Test
  fun needsMachineAuth() {
    assertEquals(
        ConnectionPhase.NEEDS_AUTH,
        compute(State.NeedsMachineAuth, official, null, false).phase,
    )
  }

  @Test
  fun runningWithVpnIsConnected() {
    val connected = compute(State.Running, custom, null, true)
    assertEquals(ConnectionPhase.CONNECTED, connected.phase)
    assertEquals("headscale.example.com", connected.serverHost)
    assertTrue(connected.isCustomServer)
  }

  @Test
  fun runningWithoutVpnIsStillEstablishingTunnel() {
    assertEquals(
        ConnectionPhase.ESTABLISHING_TUNNEL,
        compute(State.Running, official, null, false).phase,
    )
  }

  @Test
  fun stoppingAndStopped() {
    assertEquals(ConnectionPhase.STOPPING, compute(State.Stopping, official, null, true).phase)
    assertEquals(ConnectionPhase.STOPPED, compute(State.Stopped, official, null, false).phase)
    assertEquals(
        ConnectionPhase.STOPPED,
        compute(State.InUseOtherUser, official, null, false).phase,
    )
  }
}

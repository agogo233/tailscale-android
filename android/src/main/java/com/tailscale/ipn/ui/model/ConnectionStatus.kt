// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.model

import com.tailscale.ipn.ui.model.Ipn.State
import com.tailscale.ipn.util.ControlServer

// The coarse lifecycle phase of the Tailscale engine as observed by the UI.
enum class ConnectionPhase {
  INITIALIZING,
  CONNECTING,
  NEEDS_LOGIN,
  NEEDS_AUTH,
  ESTABLISHING_TUNNEL,
  CONNECTED,
  STOPPING,
  STOPPED,
}

// A snapshot of the connection progress: which phase the engine is in, which
// control server it talks to, and whether the user is waiting in a browser.
data class ConnectionStatus(
    val phase: ConnectionPhase,
    val serverHost: String?,
    val isCustomServer: Boolean,
    val waitingForBrowser: Boolean,
    val vpnActive: Boolean,
) {
  companion object {
    fun compute(
        state: State?,
        controlUrl: String?,
        browseToUrl: String?,
        vpnActive: Boolean,
    ): ConnectionStatus {
      val host = ControlServer.hostname(controlUrl)
      val phase =
          when (state) {
            null,
            State.NoState -> ConnectionPhase.INITIALIZING
            State.Starting ->
                if (vpnActive) ConnectionPhase.ESTABLISHING_TUNNEL else ConnectionPhase.CONNECTING
            State.NeedsLogin -> ConnectionPhase.NEEDS_LOGIN
            State.NeedsMachineAuth -> ConnectionPhase.NEEDS_AUTH
            State.Running ->
                if (vpnActive) ConnectionPhase.CONNECTED else ConnectionPhase.ESTABLISHING_TUNNEL
            State.Stopping -> ConnectionPhase.STOPPING
            State.Stopped,
            State.InUseOtherUser -> ConnectionPhase.STOPPED
          }
      return ConnectionStatus(
          phase,
          host,
          ControlServer.isCustom(controlUrl),
          browseToUrl != null,
          vpnActive,
      )
    }
  }
}

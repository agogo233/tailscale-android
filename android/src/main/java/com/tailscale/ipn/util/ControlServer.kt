// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.util

// ControlServer centralizes the logic for classifying control server URLs,
// replacing the ad-hoc comparisons scattered across the app.
object ControlServer {
  // Placeholder written into the app source at build time; CI replaces it
  // with a fixed server URL when a custom server build is requested.
  private const val BUILD_PLACEHOLDER = "<server_Address>"

  // Hosts operated by Tailscale, i.e. the official service.
  private val officialHosts = setOf("controlplane.tailscale.com", "login.tailscale.com")

  // hostname returns the host part of the URL, lowercased.
  //
  // It returns null when the URL is missing, blank, the build placeholder,
  // or cannot be parsed.
  fun hostname(url: String?): String? {
    if (url.isNullOrBlank()) return null
    val trimmed = url.trim()
    if (trimmed == BUILD_PLACEHOLDER) return null
    val host = runCatching { java.net.URI(trimmed).host }.getOrNull()?.lowercase()
    return host?.takeIf { it.isNotEmpty() }
  }

  // isCustom reports whether the URL points at a control server that is not
  // the official Tailscale service. Unknown or unset URLs are not custom.
  fun isCustom(url: String?): Boolean = hostname(url)?.let { it !in officialHosts } ?: false

  // isOfficial reports whether the URL points at the official Tailscale service.
  fun isOfficial(url: String?): Boolean = hostname(url)?.let { it in officialHosts } ?: false
}

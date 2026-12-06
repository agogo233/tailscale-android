// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlServerTest {

  @Test
  fun officialServersAreNotCustom() {
    assertFalse(ControlServer.isCustom("https://controlplane.tailscale.com"))
    assertFalse(ControlServer.isCustom("https://login.tailscale.com"))
    assertTrue(ControlServer.isOfficial("https://controlplane.tailscale.com"))
    assertTrue(ControlServer.isOfficial("https://login.tailscale.com"))
  }

  @Test
  fun unsetAndPlaceholderUrlsAreUnknown() {
    assertNull(ControlServer.hostname(null))
    assertNull(ControlServer.hostname(""))
    assertNull(ControlServer.hostname("<server_Address>"))
    assertFalse(ControlServer.isCustom(null))
    assertFalse(ControlServer.isCustom("  "))
    assertFalse(ControlServer.isCustom("<server_Address>"))
  }

  @Test
  fun schemeOnlyUrlsAreUnknown() {
    assertNull(ControlServer.hostname("https://"))
    assertFalse(ControlServer.isCustom("https://"))
  }

  @Test
  fun customServerIsDetected() {
    val url = "https://headscale.example.com"
    assertTrue(ControlServer.isCustom(url))
    assertFalse(ControlServer.isOfficial(url))
    assertEquals("headscale.example.com", ControlServer.hostname(url))
  }

  @Test
  fun hostnameIgnoresPortTrailingSlashAndCase() {
    assertEquals("headscale.example.com", ControlServer.hostname("https://headscale.example.com"))
    assertEquals(
        "headscale.example.com",
        ControlServer.hostname("https://HEADSCALE.Example.com:8443/"),
    )
    assertTrue(ControlServer.isOfficial("HTTPS://ControlPlane.Tailscale.com/"))
  }

  @Test
  fun unparseableUrlsAreUnknown() {
    assertNull(ControlServer.hostname("not a url"))
    assertFalse(ControlServer.isCustom("not a url"))
  }
}

// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.util

import com.tailscale.ipn.App
import com.tailscale.ipn.util.TSLog

// Remembers the last custom control server URL the user entered so that the
// login forms can prefill it.
object ControlURLStore {
  private const val KEY = "last_custom_control_url"
  private const val TAG = "ControlURLStore"

  fun load(): String? {
    return try {
      App.get().getEncryptedPrefs().getString(KEY, null)
    } catch (e: Exception) {
      TSLog.e(TAG, "failed to load last control URL: ${e.message}")
      null
    }
  }

  // Remembers a custom control server URL entered by the user. Pass null to
  // forget the remembered URL (e.g. when the user switches back to the official
  // service).
  fun save(url: String?) {
    try {
      val edit = App.get().getEncryptedPrefs().edit()
      if (url == null) {
        edit.remove(KEY)
      } else {
        edit.putString(KEY, url)
      }
      edit.apply()
    } catch (e: Exception) {
      TSLog.e(TAG, "failed to save last control URL: ${e.message}")
    }
  }

  // Forgets the remembered URL.
  fun clear() {
    save(null)
  }
}

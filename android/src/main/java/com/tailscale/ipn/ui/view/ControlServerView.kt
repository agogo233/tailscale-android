// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.components.Header
import com.tailscale.ipn.ui.dataSource.CustomControlURLLoginDataSource
import com.tailscale.ipn.ui.notifier.Notifier
import com.tailscale.ipn.ui.theme.AppTheme
import com.tailscale.ipn.ui.util.AndroidTVUtil
import com.tailscale.ipn.ui.util.ControlURLStore
import com.tailscale.ipn.ui.util.LoadingIndicator
import com.tailscale.ipn.ui.viewModel.LoginWithCustomControlURLViewModel
import com.tailscale.ipn.ui.viewModel.LoginWithCustomControlURLViewModelFactory

// Full page for viewing and changing the control server, reached from the
// settings screen. Changing the server reconnects Tailscale and may require
// the user to log in again.
@Composable
fun ControlServerView(
    backToSettings: () -> Unit,
    dataSource: CustomControlURLLoginDataSource,
) {
  val factory = remember(dataSource) { LoginWithCustomControlURLViewModelFactory(dataSource) }
  val loginViewModel: LoginWithCustomControlURLViewModel = viewModel(factory = factory)
  val error by loginViewModel.errorDialog.collectAsStateWithLifecycle()

  val strings =
      LoginViewStrings(
          title = stringResource(id = R.string.control_server),
          explanation = stringResource(id = R.string.control_server_change_warning),
          inputTitle = stringResource(id = R.string.custom_control_url_title),
          placeholder = stringResource(id = R.string.custom_control_placeholder),
          secondTitle = stringResource(id = R.string.auth_key_input_title),
          secondExplanation = stringResource(id = R.string.auth_key_explanation),
          secondPlaceholder = stringResource(id = R.string.auth_key_placeholder),
      )

  Scaffold(
      topBar = {
        Header(
            R.string.control_server,
            onBack = backToSettings,
            isTv = AndroidTVUtil.isAndroidTV(),
        )
      }
  ) { innerPadding ->
    val inProgress by loginViewModel.inProgress.collectAsStateWithLifecycle()
    val initialUrl = remember { Notifier.prefs.value?.ControlURL ?: ControlURLStore.load() ?: "" }
    LoadingIndicator.Wrap {
      LoginView(
          innerPadding = innerPadding,
          strings = strings,
          inProgress = inProgress,
          initialText = initialUrl,
          onSubmitAction = { url, key ->
            loginViewModel.setControlURL(url, key, backToSettings)
          },
      )
    }
  }

  error?.let {
    ErrorDialog(type = it, action = { loginViewModel.clearErrorDialog() })
  }
}

@Preview(showSystemUi = true)
@Composable
private fun ControlServerPreview() {
  val strings =
      LoginViewStrings(
          title = stringResource(id = R.string.control_server),
          explanation = stringResource(id = R.string.control_server_change_warning),
          inputTitle = stringResource(id = R.string.custom_control_url_title),
          placeholder = stringResource(id = R.string.custom_control_placeholder),
      )

  AppTheme {
    LoginView(
        strings = strings,
        onSubmitAction = { _, _ -> },
    )
  }
}

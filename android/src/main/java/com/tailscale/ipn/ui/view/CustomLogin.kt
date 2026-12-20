// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.components.Header
import com.tailscale.ipn.ui.dataSource.AuthKeyLoginDataSource
import com.tailscale.ipn.ui.dataSource.CustomControlURLLoginDataSource
import com.tailscale.ipn.ui.theme.AppTheme
import com.tailscale.ipn.ui.theme.listItem
import com.tailscale.ipn.ui.util.AndroidTVUtil
import com.tailscale.ipn.ui.util.ControlURLStore
import com.tailscale.ipn.ui.util.LoadingIndicator
import com.tailscale.ipn.ui.viewModel.CustomLoginNav
import com.tailscale.ipn.ui.viewModel.LoginWithAuthKeyViewModel
import com.tailscale.ipn.ui.viewModel.LoginWithAuthKeyViewModelFactory
import com.tailscale.ipn.ui.viewModel.LoginWithCustomControlURLViewModel
import com.tailscale.ipn.ui.viewModel.LoginWithCustomControlURLViewModelFactory

data class LoginViewStrings(
    var title: String,
    var explanation: String,
    var inputTitle: String,
    var placeholder: String,
    var secondTitle: String? = null,
    var secondExplanation: String? = null,
    var secondPlaceholder: String? = null,
)

@Composable
fun LoginWithCustomControlURLView(
    customLoginNav: CustomLoginNav,
    dataSource: CustomControlURLLoginDataSource,
) {
  val factory = remember(dataSource) { LoginWithCustomControlURLViewModelFactory(dataSource) }
  val loginWithCustomControlURLViewModel: LoginWithCustomControlURLViewModel =
      viewModel(factory = factory)
  val error by loginWithCustomControlURLViewModel.errorDialog.collectAsStateWithLifecycle()
  val errorDetail by loginWithCustomControlURLViewModel.errorDetail.collectAsStateWithLifecycle()

  val strings =
      LoginViewStrings(
          title = stringResource(id = R.string.custom_control_menu),
          explanation = stringResource(id = R.string.custom_control_menu_desc),
          inputTitle = stringResource(id = R.string.custom_control_url_title),
          placeholder = stringResource(id = R.string.custom_control_placeholder),
          secondTitle = stringResource(id = R.string.auth_key_input_title),
          secondExplanation = stringResource(id = R.string.auth_key_explanation),
          secondPlaceholder = stringResource(id = R.string.auth_key_placeholder),
      )

  Scaffold(
      topBar = {
        Header(
            R.string.add_account,
            onBack = customLoginNav.backToSettings,
            isTv = AndroidTVUtil.isAndroidTV(),
        )
      }
  ) { innerPadding ->
    val inProgress by loginWithCustomControlURLViewModel.inProgress.collectAsStateWithLifecycle()
    val initialUrl = remember { ControlURLStore.load().orEmpty() }
    LoadingIndicator.Wrap {
      LoginView(
          innerPadding = innerPadding,
          strings = strings,
          inProgress = inProgress,
          initialText = initialUrl,
          onSubmitAction = { url, key ->
            loginWithCustomControlURLViewModel.setControlURL(
                url,
                key,
                customLoginNav.onNavigateHome,
            )
          },
      )
    }
  }

  error?.let {
    ErrorDialog(
        type = it,
        messageOverride = errorDetail,
        action = { loginWithCustomControlURLViewModel.clearErrorDialog() },
    )
  }
}

@Composable
fun LoginWithAuthKeyView(
    customLoginNav: CustomLoginNav,
    dataSource: AuthKeyLoginDataSource,
) {
  val factory = remember(dataSource) { LoginWithAuthKeyViewModelFactory(dataSource) }
  val loginWithAuthKeyViewModel: LoginWithAuthKeyViewModel = viewModel(factory = factory)
  val error by loginWithAuthKeyViewModel.errorDialog.collectAsStateWithLifecycle()
  val errorDetail by loginWithAuthKeyViewModel.errorDetail.collectAsStateWithLifecycle()

  val strings =
      LoginViewStrings(
          title = stringResource(id = R.string.auth_key_title),
          explanation = stringResource(id = R.string.auth_key_explanation),
          inputTitle = stringResource(id = R.string.auth_key_input_title),
          placeholder = stringResource(id = R.string.auth_key_placeholder),
      )

  Scaffold(
      topBar = {
        Header(
            R.string.add_account,
            onBack = customLoginNav.backToSettings,
            isTv = AndroidTVUtil.isAndroidTV(),
        )
      }
  ) { innerPadding ->
    val inProgress by loginWithAuthKeyViewModel.inProgress.collectAsStateWithLifecycle()
    LoadingIndicator.Wrap {
      LoginView(
          innerPadding = innerPadding,
          strings = strings,
          inProgress = inProgress,
          onSubmitAction = { key, _ ->
            loginWithAuthKeyViewModel.setAuthKey(key, customLoginNav.onNavigateHome)
          },
      )
    }
  }
  // Show the error overlay if need be
  error?.let {
    ErrorDialog(
        type = it,
        messageOverride = errorDetail,
        action = { loginWithAuthKeyViewModel.clearErrorDialog() },
    )
  }
}

@Composable
internal fun LoginView(
    innerPadding: PaddingValues = PaddingValues(16.dp),
    strings: LoginViewStrings,
    inProgress: Boolean = false,
    initialText: String = "",
    onSubmitAction: (String, String) -> Unit,
) {
  var textVal by remember(initialText) { mutableStateOf(initialText) }
  var secondVal by remember { mutableStateOf("") }

  Column(
      modifier =
          Modifier.padding(innerPadding)
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surface)
  ) {
    ListItem(
        colors = MaterialTheme.colorScheme.listItem,
        headlineContent = { Text(text = strings.title) },
        supportingContent = { Text(text = strings.explanation) },
    )

    ListItem(
        colors = MaterialTheme.colorScheme.listItem,
        headlineContent = { Text(text = strings.inputTitle) },
        supportingContent = {
          OutlinedTextField(
              modifier = Modifier.fillMaxWidth(),
              colors =
                  TextFieldDefaults.colors(
                      focusedContainerColor = Color.Transparent,
                      unfocusedContainerColor = Color.Transparent,
                  ),
              textStyle = MaterialTheme.typography.bodyMedium,
              value = textVal,
              onValueChange = { textVal = it },
              placeholder = {
                Text(strings.placeholder, style = MaterialTheme.typography.bodySmall)
              },
              keyboardOptions =
                  KeyboardOptions(
                      capitalization = KeyboardCapitalization.None,
                      imeAction = ImeAction.Go,
                  ),
              keyboardActions =
                  KeyboardActions(
                      onGo = { if (!inProgress) onSubmitAction(textVal, secondVal) },
                  ),
          )
        },
    )

    val secondTitle = strings.secondTitle
    if (secondTitle != null) {
      val secondExplanation = strings.secondExplanation
      val secondPlaceholder = strings.secondPlaceholder
      ListItem(
          colors = MaterialTheme.colorScheme.listItem,
          headlineContent = { Text(text = secondTitle) },
          supportingContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
              secondExplanation?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
              OutlinedTextField(
                  modifier = Modifier.fillMaxWidth(),
                  colors =
                      TextFieldDefaults.colors(
                          focusedContainerColor = Color.Transparent,
                          unfocusedContainerColor = Color.Transparent,
                      ),
                  textStyle = MaterialTheme.typography.bodyMedium,
                  value = secondVal,
                  onValueChange = { secondVal = it },
                  placeholder = {
                    secondPlaceholder?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                  },
                  keyboardOptions =
                      KeyboardOptions(
                          capitalization = KeyboardCapitalization.None,
                          imeAction = ImeAction.Go,
                      ),
                  keyboardActions =
                      KeyboardActions(
                          onGo = { if (!inProgress) onSubmitAction(textVal, secondVal) },
                      ),
              )
            }
          },
      )
    }

    ListItem(
        colors = MaterialTheme.colorScheme.listItem,
        headlineContent = {
          Box(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onSubmitAction(textVal, secondVal) },
                enabled = !inProgress,
                content = { Text(stringResource(id = R.string.add_account_short)) },
            )
          }
        },
    )
  }
}

@Preview(showSystemUi = true)
@Composable
private fun LoginPreview() {
  val strings =
      LoginViewStrings(
          title = stringResource(id = R.string.auth_key_title),
          explanation = stringResource(id = R.string.auth_key_explanation),
          inputTitle = stringResource(id = R.string.auth_key_input_title),
          placeholder = stringResource(id = R.string.auth_key_placeholder),
      )

  AppTheme {
    LoginView(
        strings = strings,
        onSubmitAction = { _, _ -> },
    )
  }
}

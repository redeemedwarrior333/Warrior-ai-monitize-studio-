package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.RedeemedWarriorTheme
import com.example.ui.viewmodel.AuthUiState
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setup() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    }
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Redeemed Warrior", appName)
  }

  @Test
  fun `auth screen renders Redeemed Warrior studio UI`() {
    composeTestRule.setContent {
      RedeemedWarriorTheme {
        AuthScreen(
          authState = AuthUiState.Idle,
          onGoogleAuthSuccess = {},
          onGoogleAuthError = {},
          onClearError = {}
        )
      }
    }

    composeTestRule.onNodeWithText("Redeemed Warrior AI Monetization Studio").assertIsDisplayed()
    composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()

    // Email & password alternative sign-in renders
    composeTestRule.onNodeWithTag("email_input").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("password_input").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("email_sign_in_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("email_create_account_button").performScrollTo().assertIsDisplayed()
  }
}

package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.util.AppLanguage
import com.example.util.stringsFor
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    @Test
    fun `all language bundles instantiate cleanly`() {
        AppLanguage.entries.forEach { lang ->
            val strings = stringsFor(lang)
            assertTrue(strings.storeTagline.isNotBlank())
            assertTrue(strings.navBilling.isNotBlank())
        }
    }

    @Test
    fun `launch main activity and switch languages and auth tabs without crash`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            val opts = FirebaseOptions.Builder()
                .setApplicationId("1:442107317224:android:a7a2ee0373730ee991b25d")
                .setApiKey("AIzaSyC8kD_2oWE5P4jykXvHilqGwTYyxRgeio4")
                .setProjectId("gen-lang-client-0878776158")
                .build()
            FirebaseApp.initializeApp(ctx, opts)
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitForIdle()

            // Switch through Gujarati, Hindi, and English
            composeTestRule.onNodeWithTag("auth_lang_gu").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("auth_lang_hi").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("auth_lang_en").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            // Switch through auth tabs
            composeTestRule.onNodeWithTag("auth_tab_register").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("register_shop_name").assertIsDisplayed()

            composeTestRule.onNodeWithTag("auth_tab_forgot").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("forgot_login_id").assertIsDisplayed()

            composeTestRule.onNodeWithTag("auth_tab_login").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("login_id_input").assertIsDisplayed()
        }
    }
}

package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.LocalShopAuthState
import com.example.data.ShopAuthLocalStore
import com.example.util.AppLanguage
import com.example.util.LanguageSelectorRow
import com.example.util.LocalAppLanguage
import com.example.util.LocalAppStrings
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

fun signOutFromApp(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

enum class AuthMode {
    LOGIN,
    REGISTER,
    FORGOT
}

@Composable
fun AuthAndShopGateScreen(
    localAuthState: LocalShopAuthState,
    localStore: ShopAuthLocalStore,
    isFirebaseSignedIn: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    onUnlockSuccess: () -> Unit,
    onSwitchGoogleAccount: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val s = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current

    var mode by remember {
        mutableStateOf(AuthMode.LOGIN)
    }
    var loginId by remember { mutableStateOf(localAuthState.loginId) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    // Registration fields
    var shopName by remember { mutableStateOf(localAuthState.pendingShopName) }
    var shopAddress by remember { mutableStateOf(localAuthState.pendingAddress) }
    var mobile by remember { mutableStateOf(localAuthState.mobile) }
    var upiId by remember { mutableStateOf(localAuthState.pendingUpiId) }
    var recoveryPin by remember { mutableStateOf("") }

    // Forgot password fields
    var newPassword by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero storefront banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_shop_hero_1797502248051),
                        contentDescription = "DukanMitra smart shop counter illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                    )
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_diwan_kirana_logo),
                                contentDescription = "Diwan Kirana Store logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text(
                                    text = "Diwan Kirana Store",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.storeTagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Language Picker: English / ગુજરાતી / हिन्दी
                LanguageSelectorRow(
                    selectedLanguage = currentLanguage,
                    onLanguageSelected = onLanguageSelected,
                    testTagPrefix = "auth_lang"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3-Option Mode Selector: Login / Register / Forgot Password
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_mode_selector")
                ) {
                    AuthMode.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = AuthMode.entries.size),
                            onClick = {
                                mode = item
                                feedbackMessage = null
                                isError = false
                            },
                            selected = mode == item,
                            modifier = Modifier.testTag("auth_tab_${item.name.lowercase()}")
                        ) {
                            Text(
                                text = when (item) {
                                    AuthMode.LOGIN -> s.tabLogin
                                    AuthMode.REGISTER -> s.tabRegister
                                    AuthMode.FORGOT -> s.tabForgot
                                },
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    AnimatedContent(targetState = mode, label = "auth_mode_anim") { currentMode ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (currentMode) {
                                AuthMode.LOGIN -> {
                                    Text(
                                        text = if (isFirebaseSignedIn) s.unlockShopCounter else s.shopkeeperLogin,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (localAuthState.isRegistered) {
                                            s.loginRegisteredSubtitle
                                        } else {
                                            s.loginNewSubtitle
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedTextField(
                                        value = loginId,
                                        onValueChange = { loginId = it },
                                        label = { Text(s.loginIdLabel) },
                                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_id_input")
                                    )

                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it },
                                        label = { Text(s.passwordLabel) },
                                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                        trailingIcon = {
                                            IconButton(onClick = { showPassword = !showPassword }) {
                                                Icon(
                                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = s.passwordLabel
                                                )
                                            }
                                        },
                                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_password_input")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = {
                                                mode = AuthMode.FORGOT
                                                feedbackMessage = null
                                            },
                                            modifier = Modifier.testTag("forgot_password_link")
                                        ) {
                                            Text(s.forgotPasswordLink)
                                        }
                                        TextButton(
                                            onClick = {
                                                mode = AuthMode.REGISTER
                                                feedbackMessage = null
                                            },
                                            modifier = Modifier.testTag("register_link")
                                        ) {
                                            Text(s.newRegistrationLink)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                feedbackMessage = null
                                                if (!localAuthState.isRegistered) {
                                                    isError = true
                                                    feedbackMessage = s.errNoRegisteredShop
                                                    return@launch
                                                }
                                                if (loginId.isBlank() || password.isBlank()) {
                                                    isError = true
                                                    feedbackMessage = s.errEnterLoginAndPass
                                                    return@launch
                                                }
                                                val ok = localStore.verifyLogin(loginId, password)
                                                if (!ok) {
                                                    isError = true
                                                    feedbackMessage = s.errIncorrectLoginOrPass
                                                } else if (isFirebaseSignedIn) {
                                                    onUnlockSuccess()
                                                } else {
                                                    isLoading = true
                                                    onGoogleSignInClicked(
                                                        context = context,
                                                        credentialManager = credentialManager,
                                                        onAuthSuccess = {
                                                            isLoading = false
                                                            onUnlockSuccess()
                                                        },
                                                        onAuthError = { msg ->
                                                            isLoading = false
                                                            isError = true
                                                            feedbackMessage = msg
                                                        },
                                                        scope = scope,
                                                        onAuthCancelled = { isLoading = false }
                                                    )
                                                }
                                            }
                                        },
                                        enabled = !isLoading,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("login_submit_button")
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(22.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text(if (isFirebaseSignedIn) s.unlockShopBtn else s.loginSyncBtn)
                                        }
                                    }
                                }

                                AuthMode.REGISTER -> {
                                    Text(
                                        text = s.newShopRegTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = s.newShopRegSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedTextField(
                                        value = shopName,
                                        onValueChange = { shopName = it },
                                        label = { Text(s.shopNameLabel) },
                                        leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_shop_name")
                                    )
                                    OutlinedTextField(
                                        value = shopAddress,
                                        onValueChange = { shopAddress = it },
                                        label = { Text(s.shopAddressForBillLabel) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_shop_address")
                                    )
                                    OutlinedTextField(
                                        value = mobile,
                                        onValueChange = { mobile = it },
                                        label = { Text(s.mobileLabel) },
                                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_mobile")
                                    )
                                    OutlinedTextField(
                                        value = upiId,
                                        onValueChange = { upiId = it },
                                        label = { Text(s.upiIdLabel) },
                                        leadingIcon = { Icon(Icons.Default.QrCode2, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_upi")
                                    )
                                    OutlinedTextField(
                                        value = loginId,
                                        onValueChange = { loginId = it },
                                        label = { Text(s.chooseLoginIdLabel) },
                                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_login_id")
                                    )
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it },
                                        label = { Text(s.passwordMinLabel) },
                                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_password")
                                    )
                                    OutlinedTextField(
                                        value = recoveryPin,
                                        onValueChange = { recoveryPin = it.take(6) },
                                        label = { Text(s.recoveryPinLabel) },
                                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_recovery_pin")
                                    )

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                feedbackMessage = null
                                                if (shopName.isBlank() || mobile.isBlank() || loginId.isBlank()) {
                                                    isError = true
                                                    feedbackMessage = s.errFillRequiredReg
                                                    return@launch
                                                }
                                                if (password.length < 4) {
                                                    isError = true
                                                    feedbackMessage = s.errPasswordTooShort
                                                    return@launch
                                                }
                                                if (recoveryPin.length < 4) {
                                                    isError = true
                                                    feedbackMessage = s.errPinTooShort
                                                    return@launch
                                                }
                                                localStore.registerShopCredentials(
                                                    loginId = loginId,
                                                    password = password,
                                                    mobile = mobile,
                                                    recoveryPin = recoveryPin,
                                                    shopName = shopName,
                                                    address = shopAddress,
                                                    upiId = upiId
                                                )
                                                if (isFirebaseSignedIn) {
                                                    isError = false
                                                    feedbackMessage = s.msgRegSuccess
                                                    onUnlockSuccess()
                                                } else {
                                                    isLoading = true
                                                    onGoogleSignInClicked(
                                                        context = context,
                                                        credentialManager = credentialManager,
                                                        onAuthSuccess = {
                                                            isLoading = false
                                                            onUnlockSuccess()
                                                        },
                                                        onAuthError = { msg ->
                                                            isLoading = false
                                                            isError = true
                                                            feedbackMessage = msg
                                                        },
                                                        scope = scope,
                                                        onAuthCancelled = { isLoading = false }
                                                    )
                                                }
                                            }
                                        },
                                        enabled = !isLoading,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("register_submit_button")
                                    ) {
                                        Text(s.registerAndStartTrialBtn)
                                    }
                                }

                                AuthMode.FORGOT -> {
                                    Text(
                                        text = s.resetPasswordTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = s.resetPasswordSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedTextField(
                                        value = loginId,
                                        onValueChange = { loginId = it },
                                        label = { Text(s.registeredLoginIdLabel) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_login_id")
                                    )
                                    OutlinedTextField(
                                        value = mobile,
                                        onValueChange = { mobile = it },
                                        label = { Text(s.registeredMobileLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_mobile")
                                    )
                                    OutlinedTextField(
                                        value = recoveryPin,
                                        onValueChange = { recoveryPin = it.take(6) },
                                        label = { Text(s.recoveryPinShortLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_pin")
                                    )
                                    OutlinedTextField(
                                        value = newPassword,
                                        onValueChange = { newPassword = it },
                                        label = { Text(s.newPasswordMinLabel) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_new_password")
                                    )

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                if (newPassword.length < 4) {
                                                    isError = true
                                                    feedbackMessage = s.errPasswordTooShort
                                                    return@launch
                                                }
                                                val res = localStore.resetPassword(loginId, mobile, recoveryPin, newPassword)
                                                if (res.isSuccess) {
                                                    isError = false
                                                    feedbackMessage = s.msgResetSuccess
                                                    password = ""
                                                    mode = AuthMode.LOGIN
                                                } else {
                                                    isError = true
                                                    feedbackMessage = res.exceptionOrNull()?.localizedMessage ?: "Reset failed"
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("forgot_submit_button")
                                    ) {
                                        Text(s.resetPasswordBtn)
                                    }
                                }
                            }

                            feedbackMessage?.let { msg ->
                                Surface(
                                    color = if (isError) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = msg,
                                        color = if (isError) MaterialTheme.colorScheme.onErrorContainer
                                        else MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Mandatory visible interactive Google Sign-In button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = if (isFirebaseSignedIn) s.cloudConnectedDivider else s.cloudBackupDivider,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (!isFirebaseSignedIn) {
                    OutlinedButton(
                        onClick = {
                            isLoading = true
                            feedbackMessage = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onUnlockSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    isError = true
                                    feedbackMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = s.signInWithGoogle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.signInWithGoogle, fontWeight = FontWeight.SemiBold)
                    }
                } else if (onSwitchGoogleAccount != null) {
                    TextButton(
                        onClick = onSwitchGoogleAccount,
                        modifier = Modifier.testTag("switch_google_account_button")
                    ) {
                        Text(
                            text = s.switchGoogleAccount,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.LocalShopAuthState
import com.example.model.ShopProfile
import com.example.model.SubscriptionPlan
import com.example.model.SubscriptionStatus
import com.example.ui.theme.BakiRed
import com.example.ui.theme.JamaGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.AppLanguage
import com.example.util.LanguageSelectorRow
import com.example.util.LocalAppStrings
import com.example.util.ShopLogoHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopProfileAndSubscriptionScreen(
    shopProfile: ShopProfile?,
    localAuthState: LocalShopAuthState,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    isBusy: Boolean,
    onSaveShopProfile: (
        shopName: String,
        address: String,
        mobile: String,
        upiId: String,
        gstNumber: String,
        defaultGstPercent: Double
    ) -> Unit,
    onActivateSubscription: (SubscriptionPlan) -> Unit,
    onToggleLockOnOpen: (Boolean) -> Unit,
    onLockCounterNow: () -> Unit,
    onSignOutGoogle: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    var shopName by remember(shopProfile) { mutableStateOf(shopProfile?.shopName.orEmpty()) }
    var address by remember(shopProfile) { mutableStateOf(shopProfile?.address.orEmpty()) }
    var mobile by remember(shopProfile) { mutableStateOf(shopProfile?.mobile.orEmpty()) }
    var upiId by remember(shopProfile) { mutableStateOf(shopProfile?.upiId.orEmpty()) }
    var gstNumber by remember(shopProfile) { mutableStateOf(shopProfile?.gstNumber.orEmpty()) }
    var defaultGstPercent by remember(shopProfile) {
        mutableStateOf(shopProfile?.defaultGstPercent?.takeIf { it > 0.0 } ?: 5.0)
    }
    var logoRevision by remember { mutableIntStateOf(0) }
    val logoBitmap = remember(logoRevision) { ShopLogoHelper.loadShopLogoBitmap(context) }
    val hasCustomLogo = remember(logoRevision) { ShopLogoHelper.hasCustomLogo(context) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && ShopLogoHelper.saveCustomLogoFromUri(context, uri)) {
            logoRevision++
        }
    }

    val status = shopProfile?.effectiveStatus() ?: SubscriptionStatus.TRIAL
    val daysLeft = shopProfile?.remainingDays() ?: 30

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // App Language Card (English / Gujarati / Hindi)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = s.appLanguageCardTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = s.appLanguageSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LanguageSelectorRow(
                        selectedLanguage = selectedLanguage,
                        onLanguageSelected = onLanguageSelected,
                        testTagPrefix = "shop_lang"
                    )
                }
            }
        }

        // 1 Month Free Trial & Subscription Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when (status) {
                        SubscriptionStatus.EXPIRED -> MaterialTheme.colorScheme.errorContainer
                        SubscriptionStatus.ACTIVE -> MaterialTheme.colorScheme.primaryContainer
                        SubscriptionStatus.TRIAL -> MaterialTheme.colorScheme.secondaryContainer
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (status) {
                                    SubscriptionStatus.TRIAL -> s.trialActiveTitle
                                    SubscriptionStatus.ACTIVE -> s.proPlanActiveTitle
                                    SubscriptionStatus.EXPIRED -> s.trialEndedTitle
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = s.daysLeftCount(daysLeft),
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = if (status == SubscriptionStatus.EXPIRED) BakiRed else JamaGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = s.subscriptionDesc,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SubscriptionPlanCard(
                            title = s.monthlyPlanTitle,
                            subtitle = s.monthlySubtitle,
                            isCurrent = shopProfile?.subscriptionPlan == SubscriptionPlan.MONTHLY_199.name && status == SubscriptionStatus.ACTIVE,
                            isBusy = isBusy,
                            activeLabel = s.activeBtn,
                            activateLabel = s.activateBtn,
                            onActivate = { onActivateSubscription(SubscriptionPlan.MONTHLY_199) },
                            modifier = Modifier.weight(1f)
                        )
                        SubscriptionPlanCard(
                            title = s.yearlyPlanTitle,
                            subtitle = s.yearlySubtitle,
                            isCurrent = shopProfile?.subscriptionPlan == SubscriptionPlan.YEARLY_1499.name && status == SubscriptionStatus.ACTIVE,
                            isBusy = isBusy,
                            activeLabel = s.activeBtn,
                            activateLabel = s.activateBtn,
                            onActivate = { onActivateSubscription(SubscriptionPlan.YEARLY_1499) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Shop Logo, Details for Bill Header, GST & UPI
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(s.shopLogoDetailsTitle, style = MaterialTheme.typography.titleLarge)

                    // Shop Logo Picker Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (logoBitmap != null) {
                            Image(
                                bitmap = logoBitmap.asImageBitmap(),
                                contentDescription = s.dukanLogoLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    .testTag("shop_profile_logo_preview")
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(s.dukanLogoLabel, style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        logoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("pick_shop_logo_button")
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.changeLogoBtn)
                                }
                                if (hasCustomLogo) {
                                    OutlinedButton(
                                        onClick = {
                                            ShopLogoHelper.clearCustomLogo(context)
                                            logoRevision++
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Default.RestartAlt, contentDescription = s.changeLogoBtn)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = shopName,
                        onValueChange = { shopName = it },
                        label = { Text(s.dukanNameRequired) },
                        leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_shop_name")
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(s.shopAddressPrinted) },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_shop_address")
                    )

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text(s.mobilePrinted) },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_shop_mobile")
                    )

                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text(s.merchantUpiLabel) },
                        leadingIcon = { Icon(Icons.Default.QrCode2, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_shop_upi")
                    )

                    OutlinedTextField(
                        value = gstNumber,
                        onValueChange = { gstNumber = it.uppercase() },
                        label = { Text(s.gstinOptionalLabel) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_shop_gstin")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = s.defaultGstRateLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5.0, 12.0, 18.0, 28.0).forEach { rate ->
                                FilterChip(
                                    selected = defaultGstPercent == rate,
                                    onClick = { defaultGstPercent = rate },
                                    label = { Text("${rate.toInt()}% GST") }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveShopProfile(shopName, address, mobile, upiId, gstNumber, defaultGstPercent)
                        },
                        enabled = !isBusy && shopName.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_shop_profile_button")
                    ) {
                        Text(s.saveShopDetailsBtn)
                    }
                }
            }
        }

        // Security & Account
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(s.accountAppLockTitle, style = MaterialTheme.typography.titleLarge)

                    if (localAuthState.isRegistered) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${s.loginIdLabel}: ${localAuthState.loginId}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = s.askLoginOnOpen,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = localAuthState.requireLockOnOpen,
                                onCheckedChange = onToggleLockOnOpen
                            )
                        }
                        HorizontalDivider()
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onLockCounterNow,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lock_counter_button")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.lockLoginBtn)
                        }
                        OutlinedButton(
                            onClick = onSignOutGoogle,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sign_out_google_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.signOutBtn)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun SubscriptionPlanCard(
    title: String,
    subtitle: String,
    isCurrent: Boolean,
    isBusy: Boolean,
    activeLabel: String,
    activateLabel: String,
    onActivate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFamily)
            Button(
                onClick = onActivate,
                enabled = !isBusy && !isCurrent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isCurrent) activeLabel else activateLabel)
            }
        }
    }
}

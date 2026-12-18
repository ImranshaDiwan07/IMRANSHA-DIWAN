package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.LocalShopAuthState
import com.example.data.ShopAuthLocalStore
import com.example.data.ShopRepository
import com.example.model.Bill
import com.example.model.Product
import com.example.model.SubscriptionStatus
import com.example.model.UiState
import com.example.ui.auth.AuthAndShopGateScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOutFromApp
import com.example.ui.components.BarcodeScannerSheet
import com.example.ui.components.BillReceiptAndQrDialog
import com.example.ui.components.LooseWeightCalculatorSheet
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.KhataScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ShopProfileAndSubscriptionScreen
import com.example.ui.screens.StockScreen
import com.example.ui.theme.BakiRed
import com.example.ui.theme.BakiRedContainer
import com.example.ui.theme.DukanMitraTheme
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage
import com.example.util.LocalAppStrings
import com.example.util.stringsFor
import com.example.viewmodel.ShopEvent
import com.example.viewmodel.ShopViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

object Routes {
    const val BILLING = "billing"
    const val STOCK = "stock"
    const val KHATA = "khata"
    const val REPORTS = "reports"
    const val SHOP = "shop"
}

private data class NavTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab(Routes.BILLING, Icons.Filled.PointOfSale, Icons.Outlined.PointOfSale),
    NavTab(Routes.STOCK, Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    NavTab(Routes.KHATA, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    NavTab(Routes.REPORTS, Icons.Filled.Assessment, Icons.Outlined.Assessment),
    NavTab(Routes.SHOP, Icons.Filled.Storefront, Icons.Outlined.Storefront)
)

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DukanMitraTheme {
                DukanMitraRoot()
            }
        }
    }
}

@Composable
fun DukanMitraRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val localStore = remember { ShopAuthLocalStore(context.applicationContext) }

    val localAuthState by localStore.authState.collectAsStateWithLifecycle(initialValue = LocalShopAuthState())
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    // If user registered a Shop Login ID & Password and enabled lock on open, start locked
    var isShopUnlocked by rememberSaveable { mutableStateOf(false) }

    // Attempt silent Google Auto Sign-In once on startup when no local password lock is blocking
    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    if (!localAuthState.isRegistered || !localAuthState.requireLockOnOpen) {
                        isShopUnlocked = true
                    }
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    val shouldShowGate = user == null || (localAuthState.isRegistered && localAuthState.requireLockOnOpen && !isShopUnlocked)
    val appLanguage = AppLanguage.fromCode(localAuthState.languageCode)
    val appStrings = remember(appLanguage) { stringsFor(appLanguage) }

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalAppStrings provides appStrings
    ) {
        if (shouldShowGate) {
            AuthAndShopGateScreen(
                localAuthState = localAuthState,
                localStore = localStore,
                isFirebaseSignedIn = user != null,
                onLanguageSelected = { lang ->
                    scope.launch { localStore.setAppLanguage(lang.code) }
                },
                onUnlockSuccess = { isShopUnlocked = true },
                onSwitchGoogleAccount = if (user != null) {
                    {
                        isShopUnlocked = false
                        signOutFromApp(credentialManager, scope)
                    }
                } else null
            )
        } else {
            val uid = user.uid
            key(uid) {
                val viewModel: ShopViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val databaseId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(databaseId)
                            ShopViewModel(ShopRepository(db), uid)
                        }
                    }
                )
                MainShopShell(
                    viewModel = viewModel,
                    localAuthState = localAuthState,
                    onLanguageSelected = { lang ->
                        scope.launch { localStore.setAppLanguage(lang.code) }
                    },
                    onToggleLockOnOpen = { enabled ->
                        scope.launch { localStore.setRequireLockOnOpen(enabled) }
                    },
                    onLockCounterNow = { isShopUnlocked = false },
                    onSignOutGoogle = {
                        isShopUnlocked = false
                        signOutFromApp(credentialManager, scope)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShopShell(
    viewModel: ShopViewModel,
    localAuthState: LocalShopAuthState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleLockOnOpen: (Boolean) -> Unit,
    onLockCounterNow: () -> Unit,
    onSignOutGoogle: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.BILLING
    val snackbarHostState = remember { SnackbarHostState() }

    val shopProfileUi by viewModel.shopProfileState.collectAsStateWithLifecycle()
    val productsUi by viewModel.productsState.collectAsStateWithLifecycle()
    val customersUi by viewModel.customersState.collectAsStateWithLifecycle()
    val billsUi by viewModel.billsState.collectAsStateWithLifecycle()
    val khataUi by viewModel.khataState.collectAsStateWithLifecycle()
    val billingSummary by viewModel.billingSummary.collectAsStateWithLifecycle()
    val reportPeriod by viewModel.reportPeriod.collectAsStateWithLifecycle()
    val reportData by viewModel.reportData.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val shopProfile = (shopProfileUi as? UiState.Success)?.data

    var showScannerSheet by remember { mutableStateOf(false) }
    var looseCalcProduct by remember { mutableStateOf<Product?>(null) }
    var activeReceiptBill by remember { mutableStateOf<Bill?>(null) }
    var prefillBarcodeForStock by remember { mutableStateOf<String?>(null) }

    val s = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    var showLanguageMenu by remember { mutableStateOf(false) }

    fun navLabel(route: String): String = when (route) {
        Routes.BILLING -> s.navBilling
        Routes.STOCK -> s.navStock
        Routes.KHATA -> s.navKhata
        Routes.REPORTS -> s.navReports
        Routes.SHOP -> s.navShop
        else -> route
    }

    // Ensure ShopProfile with 30-day free trial exists on first sign-in
    LaunchedEffect(shopProfileUi) {
        if (shopProfileUi is UiState.Success && (shopProfileUi as UiState.Success).data == null) {
            viewModel.ensureInitialShopProfile(
                shopName = localAuthState.pendingShopName.ifBlank { "Diwan Kirana Store" },
                address = localAuthState.pendingAddress,
                mobile = localAuthState.mobile,
                upiId = localAuthState.pendingUpiId
            )
        }
    }

    // Handle one-shot events
    LaunchedEffect(s) {
        viewModel.events.collect { event ->
            when (event) {
                is ShopEvent.Message -> snackbarHostState.showSnackbar(event.text)
                is ShopEvent.OpenLooseCalculator -> looseCalcProduct = event.product
                is ShopEvent.BillCompleted -> activeReceiptBill = event.bill
                is ShopEvent.UnrecognizedBarcode -> {
                    prefillBarcodeForStock = event.barcode
                    navController.navigate(Routes.STOCK) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                    snackbarHostState.showSnackbar(s.newBarcodePrompt(event.barcode))
                }
            }
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val trialStatus = shopProfile?.effectiveStatus() ?: SubscriptionStatus.TRIAL
    val trialDays = shopProfile?.remainingDays() ?: 30

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (trialStatus) {
                                    SubscriptionStatus.TRIAL -> s.freeTrialDaysLeft(trialDays)
                                    SubscriptionStatus.ACTIVE -> s.proPlanDaysLeft(trialDays)
                                    SubscriptionStatus.EXPIRED -> s.trialExpiredShort
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (trialStatus == SubscriptionStatus.EXPIRED) BakiRed else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { navigateTo(Routes.SHOP) }
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navigateTo(Routes.SHOP) },
                            modifier = Modifier.testTag("top_subscription_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = s.navShop,
                                tint = if (trialStatus == SubscriptionStatus.EXPIRED) BakiRed else MaterialTheme.colorScheme.secondary
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showLanguageMenu = true },
                            modifier = Modifier.testTag("top_language_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = s.selectLanguageLabel,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        DropdownMenu(
                            expanded = showLanguageMenu,
                            onDismissRequest = { showLanguageMenu = false }
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = lang.nativeLabel,
                                            fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    trailingIcon = if (lang == currentLanguage) {
                                        { Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                                    } else null,
                                    onClick = {
                                        showLanguageMenu = false
                                        onLanguageSelected(lang)
                                    },
                                    modifier = Modifier.testTag("top_lang_${lang.code}")
                                )
                            }
                        }
                        IconButton(
                            onClick = { showScannerSheet = true },
                            modifier = Modifier.testTag("top_scanner_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = s.scanProductBarcodeTitle,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val tabLabel = navLabel(tab.route)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = { Text(tabLabel, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val tabLabel = navLabel(tab.route)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = { Text(tabLabel) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (trialStatus == SubscriptionStatus.EXPIRED && currentRoute != Routes.SHOP) {
                        Surface(
                            color = BakiRedContainer,
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navigateTo(Routes.SHOP) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = s.trialExpiredBanner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BakiRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.BILLING,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Routes.BILLING) {
                            BillingScreen(
                                shopProfile = shopProfile,
                                productsState = productsUi,
                                customersState = customersUi,
                                billingSummary = billingSummary,
                                isBusy = isBusy,
                                onOpenScanner = { showScannerSheet = true },
                                onOpenLooseCalculator = { prod -> looseCalcProduct = prod },
                                onAddUnitItem = { prod, delta -> viewModel.addUnitProductToCart(prod, delta) },
                                onRemoveCartItem = { prodId -> viewModel.removeCartItem(prodId) },
                                onSelectCustomer = { cust -> viewModel.selectCustomerForBill(cust) },
                                onSaveNewCustomer = { cust ->
                                    viewModel.upsertCustomer(cust)
                                },
                                onSetDiscount = { type, valAmt -> viewModel.setDiscount(type, valAmt) },
                                onToggleGst = {
                                    viewModel.toggleGst(shopProfile?.defaultGstPercent ?: 5.0)
                                },
                                onSetGstPercent = { pct -> viewModel.setGstPercent(pct) },
                                onFinalizeBill = { mode, paid, newCust ->
                                    viewModel.finalizeBill(mode, paid, newCust)
                                },
                                onSeedStarterItems = { viewModel.seedStarterCatalog() },
                                onNavigateToStock = { navigateTo(Routes.STOCK) }
                            )
                        }

                        composable(Routes.STOCK) {
                            StockScreen(
                                productsState = productsUi,
                                prefillBarcode = prefillBarcodeForStock,
                                onClearPrefillBarcode = { prefillBarcodeForStock = null },
                                onUpsertProduct = { prod -> viewModel.upsertProduct(prod) },
                                onRestockProduct = { prodId, addQty -> viewModel.restockProduct(prodId, addQty) },
                                onDeleteProduct = { prodId -> viewModel.deleteProduct(prodId) },
                                onSeedStarterItems = { viewModel.seedStarterCatalog() }
                            )
                        }

                        composable(Routes.KHATA) {
                            KhataScreen(
                                shopProfile = shopProfile,
                                customersState = customersUi,
                                khataState = khataUi,
                                billsState = billsUi,
                                onUpsertCustomer = { cust -> viewModel.upsertCustomer(cust) },
                                onRecordKhata = { cust, type, amt, mode, note ->
                                    viewModel.recordKhata(cust, type, amt, mode, note)
                                },
                                onOpenBillReceipt = { bill -> activeReceiptBill = bill }
                            )
                        }

                        composable(Routes.REPORTS) {
                            ReportsScreen(
                                shopProfile = shopProfile,
                                period = reportPeriod,
                                reportData = reportData,
                                billsState = billsUi,
                                onSelectPeriod = { viewModel.setReportPeriod(it) },
                                onOpenBillReceipt = { bill -> activeReceiptBill = bill }
                            )
                        }

                        composable(Routes.SHOP) {
                            ShopProfileAndSubscriptionScreen(
                                shopProfile = shopProfile,
                                localAuthState = localAuthState,
                                selectedLanguage = currentLanguage,
                                onLanguageSelected = onLanguageSelected,
                                isBusy = isBusy,
                                onSaveShopProfile = { name, addr, mob, upi, gstNo, gstPct ->
                                    viewModel.updateShopProfile(name, addr, mob, upi, gstNo, gstPct)
                                },
                                onActivateSubscription = { plan ->
                                    viewModel.activateSubscription(plan)
                                },
                                onToggleLockOnOpen = onToggleLockOnOpen,
                                onLockCounterNow = onLockCounterNow,
                                onSignOutGoogle = onSignOutGoogle
                            )
                        }
                    }
                }
            }
        }
    }

    if (showScannerSheet) {
        BarcodeScannerSheet(
            title = s.scanForBillTitle,
            onBarcodeScanned = { code ->
                showScannerSheet = false
                viewModel.onBarcodeDetected(code)
            },
            onDismiss = { showScannerSheet = false }
        )
    }

    looseCalcProduct?.let { prod ->
        LooseWeightCalculatorSheet(
            product = prod,
            onAddToBill = { kg ->
                viewModel.addWeightProductToCart(prod, kg)
                looseCalcProduct = null
            },
            onDismiss = { looseCalcProduct = null }
        )
    }

    activeReceiptBill?.let { bill ->
        BillReceiptAndQrDialog(
            bill = bill,
            shopProfile = shopProfile,
            onSaveCustomerForBill = { cust ->
                viewModel.saveCustomerAfterBill(bill, cust)
                activeReceiptBill = bill.copy(customerName = cust.name, customerPhone = cust.phone)
            },
            onDismiss = { activeReceiptBill = null }
        )
    }
}

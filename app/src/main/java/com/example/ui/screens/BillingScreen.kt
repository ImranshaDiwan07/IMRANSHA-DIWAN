package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Customer
import com.example.model.DiscountType
import com.example.model.PaymentMode
import com.example.model.PricingType
import com.example.model.Product
import com.example.model.ShopProfile
import com.example.model.UiState
import com.example.ui.components.SaveCustomerAfterBillDialog
import com.example.ui.theme.BakiRed
import com.example.ui.theme.JamaGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.CurrencyAndWeightUtils
import com.example.util.LocalAppStrings
import com.example.util.ProductIconHelper
import com.example.util.UpiQrGenerator
import com.example.viewmodel.BillingSummary
import com.example.viewmodel.CartItem

@Composable
fun BillingScreen(
    shopProfile: ShopProfile?,
    productsState: UiState<List<Product>>,
    customersState: UiState<List<Customer>>,
    billingSummary: BillingSummary,
    isBusy: Boolean,
    onOpenScanner: () -> Unit,
    onOpenLooseCalculator: (Product) -> Unit,
    onAddUnitItem: (Product, Double) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onSelectCustomer: (Customer?) -> Unit,
    onSaveNewCustomer: (Customer) -> Unit,
    onSetDiscount: (DiscountType, Double) -> Unit,
    onToggleGst: () -> Unit,
    onSetGstPercent: (Double) -> Unit,
    onFinalizeBill: (PaymentMode, Double, Customer?) -> Unit,
    onSeedStarterItems: () -> Unit,
    onNavigateToStock: () -> Unit
) {
    val s = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, WEIGHT, UNIT
    var showCustomerPicker by remember { mutableStateOf(false) }
    var showQuickAddCustomer by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var discountInput by remember(billingSummary.discountValue) {
        mutableStateOf(
            if (billingSummary.discountValue > 0.0) {
                if (billingSummary.discountValue % 1.0 == 0.0) billingSummary.discountValue.toInt().toString()
                else billingSummary.discountValue.toString()
            } else ""
        )
    }

    val products = (productsState as? UiState.Success)?.data ?: emptyList()
    val customers = (customersState as? UiState.Success)?.data ?: emptyList()

    val filteredProducts = remember(products, searchQuery, filterMode) {
        products.filter { prod ->
            val matchesFilter = when (filterMode) {
                "WEIGHT" -> prod.pricingEnum() == PricingType.WEIGHT
                "UNIT" -> prod.pricingEnum() == PricingType.UNIT
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                prod.name.contains(searchQuery, ignoreCase = true) ||
                prod.barcode.contains(searchQuery, ignoreCase = true) ||
                prod.category.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search & Scan Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(s.searchProductOrBarcode) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = s.close)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("billing_search_input")
                )
                Button(
                    onClick = onOpenScanner,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("scan_barcode_button")
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = s.scanBtn)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.scanBtn)
                }
            }
        }

        // Filter Chips + GST Icon Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    FilterChip(
                        selected = filterMode == "ALL",
                        onClick = { filterMode = "ALL" },
                        label = { Text(s.all) }
                    )
                    FilterChip(
                        selected = filterMode == "WEIGHT",
                        onClick = { filterMode = "WEIGHT" },
                        label = { Text(s.filterKgGram) },
                        leadingIcon = {
                            Icon(Icons.Default.Scale, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                    FilterChip(
                        selected = filterMode == "UNIT",
                        onClick = { filterMode = "UNIT" },
                        label = { Text(s.filterPack) }
                    )
                }

                FilterChip(
                    selected = billingSummary.gstEnabled,
                    onClick = onToggleGst,
                    label = {
                        val pctStr = if (billingSummary.gstPercent % 1.0 == 0.0) {
                            billingSummary.gstPercent.toInt().toString()
                        } else billingSummary.gstPercent.toString()
                        Text(if (billingSummary.gstEnabled) "${s.gstOnPrefix} ${pctStr}%" else s.gstOff)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = s.gstOnPrefix,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("gst_toggle_button")
                )
            }
        }

        // Customer selector card (with Special Discount indicator)
        item {
            Surface(
                color = if (billingSummary.selectedCustomer != null) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCustomerPicker = true }
                    .testTag("select_customer_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            val cust = billingSummary.selectedCustomer
                            Text(
                                text = cust?.name ?: s.walkInCustomerPrompt,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    cust == null -> s.selectCustomerSubtitle
                                    cust.specialDiscountPercent > 0.0 -> "${s.customerSpecialDisc(cust.specialDiscountPercent.toInt())} • ${s.bakiDueLine}: ${CurrencyAndWeightUtils.formatCompactInr(cust.bakiBalance)}"
                                    else -> "${cust.phone.ifBlank { s.noPhone }} • ${s.bakiDueLine}: ${CurrencyAndWeightUtils.formatCompactInr(cust.bakiBalance)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (cust != null && cust.specialDiscountPercent > 0.0) JamaGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (billingSummary.selectedCustomer != null) {
                        IconButton(onClick = { onSelectCustomer(null) }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear selected customer")
                        }
                    } else {
                        IconButton(onClick = { showQuickAddCustomer = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Add new customer")
                        }
                    }
                }
            }
        }

        // Quick Catalog Shelf
        item {
            when (productsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Text(
                        text = productsState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is UiState.Success -> {
                    if (products.isEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = s.catalogEmptyTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = s.catalogEmptySubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = onNavigateToStock) {
                                        Text(s.addProductBtn)
                                    }
                                    Button(
                                        onClick = onSeedStarterItems,
                                        modifier = Modifier.testTag("seed_starter_items_button")
                                    ) {
                                        Text(s.loadKiranaItemsBtn)
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = s.tapItemToBill(filteredProducts.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (filteredProducts.isEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = s.noMatchingItems(searchQuery),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val columns = when {
                                    maxWidth >= 700.dp -> 4
                                    maxWidth >= 360.dp -> 3
                                    else -> 2
                                }
                                val rows = remember(filteredProducts, columns) {
                                    filteredProducts.chunked(columns)
                                }
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rows.forEach { rowProducts ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowProducts.forEach { product ->
                                                QuickProductTile(
                                                    product = product,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = {
                                                        if (product.pricingEnum() == PricingType.WEIGHT) {
                                                            onOpenLooseCalculator(product)
                                                        } else {
                                                            onAddUnitItem(product, 1.0)
                                                        }
                                                    }
                                                )
                                            }
                                            repeat(columns - rowProducts.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Current Bill Cart
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.currentBillTitle(billingSummary.items.size),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                if (billingSummary.items.isNotEmpty()) {
                    Text(
                        text = CurrencyAndWeightUtils.formatInr(billingSummary.totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (billingSummary.items.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = s.scanOrTapPrompt,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = s.looseItemsHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(billingSummary.items, key = { it.product.id }) { cartItem ->
                CartLineItemCard(
                    cartItem = cartItem,
                    onIncrement = {
                        if (cartItem.product.pricingEnum() == PricingType.WEIGHT) {
                            onOpenLooseCalculator(cartItem.product)
                        } else {
                            onAddUnitItem(cartItem.product, 1.0)
                        }
                    },
                    onDecrement = {
                        if (cartItem.product.pricingEnum() == PricingType.WEIGHT) {
                            onRemoveCartItem(cartItem.product.id)
                        } else {
                            onAddUnitItem(cartItem.product, -1.0)
                        }
                    },
                    onRemove = { onRemoveCartItem(cartItem.product.id) }
                )
            }

            // Discount & Checkout Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.discountGstTotalTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            FilterChip(
                                selected = billingSummary.gstEnabled,
                                onClick = onToggleGst,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Percent,
                                        contentDescription = s.gstOnPrefix,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    val pctStr = if (billingSummary.gstPercent % 1.0 == 0.0) {
                                        billingSummary.gstPercent.toInt().toString()
                                    } else billingSummary.gstPercent.toString()
                                    Text(if (billingSummary.gstEnabled) "${s.gstOnPrefix} ($pctStr%)" else s.gstOff)
                                },
                                modifier = Modifier.testTag("gst_summary_toggle_chip")
                            )
                        }

                        AnimatedVisibility(visible = billingSummary.gstEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${s.gstOnPrefix}:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                listOf(5.0, 12.0, 18.0, 28.0).forEach { rate ->
                                    FilterChip(
                                        selected = billingSummary.gstPercent == rate,
                                        onClick = { onSetGstPercent(rate) },
                                        label = { Text("${rate.toInt()}%") },
                                        modifier = Modifier.testTag("gst_rate_${rate.toInt()}")
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(0.9f)) {
                                SegmentedButton(
                                    selected = billingSummary.discountType == DiscountType.FLAT,
                                    onClick = {
                                        onSetDiscount(DiscountType.FLAT, discountInput.toDoubleOrNull() ?: 0.0)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                                ) {
                                    Text(s.flatRs)
                                }
                                SegmentedButton(
                                    selected = billingSummary.discountType == DiscountType.PERCENT,
                                    onClick = {
                                        onSetDiscount(DiscountType.PERCENT, discountInput.toDoubleOrNull() ?: 0.0)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                                ) {
                                    Text(s.percentOff)
                                }
                            }

                            OutlinedTextField(
                                value = discountInput,
                                onValueChange = { txt ->
                                    discountInput = txt
                                    onSetDiscount(billingSummary.discountType, txt.toDoubleOrNull() ?: 0.0)
                                },
                                label = { Text(s.discountLabel) },
                                leadingIcon = { Icon(Icons.Default.Discount, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bill_discount_input")
                            )
                        }

                        HorizontalDivider()

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.subtotalLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(CurrencyAndWeightUtils.formatInr(billingSummary.subtotal), fontFamily = JetBrainsMonoFamily)
                        }

                        AnimatedVisibility(visible = billingSummary.specialDiscountAmount > 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    s.customerSpecialDisc(billingSummary.specialDiscountPercent.toInt()),
                                    color = JamaGreen
                                )
                                Text(
                                    "-${CurrencyAndWeightUtils.formatInr(billingSummary.specialDiscountAmount)}",
                                    fontFamily = JetBrainsMonoFamily,
                                    color = JamaGreen
                                )
                            }
                        }

                        AnimatedVisibility(visible = billingSummary.manualDiscountAmount > 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(s.billDiscountLabel, color = JamaGreen)
                                Text(
                                    "-${CurrencyAndWeightUtils.formatInr(billingSummary.manualDiscountAmount)}",
                                    fontFamily = JetBrainsMonoFamily,
                                    color = JamaGreen
                                )
                            }
                        }

                        AnimatedVisibility(visible = billingSummary.gstEnabled && billingSummary.gstAmount > 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                val pctText = if (billingSummary.gstPercent % 1.0 == 0.0) {
                                    billingSummary.gstPercent.toInt().toString()
                                } else billingSummary.gstPercent.toString()
                                Text("${s.gstOnPrefix} ($pctText%)", color = MaterialTheme.colorScheme.primary)
                                Text(
                                    "+${CurrencyAndWeightUtils.formatInr(billingSummary.gstAmount)}",
                                    fontFamily = JetBrainsMonoFamily,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.payableTotalLabel,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = CurrencyAndWeightUtils.formatInr(billingSummary.totalAmount),
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Button(
                            onClick = { showCheckoutDialog = true },
                            enabled = !isBusy && billingSummary.items.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("checkout_bill_button")
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.payAndGenerateBillBtn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showCustomerPicker) {
        CustomerPickerDialog(
            customers = customers,
            onSelect = {
                onSelectCustomer(it)
                showCustomerPicker = false
            },
            onAddNew = {
                showCustomerPicker = false
                showQuickAddCustomer = true
            },
            onDismiss = { showCustomerPicker = false }
        )
    }

    if (showQuickAddCustomer) {
        SaveCustomerAfterBillDialog(
            onSave = { cust ->
                onSaveNewCustomer(cust)
                showQuickAddCustomer = false
            },
            onDismiss = { showQuickAddCustomer = false }
        )
    }

    if (showCheckoutDialog) {
        CheckoutPaymentDialog(
            summary = billingSummary,
            shopProfile = shopProfile,
            onConfirm = { mode, paidAmt, newCust ->
                showCheckoutDialog = false
                onFinalizeBill(mode, paidAmt, newCust)
            },
            onDismiss = { showCheckoutDialog = false }
        )
    }
}

@Composable
private fun QuickProductTile(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isWeight = product.pricingEnum() == PricingType.WEIGHT
    val isLow = product.lowStockAlert()
    val visual = remember(product.name, product.category, product.pricingType) {
        ProductIconHelper.resolve(product)
    }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.testTag("quick_product_${product.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isWeight) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isWeight) "KG/g" else "PC",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isWeight) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = if (isWeight) CurrencyAndWeightUtils.formatShortWeight(product.stockQuantity)
                    else "${product.stockQuantity.toInt()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLow) BakiRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(visual.container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = product.name,
                    tint = visual.tint,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            Text(
                text = "${CurrencyAndWeightUtils.formatCompactInr(product.pricePerUnit)}${if (isWeight) "/kg" else ""}",
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CartLineItemCard(
    cartItem: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    val isWeight = cartItem.product.pricingEnum() == PricingType.WEIGHT
    val visual = remember(cartItem.product.name, cartItem.product.category, cartItem.product.pricingType) {
        ProductIconHelper.resolve(cartItem.product)
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(visual.container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cartItem.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val rateDetail = when {
                    !isWeight -> "${cartItem.unitLabel} @ ${CurrencyAndWeightUtils.formatCompactInr(cartItem.product.pricePerUnit)}"
                    cartItem.quantity < 1.0 -> "${cartItem.unitLabel} @ ${CurrencyAndWeightUtils.formatPerGramRate(cartItem.product.pricePerUnit)}/g"
                    else -> "${cartItem.unitLabel} @ ${CurrencyAndWeightUtils.formatCompactInr(cartItem.product.pricePerUnit)}/kg"
                }
                Text(
                    text = rateDetail,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isWeight) {
                AssistChip(
                    onClick = onIncrement,
                    label = { Text(cartItem.unitLabel) }
                )
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove item", tint = BakiRed)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrement) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                    }
                    Text(
                        text = cartItem.quantity.toInt().toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = JetBrainsMonoFamily,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(onClick = onIncrement) {
                        Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = CurrencyAndWeightUtils.formatInr(cartItem.lineTotal),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CustomerPickerDialog(
    customers: List<Customer>,
    onSelect: (Customer) -> Unit,
    onAddNew: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(customers, query) {
        customers.filter {
            query.isBlank() || it.name.contains(query, ignoreCase = true) || it.phone.contains(query)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.selectCustomerTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(s.searchNameOrPhone) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (filtered.isEmpty()) {
                    Text(
                        text = s.noMatchingCustomers,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(modifier = Modifier.height(220.dp)) {
                        items(filtered, key = { it.id }) { customer ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(customer) }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(customer.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${customer.phone.ifBlank { s.noPhone }} • ${s.bakiDueLine}: ${CurrencyAndWeightUtils.formatCompactInr(customer.bakiBalance)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (customer.specialDiscountPercent > 0.0) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${customer.specialDiscountPercent.toInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onAddNew) {
                Text(s.newCustomerBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close)
            }
        }
    )
}

@Composable
private fun CheckoutPaymentDialog(
    summary: BillingSummary,
    shopProfile: ShopProfile?,
    onConfirm: (PaymentMode, Double, Customer?) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var mode by remember { mutableStateOf(PaymentMode.UPI) }
    var paidText by remember(summary.totalAmount) { mutableStateOf(summary.totalAmount.toString()) }
    var saveCustomerName by remember { mutableStateOf("") }
    var saveCustomerPhone by remember { mutableStateOf("") }
    var saveSpecialDiscount by remember { mutableStateOf("5") }

    val needsCustomerForBaki = (mode == PaymentMode.BAKI || mode == PaymentMode.SPLIT) && summary.selectedCustomer == null
    val paidValForQr = when (mode) {
        PaymentMode.UPI -> summary.totalAmount
        PaymentMode.SPLIT -> (paidText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, summary.totalAmount)
        else -> 0.0
    }
    val shopName = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"
    val upiId = shopProfile?.upiId.orEmpty()
    val qrBitmap = remember(upiId, shopName, paidValForQr, mode) {
        if ((mode == PaymentMode.UPI || mode == PaymentMode.SPLIT) && paidValForQr > 0.0) {
            val uri = UpiQrGenerator.buildUpiUri(upiId, shopName, paidValForQr, "PAY")
            UpiQrGenerator.generateQrBitmap(uri, sizePx = 380)
        } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.completePaymentTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${s.payableLabel}: ${CurrencyAndWeightUtils.formatInr(summary.totalAmount)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    PaymentMode.entries.forEachIndexed { idx, pm ->
                        SegmentedButton(
                            selected = mode == pm,
                            onClick = {
                                mode = pm
                                paidText = when (pm) {
                                    PaymentMode.CASH, PaymentMode.UPI -> summary.totalAmount.toString()
                                    PaymentMode.BAKI -> "0"
                                    PaymentMode.SPLIT -> (summary.totalAmount / 2.0).toInt().toString()
                                }
                            },
                            shape = SegmentedButtonDefaults.itemShape(idx, PaymentMode.entries.size)
                        ) {
                            Text(pm.name, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                if (mode == PaymentMode.SPLIT) {
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it },
                        label = { Text(s.paidNowLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val paidVal = (paidText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, summary.totalAmount)
                    Text(
                        text = "${s.remainingBakiLabel}: ${CurrencyAndWeightUtils.formatInr(summary.totalAmount - paidVal)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BakiRed
                    )
                }

                if (qrBitmap != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = s.scanAndPayUpi,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF0F4C3A),
                                fontWeight = FontWeight.Bold
                            )
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = s.scanAndPayUpi,
                                modifier = Modifier
                                    .size(160.dp)
                                    .testTag("checkout_upi_qr_image")
                            )
                            Text(
                                text = CurrencyAndWeightUtils.formatInr(paidValForQr),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F4C3A)
                            )
                            Text(
                                text = upiId.ifBlank { s.setUpiTip },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (needsCustomerForBaki) {
                    Text(
                        text = s.enterCustomerForBaki,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = saveCustomerName,
                        onValueChange = { saveCustomerName = it },
                        label = { Text(s.customerNameRequired) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = saveCustomerPhone,
                        onValueChange = { saveCustomerPhone = it },
                        label = { Text(s.mobileNumberLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = saveSpecialDiscount,
                        onValueChange = { saveSpecialDiscount = it },
                        label = { Text(s.nextVisitSpecialDiscLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (shopProfile?.upiId.isNullOrBlank() && mode == PaymentMode.UPI) {
                    Text(
                        text = s.setUpiTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paidAmt = when (mode) {
                        PaymentMode.CASH, PaymentMode.UPI -> summary.totalAmount
                        PaymentMode.BAKI -> 0.0
                        PaymentMode.SPLIT -> (paidText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, summary.totalAmount)
                    }
                    val newCust = if (needsCustomerForBaki && saveCustomerName.isNotBlank()) {
                        Customer(
                            name = saveCustomerName.trim(),
                            phone = saveCustomerPhone.trim(),
                            specialDiscountPercent = (saveSpecialDiscount.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 50.0)
                        )
                    } else null
                    onConfirm(mode, paidAmt, newCust)
                },
                enabled = !needsCustomerForBaki || saveCustomerName.isNotBlank(),
                modifier = Modifier.testTag("confirm_finalize_bill_button")
            ) {
                Text(s.confirmBillBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.PricingType
import com.example.model.Product
import com.example.model.UiState
import com.example.ui.components.BarcodeScannerSheet
import com.example.ui.components.WeightUnitDropdown
import com.example.ui.components.WeightUnitMode
import com.example.ui.theme.BakiRed
import com.example.ui.theme.BakiRedContainer
import com.example.ui.theme.JamaGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LowStockAmber
import com.example.ui.theme.LowStockAmberContainer
import com.example.util.CurrencyAndWeightUtils
import com.example.util.LocalAppStrings
import com.example.util.ProductIconHelper
import java.util.Locale

@Composable
fun StockScreen(
    productsState: UiState<List<Product>>,
    prefillBarcode: String?,
    onClearPrefillBarcode: () -> Unit,
    onUpsertProduct: (Product) -> Unit,
    onRestockProduct: (String, Double) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSeedStarterItems: () -> Unit
) {
    val s = LocalAppStrings.current
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") } // ALL, LOW, WEIGHT, UNIT
    var editingProduct by remember(prefillBarcode) {
        mutableStateOf(
            if (!prefillBarcode.isNullOrBlank()) Product(barcode = prefillBarcode) else null
        )
    }
    var restockTarget by remember { mutableStateOf<Product?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (productsState) {
            is UiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is UiState.Error -> {
                Text(
                    text = productsState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                )
            }
            is UiState.Success -> {
                val allProducts = productsState.data
                val lowCount = allProducts.count { it.lowStockAlert() }
                val totalValue = allProducts.sumOf { it.stockQuantity * it.pricePerUnit }

                val filtered = remember(allProducts, search, filter) {
                    allProducts.filter { p ->
                        val matchesFilter = when (filter) {
                            "LOW" -> p.lowStockAlert()
                            "WEIGHT" -> p.pricingEnum() == PricingType.WEIGHT
                            "UNIT" -> p.pricingEnum() == PricingType.UNIT
                            else -> true
                        }
                        val matchesQuery = search.isBlank() ||
                            p.name.contains(search, ignoreCase = true) ||
                            p.barcode.contains(search, ignoreCase = true)
                        matchesFilter && matchesQuery
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // KPI Summary Strip
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StockKpiCard(
                                title = s.totalItemsKpi,
                                value = allProducts.size.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            StockKpiCard(
                                title = s.lowStockKpi,
                                value = lowCount.toString(),
                                highlightWarning = lowCount > 0,
                                modifier = Modifier.weight(1f)
                            )
                            StockKpiCard(
                                title = s.stockValueKpi,
                                value = CurrencyAndWeightUtils.formatCompactInr(totalValue),
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text(s.searchStockHint) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stock_search_input")
                        )
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = filter == "ALL", onClick = { filter = "ALL" }, label = { Text(s.all) })
                            FilterChip(selected = filter == "LOW", onClick = { filter = "LOW" }, label = { Text(s.lowFilter(lowCount)) })
                            FilterChip(selected = filter == "WEIGHT", onClick = { filter = "WEIGHT" }, label = { Text(s.looseKgFilter) })
                            FilterChip(selected = filter == "UNIT", onClick = { filter = "UNIT" }, label = { Text(s.unitFilter) })
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Inventory2,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(s.noStockFound, style = MaterialTheme.typography.titleMedium)
                                    if (allProducts.isEmpty()) {
                                        Button(onClick = onSeedStarterItems) {
                                            Text(s.loadStarterCatalogBtn)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { product ->
                            StockProductRow(
                                product = product,
                                onRestock = { restockTarget = product },
                                onEdit = { editingProduct = product },
                                onDelete = { onDeleteProduct(product.id) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(78.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { editingProduct = Product() },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_product_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add product")
        }
    }

    editingProduct?.let { target ->
        ProductEditorDialog(
            initial = target,
            onSave = { saved ->
                onUpsertProduct(saved)
                editingProduct = null
                onClearPrefillBarcode()
            },
            onDismiss = {
                editingProduct = null
                onClearPrefillBarcode()
            }
        )
    }

    restockTarget?.let { target ->
        RestockDialog(
            product = target,
            onConfirm = { addQty ->
                onRestockProduct(target.id, addQty)
                restockTarget = null
            },
            onDismiss = { restockTarget = null }
        )
    }
}

@Composable
private fun StockKpiCard(
    title: String,
    value: String,
    highlightWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (highlightWarning) LowStockAmberContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = if (highlightWarning) LowStockAmber else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = if (highlightWarning) BakiRed else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StockProductRow(
    product: Product,
    onRestock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    val isWeight = product.pricingEnum() == PricingType.WEIGHT
    val isLow = product.lowStockAlert()
    val visual = remember(product.name, product.category, product.pricingType) {
        ProductIconHelper.resolve(product)
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(visual.container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    if (isLow) {
                        Surface(color = BakiRedContainer, shape = RoundedCornerShape(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = BakiRed, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(s.lowBadge, style = MaterialTheme.typography.labelSmall, color = BakiRed)
                            }
                        }
                    }
                }
                val rateSummary = if (isWeight) {
                    "${CurrencyAndWeightUtils.formatInr(product.pricePerUnit)}/kg (${CurrencyAndWeightUtils.formatPerGramRate(product.pricePerUnit)}/g)"
                } else {
                    "${CurrencyAndWeightUtils.formatInr(product.pricePerUnit)}/pc"
                }
                Text(
                    text = "$rateSummary  •  ${product.category}" +
                        if (product.barcode.isNotBlank()) "  •  #${product.barcode}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = s.availableStockPrefix + if (isWeight) CurrencyAndWeightUtils.formatWeightFromKg(product.stockQuantity)
                    else "${product.stockQuantity.toInt()} ${s.pcsLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = JetBrainsMonoFamily,
                    color = if (isLow) BakiRed else JamaGreen
                )
            }

            IconButton(onClick = onRestock) {
                Icon(Icons.Default.AddBox, contentDescription = s.addStock, tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = s.editProductTitle)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = product.name, tint = BakiRed)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
    initial: Product,
    onSave: (Product) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initial.name) }
    var barcode by remember { mutableStateOf(initial.barcode) }
    var category by remember { mutableStateOf(initial.category.ifBlank { "General" }) }
    var pricingType by remember { mutableStateOf(initial.pricingEnum()) }
    var weightUnit by remember { mutableStateOf(WeightUnitMode.KG) }
    var priceText by remember { mutableStateOf(if (initial.pricePerUnit > 0.0) initial.pricePerUnit.toString() else "") }
    var costText by remember { mutableStateOf(if (initial.costPrice > 0.0) initial.costPrice.toString() else "") }
    var stockText by remember { mutableStateOf(if (initial.stockQuantity > 0.0) initial.stockQuantity.toString() else "") }
    var lowThresholdText by remember { mutableStateOf(initial.lowStockThreshold.toString()) }
    var showBarcodeScanner by remember { mutableStateOf(false) }

    val previewVisual = remember(name, category, pricingType) {
        ProductIconHelper.resolve(
            initial.copy(
                name = name,
                category = category,
                pricingType = pricingType.name
            )
        )
    }
    val categoryPresets = remember {
        listOf(
            "Loose Grains", "Pulses & Dal", "Oils", "Snacks",
            "Dairy", "Tea & Coffee", "Spices", "Home Care", "General"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(previewVisual.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = previewVisual.icon,
                        contentDescription = null,
                        tint = previewVisual.tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(if (initial.id.isBlank()) s.addNewProductTitle else s.editProductTitle)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.productNameRequired) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text(s.barcodeLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_barcode_input")
                    )
                    OutlinedButton(
                        onClick = { showBarcodeScanner = true },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = s.scanBtn)
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = pricingType == PricingType.UNIT,
                        onClick = { pricingType = PricingType.UNIT },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) {
                        Text(s.perPiecePacket)
                    }
                    SegmentedButton(
                        selected = pricingType == PricingType.WEIGHT,
                        onClick = { pricingType = PricingType.WEIGHT },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) {
                        Text(s.looseKgGram)
                    }
                }

                if (pricingType == PricingType.WEIGHT) {
                    WeightUnitDropdown(
                        selectedUnit = weightUnit,
                        onUnitSelected = { weightUnit = it },
                        label = s.stockUnitDropdownLabel,
                        testTag = "stock_weight_unit_dropdown"
                    )
                }

                val enteredPrice = priceText.toDoubleOrNull() ?: 0.0
                val effectiveKgRate = if (pricingType == PricingType.WEIGHT && weightUnit == WeightUnitMode.GRAM) {
                    enteredPrice * 1000.0
                } else enteredPrice

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = {
                            Text(
                                when {
                                    pricingType == PricingType.UNIT -> s.sellPerPc
                                    weightUnit == WeightUnitMode.GRAM -> s.sellPerGram
                                    else -> s.sellPerKg
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_price_input")
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = {
                            Text(
                                when {
                                    pricingType == PricingType.UNIT -> s.costPerPc
                                    weightUnit == WeightUnitMode.GRAM -> s.costPerGram
                                    else -> s.costPerKg
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (pricingType == PricingType.WEIGHT && enteredPrice > 0.0) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (weightUnit == WeightUnitMode.KG) {
                                "${CurrencyAndWeightUtils.formatInr(effectiveKgRate)} / KG  •  ${CurrencyAndWeightUtils.formatPerGramRate(effectiveKgRate)} / g"
                            } else {
                                "${CurrencyAndWeightUtils.formatPerGramRate(effectiveKgRate)} / g  •  = ${CurrencyAndWeightUtils.formatInr(effectiveKgRate)} / KG"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        label = {
                            Text(
                                when {
                                    pricingType == PricingType.UNIT -> s.stockPcs
                                    weightUnit == WeightUnitMode.GRAM -> s.stockGram
                                    else -> s.stockKg
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_stock_input")
                    )
                    OutlinedTextField(
                        value = lowThresholdText,
                        onValueChange = { lowThresholdText = it },
                        label = {
                            Text(
                                when {
                                    pricingType == PricingType.UNIT -> s.lowAlertLabel
                                    weightUnit == WeightUnitMode.GRAM -> s.lowGramLabel
                                    else -> s.lowKgLabel
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(s.categoryHintLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    categoryPresets.forEach { preset ->
                        FilterChip(
                            selected = category.equals(preset, ignoreCase = true),
                            onClick = { category = preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rawPrice = priceText.toDoubleOrNull() ?: 0.0
                    val rawCost = costText.toDoubleOrNull() ?: (rawPrice * 0.85)
                    val rawStock = stockText.toDoubleOrNull() ?: 0.0
                    val rawLow = lowThresholdText.toDoubleOrNull() ?: 5.0
                    val isGramInput = pricingType == PricingType.WEIGHT && weightUnit == WeightUnitMode.GRAM
                    val normalizedPricePerKg = if (isGramInput) rawPrice * 1000.0 else rawPrice
                    val normalizedCostPerKg = if (isGramInput) rawCost * 1000.0 else rawCost
                    val normalizedStockKg = if (isGramInput) rawStock / 1000.0 else rawStock
                    val normalizedLowKg = if (isGramInput) rawLow / 1000.0 else rawLow
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            barcode = barcode.trim(),
                            category = category.trim().ifBlank { "General" },
                            pricingType = pricingType.name,
                            pricePerUnit = normalizedPricePerKg,
                            costPrice = normalizedCostPerKg,
                            stockQuantity = normalizedStockKg,
                            lowStockThreshold = normalizedLowKg
                        )
                    )
                },
                enabled = name.isNotBlank() && (priceText.toDoubleOrNull() ?: -1.0) >= 0.0,
                modifier = Modifier.testTag("save_product_button")
            ) {
                Text(s.saveProductBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )

    if (showBarcodeScanner) {
        BarcodeScannerSheet(
            title = s.scanForProductTitle,
            onBarcodeScanned = { code ->
                barcode = code
                showBarcodeScanner = false
            },
            onDismiss = { showBarcodeScanner = false }
        )
    }
}

@Composable
private fun RestockDialog(
    product: Product,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isWeight = product.pricingEnum() == PricingType.WEIGHT
    var restockUnit by remember { mutableStateOf(WeightUnitMode.KG) }
    var qtyText by remember { mutableStateOf("") }
    val rawQty = qtyText.toDoubleOrNull() ?: 0.0
    val normalizedAddQty = if (isWeight && restockUnit == WeightUnitMode.GRAM) rawQty / 1000.0 else rawQty
    val unitLabel = when {
        !isWeight -> s.unitPieces
        restockUnit == WeightUnitMode.GRAM -> s.unitGramsPlural
        else -> s.unitKgShort
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.addStockTitle(product.name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.currentStockPrefix + if (isWeight) {
                        CurrencyAndWeightUtils.formatWeightFromKg(product.stockQuantity)
                    } else {
                        "${product.stockQuantity.toInt()} ${s.pcsLabel}"
                    }
                )
                if (isWeight) {
                    WeightUnitDropdown(
                        selectedUnit = restockUnit,
                        onUnitSelected = { restockUnit = it },
                        label = s.restockUnitDropdownLabel,
                        testTag = "restock_weight_unit_dropdown"
                    )
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text(s.qtyToAddLabel(unitLabel)) },
                    supportingText = if (isWeight && rawQty > 0.0) {
                        {
                            Text(
                                text = if (restockUnit == WeightUnitMode.GRAM) {
                                    String.format(Locale.US, "= %.3f kg", normalizedAddQty)
                                } else {
                                    "= ${(normalizedAddQty * 1000.0).toInt()} g"
                                },
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (normalizedAddQty > 0.0) onConfirm(normalizedAddQty)
                },
                enabled = normalizedAddQty > 0.0
            ) {
                Text(s.addStock)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}

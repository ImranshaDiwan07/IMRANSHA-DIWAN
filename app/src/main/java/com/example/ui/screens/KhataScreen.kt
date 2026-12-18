package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Bill
import com.example.model.Customer
import com.example.model.KhataEntry
import com.example.model.KhataType
import com.example.model.ShopProfile
import com.example.model.UiState
import com.example.ui.components.SaveCustomerAfterBillDialog
import com.example.ui.theme.BakiRed
import com.example.ui.theme.BakiRedContainer
import com.example.ui.theme.JamaGreen
import com.example.ui.theme.JamaGreenContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.BillPrintSize
import com.example.util.CurrencyAndWeightUtils
import com.example.util.KhataStatementHelper
import com.example.util.LocalAppStrings
import com.example.util.ProductIconHelper

@Composable
fun KhataScreen(
    shopProfile: ShopProfile?,
    customersState: UiState<List<Customer>>,
    khataState: UiState<List<KhataEntry>>,
    billsState: UiState<List<Bill>>,
    onUpsertCustomer: (Customer) -> Unit,
    onRecordKhata: (Customer, KhataType, Double, String, String) -> Unit,
    onOpenBillReceipt: (Bill) -> Unit
) {
    val s = LocalAppStrings.current
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") } // ALL, BAKI, VIP
    var selectedCustomerId by remember { mutableStateOf<String?>(null) }
    var editingCustomer by remember { mutableStateOf<Customer?>(null) }
    var showAddCustomer by remember { mutableStateOf(false) }

    val customers = (customersState as? UiState.Success)?.data ?: emptyList()
    val entries = (khataState as? UiState.Success)?.data ?: emptyList()
    val allBills = (billsState as? UiState.Success)?.data ?: emptyList()
    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }

    Box(modifier = Modifier.fillMaxSize()) {
        when (customersState) {
            is UiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is UiState.Error -> {
                Text(
                    text = customersState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                )
            }
            is UiState.Success -> {
                val totalBaki = customers.filter { it.bakiBalance > 0.0 }.sumOf { it.bakiBalance }
                val totalJama = customers.sumOf { it.totalJama }

                val filtered = remember(customers, search, filter) {
                    customers.filter { c ->
                        val matchesFilter = when (filter) {
                            "BAKI" -> c.bakiBalance > 0.01
                            "VIP" -> c.specialDiscountPercent > 0.0
                            else -> true
                        }
                        val matchesQuery = search.isBlank() ||
                            c.name.contains(search, ignoreCase = true) ||
                            c.phone.contains(search)
                        matchesFilter && matchesQuery
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = BakiRedContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(s.totalBakiDue, style = MaterialTheme.typography.bodySmall, color = BakiRed)
                                    Text(
                                        text = CurrencyAndWeightUtils.formatInr(totalBaki),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = BakiRed
                                    )
                                }
                            }
                            Surface(
                                color = JamaGreenContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(s.totalJamaReceived, style = MaterialTheme.typography.bodySmall, color = JamaGreen)
                                    Text(
                                        text = CurrencyAndWeightUtils.formatInr(totalJama),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = JamaGreen
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text(s.searchCustomerHint) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("khata_search_input")
                        )
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = filter == "ALL", onClick = { filter = "ALL" }, label = { Text(s.allCount(customers.size)) })
                            FilterChip(selected = filter == "BAKI", onClick = { filter = "BAKI" }, label = { Text(s.bakiDueFilter) })
                            FilterChip(selected = filter == "VIP", onClick = { filter = "VIP" }, label = { Text(s.specialDiscFilter) })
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
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(40.dp))
                                    Text(s.noCustomersYet, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = s.noCustomersSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { customer ->
                            CustomerKhataCard(
                                customer = customer,
                                onClick = { selectedCustomerId = customer.id }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(78.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddCustomer = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_customer_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add customer")
        }
    }

    if (showAddCustomer) {
        SaveCustomerAfterBillDialog(
            onSave = { cust ->
                onUpsertCustomer(cust)
                showAddCustomer = false
            },
            onDismiss = { showAddCustomer = false }
        )
    }

    editingCustomer?.let { target ->
        SaveCustomerAfterBillDialog(
            initialCustomer = target,
            onSave = { updated ->
                onUpsertCustomer(updated)
                editingCustomer = null
            },
            onDismiss = { editingCustomer = null }
        )
    }

    selectedCustomer?.let { cust ->
        val customerBills = remember(allBills, cust.id, cust.phone) {
            allBills.filter { bill ->
                bill.customerId == cust.id ||
                    (bill.customerId.isBlank() && cust.phone.isNotBlank() && bill.customerPhone == cust.phone)
            }
        }
        val customerEntries = remember(entries, cust.id) {
            entries.filter { it.customerId == cust.id }
        }
        CustomerDetailSheet(
            customer = cust,
            shopProfile = shopProfile,
            customerBills = customerBills,
            entries = customerEntries,
            onEdit = { editingCustomer = cust },
            onRecordKhata = { type, amt, mode, note ->
                onRecordKhata(cust, type, amt, mode, note)
            },
            onOpenBillReceipt = { bill ->
                onOpenBillReceipt(bill)
            },
            onDismiss = { selectedCustomerId = null }
        )
    }
}

@Composable
private fun CustomerKhataCard(
    customer: Customer,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val hasBaki = customer.bakiBalance > 0.01
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("customer_card_${customer.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(customer.name, style = MaterialTheme.typography.titleMedium)
                    if (customer.specialDiscountPercent > 0.0) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${customer.specialDiscountPercent.toInt()}% VIP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${customer.phone.ifBlank { s.noPhone }}  •  ${customer.visitCount} ${s.visitsWord}  •  ${s.spentWord} ${CurrencyAndWeightUtils.formatCompactInr(customer.totalSpent)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyAndWeightUtils.formatInr(kotlin.math.abs(customer.bakiBalance)),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (hasBaki) BakiRed else JamaGreen
                )
                Text(
                    text = when {
                        hasBaki -> s.bakiDueBadge
                        customer.bakiBalance < -0.01 -> s.advanceBadge
                        else -> s.settledBadge
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasBaki) BakiRed else JamaGreen
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CustomerDetailSheet(
    customer: Customer,
    shopProfile: ShopProfile?,
    customerBills: List<Bill>,
    entries: List<KhataEntry>,
    onEdit: () -> Unit,
    onRecordKhata: (KhataType, Double, String, String) -> Unit,
    onOpenBillReceipt: (Bill) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var txDialogType by remember { mutableStateOf<KhataType?>(null) }
    var selectedPrintSize by remember { mutableStateOf(BillPrintSize.A4) }
    var historyTab by remember { mutableIntStateOf(0) } // 0 = Items/Bills, 1 = Baki/Jama Ledger

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("khata_detail_list"),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(customer.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = listOfNotNull(
                                customer.phone.takeIf { it.isNotBlank() },
                                customer.address.takeIf { it.isNotBlank() }
                            ).joinToString(" • ").ifBlank { s.savedCustomerFallback },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_customer_button")) {
                        Icon(Icons.Default.Edit, contentDescription = s.editCustomerDialogTitle)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_customer_sheet_button")) {
                        Icon(Icons.Default.Close, contentDescription = s.close)
                    }
                }
            }

            // Summary Balances
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(s.currentBakiLabel, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = CurrencyAndWeightUtils.formatInr(kotlin.math.abs(customer.bakiBalance)),
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (customer.bakiBalance > 0.01) BakiRed else JamaGreen
                            )
                            Text(
                                text = "${s.totalPurchasedLabel}: ${CurrencyAndWeightUtils.formatCompactInr(customer.totalSpent)} (${customerBills.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(s.specialDiscountLabel, style = MaterialTheme.typography.bodySmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Discount, contentDescription = null, tint = JamaGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${customer.specialDiscountPercent.toInt()}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = JamaGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // PDF Print & WhatsApp Share Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("khata_statement_actions_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = s.khataPdfShareTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BillPrintSize.entries.forEach { size ->
                                FilterChip(
                                    selected = selectedPrintSize == size,
                                    onClick = { selectedPrintSize = size },
                                    label = { Text(size.label, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag("khata_print_size_${size.label}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    KhataStatementHelper.printCustomerKhataStatement(
                                        context = context,
                                        customer = customer,
                                        bills = customerBills,
                                        entries = entries,
                                        shopProfile = shopProfile,
                                        size = selectedPrintSize
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("print_khata_pdf_button")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.printPdfBtn(selectedPrintSize.label),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    KhataStatementHelper.shareCustomerKhataPdf(
                                        context = context,
                                        customer = customer,
                                        bills = customerBills,
                                        entries = entries,
                                        shopProfile = shopProfile,
                                        preferWhatsApp = true
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF15803D),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("whatsapp_khata_pdf_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.whatsappPdfBtn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    KhataStatementHelper.shareCustomerKhataTextOnWhatsApp(
                                        context = context,
                                        customer = customer,
                                        bills = customerBills,
                                        entries = entries,
                                        shopProfile = shopProfile
                                    )
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("whatsapp_khata_msg_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = s.whatsappMsgBtn, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Record Jama / Give Baki Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { txDialogType = KhataType.JAMA },
                        colors = ButtonDefaults.buttonColors(containerColor = JamaGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("record_jama_button")
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.gotJamaBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { txDialogType = KhataType.BAKI },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("record_baki_button")
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = BakiRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.giveBakiBtn, color = BakiRed, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // History View Switcher: Items Purchased (When / What / How Much) vs Baki/Jama Ledger
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("khata_history_tab_row")
                ) {
                    SegmentedButton(
                        selected = historyTab == 0,
                        onClick = { historyTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("khata_tab_items")
                    ) {
                        Text(s.itemsPurchasedTab(customerBills.size), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    SegmentedButton(
                        selected = historyTab == 1,
                        onClick = { historyTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("khata_tab_ledger")
                    ) {
                        Text(s.ledgerTab(entries.size), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            if (historyTab == 0) {
                if (customerBills.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null)
                                Text(
                                    text = s.noCustomerBillsYet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(customerBills, key = { it.id }) { bill ->
                        CustomerBillHistoryCard(
                            bill = bill,
                            onClick = { onOpenBillReceipt(bill) }
                        )
                    }
                }
            } else {
                if (entries.isEmpty()) {
                    item {
                        Text(
                            text = s.noKhataTxYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(entries, key = { it.id }) { entry ->
                        val isJama = entry.type == KhataType.JAMA.name
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isJama) "JAMA (${entry.paymentMode})" else "BAKI (${entry.paymentMode})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isJama) JamaGreen else BakiRed
                                    )
                                    if (entry.note.isNotBlank()) {
                                        Text(entry.note, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        text = CurrencyAndWeightUtils.formatDateTime(
                                            entry.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = (if (isJama) "- " else "+ ") + CurrencyAndWeightUtils.formatInr(entry.amount),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isJama) JamaGreen else BakiRed
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }

    txDialogType?.let { type ->
        var amountText by remember { mutableStateOf("") }
        var noteText by remember { mutableStateOf("") }
        var payMode by remember { mutableStateOf("CASH") }
        AlertDialog(
            onDismissRequest = { txDialogType = null },
            title = { Text(if (type == KhataType.JAMA) s.recordJamaTitle else s.addBakiTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text(s.amountRsRequired) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("CASH", "UPI").forEachIndexed { idx, m ->
                            SegmentedButton(
                                selected = payMode == m,
                                onClick = { payMode = m },
                                shape = SegmentedButtonDefaults.itemShape(idx, 2)
                            ) {
                                Text(m)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(s.noteOptionalLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onRecordKhata(type, amt, payMode, noteText)
                            txDialogType = null
                        }
                    },
                    enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0
                ) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { txDialogType = null }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

@Composable
private fun CustomerBillHistoryCard(
    bill: Bill,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val dateStr = CurrencyAndWeightUtils.formatDateTime(
        bill.createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("khata_bill_card_${bill.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${bill.billNumber} • $dateStr",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = CurrencyAndWeightUtils.formatInr(bill.totalAmount),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                bill.items.forEach { item ->
                    val visual = ProductIconHelper.resolve(item)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(visual.container),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = visual.icon,
                                    contentDescription = null,
                                    tint = visual.tint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = item.productName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.unitLabel} × ${CurrencyAndWeightUtils.formatCompactInr(item.unitPrice)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = CurrencyAndWeightUtils.formatInr(item.lineTotal),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${s.paidPrefix} (${bill.paymentMode}): ${CurrencyAndWeightUtils.formatInr(bill.paidAmount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = JamaGreen,
                    fontWeight = FontWeight.SemiBold
                )
                if (bill.bakiAmount > 0.005) {
                    Text(
                        text = "${s.bakiDueBadge}: ${CurrencyAndWeightUtils.formatInr(bill.bakiAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BakiRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.Bill
import com.example.model.Customer
import com.example.model.ShopProfile
import com.example.ui.theme.BakiRed
import com.example.ui.theme.JamaGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.BillPrintAndShareHelper
import com.example.util.BillPrintSize
import com.example.util.CurrencyAndWeightUtils
import com.example.util.LocalAppStrings
import com.example.util.ProductIconHelper
import com.example.util.ShopLogoHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BillReceiptAndQrDialog(
    bill: Bill,
    shopProfile: ShopProfile?,
    onSaveCustomerForBill: (Customer) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val shopName = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"
    val shopAddress = shopProfile?.address.orEmpty()
    val shopMobile = shopProfile?.mobile.orEmpty()
    val gstNumber = shopProfile?.gstNumber.orEmpty()
    val logoBitmap = remember { ShopLogoHelper.loadShopLogoBitmap(context) }

    var selectedPrintSize by remember { mutableStateOf(BillPrintSize.THERMAL_80MM) }
    var showSaveCustomerDialog by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = JamaGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.billGeneratedTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = JamaGreen
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = s.close)
                    }
                }

                // Bordered Invoice Paper Frame with Bold Fonts
                val borderColor = MaterialTheme.colorScheme.outline
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, borderColor, RoundedCornerShape(14.dp))
                        .testTag("bill_bordered_container")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Shop Header (Dukan Logo, Name, Address, Mobile Number, optional GSTIN)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (logoBitmap != null) {
                                    Image(
                                        bitmap = logoBitmap.asImageBitmap(),
                                        contentDescription = "$shopName Logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            .testTag("bill_shop_logo")
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                                Text(
                                    text = shopName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("bill_shop_name")
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = shopAddress.ifBlank { s.addShopAddressPrompt },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("bill_shop_address")
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Mob: ${shopMobile.ifBlank { s.addMobilePrompt }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("bill_shop_mobile")
                                    )
                                }
                                if (bill.gstEnabled && gstNumber.isNotBlank()) {
                                    Text(
                                        text = "GSTIN: $gstNumber",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Invoice meta & Customer info (bordered box)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${s.billNumberPrefix}: ${bill.billNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = CurrencyAndWeightUtils.formatDateTime(
                                        bill.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${s.customerPrefix}: ${bill.customerName.ifBlank { s.walkInLabel }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (bill.customerPhone.isNotBlank()) {
                                    Text(
                                        text = bill.customerPhone,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Bordered Line Items Table with Product Icons & Bold Text
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                        RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = s.tableItemCol,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = s.tableAmountCol,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            HorizontalDivider(thickness = 1.dp, color = borderColor)

                            bill.items.forEachIndexed { index, item ->
                                val visual = remember(item.productName, item.category, item.pricingType) {
                                    ProductIconHelper.resolve(item)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(visual.container)
                                                .testTag("bill_item_icon_$index"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = visual.icon,
                                                contentDescription = item.productName,
                                                tint = visual.tint,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.productName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${item.unitLabel} × ${CurrencyAndWeightUtils.formatInr(item.unitPrice)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = CurrencyAndWeightUtils.formatInr(item.lineTotal),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (index < bill.items.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = borderColor.copy(alpha = 0.5f))
                                }
                            }
                        }

                        // Bordered Totals & Payment Box with Bold Fonts
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SummaryLine(s.subtotalLabel, CurrencyAndWeightUtils.formatInr(bill.subtotal))
                            if (bill.specialDiscountAmount > 0.0) {
                                SummaryLine(
                                    s.customerSpecialDisc(bill.specialDiscountPercent.toInt()),
                                    "-${CurrencyAndWeightUtils.formatInr(bill.specialDiscountAmount)}",
                                    JamaGreen
                                )
                            }
                            if (bill.discountAmount > 0.0) {
                                SummaryLine(
                                    s.billDiscountLabel,
                                    "-${CurrencyAndWeightUtils.formatInr(bill.discountAmount)}",
                                    JamaGreen
                                )
                            }
                            if (bill.gstEnabled && bill.gstAmount > 0.0) {
                                val pctText = if (bill.gstPercent % 1.0 == 0.0) {
                                    bill.gstPercent.toInt().toString()
                                } else bill.gstPercent.toString()
                                SummaryLine(
                                    "${s.gstOnPrefix} ($pctText%)",
                                    "+${CurrencyAndWeightUtils.formatInr(bill.gstAmount)}",
                                    MaterialTheme.colorScheme.primary
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = borderColor)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = s.netTotalLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = CurrencyAndWeightUtils.formatInr(bill.totalAmount),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${s.paidPrefix} (${bill.paymentMode})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = CurrencyAndWeightUtils.formatInr(bill.paidAmount),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = JamaGreen
                                )
                            }

                            if (bill.bakiAmount > 0.0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = s.bakiDueLine,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BakiRed
                                    )
                                    Text(
                                        text = CurrencyAndWeightUtils.formatInr(bill.bakiAmount),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BakiRed
                                    )
                                }
                            }
                        }
                    }
                }

                // Print Bill Size Selector (58mm, 80mm, A5, A4)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = s.printSizeTitle(selectedPrintSize.subtitle),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BillPrintSize.entries.forEach { size ->
                                FilterChip(
                                    selected = selectedPrintSize == size,
                                    onClick = { selectedPrintSize = size },
                                    label = { Text(size.label, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag("print_size_${size.label}")
                                )
                            }
                        }
                        Button(
                            onClick = {
                                BillPrintAndShareHelper.printBill(
                                    context = context,
                                    bill = bill,
                                    shopProfile = shopProfile,
                                    size = selectedPrintSize
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("print_bill_button")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.printSizedBillBtn(selectedPrintSize.label), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Save customer & special discount right after billing
                if (bill.customerId.isBlank()) {
                    OutlinedButton(
                        onClick = { showSaveCustomerDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_customer_after_bill_button")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.saveCustomerSpecialBtn)
                    }
                }

                // WhatsApp Direct Share + Generic Share + Done
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            BillPrintAndShareHelper.shareBillOnWhatsApp(
                                context = context,
                                bill = bill,
                                shopProfile = shopProfile
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF15803D),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("whatsapp_share_bill_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.whatsapp, maxLines = 1, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            BillPrintAndShareHelper.shareBillGeneric(
                                context = context,
                                bill = bill,
                                shopProfile = shopProfile
                            )
                        },
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("generic_share_bill_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.share, maxLines = 1, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .testTag("receipt_done_button")
                    ) {
                        Text(s.done, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSaveCustomerDialog) {
        SaveCustomerAfterBillDialog(
            onSave = { cust ->
                onSaveCustomerForBill(cust)
                showSaveCustomerDialog = false
            },
            onDismiss = { showSaveCustomerDialog = false }
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
fun SaveCustomerAfterBillDialog(
    initialCustomer: Customer? = null,
    onSave: (Customer) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initialCustomer?.name.orEmpty()) }
    var phone by remember { mutableStateOf(initialCustomer?.phone.orEmpty()) }
    var address by remember { mutableStateOf(initialCustomer?.address.orEmpty()) }
    var discountPct by remember {
        mutableStateOf(
            if (initialCustomer != null && initialCustomer.specialDiscountPercent > 0.0) {
                initialCustomer.specialDiscountPercent.toString()
            } else "5"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialCustomer == null) s.saveCustomerDialogTitle else s.editCustomerDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.customerNameRequired) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.whatsappMobileLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(s.addressAreaLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = discountPct,
                    onValueChange = { discountPct = it },
                    label = { Text(s.nextVisitSpecialDiscLabel) },
                    leadingIcon = { Icon(Icons.Default.Discount, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pct = (discountPct.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 50.0)
                    onSave(
                        (initialCustomer ?: Customer()).copy(
                            name = name.trim(),
                            phone = phone.trim(),
                            address = address.trim(),
                            specialDiscountPercent = pct
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}

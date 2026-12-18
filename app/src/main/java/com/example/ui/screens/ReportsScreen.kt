package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Bill
import com.example.model.ShopProfile
import com.example.model.UiState
import com.example.ui.theme.BakiRed
import com.example.ui.theme.JamaGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.BillPrintAndShareHelper
import com.example.util.BillPrintSize
import com.example.util.CurrencyAndWeightUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.ReportBucket
import com.example.viewmodel.ReportPeriod
import com.example.viewmodel.SalesReportData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    shopProfile: ShopProfile?,
    period: ReportPeriod,
    reportData: SalesReportData,
    billsState: UiState<List<Bill>>,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onOpenBillReceipt: (Bill) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val allBills = (billsState as? UiState.Success)?.data ?: emptyList()
    val shownBills = if (reportData.periodBills.isNotEmpty() || reportData.billCount == 0) {
        reportData.periodBills
    } else {
        allBills
    }
    var selectedPrintSize by remember { mutableStateOf(BillPrintSize.A4) }

    fun periodText(p: ReportPeriod): String = when (p) {
        ReportPeriod.DAILY -> s.dailyLabel
        ReportPeriod.WEEKLY -> s.weeklyLabel
        ReportPeriod.MONTHLY -> s.monthlyLabel
    }
    val activePeriodText = periodText(period)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_period_selector")
            ) {
                ReportPeriod.entries.forEachIndexed { idx, p ->
                    SegmentedButton(
                        selected = period == p,
                        onClick = { onSelectPeriod(p) },
                        shape = SegmentedButtonDefaults.itemShape(idx, ReportPeriod.entries.size)
                    ) {
                        Text(periodText(p))
                    }
                }
            }
        }

        // Main Sales & Profit Highlight
        item {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.periodTotalSales(activePeriodText),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                    Text(
                        text = CurrencyAndWeightUtils.formatInr(reportData.totalSales),
                        style = MaterialTheme.typography.displayLarge,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.billsCountLabel(reportData.billCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                        Text(
                            text = s.estProfitLabel(CurrencyAndWeightUtils.formatInr(reportData.estimatedProfit)),
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }
                }
            }
        }

        // Print & WhatsApp Share for Daily / Weekly / Monthly Bill Report
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.printOrShareReportTitle(activePeriodText),
                        style = MaterialTheme.typography.titleMedium,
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
                                modifier = Modifier.testTag("report_print_size_${size.label}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                BillPrintAndShareHelper.printReport(
                                    context = context,
                                    reportData = reportData,
                                    shopProfile = shopProfile,
                                    size = selectedPrintSize
                                )
                            },
                            modifier = Modifier
                                .weight(1.1f)
                                .height(48.dp)
                                .testTag("print_report_button")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${s.print} ${selectedPrintSize.label}", maxLines = 1, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                BillPrintAndShareHelper.shareReportOnWhatsApp(
                                    context = context,
                                    reportData = reportData,
                                    shopProfile = shopProfile
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF15803D),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1.1f)
                                .height(48.dp)
                                .testTag("whatsapp_share_report_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.whatsapp, maxLines = 1, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                BillPrintAndShareHelper.shareReportGeneric(
                                    context = context,
                                    reportData = reportData,
                                    shopProfile = shopProfile
                                )
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("generic_share_report_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = s.share)
                        }
                    }
                }
            }
        }

        // Breakdown Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportMetricCard(s.cashCollectedLabel, reportData.cashCollected, JamaGreen, Modifier.weight(1f))
                    ReportMetricCard(s.upiCollectedLabel, reportData.upiCollected, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportMetricCard(s.bakiGivenLabel, reportData.bakiGiven, BakiRed, Modifier.weight(1f))
                    ReportMetricCard(s.jamaReceivedLabel, reportData.jamaCollected, JamaGreen, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportMetricCard(s.discountsGivenLabel, reportData.totalDiscounts, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
            }
        }

        // Bar Chart
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(s.salesTrendTitle(activePeriodText), style = MaterialTheme.typography.titleMedium)
                    SalesBarChart(
                        buckets = reportData.buckets,
                        barColor = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Top Selling Products
        if (reportData.topProducts.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(s.topSellingProductsTitle, style = MaterialTheme.typography.titleMedium)
                        reportData.topProducts.forEach { prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(prod.name, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = CurrencyAndWeightUtils.formatInr(prod.revenue),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Period Bills (Tap to view/print/share Receipt)
        item {
            Text(
                text = s.periodBillsTapTitle(activePeriodText, shownBills.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (shownBills.isEmpty()) {
            item {
                Text(
                    text = s.noBillsForPeriod(activePeriodText),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(shownBills.take(30), key = { it.id }) { bill ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBillReceipt(bill) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${bill.billNumber} • ${bill.customerName.ifBlank { s.walkInLabel }}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = CurrencyAndWeightUtils.formatDateTime(
                                    bill.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyAndWeightUtils.formatInr(bill.totalAmount),
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (bill.bakiAmount > 0.0) "Baki ${CurrencyAndWeightUtils.formatCompactInr(bill.bakiAmount)}" else bill.paymentMode,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (bill.bakiAmount > 0.0) BakiRed else JamaGreen
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun ReportMetricCard(
    title: String,
    amount: Double,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = CurrencyAndWeightUtils.formatInr(amount),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun SalesBarChart(
    buckets: List<ReportBucket>,
    barColor: Color,
    trackColor: Color
) {
    if (buckets.isEmpty()) return
    val maxVal = (buckets.maxOfOrNull { it.salesAmount } ?: 0.0).coerceAtLeast(1.0)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val count = buckets.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.5f).coerceAtMost(48f)
            buckets.forEachIndexed { index, bucket ->
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                val ratio = (bucket.salesAmount / maxVal).toFloat().coerceIn(0f, 1f)
                val barHeight = size.height * ratio
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            buckets.forEach { bucket ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = CurrencyAndWeightUtils.formatCompactInr(bucket.salesAmount),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily
                    )
                    Text(
                        text = bucket.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

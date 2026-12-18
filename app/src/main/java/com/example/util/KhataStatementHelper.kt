package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.TextPaint
import android.util.Log
import androidx.core.content.FileProvider
import com.example.model.Bill
import com.example.model.Customer
import com.example.model.KhataEntry
import com.example.model.KhataType
import com.example.model.ShopProfile
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.roundToInt

object KhataStatementHelper {

    private fun resolvedShopName(shopProfile: ShopProfile?): String =
        shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"

    fun buildCustomerKhataText(
        customer: Customer,
        bills: List<Bill>,
        entries: List<KhataEntry>,
        shopProfile: ShopProfile?
    ): String = buildString {
        val shopName = resolvedShopName(shopProfile)
        val shopAddress = shopProfile?.address.orEmpty()
        val shopMobile = shopProfile?.mobile.orEmpty()

        appendLine("*$shopName*")
        if (shopAddress.isNotBlank()) appendLine(shopAddress)
        if (shopMobile.isNotBlank()) appendLine("Mob: $shopMobile")
        appendLine("========================")
        appendLine("*CUSTOMER KHATA STATEMENT*")
        appendLine("*Customer:* ${customer.name}")
        if (customer.phone.isNotBlank()) appendLine("*Phone:* ${customer.phone}")
        if (customer.address.isNotBlank()) appendLine("*Address:* ${customer.address}")
        appendLine("Generated: ${CurrencyAndWeightUtils.formatDateTime(System.currentTimeMillis())}")
        appendLine("------------------------")
        val balanceLabel = when {
            customer.bakiBalance > 0.01 -> "Baki Due: *${CurrencyAndWeightUtils.formatInr(customer.bakiBalance)}*"
            customer.bakiBalance < -0.01 -> "Advance Jama: *${CurrencyAndWeightUtils.formatInr(abs(customer.bakiBalance))}*"
            else -> "Balance: *Settled (₹0.00)*"
        }
        appendLine(balanceLabel)
        appendLine("Total Spent: ${CurrencyAndWeightUtils.formatInr(customer.totalSpent)} (${bills.size} bills)")
        appendLine("Total Jama Received: ${CurrencyAndWeightUtils.formatInr(customer.totalJama)}")

        if (bills.isNotEmpty()) {
            appendLine("------------------------")
            appendLine("*PURCHASE HISTORY (Kab, Kya & Kitna):*")
            bills.forEach { bill ->
                val dt = CurrencyAndWeightUtils.formatDateTime(
                    bill.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                )
                appendLine("• *$dt* | ${bill.billNumber}")
                bill.items.forEach { item ->
                    appendLine("   - ${item.productName} (${item.unitLabel} × ${CurrencyAndWeightUtils.formatCompactInr(item.unitPrice)}) = ${CurrencyAndWeightUtils.formatInr(item.lineTotal)}")
                }
                val bakiNote = if (bill.bakiAmount > 0.005) " | Baki: ${CurrencyAndWeightUtils.formatInr(bill.bakiAmount)}" else ""
                appendLine("   *Total: ${CurrencyAndWeightUtils.formatInr(bill.totalAmount)}* | Paid (${bill.paymentMode}): ${CurrencyAndWeightUtils.formatInr(bill.paidAmount)}$bakiNote")
            }
        }

        if (entries.isNotEmpty()) {
            appendLine("------------------------")
            appendLine("*BAKI & JAMA LEDGER:*")
            entries.forEach { entry ->
                val dt = CurrencyAndWeightUtils.formatDateTime(
                    entry.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                )
                val sign = if (entry.type == KhataType.JAMA.name) "-" else "+"
                val note = if (entry.note.isNotBlank()) " (${entry.note})" else ""
                appendLine("• $dt | ${entry.type} (${entry.paymentMode}): $sign${CurrencyAndWeightUtils.formatInr(entry.amount)}$note")
            }
        }
        appendLine("========================")
    }

    fun printCustomerKhataStatement(
        context: Context,
        customer: Customer,
        bills: List<Bill>,
        entries: List<KhataEntry>,
        shopProfile: ShopProfile?,
        size: BillPrintSize
    ) {
        val cleanCust = customer.name.replace(Regex("[^a-zA-Z0-9_]"), "_").take(24).ifBlank { "Customer" }
        NativePdfPrintHelper.print(
            context = context,
            jobName = "Khata_${cleanCust}_${size.label}",
            size = size
        ) { pdf, pageW, pageH ->
            writeCustomerKhataToPdf(
                context = context,
                pdf = pdf,
                pageW = pageW,
                pageH = pageH,
                customer = customer,
                bills = bills,
                entries = entries,
                shopProfile = shopProfile,
                size = size
            )
        }
    }

    fun generateCustomerKhataPdf(
        context: Context,
        customer: Customer,
        bills: List<Bill>,
        entries: List<KhataEntry>,
        shopProfile: ShopProfile?
    ): File? {
        val dir = File(context.cacheDir, "shared_pdfs").apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - 3_600_000L
        dir.listFiles()?.forEach { f -> if (f.lastModified() < cutoff) f.delete() }

        val cleanCust = customer.name.replace(Regex("[^a-zA-Z0-9_]"), "_").take(24).ifBlank { "Customer" }
        val outFile = File(dir, "Khata_${cleanCust}_${System.currentTimeMillis()}.pdf")

        val pdf = PdfDocument()
        try {
            writeCustomerKhataToPdf(
                context = context,
                pdf = pdf,
                pageW = 595,
                pageH = 842,
                customer = customer,
                bills = bills,
                entries = entries,
                shopProfile = shopProfile,
                size = BillPrintSize.A4
            )
            FileOutputStream(outFile).use { fos ->
                pdf.writeTo(fos)
            }
        } catch (e: Exception) {
            Log.w("KhataStatementHelper", "Failed generating customer khata PDF", e)
            return null
        } finally {
            pdf.close()
        }
        return if (outFile.exists()) outFile else null
    }

    private fun writeCustomerKhataToPdf(
        context: Context,
        pdf: PdfDocument,
        pageW: Int,
        pageH: Int,
        customer: Customer,
        bills: List<Bill>,
        entries: List<KhataEntry>,
        shopProfile: ShopProfile?,
        size: BillPrintSize
    ) {
        val isThermal = size == BillPrintSize.THERMAL_58MM || size == BillPrintSize.THERMAL_80MM
        val margin = when (size) {
            BillPrintSize.THERMAL_58MM -> 8f
            BillPrintSize.THERMAL_80MM -> 12f
            BillPrintSize.A5 -> 20f
            BillPrintSize.A4 -> 26f
        }
        val baseFont = when (size) {
            BillPrintSize.THERMAL_58MM -> 7.0f
            BillPrintSize.THERMAL_80MM -> 8.2f
            BillPrintSize.A5 -> 9.0f
            BillPrintSize.A4 -> 10.0f
        }
        val contentW = (pageW - margin * 2f).coerceAtLeast(80f)
        val innerPad = if (isThermal) 6f else 10f
        val usableW = (contentW - innerPad * 2f).coerceAtLeast(60f)
        val leftX = margin + innerPad
        val rightX = pageW - margin - innerPad
        val widthInt = usableW.roundToInt()
        val maxY = pageH - margin - 20f

        val borderPaint = Paint().apply {
            color = AndroidColor.parseColor("#111827")
            style = Paint.Style.STROKE
            strokeWidth = if (isThermal) 1.3f else 1.6f
        }
        val thinBorderPaint = Paint().apply {
            color = AndroidColor.parseColor("#6B7280")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val fillDarkPaint = Paint().apply {
            color = AndroidColor.parseColor("#0F4C3A")
            style = Paint.Style.FILL
        }
        val fillTintPaint = Paint().apply {
            color = AndroidColor.parseColor("#F3F4F6")
            style = Paint.Style.FILL
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont + 4.0f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#1F2937")
            textSize = (baseFont - 0.5f).coerceAtLeast(6.2f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#374151")
            textSize = (baseFont - 1.2f).coerceAtLeast(5.8f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = baseFont + 0.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val amtBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val redBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#991B1B")
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val greenBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#15803D")
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val redAmtPaint = TextPaint(redBoldPaint).apply { textAlign = Paint.Align.RIGHT }
        val greenAmtPaint = TextPaint(greenBoldPaint).apply { textAlign = Paint.Align.RIGHT }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.DKGRAY
            textSize = (baseFont - 2.0f).coerceAtLeast(5.5f)
            textAlign = Paint.Align.CENTER
        }

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNumber).create())
        var canvas = page.canvas
        var y = margin + innerPad

        fun drawPageBorderAndFooter(pgNo: Int) {
            canvas.drawRoundRect(
                RectF(margin, margin, pageW - margin, pageH - margin),
                5f,
                5f,
                borderPaint
            )
            canvas.drawText(
                "${resolvedShopName(shopProfile)} • Khata • Page $pgNo",
                pageW / 2f,
                pageH - margin - 4f,
                footerPaint
            )
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > maxY) {
                drawPageBorderAndFooter(pageNumber)
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNumber).create())
                canvas = page.canvas
                y = margin + innerPad
            }
        }

        val shopName = resolvedShopName(shopProfile)
        val shopAddress = shopProfile?.address.orEmpty()
        val shopMobile = shopProfile?.mobile.orEmpty()

        val logoBmp = ShopLogoHelper.loadShopLogoBitmap(context)
        try {
            if (logoBmp != null && !logoBmp.isRecycled) {
                try {
                    val logoSz = if (size == BillPrintSize.THERMAL_58MM) 26 else 36
                    val scaled = Bitmap.createScaledBitmap(logoBmp, logoSz, logoSz, true)
                    canvas.drawBitmap(scaled, (pageW - logoSz) / 2f, y, null)
                    if (scaled != logoBmp && !scaled.isRecycled) scaled.recycle()
                    y += logoSz + 4f
                } catch (_: Exception) {
                }
            }
        } finally {
            if (logoBmp != null && !logoBmp.isRecycled) logoBmp.recycle()
        }

        y += NativePdfPrintHelper.drawTextBlock(canvas, shopName, leftX, y, widthInt, titlePaint, Layout.Alignment.ALIGN_CENTER) + 2f
        if (shopAddress.isNotBlank()) {
            y += NativePdfPrintHelper.drawTextBlock(canvas, shopAddress, leftX, y, widthInt, subPaint, Layout.Alignment.ALIGN_CENTER) + 1f
        }
        if (shopMobile.isNotBlank()) {
            y += NativePdfPrintHelper.drawTextBlock(canvas, "Mob: $shopMobile", leftX, y, widthInt, boldPaint, Layout.Alignment.ALIGN_CENTER) + 2f
        }
        y += 3f

        // Banner
        val bannerH = baseFont + 10f
        canvas.drawRoundRect(RectF(leftX, y, rightX, y + bannerH), 3f, 3f, fillDarkPaint)
        NativePdfPrintHelper.drawTextBlock(
            canvas,
            "CUSTOMER KHATA STATEMENT",
            leftX + 4f,
            y + 4f,
            (usableW - 8f).roundToInt(),
            whiteBoldPaint,
            Layout.Alignment.ALIGN_CENTER
        )
        y += bannerH + 4f

        // Customer Info + Balance Box
        val phoneAddr = listOfNotNull(
            customer.phone.takeIf { it.isNotBlank() }?.let { "Mob: $it" },
            customer.address.takeIf { it.isNotBlank() }
        ).joinToString(" | ").ifBlank { "Saved Customer" }
        val balText = when {
            customer.bakiBalance > 0.01 -> "BAKI DUE: ${CurrencyAndWeightUtils.formatInr(customer.bakiBalance)}"
            customer.bakiBalance < -0.01 -> "ADVANCE: ${CurrencyAndWeightUtils.formatInr(abs(customer.bakiBalance))}"
            else -> "SETTLED: ₹0.00"
        }
        val balPaint = if (customer.bakiBalance > 0.01) redBoldPaint else greenBoldPaint
        val statsText = "Spent: ${CurrencyAndWeightUtils.formatInr(customer.totalSpent)} (${bills.size} Bills)  •  Jama: ${CurrencyAndWeightUtils.formatInr(customer.totalJama)}"
        val boxTextW = (usableW - 10f).roundToInt()
        val hName = NativePdfPrintHelper.measureTextBlockHeight("Customer: ${customer.name}", boxTextW, boldPaint)
        val hPhone = NativePdfPrintHelper.measureTextBlockHeight(phoneAddr, boxTextW, bodyPaint)
        val hBal = NativePdfPrintHelper.measureTextBlockHeight(balText, boxTextW, balPaint)
        val hStats = NativePdfPrintHelper.measureTextBlockHeight(statsText, boxTextW, subPaint)
        val boxH = hName + hPhone + hBal + hStats + 14f

        canvas.drawRoundRect(RectF(leftX, y, rightX, y + boxH), 3f, 3f, fillTintPaint)
        canvas.drawRoundRect(RectF(leftX, y, rightX, y + boxH), 3f, 3f, thinBorderPaint)
        var by = y + 5f
        by += NativePdfPrintHelper.drawTextBlock(canvas, "Customer: ${customer.name}", leftX + 5f, by, boxTextW, boldPaint) + 2f
        by += NativePdfPrintHelper.drawTextBlock(canvas, phoneAddr, leftX + 5f, by, boxTextW, bodyPaint) + 2f
        by += NativePdfPrintHelper.drawTextBlock(canvas, balText, leftX + 5f, by, boxTextW, balPaint) + 2f
        NativePdfPrintHelper.drawTextBlock(canvas, statsText, leftX + 5f, by, boxTextW, subPaint)
        y += boxH + 8f

        // Section 1: Purchases ("When, What & How Much")
        ensureSpace(22f)
        y += NativePdfPrintHelper.drawTextBlock(canvas, "1. PURCHASE HISTORY (DATE, ITEMS & QTY)", leftX, y, widthInt, boldPaint) + 4f

        val amtColW = (usableW * 0.30f).coerceAtLeast(46f)
        val itemColW = (usableW - amtColW - 12f).roundToInt().coerceAtLeast(42)

        if (bills.isEmpty()) {
            ensureSpace(16f)
            y += NativePdfPrintHelper.drawTextBlock(canvas, "No billed purchases recorded yet.", leftX + 4f, y, widthInt, bodyPaint) + 6f
        } else {
            bills.forEach { bill ->
                val dt = CurrencyAndWeightUtils.formatDateTime(
                    bill.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                )
                val hdrLabel = "$dt | ${bill.billNumber}"
                val hdrTextH = NativePdfPrintHelper.measureTextBlockHeight(hdrLabel, itemColW, boldPaint)
                val hdrBoxH = hdrTextH + 7f
                ensureSpace(hdrBoxH + 20f)
                canvas.drawRect(leftX, y, rightX, y + hdrBoxH, fillTintPaint)
                canvas.drawRect(leftX, y, rightX, y + hdrBoxH, thinBorderPaint)
                NativePdfPrintHelper.drawTextBlock(canvas, hdrLabel, leftX + 4f, y + 3.5f, itemColW, boldPaint)
                canvas.drawText(
                    CurrencyAndWeightUtils.formatInr(bill.totalAmount),
                    rightX - 4f,
                    y + 4f + baseFont,
                    amtBoldPaint
                )
                y += hdrBoxH + 3f

                bill.items.forEach { item ->
                    val itemLine = "• ${item.productName} (${item.unitLabel} × ${CurrencyAndWeightUtils.formatCompactInr(item.unitPrice)})"
                    val itemH = NativePdfPrintHelper.measureTextBlockHeight(itemLine, itemColW, bodyPaint)
                    ensureSpace(itemH + 4f)
                    NativePdfPrintHelper.drawTextBlock(canvas, itemLine, leftX + 6f, y, itemColW, bodyPaint)
                    canvas.drawText(
                        CurrencyAndWeightUtils.formatInr(item.lineTotal),
                        rightX - 4f,
                        y + baseFont,
                        amtBoldPaint
                    )
                    y += itemH + 3f
                }

                val paySummary = buildString {
                    append("Paid (${bill.paymentMode}): ${CurrencyAndWeightUtils.formatInr(bill.paidAmount)}")
                    if (bill.bakiAmount > 0.005) {
                        append("  |  Baki Added: ${CurrencyAndWeightUtils.formatInr(bill.bakiAmount)}")
                    }
                }
                val payH = NativePdfPrintHelper.measureTextBlockHeight(paySummary, widthInt - 8, subPaint)
                ensureSpace(payH + 6f)
                y += NativePdfPrintHelper.drawTextBlock(canvas, paySummary, leftX + 6f, y, widthInt - 8, subPaint) + 5f
                canvas.drawLine(leftX, y, rightX, y, thinBorderPaint)
                y += 5f
            }
        }

        // Section 2: Baki & Jama Ledger
        y += 4f
        ensureSpace(22f)
        y += NativePdfPrintHelper.drawTextBlock(canvas, "2. BAKI & JAMA LEDGER", leftX, y, widthInt, boldPaint) + 4f

        if (entries.isEmpty()) {
            ensureSpace(16f)
            NativePdfPrintHelper.drawTextBlock(canvas, "No Baki/Jama transactions recorded yet.", leftX + 4f, y, widthInt, bodyPaint)
        } else {
            entries.forEach { entry ->
                val dt = CurrencyAndWeightUtils.formatDateTime(
                    entry.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                )
                val isJama = entry.type == KhataType.JAMA.name
                val label = "$dt | ${entry.type} (${entry.paymentMode})" +
                    if (entry.note.isNotBlank()) " — ${entry.note}" else ""
                val h = NativePdfPrintHelper.measureTextBlockHeight(label, itemColW, bodyPaint)
                ensureSpace(h + 8f)
                NativePdfPrintHelper.drawTextBlock(canvas, label, leftX + 4f, y, itemColW, bodyPaint)
                val amtText = (if (isJama) "- " else "+ ") + CurrencyAndWeightUtils.formatInr(entry.amount)
                canvas.drawText(amtText, rightX - 4f, y + baseFont, if (isJama) greenAmtPaint else redAmtPaint)
                y += h + 4f
                canvas.drawLine(leftX, y, rightX, y, thinBorderPaint)
                y += 4f
            }
        }

        drawPageBorderAndFooter(pageNumber)
        pdf.finishPage(page)
    }

    fun shareCustomerKhataPdf(
        context: Context,
        customer: Customer,
        bills: List<Bill>,
        entries: List<KhataEntry>,
        shopProfile: ShopProfile?,
        preferWhatsApp: Boolean = true
    ): Boolean {
        val pdfFile = generateCustomerKhataPdf(context, customer, bills, entries, shopProfile)
        if (pdfFile == null) {
            shareCustomerKhataTextOnWhatsApp(context, customer, bills, entries, shopProfile)
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shopName = resolvedShopName(shopProfile)
        val summaryCaption = buildString {
            append("*$shopName* - Khata PDF Statement for *${customer.name}*")
            if (customer.bakiBalance > 0.01) {
                append("\nBaki Due: ${CurrencyAndWeightUtils.formatInr(customer.bakiBalance)}")
            }
        }

        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "$shopName - ${customer.name} Khata")
            putExtra(Intent.EXTRA_TEXT, summaryCaption)
            clipData = ClipData.newRawUri("Khata Statement PDF", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (preferWhatsApp) {
            for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
                val waIntent = Intent(baseIntent).apply { setPackage(pkg) }
                try {
                    context.startActivity(waIntent)
                    return true
                } catch (_: ActivityNotFoundException) {
                    // Try next package or chooser
                }
            }
        }

        return try {
            context.startActivity(Intent.createChooser(baseIntent, "Share Khata PDF"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareCustomerKhataTextOnWhatsApp(
        context: Context,
        customer: Customer,
        bills: List<Bill>,
        entries: List<KhataEntry>,
        shopProfile: ShopProfile?
    ) {
        val message = buildCustomerKhataText(customer, bills, entries, shopProfile)
        val rawDigits = customer.phone.filter { it.isDigit() }
        val normalizedPhone = when {
            rawDigits.length == 10 -> "91$rawDigits"
            rawDigits.length > 10 -> rawDigits
            else -> ""
        }

        if (normalizedPhone.isNotBlank()) {
            val uri = Uri.parse("https://wa.me/$normalizedPhone?text=${Uri.encode(message)}")
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                return
            } catch (_: ActivityNotFoundException) {
                // Fallback below
            }
        }

        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                setPackage(pkg)
            }
            try {
                context.startActivity(send)
                return
            } catch (_: ActivityNotFoundException) {
                // Try next
            }
        }

        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(fallback, "Share Khata Statement"))
    }
}

package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import com.example.model.Bill
import com.example.viewmodel.SalesReportData
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.roundToInt

object NativePdfPrintHelper {

    fun print(
        context: Context,
        jobName: String,
        size: BillPrintSize,
        drawPdf: (pdf: PdfDocument, pageW: Int, pageH: Int) -> Unit
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val mediaSize = when (size) {
            BillPrintSize.A4 -> PrintAttributes.MediaSize.ISO_A4
            BillPrintSize.A5 -> PrintAttributes.MediaSize.ISO_A5
            BillPrintSize.THERMAL_58MM, BillPrintSize.THERMAL_80MM ->
                PrintAttributes.MediaSize("ROLL_${size.label}", size.label, size.widthMils, size.heightMils)
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        val adapter = object : PrintDocumentAdapter() {
            private var renderedBytes: ByteArray? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val pageW = ((newAttributes.mediaSize?.widthMils ?: size.widthMils) * 72f / 1000f)
                    .roundToInt().coerceAtLeast(140)
                val pageH = ((newAttributes.mediaSize?.heightMils ?: size.heightMils) * 72f / 1000f)
                    .roundToInt().coerceAtLeast(220)

                val pdf = PdfDocument()
                try {
                    drawPdf(pdf, pageW, pageH)
                    val pages = pdf.pages.size.coerceAtLeast(1)
                    val baos = ByteArrayOutputStream()
                    pdf.writeTo(baos)
                    renderedBytes = baos.toByteArray()
                    val info = PrintDocumentInfo.Builder(jobName)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(pages)
                        .build()
                    callback.onLayoutFinished(info, true)
                } catch (e: Exception) {
                    renderedBytes = null
                    callback.onLayoutFailed(e.localizedMessage ?: "Failed to render PDF")
                } finally {
                    pdf.close()
                }
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                val data = renderedBytes
                if (data == null) {
                    callback.onWriteFailed("PDF content unavailable")
                    return
                }
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        out.write(data)
                        out.flush()
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage ?: "Failed to write PDF")
                }
            }

            override fun onFinish() {
                renderedBytes = null
            }
        }

        printManager.print(jobName, adapter, attrs)
    }

    fun drawTextBlock(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        paint: TextPaint,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): Float {
        if (text.isEmpty() || maxWidth <= 8) return 0f
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth)
            .setAlignment(alignment)
            .setLineSpacing(0f, 1.12f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    fun measureTextBlockHeight(
        text: String,
        maxWidth: Int,
        paint: TextPaint,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): Float {
        if (text.isEmpty() || maxWidth <= 8) return 0f
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth)
            .setAlignment(alignment)
            .setLineSpacing(0f, 1.12f)
            .setIncludePad(false)
            .build()
        return layout.height.toFloat()
    }

    fun drawBillPdf(
        context: Context,
        pdf: PdfDocument,
        pageW: Int,
        pageH: Int,
        bill: Bill,
        shopName: String,
        shopAddress: String,
        shopMobile: String,
        gstNumber: String,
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
            BillPrintSize.THERMAL_58MM -> 7.2f
            BillPrintSize.THERMAL_80MM -> 8.6f
            BillPrintSize.A5 -> 9.5f
            BillPrintSize.A4 -> 10.5f
        }
        val contentW = (pageW - margin * 2f).coerceAtLeast(80f)
        val innerPad = if (isThermal) 6f else 10f
        val usableW = (contentW - innerPad * 2f).coerceAtLeast(60f)
        val maxY = pageH - margin - 14f

        val outerBorder = Paint().apply {
            color = AndroidColor.parseColor("#111111")
            style = Paint.Style.STROKE
            strokeWidth = if (isThermal) 1.4f else 1.8f
        }
        val cellBorder = Paint().apply {
            color = AndroidColor.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val headerBg = Paint().apply {
            color = AndroidColor.parseColor("#F3F4F6")
            style = Paint.Style.FILL
        }
        val shopTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont + 3.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#222222")
            textSize = (baseFont - 1.1f).coerceAtLeast(6.0f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val amtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val totalBigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont + 1.4f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val totalAmtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont + 1.4f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val bakiRedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#991B1B")
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bakiRedAmtPaint = TextPaint(bakiRedPaint).apply {
            textAlign = Paint.Align.RIGHT
        }

        var pageNo = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
        var canvas = page.canvas
        var y = margin + innerPad

        fun finishCurrentPage() {
            canvas.drawRoundRect(
                RectF(margin, margin, pageW - margin, pageH - margin),
                5f,
                5f,
                outerBorder
            )
            pdf.finishPage(page)
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > maxY) {
                finishCurrentPage()
                pageNo++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
                canvas = page.canvas
                y = margin + innerPad
            }
        }

        // Logo + Shop Info Header
        val logoBmp = ShopLogoHelper.loadShopLogoBitmap(context)
        try {
            if (logoBmp != null && !logoBmp.isRecycled) {
                try {
                    val logoSz = if (size == BillPrintSize.THERMAL_58MM) 28 else 38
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

        val leftX = margin + innerPad
        val rightX = pageW - margin - innerPad
        val widthInt = usableW.roundToInt()

        y += drawTextBlock(canvas, shopName, leftX, y, widthInt, shopTitlePaint, Layout.Alignment.ALIGN_CENTER) + 2f
        y += drawTextBlock(
            canvas,
            shopAddress.ifBlank { "Address not set" },
            leftX,
            y,
            widthInt,
            subPaint,
            Layout.Alignment.ALIGN_CENTER
        ) + 1f
        y += drawTextBlock(
            canvas,
            "Mob: ${shopMobile.ifBlank { "Not set" }}",
            leftX,
            y,
            widthInt,
            subPaint,
            Layout.Alignment.ALIGN_CENTER
        ) + 2f
        if (bill.gstEnabled && gstNumber.isNotBlank()) {
            y += drawTextBlock(canvas, "GSTIN: $gstNumber", leftX, y, widthInt, subPaint, Layout.Alignment.ALIGN_CENTER) + 2f
        }

        y += 3f
        val dateText = CurrencyAndWeightUtils.formatDateTime(
            bill.createdAt?.toDate()?.time ?: System.currentTimeMillis()
        )
        val metaText = "Bill: ${bill.billNumber} | $dateText\nCustomer: ${bill.customerName.ifBlank { "Walk-in" }}" +
            if (bill.customerPhone.isNotBlank()) " (${bill.customerPhone})" else ""
        val metaH = measureTextBlockHeight(metaText, (usableW - 8f).roundToInt(), subPaint) + 8f
        canvas.drawRoundRect(RectF(leftX, y, rightX, y + metaH), 3f, 3f, cellBorder)
        drawTextBlock(canvas, metaText, leftX + 4f, y + 4f, (usableW - 8f).roundToInt(), subPaint)
        y += metaH + 5f

        // Table Header
        val hdrH = baseFont + 8f
        ensureSpace(hdrH + 16f)
        canvas.drawRect(leftX, y, rightX, y + hdrH, headerBg)
        canvas.drawRect(leftX, y, rightX, y + hdrH, cellBorder)
        canvas.drawText("ITEM", leftX + 4f, y + hdrH - 4f, boldPaint)
        canvas.drawText("AMOUNT", rightX - 4f, y + hdrH - 4f, amtPaint)
        y += hdrH

        val amtColW = (usableW * 0.30f).coerceAtLeast(46f)
        val nameColW = (usableW - amtColW - 18f).roundToInt().coerceAtLeast(40)

        bill.items.forEach { item ->
            val visual = ProductIconHelper.resolve(item)
            val titleH = measureTextBlockHeight(item.productName, nameColW, boldPaint)
            val subText = "${item.unitLabel} × ${CurrencyAndWeightUtils.formatInr(item.unitPrice)}"
            val subH = measureTextBlockHeight(subText, nameColW, subPaint)
            val rowH = (titleH + subH + 7f).coerceAtLeast(baseFont * 2.1f)

            ensureSpace(rowH + 4f)
            canvas.drawRect(leftX, y, rightX, y + rowH, cellBorder)

            // Category dot badge
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = visual.tint.toArgb()
                style = Paint.Style.FILL
            }
            val dotRadius = if (isThermal) 3.2f else 4f
            canvas.drawCircle(leftX + 7f, y + 5f + titleH / 2f, dotRadius, badgePaint)

            drawTextBlock(canvas, item.productName, leftX + 14f, y + 3f, nameColW, boldPaint)
            drawTextBlock(canvas, subText, leftX + 14f, y + 4f + titleH, nameColW, subPaint)
            canvas.drawText(
                CurrencyAndWeightUtils.formatInr(item.lineTotal),
                rightX - 4f,
                y + 4f + baseFont,
                amtPaint
            )
            y += rowH
        }

        y += 4f
        fun drawTotalRow(label: String, value: String, shaded: Boolean = false, big: Boolean = false, isBaki: Boolean = false) {
            val lp = when {
                isBaki -> bakiRedPaint
                big -> totalBigPaint
                else -> boldPaint
            }
            val rp = when {
                isBaki -> bakiRedAmtPaint
                big -> totalAmtPaint
                else -> amtPaint
            }
            val h = lp.textSize + 8f
            ensureSpace(h + 2f)
            if (shaded) {
                canvas.drawRect(leftX, y, rightX, y + h, headerBg)
            }
            canvas.drawRect(leftX, y, rightX, y + h, cellBorder)
            canvas.drawText(label, leftX + 4f, y + h - 4f, lp)
            canvas.drawText(value, rightX - 4f, y + h - 4f, rp)
            y += h
        }

        drawTotalRow("Subtotal", CurrencyAndWeightUtils.formatInr(bill.subtotal))
        if (bill.specialDiscountAmount > 0.0) {
            drawTotalRow("Special Disc (${bill.specialDiscountPercent.toInt()}%)", "-${CurrencyAndWeightUtils.formatInr(bill.specialDiscountAmount)}")
        }
        if (bill.discountAmount > 0.0) {
            drawTotalRow("Bill Discount", "-${CurrencyAndWeightUtils.formatInr(bill.discountAmount)}")
        }
        if (bill.gstEnabled && bill.gstAmount > 0.0) {
            val pctText = if (bill.gstPercent % 1.0 == 0.0) bill.gstPercent.toInt().toString() else bill.gstPercent.toString()
            drawTotalRow("GST ($pctText%)", "+${CurrencyAndWeightUtils.formatInr(bill.gstAmount)}")
        }
        drawTotalRow("Net Total", CurrencyAndWeightUtils.formatInr(bill.totalAmount), shaded = true, big = true)
        drawTotalRow("Paid (${bill.paymentMode})", CurrencyAndWeightUtils.formatInr(bill.paidAmount))
        if (bill.bakiAmount > 0.0) {
            drawTotalRow("Baki Due", CurrencyAndWeightUtils.formatInr(bill.bakiAmount), isBaki = true)
        }

        ensureSpace(18f)
        y += 6f
        drawTextBlock(canvas, "Thank you! Visit Again", leftX, y, widthInt, subPaint, Layout.Alignment.ALIGN_CENTER)

        finishCurrentPage()
    }

    fun drawReportPdf(
        context: Context,
        pdf: PdfDocument,
        pageW: Int,
        pageH: Int,
        reportData: SalesReportData,
        shopName: String,
        shopAddress: String,
        shopMobile: String,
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
        val maxY = pageH - margin - 14f

        val outerBorder = Paint().apply {
            color = AndroidColor.parseColor("#111111")
            style = Paint.Style.STROKE
            strokeWidth = if (isThermal) 1.4f else 1.8f
        }
        val cellBorder = Paint().apply {
            color = AndroidColor.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val headerBg = Paint().apply {
            color = AndroidColor.parseColor("#F3F4F6")
            style = Paint.Style.FILL
        }
        val darkBannerPaint = Paint().apply {
            color = AndroidColor.parseColor("#111111")
            style = Paint.Style.FILL
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont + 3.0f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bannerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = baseFont + 0.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = baseFont
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#222222")
            textSize = (baseFont - 1.1f).coerceAtLeast(5.8f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val amtPaint = TextPaint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        val bakiRedSubPaint = TextPaint(subPaint).apply { color = AndroidColor.parseColor("#991B1B") }

        var pageNo = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
        var canvas = page.canvas
        var y = margin + innerPad

        fun finishCurrentPage() {
            canvas.drawRoundRect(
                RectF(margin, margin, pageW - margin, pageH - margin),
                5f,
                5f,
                outerBorder
            )
            pdf.finishPage(page)
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > maxY) {
                finishCurrentPage()
                pageNo++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
                canvas = page.canvas
                y = margin + innerPad
            }
        }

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

        y += drawTextBlock(canvas, shopName, leftX, y, widthInt, titlePaint, Layout.Alignment.ALIGN_CENTER) + 2f
        y += drawTextBlock(canvas, shopAddress.ifBlank { "Address not set" }, leftX, y, widthInt, subPaint, Layout.Alignment.ALIGN_CENTER) + 1f
        y += drawTextBlock(canvas, "Mob: ${shopMobile.ifBlank { "Not set" }}", leftX, y, widthInt, subPaint, Layout.Alignment.ALIGN_CENTER) + 4f

        val bannerH = baseFont + 10f
        canvas.drawRoundRect(RectF(leftX, y, rightX, y + bannerH), 3f, 3f, darkBannerPaint)
        drawTextBlock(
            canvas,
            "${reportData.period.label.uppercase(Locale.US)} SALES & BILL REPORT",
            leftX + 4f,
            y + 4f,
            (usableW - 8f).roundToInt(),
            bannerTextPaint,
            Layout.Alignment.ALIGN_CENTER
        )
        y += bannerH + 3f
        y += drawTextBlock(
            canvas,
            "Generated: ${CurrencyAndWeightUtils.formatDateTime(System.currentTimeMillis())}",
            leftX,
            y,
            widthInt,
            subPaint,
            Layout.Alignment.ALIGN_CENTER
        ) + 6f

        fun drawKeyValueRow(label: String, value: String, shaded: Boolean = false) {
            val h = boldPaint.textSize + 8f
            ensureSpace(h + 2f)
            if (shaded) canvas.drawRect(leftX, y, rightX, y + h, headerBg)
            canvas.drawRect(leftX, y, rightX, y + h, cellBorder)
            canvas.drawText(label, leftX + 4f, y + h - 4f, boldPaint)
            canvas.drawText(value, rightX - 4f, y + h - 4f, amtPaint)
            y += h
        }

        fun drawSectionHeader(title: String) {
            ensureSpace(22f)
            y += 4f
            y += drawTextBlock(canvas, title.uppercase(Locale.US), leftX, y, widthInt, boldPaint) + 3f
        }

        drawSectionHeader("Summary")
        drawKeyValueRow("Total Sales (${reportData.billCount} Bills)", CurrencyAndWeightUtils.formatInr(reportData.totalSales), shaded = true)
        drawKeyValueRow("Estimated Profit", CurrencyAndWeightUtils.formatInr(reportData.estimatedProfit))
        drawKeyValueRow("Cash Collected", CurrencyAndWeightUtils.formatInr(reportData.cashCollected))
        drawKeyValueRow("UPI Collected", CurrencyAndWeightUtils.formatInr(reportData.upiCollected))
        drawKeyValueRow("Baki Given", CurrencyAndWeightUtils.formatInr(reportData.bakiGiven))
        drawKeyValueRow("Jama Received", CurrencyAndWeightUtils.formatInr(reportData.jamaCollected))
        drawKeyValueRow("Total Discounts", CurrencyAndWeightUtils.formatInr(reportData.totalDiscounts))

        if (reportData.buckets.isNotEmpty()) {
            drawSectionHeader("${reportData.period.label} Trend")
            reportData.buckets.forEach { bucket ->
                drawKeyValueRow(bucket.label, CurrencyAndWeightUtils.formatInr(bucket.salesAmount))
            }
        }

        if (reportData.topProducts.isNotEmpty()) {
            drawSectionHeader("Top Selling Items")
            reportData.topProducts.forEach { prod ->
                drawKeyValueRow(prod.name, CurrencyAndWeightUtils.formatInr(prod.revenue))
            }
        }

        drawSectionHeader("${reportData.period.label} Bills (${reportData.periodBills.size})")
        if (reportData.periodBills.isEmpty()) {
            ensureSpace(16f)
            drawTextBlock(canvas, "No bills in this period.", leftX + 2f, y, widthInt, subPaint)
        } else {
            val colW = (usableW * 0.65f).roundToInt().coerceAtLeast(45)
            reportData.periodBills.forEach { b ->
                val dt = CurrencyAndWeightUtils.formatShortDate(b.createdAt?.toDate()?.time ?: System.currentTimeMillis())
                val title = "${b.billNumber} • ${b.customerName.ifBlank { "Walk-in" }} ($dt)"
                val modeLine = b.paymentMode + if (b.bakiAmount > 0.0) " | Baki ${CurrencyAndWeightUtils.formatCompactInr(b.bakiAmount)}" else ""
                val h1 = measureTextBlockHeight(title, colW, boldPaint)
                val h2 = measureTextBlockHeight(modeLine, colW, subPaint)
                val rowH = (h1 + h2 + 7f).coerceAtLeast(baseFont * 2.1f)

                ensureSpace(rowH + 3f)
                canvas.drawRect(leftX, y, rightX, y + rowH, cellBorder)
                drawTextBlock(canvas, title, leftX + 4f, y + 3f, colW, boldPaint)
                drawTextBlock(
                    canvas,
                    modeLine,
                    leftX + 4f,
                    y + 4f + h1,
                    colW,
                    if (b.bakiAmount > 0.0) bakiRedSubPaint else subPaint
                )
                canvas.drawText(
                    CurrencyAndWeightUtils.formatInr(b.totalAmount),
                    rightX - 4f,
                    y + 4f + baseFont,
                    amtPaint
                )
                y += rowH
            }
        }

        finishCurrentPage()
    }
}

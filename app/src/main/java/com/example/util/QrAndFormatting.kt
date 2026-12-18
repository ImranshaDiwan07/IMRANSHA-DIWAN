package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.model.Bill
import com.example.model.BillLineItem
import com.example.model.PricingType
import com.example.model.Product
import com.example.model.ShopProfile
import com.example.viewmodel.SalesReportData
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object CurrencyAndWeightUtils {

    private val indiaLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()
    private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(indiaLocale).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }

    fun formatInr(amount: Double): String {
        val rounded = (amount * 100.0).roundToLong() / 100.0
        return currencyFormat.format(rounded)
    }

    fun formatCompactInr(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            "₹${amount.roundToLong()}"
        } else {
            formatInr(amount)
        }
    }

    fun formatWeightFromKg(kg: Double): String {
        val grams = (kg * 1000.0).roundToInt()
        return when {
            grams <= 0 -> "0 g"
            grams < 1000 -> "$grams g"
            grams % 1000 == 0 -> "${grams / 1000} kg"
            else -> String.format(Locale.US, "%.3f kg (%d g)", kg, grams).replace(Regex("0+ kg"), " kg")
        }
    }

    fun formatShortWeight(kg: Double): String {
        val grams = (kg * 1000.0).roundToInt()
        return if (grams < 1000) "$grams g"
        else String.format(Locale.US, "%.2f kg", kg).trimEnd('0').trimEnd('.')
    }

    fun gramsToRupees(grams: Double, pricePerKg: Double): Double {
        if (grams <= 0.0 || pricePerKg <= 0.0) return 0.0
        return ((grams / 1000.0) * pricePerKg * 100.0).roundToLong() / 100.0
    }

    fun rupeesToGrams(rupees: Double, pricePerKg: Double): Double {
        if (rupees <= 0.0 || pricePerKg <= 0.0) return 0.0
        return ((rupees / pricePerKg) * 1000.0).roundToInt().toDouble()
    }

    fun kgToRupees(kg: Double, pricePerKg: Double): Double {
        if (kg <= 0.0 || pricePerKg <= 0.0) return 0.0
        return (kg * pricePerKg * 100.0).roundToLong() / 100.0
    }

    fun rupeesToKg(rupees: Double, pricePerKg: Double): Double {
        if (rupees <= 0.0 || pricePerKg <= 0.0) return 0.0
        return ((rupees / pricePerKg) * 1000.0).roundToLong() / 1000.0
    }

    fun formatPerGramRate(pricePerKg: Double): String {
        val perGram = pricePerKg / 1000.0
        if (perGram <= 0.0) return "₹0.00"
        if (perGram >= 1.0) return formatInr(perGram)
        val rounded3 = (perGram * 1000.0).roundToLong() / 1000.0
        val hasThirdDecimal = ((rounded3 * 1000.0).roundToLong() % 10L) != 0L
        return if (hasThirdDecimal) {
            "₹" + String.format(Locale.US, "%.3f", rounded3)
        } else {
            "₹" + String.format(Locale.US, "%.2f", rounded3)
        }
    }

    fun formatPer100gRate(pricePerKg: Double): String {
        if (pricePerKg <= 0.0) return "₹0.00"
        return formatInr(pricePerKg / 10.0)
    }

    fun formatDateTime(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun formatShortDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }
}

object ShopLogoHelper {
    private const val LOGO_FILE_NAME = "shop_logo.png"

    private fun logoFile(context: Context): File = File(context.applicationContext.filesDir, LOGO_FILE_NAME)

    fun hasCustomLogo(context: Context): Boolean = logoFile(context).exists()

    fun clearCustomLogo(context: Context) {
        val file = logoFile(context)
        if (file.exists()) file.delete()
    }

    fun saveCustomLogoFromUri(context: Context, uri: Uri): Boolean {
        return try {
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return false
            val side = min(decoded.width, decoded.height)
            val x = (decoded.width - side) / 2
            val y = (decoded.height - side) / 2
            val square = Bitmap.createBitmap(decoded, x, y, side, side)
            val scaled = Bitmap.createScaledBitmap(square, 192, 192, true)
            FileOutputStream(logoFile(context)).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (square != decoded) square.recycle()
            if (scaled != square) scaled.recycle()
            decoded.recycle()
            true
        } catch (_: Exception) {
            false
        }
    }

    fun loadShopLogoBitmap(context: Context): Bitmap? {
        return try {
            val custom = logoFile(context)
            if (custom.exists()) {
                BitmapFactory.decodeFile(custom.absolutePath)
            } else {
                BitmapFactory.decodeResource(context.resources, R.drawable.ic_diwan_kirana_logo)
            }
        } catch (_: Exception) {
            null
        }
    }
}

object UpiQrGenerator {
    fun buildUpiUri(
        upiId: String,
        shopName: String,
        amount: Double,
        billNumber: String
    ): String {
        val cleanUpi = upiId.trim().ifBlank { "dukan@upi" }
        val cleanName = shopName.trim().ifBlank { "Diwan Kirana Store" }
        val formattedAmount = String.format(Locale.US, "%.2f", amount.coerceAtLeast(0.0))
        return Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", cleanUpi)
            .appendQueryParameter("pn", cleanName)
            .appendQueryParameter("am", formattedAmount)
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("tn", "Bill $billNumber")
            .build()
            .toString()
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        return try {
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bitmap.setPixel(x, y, if (matrix[x, y]) AndroidColor.parseColor("#0F4C3A") else AndroidColor.WHITE)
                }
            }
            bitmap
        } catch (_: Exception) {
            null
        }
    }
}

enum class BillPrintSize(
    val label: String,
    val subtitle: String,
    val widthMils: Int,
    val heightMils: Int,
    val cssWidth: String,
    val fontSizePx: Int
) {
    THERMAL_58MM("58mm", "2-inch Thermal", 2283, 8000, "52mm", 10),
    THERMAL_80MM("80mm", "3-inch Thermal", 3150, 9000, "72mm", 12),
    A5("A5", "Half Page", 5830, 8270, "136mm", 13),
    A4("A4", "Full Invoice", 8270, 11690, "190mm", 14)
}

object BillPrintAndShareHelper {

    fun buildWhatsAppReceiptText(
        bill: Bill,
        shopName: String,
        shopAddress: String,
        shopMobile: String,
        gstNumber: String = ""
    ): String = buildString {
        appendLine("*$shopName*")
        appendLine("Address: ${shopAddress.ifBlank { "Update in Shop Profile" }}")
        appendLine("Mob: ${shopMobile.ifBlank { "Update in Shop Profile" }}")
        if (bill.gstEnabled && gstNumber.isNotBlank()) {
            appendLine("GSTIN: $gstNumber")
        }
        appendLine("------------------------")
        appendLine("*Bill:* ${bill.billNumber}")
        appendLine("*Date:* ${CurrencyAndWeightUtils.formatDateTime(bill.createdAt?.toDate()?.time ?: System.currentTimeMillis())}")
        if (bill.customerName.isNotBlank()) appendLine("*Customer:* ${bill.customerName}")
        appendLine("------------------------")
        bill.items.forEach { item ->
            appendLine("• *${item.productName}* (${item.unitLabel}) = *${CurrencyAndWeightUtils.formatInr(item.lineTotal)}*")
        }
        appendLine("------------------------")
        appendLine("Subtotal: ${CurrencyAndWeightUtils.formatInr(bill.subtotal)}")
        if (bill.specialDiscountAmount > 0) {
            appendLine("Special Disc (${bill.specialDiscountPercent.toInt()}%): -${CurrencyAndWeightUtils.formatInr(bill.specialDiscountAmount)}")
        }
        if (bill.discountAmount > 0) {
            appendLine("Discount: -${CurrencyAndWeightUtils.formatInr(bill.discountAmount)}")
        }
        if (bill.gstEnabled && bill.gstAmount > 0) {
            val pctText = if (bill.gstPercent % 1.0 == 0.0) bill.gstPercent.toInt().toString() else bill.gstPercent.toString()
            appendLine("GST ($pctText%): +${CurrencyAndWeightUtils.formatInr(bill.gstAmount)}")
        }
        appendLine("*Payable Total: ${CurrencyAndWeightUtils.formatInr(bill.totalAmount)}*")
        appendLine("Paid (${bill.paymentMode}): ${CurrencyAndWeightUtils.formatInr(bill.paidAmount)}")
        if (bill.bakiAmount > 0) {
            appendLine("*Baki Due: ${CurrencyAndWeightUtils.formatInr(bill.bakiAmount)}*")
        }
        appendLine("Thank you for shopping with us!")
    }

    fun shareBillOnWhatsApp(
        context: Context,
        bill: Bill,
        shopProfile: ShopProfile?
    ) {
        val shopName = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"
        val shopAddress = shopProfile?.address.orEmpty()
        val shopMobile = shopProfile?.mobile.orEmpty()
        val gstNumber = shopProfile?.gstNumber.orEmpty()
        val message = buildWhatsAppReceiptText(bill, shopName, shopAddress, shopMobile, gstNumber)

        val rawDigits = bill.customerPhone.filter { it.isDigit() }
        val normalizedPhone = when {
            rawDigits.length == 10 -> "91$rawDigits"
            rawDigits.length > 10 -> rawDigits
            else -> ""
        }

        if (normalizedPhone.isNotBlank()) {
            val uri = Uri.parse("https://wa.me/$normalizedPhone?text=${Uri.encode(message)}")
            val directIntent = Intent(Intent.ACTION_VIEW, uri)
            try {
                context.startActivity(directIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // Fallback below
            }
        }

        val whatsappSend = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(whatsappSend)
        } catch (_: ActivityNotFoundException) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(fallback, "Share Bill via WhatsApp"))
        }
    }

    fun shareBillGeneric(
        context: Context,
        bill: Bill,
        shopProfile: ShopProfile?
    ) {
        val shopName = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"
        val message = buildWhatsAppReceiptText(
            bill,
            shopName,
            shopProfile?.address.orEmpty(),
            shopProfile?.mobile.orEmpty(),
            shopProfile?.gstNumber.orEmpty()
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(intent, "Share Bill Receipt"))
    }

    fun printBill(
        context: Context,
        bill: Bill,
        shopProfile: ShopProfile?,
        size: BillPrintSize
    ) {
        val shopName = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"
        val shopAddress = shopProfile?.address.orEmpty()
        val shopMobile = shopProfile?.mobile.orEmpty()
        val gstNumber = shopProfile?.gstNumber.orEmpty()
        NativePdfPrintHelper.print(
            context = context,
            jobName = "DiwanKiranaStore_${bill.billNumber}_${size.label}",
            size = size
        ) { pdf, pageW, pageH ->
            NativePdfPrintHelper.drawBillPdf(
                context = context,
                pdf = pdf,
                pageW = pageW,
                pageH = pageH,
                bill = bill,
                shopName = shopName,
                shopAddress = shopAddress,
                shopMobile = shopMobile,
                gstNumber = gstNumber,
                size = size
            )
        }
    }

    fun buildReportWhatsAppText(
        reportData: SalesReportData,
        shopProfile: ShopProfile?
    ): String = buildString {
        val shopName = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"
        val shopAddress = shopProfile?.address.orEmpty()
        val shopMobile = shopProfile?.mobile.orEmpty()
        appendLine("*$shopName*")
        if (shopAddress.isNotBlank()) appendLine("Address: $shopAddress")
        if (shopMobile.isNotBlank()) appendLine("Mob: $shopMobile")
        appendLine("========================")
        appendLine("*${reportData.period.label.uppercase(Locale.US)} BILL & SALES REPORT*")
        appendLine("Generated: ${CurrencyAndWeightUtils.formatDateTime(System.currentTimeMillis())}")
        appendLine("------------------------")
        appendLine("*Total Sales:* ${CurrencyAndWeightUtils.formatInr(reportData.totalSales)}")
        appendLine("*Total Bills:* ${reportData.billCount}")
        appendLine("*Est. Profit:* ${CurrencyAndWeightUtils.formatInr(reportData.estimatedProfit)}")
        appendLine("Cash: ${CurrencyAndWeightUtils.formatInr(reportData.cashCollected)}")
        appendLine("UPI: ${CurrencyAndWeightUtils.formatInr(reportData.upiCollected)}")
        appendLine("Baki Given: ${CurrencyAndWeightUtils.formatInr(reportData.bakiGiven)}")
        appendLine("Jama Received: ${CurrencyAndWeightUtils.formatInr(reportData.jamaCollected)}")
        appendLine("Discounts: ${CurrencyAndWeightUtils.formatInr(reportData.totalDiscounts)}")
        if (reportData.buckets.isNotEmpty()) {
            appendLine("------------------------")
            appendLine("*${reportData.period.label} Breakdown:*")
            reportData.buckets.forEach { bucket ->
                appendLine("• ${bucket.label}: ${CurrencyAndWeightUtils.formatInr(bucket.salesAmount)}")
            }
        }
        if (reportData.topProducts.isNotEmpty()) {
            appendLine("------------------------")
            appendLine("*Top Selling Items:*")
            reportData.topProducts.forEach { prod ->
                appendLine("• ${prod.name}: ${CurrencyAndWeightUtils.formatInr(prod.revenue)}")
            }
        }
        if (reportData.periodBills.isNotEmpty()) {
            appendLine("------------------------")
            appendLine("*Bills (${reportData.periodBills.size}):*")
            reportData.periodBills.take(30).forEach { bill ->
                val bakiNote = if (bill.bakiAmount > 0.0) " | Baki: ${CurrencyAndWeightUtils.formatCompactInr(bill.bakiAmount)}" else ""
                appendLine("• ${bill.billNumber} | ${bill.customerName.ifBlank { "Walk-in" }} | ${CurrencyAndWeightUtils.formatInr(bill.totalAmount)} (${bill.paymentMode})$bakiNote")
            }
        }
        appendLine("========================")
    }

    fun shareReportOnWhatsApp(
        context: Context,
        reportData: SalesReportData,
        shopProfile: ShopProfile?
    ) {
        val message = buildReportWhatsAppText(reportData, shopProfile)
        val whatsappSend = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(whatsappSend)
        } catch (_: ActivityNotFoundException) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(fallback, "Share ${reportData.period.label} Report on WhatsApp"))
        }
    }

    fun shareReportGeneric(
        context: Context,
        reportData: SalesReportData,
        shopProfile: ShopProfile?
    ) {
        val message = buildReportWhatsAppText(reportData, shopProfile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(intent, "Share ${reportData.period.label} Report"))
    }

    fun printReport(
        context: Context,
        reportData: SalesReportData,
        shopProfile: ShopProfile?,
        size: BillPrintSize
    ) {
        val shopName = shopProfile?.shopName?.ifBlank { "Diwan Kirana Store" } ?: "Diwan Kirana Store"
        val shopAddress = shopProfile?.address.orEmpty()
        val shopMobile = shopProfile?.mobile.orEmpty()
        NativePdfPrintHelper.print(
            context = context,
            jobName = "DiwanKiranaStore_${reportData.period.label}_Report_${size.label}",
            size = size
        ) { pdf, pageW, pageH ->
            NativePdfPrintHelper.drawReportPdf(
                context = context,
                pdf = pdf,
                pageW = pageW,
                pageH = pageH,
                reportData = reportData,
                shopName = shopName,
                shopAddress = shopAddress,
                shopMobile = shopMobile,
                size = size
            )
        }
    }
}

data class ProductVisual(
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

object ProductIconHelper {
    fun resolve(product: Product): ProductVisual =
        resolve(product.name, product.category, product.pricingType)

    fun resolve(item: BillLineItem): ProductVisual =
        resolve(item.productName, item.category, item.pricingType)

    fun resolve(name: String, category: String, pricingType: String): ProductVisual {
        val text = "$name $category".lowercase(Locale.ROOT)
        return when {
            text.contains("oil") || text.contains("tel") || text.contains("ghee") -> ProductVisual(
                Icons.Default.OilBarrel, Color(0xFFB45309), Color(0xFFFEF3C7)
            )
            text.contains("milk") || text.contains("doodh") || text.contains("dairy") || text.contains("paneer") || text.contains("curd") -> ProductVisual(
                Icons.Default.WaterDrop, Color(0xFF0369A1), Color(0xFFE0F2FE)
            )
            text.contains("dal") || text.contains("pulse") || text.contains("chana") || text.contains("moong") || text.contains("toor") -> ProductVisual(
                Icons.Default.Grain, Color(0xFF9A3412), Color(0xFFFFEDD5)
            )
            text.contains("rice") || text.contains("chawal") || text.contains("chokha") || text.contains("atta") || text.contains("flour") || text.contains("wheat") -> ProductVisual(
                Icons.Default.RiceBowl, Color(0xFF0F4C3A), Color(0xFFD1FAE5)
            )
            text.contains("chini") || text.contains("sugar") || text.contains("salt") || text.contains("namak") || text.contains("mithu") -> ProductVisual(
                Icons.Default.Scale, Color(0xFF4338CA), Color(0xFFE0E7FF)
            )
            text.contains("biscuit") || text.contains("parle") || text.contains("snack") || text.contains("namkeen") || text.contains("chips") -> ProductVisual(
                Icons.Default.Cookie, Color(0xFFC2410C), Color(0xFFFFEDD5)
            )
            text.contains("bread") || text.contains("bakery") || text.contains("cake") || text.contains("toast") -> ProductVisual(
                Icons.Default.BakeryDining, Color(0xFF92400E), Color(0xFFFEF3C7)
            )
            text.contains("tea") || text.contains("chai") || text.contains("coffee") -> ProductVisual(
                Icons.Default.LocalCafe, Color(0xFF78350F), Color(0xFFFDE68A)
            )
            text.contains("drink") || text.contains("juice") || text.contains("soda") || text.contains("water") || text.contains("cola") -> ProductVisual(
                Icons.Default.LocalDrink, Color(0xFF0284C7), Color(0xFFE0F2FE)
            )
            text.contains("soap") || text.contains("detergent") || text.contains("clean") || text.contains("surf") || text.contains("wash") -> ProductVisual(
                Icons.Default.CleaningServices, Color(0xFF0F766E), Color(0xFFCCFBF1)
            )
            text.contains("spice") || text.contains("masala") || text.contains("haldi") || text.contains("mirch") -> ProductVisual(
                Icons.Default.Spa, Color(0xFFB91C1C), Color(0xFFFEE2E2)
            )
            text.contains("egg") -> ProductVisual(
                Icons.Default.Egg, Color(0xFFA16207), Color(0xFFFEF9C3)
            )
            pricingType == PricingType.WEIGHT.name -> ProductVisual(
                Icons.Default.Scale, Color(0xFF0F4C3A), Color(0xFFD1FAE5)
            )
            text.contains("packaged") -> ProductVisual(
                Icons.Default.Inventory2, Color(0xFF1E40AF), Color(0xFFDBEAFE)
            )
            else -> ProductVisual(
                Icons.Default.LocalGroceryStore, Color(0xFF0F4C3A), Color(0xFFDCEFE6)
            )
        }
    }
}

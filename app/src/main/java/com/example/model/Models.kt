package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PricingType {
    UNIT,
    WEIGHT;

    companion object {
        fun safeValueOf(raw: String?): PricingType =
            entries.firstOrNull { it.name == raw } ?: UNIT
    }
}

enum class DiscountType {
    FLAT,
    PERCENT;

    companion object {
        fun safeValueOf(raw: String?): DiscountType =
            entries.firstOrNull { it.name == raw } ?: FLAT
    }
}

enum class PaymentMode {
    CASH,
    UPI,
    BAKI,
    SPLIT;

    companion object {
        fun safeValueOf(raw: String?): PaymentMode =
            entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class SubscriptionStatus {
    TRIAL,
    ACTIVE,
    EXPIRED;

    companion object {
        fun safeValueOf(raw: String?): SubscriptionStatus =
            entries.firstOrNull { it.name == raw } ?: TRIAL
    }
}

enum class SubscriptionPlan(val title: String, val priceInr: Int, val durationDays: Int) {
    FREE_TRIAL("30-Day Free Trial", 0, 30),
    MONTHLY_199("Monthly Pro", 199, 30),
    YEARLY_1499("Yearly Pro", 1499, 365);

    companion object {
        fun safeValueOf(raw: String?): SubscriptionPlan =
            entries.firstOrNull { it.name == raw } ?: FREE_TRIAL
    }
}

enum class KhataType {
    BAKI,
    JAMA;

    companion object {
        fun safeValueOf(raw: String?): KhataType =
            entries.firstOrNull { it.name == raw } ?: BAKI
    }
}

@Keep
@IgnoreExtraProperties
data class ShopProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val shopName: String = "",
    val address: String = "",
    val mobile: String = "",
    val upiId: String = "",
    val gstNumber: String = "",
    val defaultGstPercent: Double = 5.0,
    val trialStartMs: Long = 0L,
    val subscriptionStatus: String = SubscriptionStatus.TRIAL.name,
    val subscriptionPlan: String = SubscriptionPlan.FREE_TRIAL.name,
    val subscriptionValidUntilMs: Long = 0L,
    val billCounter: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveStatus(nowMs: Long = System.currentTimeMillis()): SubscriptionStatus {
        val status = SubscriptionStatus.safeValueOf(subscriptionStatus)
        return when {
            status == SubscriptionStatus.ACTIVE && subscriptionValidUntilMs > nowMs -> SubscriptionStatus.ACTIVE
            status == SubscriptionStatus.TRIAL && subscriptionValidUntilMs > nowMs -> SubscriptionStatus.TRIAL
            else -> SubscriptionStatus.EXPIRED
        }
    }

    fun remainingDays(nowMs: Long = System.currentTimeMillis()): Int {
        val diff = subscriptionValidUntilMs - nowMs
        if (diff <= 0L) return 0
        return ((diff + 86_399_999L) / 86_400_000L).toInt()
    }
}

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val barcode: String = "",
    val category: String = "General",
    val pricingType: String = PricingType.UNIT.name,
    val pricePerUnit: Double = 0.0,
    val costPrice: Double = 0.0,
    val stockQuantity: Double = 0.0,
    val lowStockThreshold: Double = 5.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun pricingEnum(): PricingType = PricingType.safeValueOf(pricingType)
    fun lowStockAlert(): Boolean = stockQuantity <= lowStockThreshold
}

@Keep
@IgnoreExtraProperties
data class Customer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val specialDiscountPercent: Double = 0.0,
    val bakiBalance: Double = 0.0,
    val totalJama: Double = 0.0,
    val totalSpent: Double = 0.0,
    val visitCount: Long = 0L,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BillLineItem(
    val productId: String = "",
    val productName: String = "",
    val category: String = "",
    val pricingType: String = PricingType.UNIT.name,
    val quantity: Double = 0.0, // Pieces for UNIT, KG for WEIGHT
    val unitLabel: String = "",
    val unitPrice: Double = 0.0,
    val lineTotal: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class Bill(
    @DocumentId val id: String = "",
    val userId: String = "",
    val billNumber: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val items: List<BillLineItem> = emptyList(),
    val subtotal: Double = 0.0,
    val discountType: String = DiscountType.FLAT.name,
    val discountValue: Double = 0.0,
    val discountAmount: Double = 0.0,
    val specialDiscountPercent: Double = 0.0,
    val specialDiscountAmount: Double = 0.0,
    val gstEnabled: Boolean = false,
    val gstPercent: Double = 0.0,
    val gstAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val bakiAmount: Double = 0.0,
    val paymentMode: String = PaymentMode.CASH.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KhataEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val billId: String = "",
    val type: String = KhataType.BAKI.name,
    val amount: Double = 0.0,
    val paymentMode: String = "CASH",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ShopRepository
import com.example.model.Bill
import com.example.model.BillLineItem
import com.example.model.Customer
import com.example.model.DiscountType
import com.example.model.KhataEntry
import com.example.model.KhataType
import com.example.model.PaymentMode
import com.example.model.PricingType
import com.example.model.Product
import com.example.model.ShopProfile
import com.example.model.SubscriptionPlan
import com.example.model.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

data class CartItem(
    val product: Product,
    val quantity: Double // Pieces for UNIT, KG for WEIGHT
) {
    val lineTotal: Double
        get() = ((quantity * product.pricePerUnit) * 100.0).roundToLong() / 100.0

    val unitLabel: String
        get() = if (product.pricingEnum() == PricingType.WEIGHT) {
            val grams = (quantity * 1000.0).roundToLong()
            if (grams < 1000) "${grams}g"
            else String.format(Locale.US, "%.3f kg", quantity).trimEnd('0').trimEnd('.')
        } else {
            val qtyInt = quantity.roundToLong()
            "$qtyInt pc"
        }
}

data class BillingSummary(
    val items: List<CartItem> = emptyList(),
    val selectedCustomer: Customer? = null,
    val discountType: DiscountType = DiscountType.FLAT,
    val discountValue: Double = 0.0,
    val subtotal: Double = 0.0,
    val manualDiscountAmount: Double = 0.0,
    val specialDiscountPercent: Double = 0.0,
    val specialDiscountAmount: Double = 0.0,
    val gstEnabled: Boolean = false,
    val gstPercent: Double = 5.0,
    val gstAmount: Double = 0.0,
    val totalAmount: Double = 0.0
)

enum class ReportPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class ReportBucket(
    val label: String,
    val salesAmount: Double
)

data class ProductSalesRank(
    val name: String,
    val revenue: Double,
    val quantityLabel: String
)

data class SalesReportData(
    val period: ReportPeriod,
    val totalSales: Double,
    val billCount: Int,
    val cashCollected: Double,
    val upiCollected: Double,
    val bakiGiven: Double,
    val jamaCollected: Double,
    val totalDiscounts: Double,
    val estimatedProfit: Double,
    val buckets: List<ReportBucket>,
    val topProducts: List<ProductSalesRank>,
    val periodBills: List<Bill> = emptyList()
)

sealed interface ShopEvent {
    data class Message(val text: String) : ShopEvent
    data class UnrecognizedBarcode(val barcode: String) : ShopEvent
    data class OpenLooseCalculator(val product: Product) : ShopEvent
    data class BillCompleted(val bill: Bill) : ShopEvent
}

class ShopViewModel(
    private val repository: ShopRepository,
    val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "ShopViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val shopProfileState: StateFlow<UiState<ShopProfile?>> =
        repository.observeShopProfile(currentUserId).toUiState("shop profile")

    val productsState: StateFlow<UiState<List<Product>>> =
        repository.observeProducts(currentUserId).toUiState("products")

    val customersState: StateFlow<UiState<List<Customer>>> =
        repository.observeCustomers(currentUserId).toUiState("customers")

    val billsState: StateFlow<UiState<List<Bill>>> =
        repository.observeBills(currentUserId).toUiState("bills")

    val khataState: StateFlow<UiState<List<KhataEntry>>> =
        repository.observeKhataEntries(currentUserId).toUiState("khata")

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    private val _discountType = MutableStateFlow(DiscountType.FLAT)
    private val _discountValue = MutableStateFlow(0.0)
    private val _gstEnabled = MutableStateFlow(false)
    private val _gstPercent = MutableStateFlow(5.0)

    private data class DiscountConfig(
        val type: DiscountType,
        val value: Double,
        val gstEnabled: Boolean,
        val gstPercent: Double
    )

    val billingSummary: StateFlow<BillingSummary> = combine(
        _cartItems,
        _selectedCustomer,
        combine(_discountType, _discountValue, _gstEnabled, _gstPercent) { t, v, gstOn, gstPct ->
            DiscountConfig(t, v, gstOn, gstPct)
        }
    ) { items, customer, cfg ->
        val subtotal = ((items.sumOf { it.lineTotal }) * 100.0).roundToLong() / 100.0
        val specialPct = customer?.specialDiscountPercent?.coerceIn(0.0, 50.0) ?: 0.0
        val specialAmt = ((subtotal * specialPct / 100.0) * 100.0).roundToLong() / 100.0
        val afterSpecial = max(0.0, subtotal - specialAmt)
        val rawManualDisc = when (cfg.type) {
            DiscountType.FLAT -> cfg.value
            DiscountType.PERCENT -> afterSpecial * (cfg.value.coerceIn(0.0, 100.0) / 100.0)
        }
        val manualDisc = min(afterSpecial, ((rawManualDisc * 100.0).roundToLong() / 100.0))
        val taxableAmount = max(0.0, (((afterSpecial - manualDisc) * 100.0).roundToLong() / 100.0))
        val activeGstPct = if (cfg.gstEnabled) cfg.gstPercent.coerceIn(0.0, 50.0) else 0.0
        val gstAmt = if (cfg.gstEnabled && activeGstPct > 0.0) {
            ((taxableAmount * (activeGstPct / 100.0)) * 100.0).roundToLong() / 100.0
        } else 0.0
        val netTotal = ((taxableAmount + gstAmt) * 100.0).roundToLong() / 100.0

        BillingSummary(
            items = items,
            selectedCustomer = customer,
            discountType = cfg.type,
            discountValue = cfg.value,
            subtotal = subtotal,
            manualDiscountAmount = manualDisc,
            specialDiscountPercent = specialPct,
            specialDiscountAmount = specialAmt,
            gstEnabled = cfg.gstEnabled,
            gstPercent = cfg.gstPercent,
            gstAmount = gstAmt,
            totalAmount = netTotal
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), BillingSummary())

    private val _reportPeriod = MutableStateFlow(ReportPeriod.DAILY)
    val reportPeriod: StateFlow<ReportPeriod> = _reportPeriod.asStateFlow()

    val reportData: StateFlow<SalesReportData> = combine(
        _reportPeriod,
        billsState,
        khataState,
        productsState
    ) { period, billsUi, khataUi, productsUi ->
        val bills = (billsUi as? UiState.Success)?.data ?: emptyList()
        val khata = (khataUi as? UiState.Success)?.data ?: emptyList()
        val products = (productsUi as? UiState.Success)?.data ?: emptyList()
        computeReport(period, bills, khata, products)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        SalesReportData(ReportPeriod.DAILY, 0.0, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, emptyList(), emptyList(), emptyList())
    )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<ShopEvent>()
    val events: SharedFlow<ShopEvent> = _events.asSharedFlow()

    fun ensureInitialShopProfile(
        shopName: String,
        address: String,
        mobile: String,
        upiId: String
    ) {
        viewModelScope.launch {
            repository.ensureShopProfile(currentUserId, shopName, address, mobile, upiId)
        }
    }

    fun updateShopProfile(
        shopName: String,
        address: String,
        mobile: String,
        upiId: String,
        gstNumber: String = "",
        defaultGstPercent: Double = 5.0
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateShopProfile(
                userId = currentUserId,
                shopName = shopName,
                address = address,
                mobile = mobile,
                upiId = upiId,
                gstNumber = gstNumber,
                defaultGstPercent = defaultGstPercent
            )
            _isBusy.value = false
            if (res.isSuccess) {
                if (defaultGstPercent > 0.0) {
                    _gstPercent.value = defaultGstPercent.coerceIn(0.0, 50.0)
                }
                _events.emit(ShopEvent.Message("Shop profile updated"))
            } else {
                _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Update failed"))
            }
        }
    }

    fun activateSubscription(plan: SubscriptionPlan) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.activateSubscription(currentUserId, plan)
            _isBusy.value = false
            if (res.isSuccess) _events.emit(ShopEvent.Message("${plan.title} activated!"))
            else _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Activation failed"))
        }
    }

    fun upsertProduct(product: Product) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.upsertProduct(currentUserId, product)
            _isBusy.value = false
            if (res.isSuccess) _events.emit(ShopEvent.Message("Product saved"))
            else _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Failed to save product"))
        }
    }

    fun restockProduct(productId: String, addQty: Double) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.restockProduct(currentUserId, productId, addQty)
            _isBusy.value = false
            if (res.isSuccess) _events.emit(ShopEvent.Message("Stock updated"))
            else _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Failed to update stock"))
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            val res = repository.deleteProduct(currentUserId, productId)
            if (res.isSuccess) _events.emit(ShopEvent.Message("Product removed"))
            else _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Delete failed"))
        }
    }

    fun seedStarterCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.seedStarterKiranaProducts(currentUserId)
            _isBusy.value = false
            if (res.isSuccess) _events.emit(ShopEvent.Message("Added starter Kirana items"))
            else _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Could not add starter items"))
        }
    }

    fun upsertCustomer(customer: Customer) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.upsertCustomer(currentUserId, customer)
            _isBusy.value = false
            if (res.isSuccess) _events.emit(ShopEvent.Message("Customer saved"))
            else _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Failed to save customer"))
        }
    }

    fun recordKhata(
        customer: Customer,
        type: KhataType,
        amount: Double,
        paymentMode: String,
        note: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.recordKhataTransaction(
                userId = currentUserId,
                customerId = customer.id,
                customerName = customer.name,
                type = type,
                amount = amount,
                paymentMode = paymentMode,
                note = note
            )
            _isBusy.value = false
            if (res.isSuccess) {
                val label = if (type == KhataType.JAMA) "Jama recorded" else "Baki added"
                _events.emit(ShopEvent.Message(label))
            } else {
                _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Transaction failed"))
            }
        }
    }

    fun onBarcodeDetected(rawCode: String) {
        val code = rawCode.trim()
        if (code.isBlank()) return
        val products = (productsState.value as? UiState.Success)?.data ?: emptyList()
        val match = products.firstOrNull { it.barcode.equals(code, ignoreCase = true) }
        viewModelScope.launch {
            if (match == null) {
                _events.emit(ShopEvent.UnrecognizedBarcode(code))
            } else if (match.pricingEnum() == PricingType.WEIGHT) {
                _events.emit(ShopEvent.OpenLooseCalculator(match))
            } else {
                addUnitProductToCart(match, 1.0)
                _events.emit(ShopEvent.Message("Scanned & added ${match.name}"))
            }
        }
    }

    fun addUnitProductToCart(product: Product, addQty: Double = 1.0) {
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) {
            val existing = current[idx]
            val updatedQty = max(0.0, existing.quantity + addQty)
            if (updatedQty <= 0.0) current.removeAt(idx)
            else current[idx] = existing.copy(quantity = updatedQty, product = product)
        } else if (addQty > 0.0) {
            current.add(CartItem(product = product, quantity = addQty))
        }
        _cartItems.value = current
    }

    fun addWeightProductToCart(product: Product, kgQuantity: Double) {
        if (kgQuantity <= 0.0) return
        val roundedKg = (kgQuantity * 1000.0).roundToLong() / 1000.0
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) {
            val existing = current[idx]
            current[idx] = existing.copy(
                quantity = ((existing.quantity + roundedKg) * 1000.0).roundToLong() / 1000.0,
                product = product
            )
        } else {
            current.add(CartItem(product = product, quantity = roundedKg))
        }
        _cartItems.value = current
    }

    fun removeCartItem(productId: String) {
        _cartItems.value = _cartItems.value.filterNot { it.product.id == productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _selectedCustomer.value = null
        _discountValue.value = 0.0
        _discountType.value = DiscountType.FLAT
    }

    fun selectCustomerForBill(customer: Customer?) {
        _selectedCustomer.value = customer
    }

    fun setDiscount(type: DiscountType, value: Double) {
        _discountType.value = type
        _discountValue.value = max(0.0, value)
    }

    fun toggleGst(defaultPercentIfZero: Double = 5.0) {
        val next = !_gstEnabled.value
        _gstEnabled.value = next
        if (next && _gstPercent.value <= 0.0) {
            _gstPercent.value = if (defaultPercentIfZero > 0.0) defaultPercentIfZero else 5.0
        }
    }

    fun setGstPercent(percent: Double) {
        _gstPercent.value = percent.coerceIn(0.0, 50.0)
    }

    fun setReportPeriod(period: ReportPeriod) {
        _reportPeriod.value = period
    }

    fun finalizeBill(
        paymentMode: PaymentMode,
        paidAmount: Double,
        newCustomerToSave: Customer?
    ) {
        val summary = billingSummary.value
        if (summary.items.isEmpty()) return

        val lineItems = summary.items.map {
            BillLineItem(
                productId = it.product.id,
                productName = it.product.name,
                category = it.product.category,
                pricingType = it.product.pricingType,
                quantity = it.quantity,
                unitLabel = it.unitLabel,
                unitPrice = it.product.pricePerUnit,
                lineTotal = it.lineTotal
            )
        }

        val clampedPaid = paidAmount.coerceIn(0.0, summary.totalAmount)
        val bakiAmt = max(0.0, ((summary.totalAmount - clampedPaid) * 100.0).roundToLong() / 100.0)

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.finalizeBillAndInventory(
                userId = currentUserId,
                items = lineItems,
                subtotal = summary.subtotal,
                discountType = summary.discountType,
                discountValue = summary.discountValue,
                discountAmount = summary.manualDiscountAmount,
                specialDiscountPercent = summary.specialDiscountPercent,
                specialDiscountAmount = summary.specialDiscountAmount,
                gstEnabled = summary.gstEnabled,
                gstPercent = if (summary.gstEnabled) summary.gstPercent else 0.0,
                gstAmount = summary.gstAmount,
                totalAmount = summary.totalAmount,
                paidAmount = clampedPaid,
                bakiAmount = bakiAmt,
                paymentMode = paymentMode,
                existingCustomer = summary.selectedCustomer,
                newCustomerToSave = newCustomerToSave
            )
            _isBusy.value = false
            res.onSuccess { bill ->
                clearCart()
                _events.emit(ShopEvent.BillCompleted(bill))
            }.onFailure { err ->
                _events.emit(ShopEvent.Message(err.localizedMessage ?: "Failed to save bill"))
            }
        }
    }

    fun saveCustomerAfterBill(bill: Bill, customer: Customer) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.attachCustomerToBill(currentUserId, bill.id, customer)
            _isBusy.value = false
            if (res.isSuccess) _events.emit(ShopEvent.Message("Customer & special discount saved!"))
            else _events.emit(ShopEvent.Message(res.exceptionOrNull()?.localizedMessage ?: "Could not save customer"))
        }
    }

    private fun computeReport(
        period: ReportPeriod,
        bills: List<Bill>,
        khata: List<KhataEntry>,
        products: List<Product>
    ): SalesReportData {
        val cal = Calendar.getInstance()
        val nowMs = System.currentTimeMillis()
        val startMs = when (period) {
            ReportPeriod.DAILY -> {
                cal.timeInMillis = nowMs
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            ReportPeriod.WEEKLY -> nowMs - 6L * 24L * 60L * 60L * 1000L
            ReportPeriod.MONTHLY -> nowMs - 29L * 24L * 60L * 60L * 1000L
        }

        fun Timestamp?.ms(): Long = this?.toDate()?.time ?: nowMs

        val periodBills = bills.filter { it.createdAt.ms() >= startMs }
        val periodKhata = khata.filter { it.createdAt.ms() >= startMs }

        val productCostMap = products.associateBy({ it.id }, { it.costPrice })
        var totalCost = 0.0
        val prodRev = mutableMapOf<String, Pair<Double, Double>>() // name -> (rev, qty)

        periodBills.forEach { bill ->
            bill.items.forEach { item ->
                val unitCost = productCostMap[item.productId] ?: (item.unitPrice * 0.82)
                totalCost += unitCost * item.quantity
                val prev = prodRev[item.productName] ?: (0.0 to 0.0)
                prodRev[item.productName] = (prev.first + item.lineTotal) to (prev.second + item.quantity)
            }
        }

        val totalSales = periodBills.sumOf { it.totalAmount }
        val cashCollected = periodBills.filter { it.paymentMode == PaymentMode.CASH.name || it.paymentMode == PaymentMode.SPLIT.name }
            .sumOf { it.paidAmount }
        val upiCollected = periodBills.filter { it.paymentMode == PaymentMode.UPI.name }
            .sumOf { it.paidAmount }
        val bakiGiven = periodBills.sumOf { it.bakiAmount }
        val jamaCollected = periodKhata.filter { it.type == KhataType.JAMA.name }.sumOf { it.amount }
        val totalDiscounts = periodBills.sumOf { it.discountAmount + it.specialDiscountAmount }
        val estimatedProfit = max(0.0, totalSales - totalCost)

        val buckets = when (period) {
            ReportPeriod.DAILY -> {
                val slots = listOf("9-12", "12-15", "15-18", "18-22")
                val sums = DoubleArray(4)
                periodBills.forEach { b ->
                    val c = Calendar.getInstance().apply { timeInMillis = b.createdAt.ms() }
                    val hr = c.get(Calendar.HOUR_OF_DAY)
                    val idx = when {
                        hr < 12 -> 0
                        hr < 15 -> 1
                        hr < 18 -> 2
                        else -> 3
                    }
                    sums[idx] += b.totalAmount
                }
                slots.mapIndexed { index, label -> ReportBucket(label, sums[index]) }
            }
            ReportPeriod.WEEKLY -> {
                val list = mutableListOf<ReportBucket>()
                val dayFmt = java.text.SimpleDateFormat("EEE", Locale.getDefault())
                for (d in 6 downTo 0) {
                    val dayCal = Calendar.getInstance().apply {
                        timeInMillis = nowMs - d * 86_400_000L
                        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                    }
                    val dayStart = dayCal.timeInMillis
                    val dayEnd = dayStart + 86_400_000L
                    val sum = periodBills.filter { val t = it.createdAt.ms(); t in dayStart until dayEnd }.sumOf { it.totalAmount }
                    list.add(ReportBucket(dayFmt.format(dayCal.time), sum))
                }
                list
            }
            ReportPeriod.MONTHLY -> {
                val sums = DoubleArray(4)
                periodBills.forEach { b ->
                    val daysAgo = ((nowMs - b.createdAt.ms()) / 86_400_000L).toInt()
                    val weekIdx = (3 - (daysAgo / 7).coerceIn(0, 3))
                    sums[weekIdx] += b.totalAmount
                }
                listOf("Wk 1", "Wk 2", "Wk 3", "Wk 4").mapIndexed { i, label -> ReportBucket(label, sums[i]) }
            }
        }

        val topProducts = prodRev.entries
            .sortedByDescending { it.value.first }
            .take(5)
            .map { (name, pair) ->
                ProductSalesRank(
                    name = name,
                    revenue = pair.first,
                    quantityLabel = String.format(Locale.US, "%.1f units", pair.second).replace(".0 ", " ")
                )
            }

        return SalesReportData(
            period = period,
            totalSales = totalSales,
            billCount = periodBills.size,
            cashCollected = cashCollected,
            upiCollected = upiCollected,
            bakiGiven = bakiGiven,
            jamaCollected = jamaCollected,
            totalDiscounts = totalDiscounts,
            estimatedProfit = estimatedProfit,
            buckets = buckets,
            topProducts = topProducts,
            periodBills = periodBills
        )
    }
}

package com.example.data

import android.content.Context
import com.example.R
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
import com.example.model.SubscriptionStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.roundToLong

class ShopRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        return if (cleaned.isNotEmpty()) cleaned.take(128) else "id_${System.currentTimeMillis()}"
    }

    private fun <T> wrapSnapshotFlow(path: String, uid: String, block: () -> Flow<T>): Flow<T> = flow {
        emitAll(
            block().catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
        )
    }

    fun observeShopProfile(userId: String): Flow<ShopProfile?> {
        val path = "users/$userId/shop/profile"
        return wrapSnapshotFlow(path, userId) {
            db.collection("users").document(userId)
                .collection("shop").document("profile")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(ShopProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        }
    }

    fun observeProducts(userId: String): Flow<List<Product>> {
        val path = "users/$userId/products"
        return wrapSnapshotFlow(path, userId) {
            db.collection("users").document(userId)
                .collection("products")
                .orderBy("name", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        }
    }

    fun observeCustomers(userId: String): Flow<List<Customer>> {
        val path = "users/$userId/customers"
        return wrapSnapshotFlow(path, userId) {
            db.collection("users").document(userId)
                .collection("customers")
                .orderBy("name", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Customer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        }
    }

    fun observeBills(userId: String): Flow<List<Bill>> {
        val path = "users/$userId/bills"
        return wrapSnapshotFlow(path, userId) {
            db.collection("users").document(userId)
                .collection("bills")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Bill::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        }
    }

    fun observeKhataEntries(userId: String): Flow<List<KhataEntry>> {
        val path = "users/$userId/khata"
        return wrapSnapshotFlow(path, userId) {
            db.collection("users").document(userId)
                .collection("khata")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(KhataEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        }
    }

    suspend fun ensureShopProfile(
        userId: String,
        shopName: String,
        address: String,
        mobile: String,
        upiId: String
    ): Result<Unit> {
        val path = "users/$userId/shop/profile"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid).collection("shop").document("profile")
            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                val nowMs = System.currentTimeMillis()
                val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
                val safeShopName = shopName.trim().ifBlank { "Diwan Kirana Store" }.take(100)
                val payload = mapOf(
                    "userId" to uid,
                    "shopName" to safeShopName,
                    "address" to address.trim().take(240),
                    "mobile" to mobile.trim().take(20),
                    "upiId" to upiId.trim().take(80),
                    "gstNumber" to "",
                    "defaultGstPercent" to 5.0,
                    "trialStartMs" to nowMs,
                    "subscriptionStatus" to SubscriptionStatus.TRIAL.name,
                    "subscriptionPlan" to SubscriptionPlan.FREE_TRIAL.name,
                    "subscriptionValidUntilMs" to (nowMs + thirtyDaysMs),
                    "billCounter" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateShopProfile(
        userId: String,
        shopName: String,
        address: String,
        mobile: String,
        upiId: String,
        gstNumber: String = "",
        defaultGstPercent: Double = 5.0
    ): Result<Unit> {
        val path = "users/$userId/shop/profile"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val cleanName = shopName.trim().take(100)
            require(cleanName.isNotEmpty()) { "Shop name cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("shop").document("profile")
            docRef.update(
                mapOf(
                    "shopName" to cleanName,
                    "address" to address.trim().take(240),
                    "mobile" to mobile.trim().take(20),
                    "upiId" to upiId.trim().take(80),
                    "gstNumber" to gstNumber.trim().uppercase().take(30),
                    "defaultGstPercent" to defaultGstPercent.coerceIn(0.0, 50.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun activateSubscription(userId: String, plan: SubscriptionPlan): Result<Unit> {
        val path = "users/$userId/shop/profile"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid).collection("shop").document("profile")
            val nowMs = System.currentTimeMillis()
            val durationMs = plan.durationDays.toLong() * 24L * 60L * 60L * 1000L
            docRef.update(
                mapOf(
                    "subscriptionStatus" to SubscriptionStatus.ACTIVE.name,
                    "subscriptionPlan" to plan.name,
                    "subscriptionValidUntilMs" to (nowMs + durationMs),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProduct(userId: String, product: Product): Result<Unit> {
        val isCreate = product.id.isBlank()
        val colRef = db.collection("users").document(userId).collection("products")
        val docRef = if (isCreate) colRef.document() else colRef.document(sanitizeId(product.id))
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val cleanName = product.name.trim().take(100)
            require(cleanName.isNotEmpty()) { "Product name is required." }
            require(product.pricePerUnit >= 0.0) { "Price cannot be negative." }
            require(product.stockQuantity >= 0.0) { "Stock cannot be negative." }

            if (isCreate) {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "barcode" to product.barcode.trim().take(64),
                    "category" to product.category.trim().ifBlank { "General" }.take(40),
                    "pricingType" to PricingType.safeValueOf(product.pricingType).name,
                    "pricePerUnit" to product.pricePerUnit,
                    "costPrice" to max(0.0, product.costPrice),
                    "stockQuantity" to max(0.0, product.stockQuantity),
                    "lowStockThreshold" to max(0.0, product.lowStockThreshold),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "barcode" to product.barcode.trim().take(64),
                        "category" to product.category.trim().ifBlank { "General" }.take(40),
                        "pricingType" to PricingType.safeValueOf(product.pricingType).name,
                        "pricePerUnit" to product.pricePerUnit,
                        "costPrice" to max(0.0, product.costPrice),
                        "stockQuantity" to max(0.0, product.stockQuantity),
                        "lowStockThreshold" to max(0.0, product.lowStockThreshold),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun restockProduct(userId: String, productId: String, addQty: Double): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("products").document(sanitizeId(productId))
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(addQty > 0.0) { "Restock quantity must be positive." }
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val current = snap.getDouble("stockQuantity") ?: 0.0
                val updated = ((current + addQty) * 1000.0).roundToLong() / 1000.0
                tx.update(
                    docRef,
                    mapOf(
                        "stockQuantity" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(userId: String, productId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("products").document(sanitizeId(productId))
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun upsertCustomer(userId: String, customer: Customer): Result<String> {
        val isCreate = customer.id.isBlank()
        val colRef = db.collection("users").document(userId).collection("customers")
        val docRef = if (isCreate) colRef.document() else colRef.document(sanitizeId(customer.id))
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val cleanName = customer.name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Customer name is required." }
            val discount = customer.specialDiscountPercent.coerceIn(0.0, 50.0)
            val notesClean = customer.notes?.trim()?.take(250)?.takeIf { it.isNotEmpty() }

            if (isCreate) {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "name" to cleanName,
                    "phone" to customer.phone.trim().take(20),
                    "address" to customer.address.trim().take(200),
                    "specialDiscountPercent" to discount,
                    "bakiBalance" to max(0.0, customer.bakiBalance),
                    "totalJama" to max(0.0, customer.totalJama),
                    "totalSpent" to max(0.0, customer.totalSpent),
                    "visitCount" to max(0L, customer.visitCount),
                    "notes" to notesClean,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "name" to cleanName,
                    "phone" to customer.phone.trim().take(20),
                    "address" to customer.address.trim().take(200),
                    "specialDiscountPercent" to discount,
                    "notes" to (notesClean ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.update(updates).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomer(userId: String, customerId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("customers").document(sanitizeId(customerId))
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedStarterKiranaProducts(userId: String): Result<Unit> {
        val path = "users/$userId/products"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val col = db.collection("users").document(uid).collection("products")
            val batch = db.batch()
            val starters = listOf(
                Product(name = "Chini (Sugar)", barcode = "1001", category = "Loose Grains", pricingType = PricingType.WEIGHT.name, pricePerUnit = 48.0, costPrice = 42.0, stockQuantity = 50.0, lowStockThreshold = 10.0),
                Product(name = "Toor Dal", barcode = "1002", category = "Pulses & Dal", pricingType = PricingType.WEIGHT.name, pricePerUnit = 145.0, costPrice = 128.0, stockQuantity = 35.0, lowStockThreshold = 5.0),
                Product(name = "Basmati Rice", barcode = "1003", category = "Loose Grains", pricingType = PricingType.WEIGHT.name, pricePerUnit = 95.0, costPrice = 80.0, stockQuantity = 40.0, lowStockThreshold = 8.0),
                Product(name = "Moong Dal", barcode = "1004", category = "Pulses & Dal", pricingType = PricingType.WEIGHT.name, pricePerUnit = 130.0, costPrice = 112.0, stockQuantity = 25.0, lowStockThreshold = 5.0),
                Product(name = "Tata Salt 1kg", barcode = "8904043901015", category = "Packaged", pricingType = PricingType.UNIT.name, pricePerUnit = 28.0, costPrice = 24.0, stockQuantity = 40.0, lowStockThreshold = 8.0),
                Product(name = "Parle-G Gold", barcode = "8901719125478", category = "Snacks", pricingType = PricingType.UNIT.name, pricePerUnit = 10.0, costPrice = 8.5, stockQuantity = 60.0, lowStockThreshold = 12.0),
                Product(name = "Groundnut Oil 1L", barcode = "8901512910023", category = "Oils", pricingType = PricingType.UNIT.name, pricePerUnit = 185.0, costPrice = 165.0, stockQuantity = 24.0, lowStockThreshold = 4.0)
            )
            starters.forEach { p ->
                val ref = col.document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "name" to p.name,
                        "barcode" to p.barcode,
                        "category" to p.category,
                        "pricingType" to p.pricingType,
                        "pricePerUnit" to p.pricePerUnit,
                        "costPrice" to p.costPrice,
                        "stockQuantity" to p.stockQuantity,
                        "lowStockThreshold" to p.lowStockThreshold,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun finalizeBillAndInventory(
        userId: String,
        items: List<BillLineItem>,
        subtotal: Double,
        discountType: DiscountType,
        discountValue: Double,
        discountAmount: Double,
        specialDiscountPercent: Double,
        specialDiscountAmount: Double,
        gstEnabled: Boolean = false,
        gstPercent: Double = 0.0,
        gstAmount: Double = 0.0,
        totalAmount: Double,
        paidAmount: Double,
        bakiAmount: Double,
        paymentMode: PaymentMode,
        existingCustomer: Customer?,
        newCustomerToSave: Customer?
    ): Result<Bill> {
        val billsPath = "users/$userId/bills"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(items.isNotEmpty()) { "Bill must contain at least one item." }

            val userRoot = db.collection("users").document(uid)
            val shopRef = userRoot.collection("shop").document("profile")
            val billRef = userRoot.collection("bills").document()
            val custCollection = userRoot.collection("customers")

            var resolvedCustomerId = existingCustomer?.id.orEmpty()
            var newCustomerRef = if (existingCustomer == null && newCustomerToSave != null) {
                custCollection.document()
            } else null

            if (newCustomerRef != null) {
                resolvedCustomerId = newCustomerRef.id
            }

            val existingCustRef = if (existingCustomer != null && existingCustomer.id.isNotBlank()) {
                custCollection.document(sanitizeId(existingCustomer.id))
            } else null

            val khataRef = if (resolvedCustomerId.isNotBlank() && bakiAmount > 0.005) {
                userRoot.collection("khata").document()
            } else null

            val createdBill = db.runTransaction { tx ->
                // 1. ALL READS FIRST
                val shopSnap = tx.get(shopRef)
                val currentCounter = shopSnap.getLong("billCounter") ?: 0L
                val nextCounter = currentCounter + 1L
                val billNumber = "INV-%04d".format(nextCounter)

                val distinctProductIds = items.map { it.productId }.filter { it.isNotBlank() }.distinct()
                val productSnapshots = distinctProductIds.associateWith { prodId ->
                    tx.get(userRoot.collection("products").document(sanitizeId(prodId)))
                }
                val custSnap = existingCustRef?.let { tx.get(it) }

                // 2. ALL WRITES AFTER READS
                // Update ShopProfile billCounter (or create if missing)
                if (shopSnap.exists()) {
                    tx.update(
                        shopRef,
                        mapOf(
                            "billCounter" to nextCounter,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                // Deduct stock per product
                val soldPerProduct = items.groupBy { it.productId }
                    .mapValues { entry -> entry.value.sumOf { it.quantity } }

                for ((prodId, prodSnap) in productSnapshots) {
                    if (prodSnap.exists()) {
                        val currentStock = prodSnap.getDouble("stockQuantity") ?: 0.0
                        val soldQty = soldPerProduct[prodId] ?: 0.0
                        val updatedStock = max(0.0, ((currentStock - soldQty) * 1000.0).roundToLong() / 1000.0)
                        tx.update(
                            prodSnap.reference,
                            mapOf(
                                "stockQuantity" to updatedStock,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                val finalCustName = (existingCustomer?.name ?: newCustomerToSave?.name ?: "Walk-in Customer").trim().take(80)
                val finalCustPhone = (existingCustomer?.phone ?: newCustomerToSave?.phone ?: "").trim().take(20)

                // Create or update customer record
                if (newCustomerRef != null && newCustomerToSave != null) {
                    val custPayload = mutableMapOf<String, Any?>(
                        "userId" to uid,
                        "name" to finalCustName.ifBlank { "Customer" },
                        "phone" to finalCustPhone,
                        "address" to newCustomerToSave.address.trim().take(200),
                        "specialDiscountPercent" to newCustomerToSave.specialDiscountPercent.coerceIn(0.0, 50.0),
                        "bakiBalance" to max(0.0, bakiAmount),
                        "totalJama" to max(0.0, paidAmount),
                        "totalSpent" to max(0.0, totalAmount),
                        "visitCount" to 1L,
                        "notes" to newCustomerToSave.notes?.trim()?.take(250)?.takeIf { it.isNotEmpty() },
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null } as Map<String, Any>
                    tx.set(newCustomerRef, custPayload)
                } else if (custSnap != null && custSnap.exists()) {
                    val oldBaki = custSnap.getDouble("bakiBalance") ?: 0.0
                    val oldJama = custSnap.getDouble("totalJama") ?: 0.0
                    val oldSpent = custSnap.getDouble("totalSpent") ?: 0.0
                    val oldVisits = custSnap.getLong("visitCount") ?: 0L
                    tx.update(
                        custSnap.reference,
                        mapOf(
                            "bakiBalance" to (oldBaki + bakiAmount),
                            "totalJama" to (oldJama + paidAmount),
                            "totalSpent" to (oldSpent + totalAmount),
                            "visitCount" to (oldVisits + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val itemMaps = items.map { item ->
                    mapOf(
                        "productId" to item.productId,
                        "productName" to item.productName,
                        "category" to item.category,
                        "pricingType" to item.pricingType,
                        "quantity" to item.quantity,
                        "unitLabel" to item.unitLabel,
                        "unitPrice" to item.unitPrice,
                        "lineTotal" to item.lineTotal
                    )
                }

                val billPayload = mapOf(
                    "userId" to uid,
                    "billNumber" to billNumber,
                    "customerId" to resolvedCustomerId,
                    "customerName" to finalCustName,
                    "customerPhone" to finalCustPhone,
                    "items" to itemMaps,
                    "subtotal" to subtotal,
                    "discountType" to discountType.name,
                    "discountValue" to discountValue,
                    "discountAmount" to discountAmount,
                    "specialDiscountPercent" to specialDiscountPercent,
                    "specialDiscountAmount" to specialDiscountAmount,
                    "gstEnabled" to gstEnabled,
                    "gstPercent" to gstPercent,
                    "gstAmount" to gstAmount,
                    "totalAmount" to totalAmount,
                    "paidAmount" to paidAmount,
                    "bakiAmount" to bakiAmount,
                    "paymentMode" to paymentMode.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                tx.set(billRef, billPayload)

                if (khataRef != null && resolvedCustomerId.isNotBlank() && bakiAmount > 0.005) {
                    tx.set(
                        khataRef,
                        mapOf(
                            "userId" to uid,
                            "customerId" to resolvedCustomerId,
                            "customerName" to finalCustName.ifBlank { "Customer" },
                            "billId" to billRef.id,
                            "type" to KhataType.BAKI.name,
                            "amount" to bakiAmount,
                            "paymentMode" to "BILL",
                            "note" to "Bill $billNumber balance due",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                Bill(
                    id = billRef.id,
                    userId = uid,
                    billNumber = billNumber,
                    customerId = resolvedCustomerId,
                    customerName = finalCustName,
                    customerPhone = finalCustPhone,
                    items = items,
                    subtotal = subtotal,
                    discountType = discountType.name,
                    discountValue = discountValue,
                    discountAmount = discountAmount,
                    specialDiscountPercent = specialDiscountPercent,
                    specialDiscountAmount = specialDiscountAmount,
                    gstEnabled = gstEnabled,
                    gstPercent = gstPercent,
                    gstAmount = gstAmount,
                    totalAmount = totalAmount,
                    paidAmount = paidAmount,
                    bakiAmount = bakiAmount,
                    paymentMode = paymentMode.name
                )
            }.await()

            Result.success(createdBill)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, billsPath)
            Result.failure(e)
        }
    }

    suspend fun attachCustomerToBill(
        userId: String,
        billId: String,
        customer: Customer
    ): Result<String> {
        val custCol = db.collection("users").document(userId).collection("customers")
        val billRef = db.collection("users").document(userId).collection("bills").document(sanitizeId(billId))
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val custRef = if (customer.id.isBlank()) custCol.document() else custCol.document(sanitizeId(customer.id))
            db.runTransaction { tx ->
                val billSnap = tx.get(billRef)
                val custSnap = tx.get(custRef)
                val billTotal = billSnap.getDouble("totalAmount") ?: 0.0
                val billPaid = billSnap.getDouble("paidAmount") ?: 0.0
                val billBaki = billSnap.getDouble("bakiAmount") ?: 0.0
                val cleanName = customer.name.trim().take(80).ifBlank { "Customer" }
                val cleanPhone = customer.phone.trim().take(20)

                if (!custSnap.exists()) {
                    val custPayload = mutableMapOf<String, Any?>(
                        "userId" to uid,
                        "name" to cleanName,
                        "phone" to cleanPhone,
                        "address" to customer.address.trim().take(200),
                        "specialDiscountPercent" to customer.specialDiscountPercent.coerceIn(0.0, 50.0),
                        "bakiBalance" to billBaki,
                        "totalJama" to billPaid,
                        "totalSpent" to billTotal,
                        "visitCount" to 1L,
                        "notes" to customer.notes?.trim()?.take(250)?.takeIf { it.isNotEmpty() },
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null } as Map<String, Any>
                    tx.set(custRef, custPayload)
                }

                tx.update(
                    billRef,
                    mapOf(
                        "customerId" to custRef.id,
                        "customerName" to cleanName,
                        "customerPhone" to cleanPhone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(custRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, billRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordKhataTransaction(
        userId: String,
        customerId: String,
        customerName: String,
        type: KhataType,
        amount: Double,
        paymentMode: String,
        note: String
    ): Result<Unit> {
        val khataPath = "users/$userId/khata"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(amount > 0.0) { "Amount must be greater than zero." }
            val custRef = db.collection("users").document(uid).collection("customers").document(sanitizeId(customerId))
            val khataRef = db.collection("users").document(uid).collection("khata").document()

            db.runTransaction { tx ->
                val custSnap = tx.get(custRef)
                require(custSnap.exists()) { "Customer not found." }
                val oldBaki = custSnap.getDouble("bakiBalance") ?: 0.0
                val oldJama = custSnap.getDouble("totalJama") ?: 0.0

                val newBaki = if (type == KhataType.JAMA) oldBaki - amount else oldBaki + amount
                val newJama = if (type == KhataType.JAMA) oldJama + amount else oldJama

                tx.update(
                    custRef,
                    mapOf(
                        "bakiBalance" to newBaki,
                        "totalJama" to newJama,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    khataRef,
                    mapOf(
                        "userId" to uid,
                        "customerId" to custRef.id,
                        "customerName" to customerName.trim().take(80).ifBlank { "Customer" },
                        "billId" to "",
                        "type" to type.name,
                        "amount" to amount,
                        "paymentMode" to paymentMode,
                        "note" to note.trim().take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, khataPath)
            Result.failure(e)
        }
    }
}

package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.model.Bill
import com.example.model.BillLineItem
import com.example.model.Customer
import com.example.model.KhataEntry
import com.example.model.KhataType
import com.example.model.PricingType
import com.example.model.ShopProfile
import com.example.model.UiState
import com.example.ui.screens.KhataScreen
import com.example.ui.theme.DukanMitraTheme
import com.example.util.KhataStatementHelper
import com.google.firebase.Timestamp
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KhataStatementTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleProfile = ShopProfile(
        id = "profile",
        shopName = "Diwan Kirana Store",
        address = "Main Bazar Road, Ahmedabad",
        mobile = "9876543210"
    )

    private val sampleCustomer = Customer(
        id = "cust1",
        name = "Ramesh Patel",
        phone = "9898123456",
        address = "Shastri Nagar",
        bakiBalance = 160.0,
        totalJama = 100.0,
        totalSpent = 260.0,
        visitCount = 1L
    )

    private val sampleBill = Bill(
        id = "bill1",
        billNumber = "INV-0012",
        customerId = "cust1",
        customerName = "Ramesh Patel",
        customerPhone = "9898123456",
        items = listOf(
            BillLineItem(
                productId = "p1",
                productName = "Basmati Rice",
                category = "Loose Grains",
                pricingType = PricingType.WEIGHT.name,
                quantity = 2.0,
                unitLabel = "2 kg",
                unitPrice = 95.0,
                lineTotal = 190.0
            ),
            BillLineItem(
                productId = "p2",
                productName = "Toor Dal",
                category = "Pulses & Dal",
                pricingType = PricingType.WEIGHT.name,
                quantity = 0.5,
                unitLabel = "500g",
                unitPrice = 140.0,
                lineTotal = 70.0
            )
        ),
        subtotal = 260.0,
        totalAmount = 260.0,
        paidAmount = 100.0,
        bakiAmount = 160.0,
        paymentMode = "SPLIT",
        createdAt = Timestamp(Date(1766000000000L))
    )

    private val sampleEntry = KhataEntry(
        id = "k1",
        customerId = "cust1",
        customerName = "Ramesh Patel",
        billId = "bill1",
        type = KhataType.BAKI.name,
        amount = 160.0,
        paymentMode = "BILL",
        note = "Bill INV-0012 balance due",
        createdAt = Timestamp(Date(1766000000000L))
    )

    @Test
    fun `customer khata WhatsApp text and FileProvider URI include date items quantities and ledger`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val text = KhataStatementHelper.buildCustomerKhataText(
            customer = sampleCustomer,
            bills = listOf(sampleBill),
            entries = listOf(sampleEntry),
            shopProfile = sampleProfile
        )
        assertTrue(text.contains("Ramesh Patel"))
        assertTrue(text.contains("INV-0012"))
        assertTrue(text.contains("Basmati Rice"))
        assertTrue(text.contains("2 kg"))
        assertTrue(text.contains("Toor Dal"))
        assertTrue(text.contains("500g"))
        assertTrue(text.contains("Bill INV-0012 balance due"))

        val pdfDir = java.io.File(ctx.cacheDir, "shared_pdfs").apply { mkdirs() }
        val samplePdf = java.io.File(pdfDir, "khata_test.pdf").apply { writeText("%PDF-1.4") }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", samplePdf)
        assertTrue(uri.toString().contains("shared_pdfs"))
    }

    @Test
    fun `clicking khata customer displays items taken and PDF WhatsApp actions`() {
        composeTestRule.setContent {
            DukanMitraTheme {
                KhataScreen(
                    shopProfile = sampleProfile,
                    customersState = UiState.Success(listOf(sampleCustomer)),
                    khataState = UiState.Success(listOf(sampleEntry)),
                    billsState = UiState.Success(listOf(sampleBill)),
                    onUpsertCustomer = {},
                    onRecordKhata = { _, _, _, _, _ -> },
                    onOpenBillReceipt = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("customer_card_cust1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("print_khata_pdf_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("whatsapp_khata_pdf_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("whatsapp_khata_msg_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("khata_detail_list").performScrollToNode(hasText("Basmati Rice"))
        composeTestRule.onNodeWithText("Basmati Rice").assertIsDisplayed()
        composeTestRule.onNodeWithText("Toor Dal").assertIsDisplayed()

        composeTestRule.onNodeWithTag("khata_detail_list").performScrollToNode(hasTestTag("khata_tab_ledger"))
        composeTestRule.onNodeWithTag("khata_tab_ledger").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("khata_detail_list").performScrollToNode(hasText("Bill INV-0012 balance due"))
        composeTestRule.onNodeWithText("Bill INV-0012 balance due").assertIsDisplayed()
    }
}

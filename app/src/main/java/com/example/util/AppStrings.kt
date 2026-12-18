package com.example.util

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortLabel: String
) {
    ENGLISH("en", "English", "EN"),
    GUJARATI("gu", "ગુજરાતી", "ગુજ"),
    HINDI("hi", "हिन्दी", "हिं");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

data class CommonStrings(
    val navBilling: String,
    val navStock: String,
    val navKhata: String,
    val navReports: String,
    val navShop: String,
    val selectLanguageLabel: String,
    val freeTrialDaysLeft: (Int) -> String,
    val proPlanDaysLeft: (Int) -> String,
    val trialExpiredBanner: String,
    val trialExpiredShort: String,
    val newBarcodePrompt: (String) -> String,
    val save: String,
    val cancel: String,
    val close: String,
    val done: String,
    val all: String,
    val print: String,
    val share: String,
    val whatsapp: String,
    val addStock: String
)

data class AuthStrings(
    val storeTagline: String,
    val tabLogin: String,
    val tabRegister: String,
    val tabForgot: String,
    val unlockShopCounter: String,
    val shopkeeperLogin: String,
    val loginRegisteredSubtitle: String,
    val loginNewSubtitle: String,
    val loginIdLabel: String,
    val passwordLabel: String,
    val forgotPasswordLink: String,
    val newRegistrationLink: String,
    val unlockShopBtn: String,
    val loginSyncBtn: String,
    val newShopRegTitle: String,
    val newShopRegSubtitle: String,
    val shopNameLabel: String,
    val shopAddressForBillLabel: String,
    val mobileLabel: String,
    val upiIdLabel: String,
    val chooseLoginIdLabel: String,
    val passwordMinLabel: String,
    val recoveryPinLabel: String,
    val registerAndStartTrialBtn: String,
    val resetPasswordTitle: String,
    val resetPasswordSubtitle: String,
    val registeredLoginIdLabel: String,
    val registeredMobileLabel: String,
    val recoveryPinShortLabel: String,
    val newPasswordMinLabel: String,
    val resetPasswordBtn: String,
    val cloudConnectedDivider: String,
    val cloudBackupDivider: String,
    val signInWithGoogle: String,
    val switchGoogleAccount: String,
    val errNoRegisteredShop: String,
    val errEnterLoginAndPass: String,
    val errIncorrectLoginOrPass: String,
    val errFillRequiredReg: String,
    val errPasswordTooShort: String,
    val errPinTooShort: String,
    val msgRegSuccess: String,
    val msgResetSuccess: String
)

data class BillingStrings(
    val searchProductOrBarcode: String,
    val scanBtn: String,
    val filterKgGram: String,
    val filterPack: String,
    val gstOff: String,
    val gstOnPrefix: String,
    val walkInCustomerPrompt: String,
    val selectCustomerSubtitle: String,
    val catalogEmptyTitle: String,
    val catalogEmptySubtitle: String,
    val addProductBtn: String,
    val loadKiranaItemsBtn: String,
    val tapItemToBill: (Int) -> String,
    val noMatchingItems: (String) -> String,
    val currentBillTitle: (Int) -> String,
    val scanOrTapPrompt: String,
    val looseItemsHint: String,
    val discountGstTotalTitle: String,
    val flatRs: String,
    val percentOff: String,
    val discountLabel: String,
    val subtotalLabel: String,
    val customerSpecialDisc: (Int) -> String,
    val billDiscountLabel: String,
    val payableTotalLabel: String,
    val payAndGenerateBillBtn: String,
    val selectCustomerTitle: String,
    val searchNameOrPhone: String,
    val noMatchingCustomers: String,
    val newCustomerBtn: String,
    val completePaymentTitle: String,
    val payableLabel: String,
    val paidNowLabel: String,
    val remainingBakiLabel: String,
    val scanAndPayUpi: String,
    val setUpiTip: String,
    val enterCustomerForBaki: String,
    val customerNameRequired: String,
    val mobileNumberLabel: String,
    val nextVisitSpecialDiscLabel: String,
    val confirmBillBtn: String,
    val walkInLabel: String
)

data class WeightStrings(
    val unitKgMenu: String,
    val unitGramMenu: String,
    val unitDropdownLabel: String,
    val stockUnitDropdownLabel: String,
    val restockUnitDropdownLabel: String,
    val activeBhavKg: (String) -> String,
    val activeBhavGram: (String, String) -> String,
    val weightHintForKg: (String) -> String,
    val weightHintForGram: (String) -> String,
    val weightKgLabel: String,
    val weightGramLabel: String,
    val amountInputLabel: String,
    val autoKg: String,
    val autoGram: String,
    val quickWeightTitle: String,
    val quickAmountTitle: String,
    val addToBillFormat: (String, String) -> String
)

data class StockStrings(
    val totalItemsKpi: String,
    val lowStockKpi: String,
    val stockValueKpi: String,
    val searchStockHint: String,
    val lowFilter: (Int) -> String,
    val looseKgFilter: String,
    val unitFilter: String,
    val noStockFound: String,
    val loadStarterCatalogBtn: String,
    val lowBadge: String,
    val availableStockPrefix: String,
    val pcsLabel: String,
    val addNewProductTitle: String,
    val editProductTitle: String,
    val productNameRequired: String,
    val barcodeLabel: String,
    val perPiecePacket: String,
    val looseKgGram: String,
    val sellPerPc: String,
    val sellPerKg: String,
    val sellPerGram: String,
    val costPerPc: String,
    val costPerKg: String,
    val costPerGram: String,
    val stockPcs: String,
    val stockKg: String,
    val stockGram: String,
    val lowAlertLabel: String,
    val lowKgLabel: String,
    val lowGramLabel: String,
    val categoryHintLabel: String,
    val saveProductBtn: String,
    val addStockTitle: (String) -> String,
    val currentStockPrefix: String,
    val qtyToAddLabel: (String) -> String,
    val unitPieces: String,
    val unitKgShort: String,
    val unitGramsPlural: String
)

data class KhataStrings(
    val totalBakiDue: String,
    val totalJamaReceived: String,
    val searchCustomerHint: String,
    val allCount: (Int) -> String,
    val bakiDueFilter: String,
    val specialDiscFilter: String,
    val noCustomersYet: String,
    val noCustomersSubtitle: String,
    val noPhone: String,
    val visitsWord: String,
    val spentWord: String,
    val bakiDueBadge: String,
    val advanceBadge: String,
    val settledBadge: String,
    val savedCustomerFallback: String,
    val currentBakiLabel: String,
    val specialDiscountLabel: String,
    val gotJamaBtn: String,
    val giveBakiBtn: String,
    val khataLedgerTitle: String,
    val noKhataTxYet: String,
    val recordJamaTitle: String,
    val addBakiTitle: String,
    val amountRsRequired: String,
    val noteOptionalLabel: String,
    val khataPdfShareTitle: String,
    val printPdfBtn: (String) -> String,
    val whatsappPdfBtn: String,
    val whatsappMsgBtn: String,
    val itemsPurchasedTab: (Int) -> String,
    val ledgerTab: (Int) -> String,
    val noCustomerBillsYet: String,
    val totalPurchasedLabel: String
)

data class ReportsStrings(
    val dailyLabel: String,
    val weeklyLabel: String,
    val monthlyLabel: String,
    val periodTotalSales: (String) -> String,
    val billsCountLabel: (Int) -> String,
    val estProfitLabel: (String) -> String,
    val printOrShareReportTitle: (String) -> String,
    val cashCollectedLabel: String,
    val upiCollectedLabel: String,
    val bakiGivenLabel: String,
    val jamaReceivedLabel: String,
    val discountsGivenLabel: String,
    val salesTrendTitle: (String) -> String,
    val topSellingProductsTitle: String,
    val periodBillsTapTitle: (String, Int) -> String,
    val noBillsForPeriod: (String) -> String
)

data class ShopSettingsStrings(
    val appLanguageCardTitle: String,
    val appLanguageSubtitle: String,
    val trialActiveTitle: String,
    val proPlanActiveTitle: String,
    val trialEndedTitle: String,
    val daysLeftCount: (Int) -> String,
    val subscriptionDesc: String,
    val monthlyPlanTitle: String,
    val yearlyPlanTitle: String,
    val monthlySubtitle: String,
    val yearlySubtitle: String,
    val activeBtn: String,
    val activateBtn: String,
    val shopLogoDetailsTitle: String,
    val dukanLogoLabel: String,
    val changeLogoBtn: String,
    val dukanNameRequired: String,
    val shopAddressPrinted: String,
    val mobilePrinted: String,
    val merchantUpiLabel: String,
    val gstinOptionalLabel: String,
    val defaultGstRateLabel: String,
    val saveShopDetailsBtn: String,
    val accountAppLockTitle: String,
    val askLoginOnOpen: String,
    val lockLoginBtn: String,
    val signOutBtn: String
)

data class ReceiptAndScannerStrings(
    val billGeneratedTitle: String,
    val addShopAddressPrompt: String,
    val addMobilePrompt: String,
    val billNumberPrefix: String,
    val customerPrefix: String,
    val tableItemCol: String,
    val tableAmountCol: String,
    val netTotalLabel: String,
    val paidPrefix: String,
    val bakiDueLine: String,
    val printSizeTitle: (String) -> String,
    val printSizedBillBtn: (String) -> String,
    val saveCustomerSpecialBtn: String,
    val saveCustomerDialogTitle: String,
    val editCustomerDialogTitle: String,
    val whatsappMobileLabel: String,
    val addressAreaLabel: String,
    val thankYouMessage: String,
    val scanProductBarcodeTitle: String,
    val scanForBillTitle: String,
    val scanForProductTitle: String,
    val pointCameraPrompt: String,
    val cameraPermissionPrompt: String,
    val allowCameraBtn: String,
    val manualBarcodeLabel: String,
    val lookupBtn: String
)

data class AppStrings(
    val language: AppLanguage,
    val common: CommonStrings,
    val auth: AuthStrings,
    val billing: BillingStrings,
    val weight: WeightStrings,
    val stock: StockStrings,
    val khata: KhataStrings,
    val reports: ReportsStrings,
    val shop: ShopSettingsStrings,
    val receipt: ReceiptAndScannerStrings
) {
    // Common & Navigation delegates
    val navBilling: String get() = common.navBilling
    val navStock: String get() = common.navStock
    val navKhata: String get() = common.navKhata
    val navReports: String get() = common.navReports
    val navShop: String get() = common.navShop
    val selectLanguageLabel: String get() = common.selectLanguageLabel
    val freeTrialDaysLeft: (Int) -> String get() = common.freeTrialDaysLeft
    val proPlanDaysLeft: (Int) -> String get() = common.proPlanDaysLeft
    val trialExpiredBanner: String get() = common.trialExpiredBanner
    val trialExpiredShort: String get() = common.trialExpiredShort
    val newBarcodePrompt: (String) -> String get() = common.newBarcodePrompt
    val save: String get() = common.save
    val cancel: String get() = common.cancel
    val close: String get() = common.close
    val done: String get() = common.done
    val all: String get() = common.all
    val print: String get() = common.print
    val share: String get() = common.share
    val whatsapp: String get() = common.whatsapp
    val addStock: String get() = common.addStock

    // Auth / Gate delegates
    val storeTagline: String get() = auth.storeTagline
    val tabLogin: String get() = auth.tabLogin
    val tabRegister: String get() = auth.tabRegister
    val tabForgot: String get() = auth.tabForgot
    val unlockShopCounter: String get() = auth.unlockShopCounter
    val shopkeeperLogin: String get() = auth.shopkeeperLogin
    val loginRegisteredSubtitle: String get() = auth.loginRegisteredSubtitle
    val loginNewSubtitle: String get() = auth.loginNewSubtitle
    val loginIdLabel: String get() = auth.loginIdLabel
    val passwordLabel: String get() = auth.passwordLabel
    val forgotPasswordLink: String get() = auth.forgotPasswordLink
    val newRegistrationLink: String get() = auth.newRegistrationLink
    val unlockShopBtn: String get() = auth.unlockShopBtn
    val loginSyncBtn: String get() = auth.loginSyncBtn
    val newShopRegTitle: String get() = auth.newShopRegTitle
    val newShopRegSubtitle: String get() = auth.newShopRegSubtitle
    val shopNameLabel: String get() = auth.shopNameLabel
    val shopAddressForBillLabel: String get() = auth.shopAddressForBillLabel
    val mobileLabel: String get() = auth.mobileLabel
    val upiIdLabel: String get() = auth.upiIdLabel
    val chooseLoginIdLabel: String get() = auth.chooseLoginIdLabel
    val passwordMinLabel: String get() = auth.passwordMinLabel
    val recoveryPinLabel: String get() = auth.recoveryPinLabel
    val registerAndStartTrialBtn: String get() = auth.registerAndStartTrialBtn
    val resetPasswordTitle: String get() = auth.resetPasswordTitle
    val resetPasswordSubtitle: String get() = auth.resetPasswordSubtitle
    val registeredLoginIdLabel: String get() = auth.registeredLoginIdLabel
    val registeredMobileLabel: String get() = auth.registeredMobileLabel
    val recoveryPinShortLabel: String get() = auth.recoveryPinShortLabel
    val newPasswordMinLabel: String get() = auth.newPasswordMinLabel
    val resetPasswordBtn: String get() = auth.resetPasswordBtn
    val cloudConnectedDivider: String get() = auth.cloudConnectedDivider
    val cloudBackupDivider: String get() = auth.cloudBackupDivider
    val signInWithGoogle: String get() = auth.signInWithGoogle
    val switchGoogleAccount: String get() = auth.switchGoogleAccount
    val errNoRegisteredShop: String get() = auth.errNoRegisteredShop
    val errEnterLoginAndPass: String get() = auth.errEnterLoginAndPass
    val errIncorrectLoginOrPass: String get() = auth.errIncorrectLoginOrPass
    val errFillRequiredReg: String get() = auth.errFillRequiredReg
    val errPasswordTooShort: String get() = auth.errPasswordTooShort
    val errPinTooShort: String get() = auth.errPinTooShort
    val msgRegSuccess: String get() = auth.msgRegSuccess
    val msgResetSuccess: String get() = auth.msgResetSuccess

    // Billing delegates
    val searchProductOrBarcode: String get() = billing.searchProductOrBarcode
    val scanBtn: String get() = billing.scanBtn
    val filterKgGram: String get() = billing.filterKgGram
    val filterPack: String get() = billing.filterPack
    val gstOff: String get() = billing.gstOff
    val gstOnPrefix: String get() = billing.gstOnPrefix
    val walkInCustomerPrompt: String get() = billing.walkInCustomerPrompt
    val selectCustomerSubtitle: String get() = billing.selectCustomerSubtitle
    val catalogEmptyTitle: String get() = billing.catalogEmptyTitle
    val catalogEmptySubtitle: String get() = billing.catalogEmptySubtitle
    val addProductBtn: String get() = billing.addProductBtn
    val loadKiranaItemsBtn: String get() = billing.loadKiranaItemsBtn
    val tapItemToBill: (Int) -> String get() = billing.tapItemToBill
    val noMatchingItems: (String) -> String get() = billing.noMatchingItems
    val currentBillTitle: (Int) -> String get() = billing.currentBillTitle
    val scanOrTapPrompt: String get() = billing.scanOrTapPrompt
    val looseItemsHint: String get() = billing.looseItemsHint
    val discountGstTotalTitle: String get() = billing.discountGstTotalTitle
    val flatRs: String get() = billing.flatRs
    val percentOff: String get() = billing.percentOff
    val discountLabel: String get() = billing.discountLabel
    val subtotalLabel: String get() = billing.subtotalLabel
    val customerSpecialDisc: (Int) -> String get() = billing.customerSpecialDisc
    val billDiscountLabel: String get() = billing.billDiscountLabel
    val payableTotalLabel: String get() = billing.payableTotalLabel
    val payAndGenerateBillBtn: String get() = billing.payAndGenerateBillBtn
    val selectCustomerTitle: String get() = billing.selectCustomerTitle
    val searchNameOrPhone: String get() = billing.searchNameOrPhone
    val noMatchingCustomers: String get() = billing.noMatchingCustomers
    val newCustomerBtn: String get() = billing.newCustomerBtn
    val completePaymentTitle: String get() = billing.completePaymentTitle
    val payableLabel: String get() = billing.payableLabel
    val paidNowLabel: String get() = billing.paidNowLabel
    val remainingBakiLabel: String get() = billing.remainingBakiLabel
    val scanAndPayUpi: String get() = billing.scanAndPayUpi
    val setUpiTip: String get() = billing.setUpiTip
    val enterCustomerForBaki: String get() = billing.enterCustomerForBaki
    val customerNameRequired: String get() = billing.customerNameRequired
    val mobileNumberLabel: String get() = billing.mobileNumberLabel
    val nextVisitSpecialDiscLabel: String get() = billing.nextVisitSpecialDiscLabel
    val confirmBillBtn: String get() = billing.confirmBillBtn
    val walkInLabel: String get() = billing.walkInLabel

    // Weight delegates
    val unitKgMenu: String get() = weight.unitKgMenu
    val unitGramMenu: String get() = weight.unitGramMenu
    val unitDropdownLabel: String get() = weight.unitDropdownLabel
    val stockUnitDropdownLabel: String get() = weight.stockUnitDropdownLabel
    val restockUnitDropdownLabel: String get() = weight.restockUnitDropdownLabel
    val activeBhavKg: (String) -> String get() = weight.activeBhavKg
    val activeBhavGram: (String, String) -> String get() = weight.activeBhavGram
    val weightHintForKg: (String) -> String get() = weight.weightHintForKg
    val weightHintForGram: (String) -> String get() = weight.weightHintForGram
    val weightKgLabel: String get() = weight.weightKgLabel
    val weightGramLabel: String get() = weight.weightGramLabel
    val amountInputLabel: String get() = weight.amountInputLabel
    val autoKg: String get() = weight.autoKg
    val autoGram: String get() = weight.autoGram
    val quickWeightTitle: String get() = weight.quickWeightTitle
    val quickAmountTitle: String get() = weight.quickAmountTitle
    val addToBillFormat: (String, String) -> String get() = weight.addToBillFormat

    // Stock delegates
    val totalItemsKpi: String get() = stock.totalItemsKpi
    val lowStockKpi: String get() = stock.lowStockKpi
    val stockValueKpi: String get() = stock.stockValueKpi
    val searchStockHint: String get() = stock.searchStockHint
    val lowFilter: (Int) -> String get() = stock.lowFilter
    val looseKgFilter: String get() = stock.looseKgFilter
    val unitFilter: String get() = stock.unitFilter
    val noStockFound: String get() = stock.noStockFound
    val loadStarterCatalogBtn: String get() = stock.loadStarterCatalogBtn
    val lowBadge: String get() = stock.lowBadge
    val availableStockPrefix: String get() = stock.availableStockPrefix
    val pcsLabel: String get() = stock.pcsLabel
    val addNewProductTitle: String get() = stock.addNewProductTitle
    val editProductTitle: String get() = stock.editProductTitle
    val productNameRequired: String get() = stock.productNameRequired
    val barcodeLabel: String get() = stock.barcodeLabel
    val perPiecePacket: String get() = stock.perPiecePacket
    val looseKgGram: String get() = stock.looseKgGram
    val sellPerPc: String get() = stock.sellPerPc
    val sellPerKg: String get() = stock.sellPerKg
    val sellPerGram: String get() = stock.sellPerGram
    val costPerPc: String get() = stock.costPerPc
    val costPerKg: String get() = stock.costPerKg
    val costPerGram: String get() = stock.costPerGram
    val stockPcs: String get() = stock.stockPcs
    val stockKg: String get() = stock.stockKg
    val stockGram: String get() = stock.stockGram
    val lowAlertLabel: String get() = stock.lowAlertLabel
    val lowKgLabel: String get() = stock.lowKgLabel
    val lowGramLabel: String get() = stock.lowGramLabel
    val categoryHintLabel: String get() = stock.categoryHintLabel
    val saveProductBtn: String get() = stock.saveProductBtn
    val addStockTitle: (String) -> String get() = stock.addStockTitle
    val currentStockPrefix: String get() = stock.currentStockPrefix
    val qtyToAddLabel: (String) -> String get() = stock.qtyToAddLabel
    val unitPieces: String get() = stock.unitPieces
    val unitKgShort: String get() = stock.unitKgShort
    val unitGramsPlural: String get() = stock.unitGramsPlural

    // Khata delegates
    val totalBakiDue: String get() = khata.totalBakiDue
    val totalJamaReceived: String get() = khata.totalJamaReceived
    val searchCustomerHint: String get() = khata.searchCustomerHint
    val allCount: (Int) -> String get() = khata.allCount
    val bakiDueFilter: String get() = khata.bakiDueFilter
    val specialDiscFilter: String get() = khata.specialDiscFilter
    val noCustomersYet: String get() = khata.noCustomersYet
    val noCustomersSubtitle: String get() = khata.noCustomersSubtitle
    val noPhone: String get() = khata.noPhone
    val visitsWord: String get() = khata.visitsWord
    val spentWord: String get() = khata.spentWord
    val bakiDueBadge: String get() = khata.bakiDueBadge
    val advanceBadge: String get() = khata.advanceBadge
    val settledBadge: String get() = khata.settledBadge
    val savedCustomerFallback: String get() = khata.savedCustomerFallback
    val currentBakiLabel: String get() = khata.currentBakiLabel
    val specialDiscountLabel: String get() = khata.specialDiscountLabel
    val gotJamaBtn: String get() = khata.gotJamaBtn
    val giveBakiBtn: String get() = khata.giveBakiBtn
    val khataLedgerTitle: String get() = khata.khataLedgerTitle
    val noKhataTxYet: String get() = khata.noKhataTxYet
    val recordJamaTitle: String get() = khata.recordJamaTitle
    val addBakiTitle: String get() = khata.addBakiTitle
    val amountRsRequired: String get() = khata.amountRsRequired
    val noteOptionalLabel: String get() = khata.noteOptionalLabel
    val khataPdfShareTitle: String get() = khata.khataPdfShareTitle
    val printPdfBtn: (String) -> String get() = khata.printPdfBtn
    val whatsappPdfBtn: String get() = khata.whatsappPdfBtn
    val whatsappMsgBtn: String get() = khata.whatsappMsgBtn
    val itemsPurchasedTab: (Int) -> String get() = khata.itemsPurchasedTab
    val ledgerTab: (Int) -> String get() = khata.ledgerTab
    val noCustomerBillsYet: String get() = khata.noCustomerBillsYet
    val totalPurchasedLabel: String get() = khata.totalPurchasedLabel

    // Reports delegates
    val dailyLabel: String get() = reports.dailyLabel
    val weeklyLabel: String get() = reports.weeklyLabel
    val monthlyLabel: String get() = reports.monthlyLabel
    val periodTotalSales: (String) -> String get() = reports.periodTotalSales
    val billsCountLabel: (Int) -> String get() = reports.billsCountLabel
    val estProfitLabel: (String) -> String get() = reports.estProfitLabel
    val printOrShareReportTitle: (String) -> String get() = reports.printOrShareReportTitle
    val cashCollectedLabel: String get() = reports.cashCollectedLabel
    val upiCollectedLabel: String get() = reports.upiCollectedLabel
    val bakiGivenLabel: String get() = reports.bakiGivenLabel
    val jamaReceivedLabel: String get() = reports.jamaReceivedLabel
    val discountsGivenLabel: String get() = reports.discountsGivenLabel
    val salesTrendTitle: (String) -> String get() = reports.salesTrendTitle
    val topSellingProductsTitle: String get() = reports.topSellingProductsTitle
    val periodBillsTapTitle: (String, Int) -> String get() = reports.periodBillsTapTitle
    val noBillsForPeriod: (String) -> String get() = reports.noBillsForPeriod

    // Shop settings delegates
    val appLanguageCardTitle: String get() = shop.appLanguageCardTitle
    val appLanguageSubtitle: String get() = shop.appLanguageSubtitle
    val trialActiveTitle: String get() = shop.trialActiveTitle
    val proPlanActiveTitle: String get() = shop.proPlanActiveTitle
    val trialEndedTitle: String get() = shop.trialEndedTitle
    val daysLeftCount: (Int) -> String get() = shop.daysLeftCount
    val subscriptionDesc: String get() = shop.subscriptionDesc
    val monthlyPlanTitle: String get() = shop.monthlyPlanTitle
    val yearlyPlanTitle: String get() = shop.yearlyPlanTitle
    val monthlySubtitle: String get() = shop.monthlySubtitle
    val yearlySubtitle: String get() = shop.yearlySubtitle
    val activeBtn: String get() = shop.activeBtn
    val activateBtn: String get() = shop.activateBtn
    val shopLogoDetailsTitle: String get() = shop.shopLogoDetailsTitle
    val dukanLogoLabel: String get() = shop.dukanLogoLabel
    val changeLogoBtn: String get() = shop.changeLogoBtn
    val dukanNameRequired: String get() = shop.dukanNameRequired
    val shopAddressPrinted: String get() = shop.shopAddressPrinted
    val mobilePrinted: String get() = shop.mobilePrinted
    val merchantUpiLabel: String get() = shop.merchantUpiLabel
    val gstinOptionalLabel: String get() = shop.gstinOptionalLabel
    val defaultGstRateLabel: String get() = shop.defaultGstRateLabel
    val saveShopDetailsBtn: String get() = shop.saveShopDetailsBtn
    val accountAppLockTitle: String get() = shop.accountAppLockTitle
    val askLoginOnOpen: String get() = shop.askLoginOnOpen
    val lockLoginBtn: String get() = shop.lockLoginBtn
    val signOutBtn: String get() = shop.signOutBtn

    // Receipt & Scanner delegates
    val billGeneratedTitle: String get() = receipt.billGeneratedTitle
    val addShopAddressPrompt: String get() = receipt.addShopAddressPrompt
    val addMobilePrompt: String get() = receipt.addMobilePrompt
    val billNumberPrefix: String get() = receipt.billNumberPrefix
    val customerPrefix: String get() = receipt.customerPrefix
    val tableItemCol: String get() = receipt.tableItemCol
    val tableAmountCol: String get() = receipt.tableAmountCol
    val netTotalLabel: String get() = receipt.netTotalLabel
    val paidPrefix: String get() = receipt.paidPrefix
    val bakiDueLine: String get() = receipt.bakiDueLine
    val printSizeTitle: (String) -> String get() = receipt.printSizeTitle
    val printSizedBillBtn: (String) -> String get() = receipt.printSizedBillBtn
    val saveCustomerSpecialBtn: String get() = receipt.saveCustomerSpecialBtn
    val saveCustomerDialogTitle: String get() = receipt.saveCustomerDialogTitle
    val editCustomerDialogTitle: String get() = receipt.editCustomerDialogTitle
    val whatsappMobileLabel: String get() = receipt.whatsappMobileLabel
    val addressAreaLabel: String get() = receipt.addressAreaLabel
    val thankYouMessage: String get() = receipt.thankYouMessage
    val scanProductBarcodeTitle: String get() = receipt.scanProductBarcodeTitle
    val scanForBillTitle: String get() = receipt.scanForBillTitle
    val scanForProductTitle: String get() = receipt.scanForProductTitle
    val pointCameraPrompt: String get() = receipt.pointCameraPrompt
    val cameraPermissionPrompt: String get() = receipt.cameraPermissionPrompt
    val allowCameraBtn: String get() = receipt.allowCameraBtn
    val manualBarcodeLabel: String get() = receipt.manualBarcodeLabel
    val lookupBtn: String get() = receipt.lookupBtn
}

val EnglishStrings = AppStrings(
    language = AppLanguage.ENGLISH,
    common = CommonStrings(
        navBilling = "Billing",
        navStock = "Stock",
        navKhata = "Khata",
        navReports = "Reports",
        navShop = "Shop",
        selectLanguageLabel = "App Language",
        freeTrialDaysLeft = { d -> "Free Trial • $d days left" },
        proPlanDaysLeft = { d -> "Pro Plan • $d days left" },
        trialExpiredBanner = "1-Month Free Trial ended. Tap here to activate Monthly/Yearly plan.",
        trialExpiredShort = "Trial Expired • Tap to Renew",
        newBarcodePrompt = { code -> "New barcode $code — add product details" },
        save = "Save",
        cancel = "Cancel",
        close = "Close",
        done = "Done",
        all = "All",
        print = "Print",
        share = "Share",
        whatsapp = "WhatsApp",
        addStock = "Add Stock"
    ),
    auth = AuthStrings(
        storeTagline = "Apki Apni Dukan • Billing & Khata",
        tabLogin = "Login",
        tabRegister = "Register",
        tabForgot = "Forgot",
        unlockShopCounter = "Unlock Shop Counter",
        shopkeeperLogin = "Shopkeeper Login",
        loginRegisteredSubtitle = "Enter your Login ID and Password to open your shop.",
        loginNewSubtitle = "New here? Register your Shop ID or sign in directly with Google.",
        loginIdLabel = "Login ID",
        passwordLabel = "Password",
        forgotPasswordLink = "Forgot Password?",
        newRegistrationLink = "New Registration",
        unlockShopBtn = "Unlock Shop",
        loginSyncBtn = "Login & Sync Cloud",
        newShopRegTitle = "New Shop Registration",
        newShopRegSubtitle = "Create your Login ID & Shop details (includes 1 Month Free Trial).",
        shopNameLabel = "Dukan (Shop) Name *",
        shopAddressForBillLabel = "Shop Address (for Bill)",
        mobileLabel = "Mobile Number *",
        upiIdLabel = "UPI ID (for Payment QR)",
        chooseLoginIdLabel = "Choose Login ID *",
        passwordMinLabel = "Password (4+ characters) *",
        recoveryPinLabel = "4-Digit Recovery PIN (for Forgot Password) *",
        registerAndStartTrialBtn = "Register & Start 1-Month Free Trial",
        resetPasswordTitle = "Reset Forgotten Password",
        resetPasswordSubtitle = "Verify your Login ID, Mobile Number, and Recovery PIN to set a new password.",
        registeredLoginIdLabel = "Registered Login ID *",
        registeredMobileLabel = "Registered Mobile Number *",
        recoveryPinShortLabel = "Recovery PIN",
        newPasswordMinLabel = "New Password (4+ characters)",
        resetPasswordBtn = "Reset Password",
        cloudConnectedDivider = "  Cloud Account Connected  ",
        cloudBackupDivider = "  Cloud Backup & Sync  ",
        signInWithGoogle = "Sign in with Google",
        switchGoogleAccount = "Signed in to Cloud • Switch Google Account",
        errNoRegisteredShop = "No shop Login ID registered yet. Please use Register or Sign in with Google.",
        errEnterLoginAndPass = "Please enter both Login ID and Password.",
        errIncorrectLoginOrPass = "Incorrect Login ID or Password.",
        errFillRequiredReg = "Please fill Shop Name, Login ID, and Mobile Number.",
        errPasswordTooShort = "Password must be at least 4 characters.",
        errPinTooShort = "Enter a 4-digit Recovery PIN.",
        msgRegSuccess = "Registration saved! Sign in with Google or unlock your shop.",
        msgResetSuccess = "Password reset successful! You can now log in."
    ),
    billing = BillingStrings(
        searchProductOrBarcode = "Search product or barcode...",
        scanBtn = "Scan",
        filterKgGram = "KG/g",
        filterPack = "Pack",
        gstOff = "GST Off",
        gstOnPrefix = "GST",
        walkInCustomerPrompt = "Walk-in Customer (Tap to select)",
        selectCustomerSubtitle = "Select saved customer for Baki or Special Discount",
        catalogEmptyTitle = "Your product catalog is empty",
        catalogEmptySubtitle = "Add products in Stock tab, scan a barcode, or load popular Kirana items (Chini, Toor Dal, Rice, Salt...) to start billing immediately.",
        addProductBtn = "Add Product",
        loadKiranaItemsBtn = "Load Kirana Items",
        tapItemToBill = { c -> "Tap product icon or name to bill ($c)" },
        noMatchingItems = { q -> "No matching items for \"$q\"" },
        currentBillTitle = { c -> "Current Bill ($c)" },
        scanOrTapPrompt = "Scan a barcode or tap an item above",
        looseItemsHint = "Loose items like Chini & Dal support automatic KG/gram to ₹ calculation.",
        discountGstTotalTitle = "Discount, GST & Total",
        flatRs = "₹ Flat",
        percentOff = "% Off",
        discountLabel = "Discount",
        subtotalLabel = "Subtotal",
        customerSpecialDisc = { p -> "Customer Special ($p%)" },
        billDiscountLabel = "Bill Discount",
        payableTotalLabel = "Payable Total",
        payAndGenerateBillBtn = "Pay & Generate Bill",
        selectCustomerTitle = "Select Customer",
        searchNameOrPhone = "Search name or phone",
        noMatchingCustomers = "No matching customers saved yet.",
        newCustomerBtn = "New Customer",
        completePaymentTitle = "Complete Payment",
        payableLabel = "Payable",
        paidNowLabel = "Paid Now (₹)",
        remainingBakiLabel = "Remaining Baki",
        scanAndPayUpi = "Scan & Pay via UPI",
        setUpiTip = "Tip: Set your real UPI ID in Shop Profile so customers can pay directly to your bank.",
        enterCustomerForBaki = "Enter Customer details to record Baki & Special Discount:",
        customerNameRequired = "Customer Name *",
        mobileNumberLabel = "Mobile Number",
        nextVisitSpecialDiscLabel = "Next-Visit Special Discount (%)",
        confirmBillBtn = "Confirm Bill",
        walkInLabel = "Walk-in"
    ),
    weight = WeightStrings(
        unitKgMenu = "KG (Kilogram)",
        unitGramMenu = "Gram (g)",
        unitDropdownLabel = "Weight Unit (KG / Gram)",
        stockUnitDropdownLabel = "Rate & Stock Unit (KG / Gram)",
        restockUnitDropdownLabel = "Add Stock Unit (KG / Gram)",
        activeBhavKg = { r -> "Active Bhav (KG): $r / KG" },
        activeBhavGram = { g, g100 -> "Active Bhav (Gram): $g / Gram  ($g100 / 100g)" },
        weightHintForKg = { gRate -> "1 Gram = $gRate • Enter KG or ₹ to auto-calculate" },
        weightHintForGram = { kgRate -> "1 KG = $kgRate • Enter Grams or ₹ to auto-calculate" },
        weightKgLabel = "Weight (KG)",
        weightGramLabel = "Weight (Grams)",
        amountInputLabel = "Bhav / Amount (₹)",
        autoKg = "Auto KG",
        autoGram = "Auto Gram",
        quickWeightTitle = "Quick Weight",
        quickAmountTitle = "Quick Amount",
        addToBillFormat = { w, amt -> "Add $w • $amt" }
    ),
    stock = StockStrings(
        totalItemsKpi = "Total Items",
        lowStockKpi = "Low Stock",
        stockValueKpi = "Stock Value",
        searchStockHint = "Search stock by name or barcode...",
        lowFilter = { c -> "Low ($c)" },
        looseKgFilter = "Loose KG",
        unitFilter = "Unit",
        noStockFound = "No stock items found",
        loadStarterCatalogBtn = "Load Starter Kirana Catalog",
        lowBadge = "Low",
        availableStockPrefix = "Available Stock: ",
        pcsLabel = "pcs",
        addNewProductTitle = "Add New Product",
        editProductTitle = "Edit Product",
        productNameRequired = "Product Name *",
        barcodeLabel = "Barcode",
        perPiecePacket = "Per Piece / Packet",
        looseKgGram = "Loose KG / Gram",
        sellPerPc = "Sell ₹/pc *",
        sellPerKg = "Sell ₹/kg *",
        sellPerGram = "Sell ₹/gram *",
        costPerPc = "Cost ₹/pc",
        costPerKg = "Cost ₹/kg",
        costPerGram = "Cost ₹/gram",
        stockPcs = "Stock (Pcs) *",
        stockKg = "Stock (KG) *",
        stockGram = "Stock (Gram) *",
        lowAlertLabel = "Low Alert",
        lowKgLabel = "Low (KG)",
        lowGramLabel = "Low (Gram)",
        categoryHintLabel = "Category (sets product icon)",
        saveProductBtn = "Save Product",
        addStockTitle = { n -> "Add Stock: $n" },
        currentStockPrefix = "Current stock: ",
        qtyToAddLabel = { u -> "Quantity to Add ($u)" },
        unitPieces = "Pieces",
        unitKgShort = "KG",
        unitGramsPlural = "Grams"
    ),
    khata = KhataStrings(
        totalBakiDue = "Total Baki (Due)",
        totalJamaReceived = "Total Jama (Received)",
        searchCustomerHint = "Search customer name or phone...",
        allCount = { c -> "All ($c)" },
        bakiDueFilter = "Baki Due",
        specialDiscFilter = "Special Disc",
        noCustomersYet = "No customers yet",
        noCustomersSubtitle = "Save customers during or after billing to track Baki/Jama and give them automatic Special Discounts next visit.",
        noPhone = "No phone",
        visitsWord = "visits",
        spentWord = "Spent",
        bakiDueBadge = "BAKI DUE",
        advanceBadge = "ADVANCE",
        settledBadge = "SETTLED",
        savedCustomerFallback = "Saved Customer",
        currentBakiLabel = "Current Baki",
        specialDiscountLabel = "Special Discount",
        gotJamaBtn = "Got Jama (₹)",
        giveBakiBtn = "Give Baki (₹)",
        khataLedgerTitle = "Baki & Jama Ledger",
        noKhataTxYet = "No khata transactions yet.",
        recordJamaTitle = "Record Jama (Received)",
        addBakiTitle = "Add Baki (Given)",
        amountRsRequired = "Amount (₹) *",
        noteOptionalLabel = "Note (optional)",
        khataPdfShareTitle = "Khata Statement (PDF & WhatsApp)",
        printPdfBtn = { sz -> "PDF ($sz)" },
        whatsappPdfBtn = "WhatsApp PDF",
        whatsappMsgBtn = "WhatsApp Msg",
        itemsPurchasedTab = { c -> "Items ($c Bills)" },
        ledgerTab = { c -> "Baki/Jama ($c)" },
        noCustomerBillsYet = "No billed purchases recorded for this customer yet.",
        totalPurchasedLabel = "Total Purchases"
    ),
    reports = ReportsStrings(
        dailyLabel = "Daily",
        weeklyLabel = "Weekly",
        monthlyLabel = "Monthly",
        periodTotalSales = { p -> "$p Total Sales" },
        billsCountLabel = { c -> "$c Bills" },
        estProfitLabel = { p -> "Est. Profit: $p" },
        printOrShareReportTitle = { p -> "Print or Share $p Bill Report" },
        cashCollectedLabel = "Cash Collected",
        upiCollectedLabel = "UPI Collected",
        bakiGivenLabel = "Baki Given",
        jamaReceivedLabel = "Jama Received",
        discountsGivenLabel = "Discounts Given",
        salesTrendTitle = { p -> "$p Sales Trend" },
        topSellingProductsTitle = "Top Selling Products",
        periodBillsTapTitle = { p, c -> "$p Bills ($c) — Tap for Receipt" },
        noBillsForPeriod = { p -> "No bills found for $p period yet." }
    ),
    shop = ShopSettingsStrings(
        appLanguageCardTitle = "App Language / ભાષા / भाषा",
        appLanguageSubtitle = "Choose the language you are most comfortable using.",
        trialActiveTitle = "1 Month Free Trial Active",
        proPlanActiveTitle = "Diwan Kirana Store Pro",
        trialEndedTitle = "Free Trial Ended",
        daysLeftCount = { d -> "$d days left" },
        subscriptionDesc = "Enjoy 30 days completely free. After 1 month, choose an affordable plan to keep unlimited billing, stock alerts, and cloud backup:",
        monthlyPlanTitle = "Monthly Pro",
        yearlyPlanTitle = "Yearly Pro",
        monthlySubtitle = "₹199 / month",
        yearlySubtitle = "₹1,499 / year (Save 37%)",
        activeBtn = "Active",
        activateBtn = "Activate",
        shopLogoDetailsTitle = "Shop Logo & Bill Details",
        dukanLogoLabel = "Dukan Logo (Shown on Every Bill)",
        changeLogoBtn = "Change Logo",
        dukanNameRequired = "Dukan / Shop Name *",
        shopAddressPrinted = "Shop Address (Printed on Bill)",
        mobilePrinted = "Mobile Number (Printed on Bill)",
        merchantUpiLabel = "Merchant UPI ID (for Payment QR)",
        gstinOptionalLabel = "GSTIN Number (Optional)",
        defaultGstRateLabel = "Default GST Rate (when GST icon is ON)",
        saveShopDetailsBtn = "Save Shop Details",
        accountAppLockTitle = "Account & App Lock",
        askLoginOnOpen = "Ask for Login ID & Password when opening app",
        lockLoginBtn = "Lock / Login",
        signOutBtn = "Sign Out"
    ),
    receipt = ReceiptAndScannerStrings(
        billGeneratedTitle = "Bill Generated",
        addShopAddressPrompt = "Add shop address in Shop tab",
        addMobilePrompt = "Add mobile in Shop tab",
        billNumberPrefix = "Bill",
        customerPrefix = "Customer",
        tableItemCol = "ITEM",
        tableAmountCol = "AMOUNT",
        netTotalLabel = "Net Total",
        paidPrefix = "Paid",
        bakiDueLine = "Baki (Due)",
        printSizeTitle = { s -> "Print Size ($s)" },
        printSizedBillBtn = { s -> "Print $s Bill" },
        saveCustomerSpecialBtn = "Save Customer & Set Special Discount",
        saveCustomerDialogTitle = "Save Customer & Discount",
        editCustomerDialogTitle = "Edit Customer",
        whatsappMobileLabel = "WhatsApp / Mobile Number",
        addressAreaLabel = "Address / Area",
        thankYouMessage = "Thank you for shopping with us!",
        scanProductBarcodeTitle = "Scan Product Barcode",
        scanForBillTitle = "Scan Product for Bill",
        scanForProductTitle = "Scan Barcode for Product",
        pointCameraPrompt = "Point camera at barcode or QR",
        cameraPermissionPrompt = "Camera permission is needed for live barcode scanning.",
        allowCameraBtn = "Allow Camera",
        manualBarcodeLabel = "Or enter barcode number",
        lookupBtn = "Lookup"
    )
)

val GujaratiStrings = AppStrings(
    language = AppLanguage.GUJARATI,
    common = CommonStrings(
        navBilling = "બિલિંગ",
        navStock = "સ્ટોક",
        navKhata = "ખાતું",
        navReports = "રિપોર્ટ",
        navShop = "દુકાન",
        selectLanguageLabel = "ભાષા પસંદ કરો",
        freeTrialDaysLeft = { d -> "ફ્રી ટ્રાયલ • $d દિવસ બાકી" },
        proPlanDaysLeft = { d -> "પ્રો પ્લાન • $d દિવસ બાકી" },
        trialExpiredBanner = "૧ મહિનાનો ફ્રી ટ્રાયલ પૂર્ણ થયો છે. પ્લાન ચાલુ કરવા અહીં ટચ કરો.",
        trialExpiredShort = "ટ્રાયલ પૂર્ણ • રિન્યુ કરો",
        newBarcodePrompt = { code -> "નવો બારકોડ $code — વસ્તુની વિગત ઉમેરો" },
        save = "સેવ કરો",
        cancel = "રદ કરો",
        close = "બંધ કરો",
        done = "પૂર્ણ",
        all = "બધા",
        print = "પ્રિન્ટ",
        share = "શેર",
        whatsapp = "વોટ્સએપ",
        addStock = "માલ ઉમેરો"
    ),
    auth = AuthStrings(
        storeTagline = "આપની પોતાની દુકાન • બિલિંગ અને ખાતું",
        tabLogin = "લોગિન",
        tabRegister = "રજીસ્ટર",
        tabForgot = "ભૂલી ગયા?",
        unlockShopCounter = "દુકાન કાઉન્ટર ખોલો",
        shopkeeperLogin = "દુકાનદાર લોગિન",
        loginRegisteredSubtitle = "દુકાન ખોલવા માટે તમારો લોગિન આઈડી અને પાસવર્ડ નાખો.",
        loginNewSubtitle = "નવા છો? તમારી દુકાન રજીસ્ટર કરો અથવા Google થી સાઇન ઇન કરો.",
        loginIdLabel = "લોગિન આઈડી (Login ID)",
        passwordLabel = "પાસવર્ડ",
        forgotPasswordLink = "પાસવર્ડ ભૂલી ગયા?",
        newRegistrationLink = "નવું રજીસ્ટ્રેશન",
        unlockShopBtn = "દુકાન ખોલો",
        loginSyncBtn = "લોગિન અને ક્લાઉડ સિંક",
        newShopRegTitle = "નવી દુકાન રજીસ્ટ્રેશન",
        newShopRegSubtitle = "તમારો લોગિન આઈડી અને દુકાનની વિગત બનાવો (૧ મહિનો ફ્રી ટ્રાયલ).",
        shopNameLabel = "દુકાનનું નામ *",
        shopAddressForBillLabel = "દુકાનનું સરનામું (બિલ માટે)",
        mobileLabel = "મોબાઇલ નંબર *",
        upiIdLabel = "UPI આઈડી (પેમેન્ટ QR માટે)",
        chooseLoginIdLabel = "લોગિન આઈડી બનાવો *",
        passwordMinLabel = "પાસવર્ડ (૪+ અક્ષરો) *",
        recoveryPinLabel = "૪-અંકનો રિકવરી PIN (પાસવર્ડ ભૂલાય તો) *",
        registerAndStartTrialBtn = "રજીસ્ટર કરો અને ૧ મહિનો ફ્રી ચાલુ કરો",
        resetPasswordTitle = "ભૂલાયેલ પાસવર્ડ બદલો",
        resetPasswordSubtitle = "નવો પાસવર્ડ બનાવવા માટે લોગિન આઈડી, મોબાઇલ અને PIN નાખો.",
        registeredLoginIdLabel = "રજીસ્ટર્ડ લોગિન આઈડી *",
        registeredMobileLabel = "રજીસ્ટર્ડ મોબાઇલ નંબર *",
        recoveryPinShortLabel = "રિકવરી PIN",
        newPasswordMinLabel = "નવો પાસવર્ડ (૪+ અક્ષરો)",
        resetPasswordBtn = "પાસવર્ડ બદલો",
        cloudConnectedDivider = "  ક્લાઉડ એકાઉન્ટ જોડાયેલ છે  ",
        cloudBackupDivider = "  ક્લાઉડ બેકઅપ અને સિંક  ",
        signInWithGoogle = "Google થી સાઇન ઇન કરો",
        switchGoogleAccount = "ક્લાઉડ જોડાયેલ છે • Google એકાઉન્ટ બદલો",
        errNoRegisteredShop = "હજુ કોઈ દુકાન રજીસ્ટર નથી. પહેલા રજીસ્ટર કરો અથવા Google થી સાઇન ઇન કરો.",
        errEnterLoginAndPass = "કૃપા કરીને લોગિન આઈડી અને પાસવર્ડ બંને નાખો.",
        errIncorrectLoginOrPass = "ખોટો લોગિન આઈડી અથવા પાસવર્ડ.",
        errFillRequiredReg = "દુકાનનું નામ, લોગિન આઈડી અને મોબાઇલ નંબર ભરો.",
        errPasswordTooShort = "પાસવર્ડ ઓછામાં ઓછો ૪ અક્ષરનો હોવો જોઈએ.",
        errPinTooShort = "૪-અંકનો રિકવરી PIN નાખો.",
        msgRegSuccess = "રજીસ્ટ્રેશન સેવ થયું! હવે Google થી સાઇન ઇન કરો.",
        msgResetSuccess = "પાસવર્ડ સફળતાપૂર્વક બદલાયો! હવે લોગિન કરો."
    ),
    billing = BillingStrings(
        searchProductOrBarcode = "વસ્તુ અથવા બારકોડ શોધો...",
        scanBtn = "સ્કેન",
        filterKgGram = "કિલો/ગ્રામ",
        filterPack = "પેકેટ",
        gstOff = "GST બંધ",
        gstOnPrefix = "GST",
        walkInCustomerPrompt = "રોકડ ગ્રાહક (પસંદ કરવા ટચ કરો)",
        selectCustomerSubtitle = "બાકી કે સ્પેશિયલ ડિસ્કાઉન્ટ માટે ગ્રાહક પસંદ કરો",
        catalogEmptyTitle = "તમારી વસ્તુઓની યાદી ખાલી છે",
        catalogEmptySubtitle = "સ્ટોકમાં વસ્તુ ઉમેરો, બારકોડ સ્કેન કરો અથવા તરત જ બિલિંગ શરૂ કરવા કિરાણાની વસ્તુઓ લોડ કરો.",
        addProductBtn = "વસ્તુ ઉમેરો",
        loadKiranaItemsBtn = "કિરાણા વસ્તુઓ લોડ કરો",
        tapItemToBill = { c -> "બિલમાં ઉમેરવા આઇકન કે નામ પર ટચ કરો ($c)" },
        noMatchingItems = { q -> "\"$q\" માટે કોઈ વસ્તુ મળી નથી" },
        currentBillTitle = { c -> "હાલનું બિલ ($c)" },
        scanOrTapPrompt = "બારકોડ સ્કેન કરો અથવા ઉપરથી વસ્તુ પસંદ કરો",
        looseItemsHint = "ખાંડ, દાળ જેવી છૂટક વસ્તુમાં કિલો/ગ્રામ મુજબ આપોઆપ ભાવ ગણાશે.",
        discountGstTotalTitle = "ડિસ્કાઉન્ટ, GST અને કુલ રકમ",
        flatRs = "₹ સીધું",
        percentOff = "% છૂટ",
        discountLabel = "ડિસ્કાઉન્ટ",
        subtotalLabel = "કુલ રકમ",
        customerSpecialDisc = { p -> "ગ્રાહક સ્પેશિયલ ($p%)" },
        billDiscountLabel = "બિલ ડિસ્કાઉન્ટ",
        payableTotalLabel = "ચૂકવવાની રકમ",
        payAndGenerateBillBtn = "પેમેન્ટ લો અને બિલ બનાવો",
        selectCustomerTitle = "ગ્રાહક પસંદ કરો",
        searchNameOrPhone = "નામ અથવા મોબાઇલ નંબર શોધો",
        noMatchingCustomers = "કોઈ સેવ કરેલ ગ્રાહક મળ્યો નથી.",
        newCustomerBtn = "નવો ગ્રાહક",
        completePaymentTitle = "પેમેન્ટ પૂર્ણ કરો",
        payableLabel = "લેવાના",
        paidNowLabel = "અત્યારે આપ્યા (₹)",
        remainingBakiLabel = "બાકી રહેલ રકમ",
        scanAndPayUpi = "સ્કેન કરીને UPI થી પેમેન્ટ કરો",
        setUpiTip = "ટિપ: દુકાન પ્રોફાઇલમાં તમારું UPI આઈડી નાખો જેથી સીધા બેંકમાં પૈસા આવે.",
        enterCustomerForBaki = "બાકી અને સ્પેશિયલ ડિસ્કાઉન્ટ માટે ગ્રાહકની વિગત નાખો:",
        customerNameRequired = "ગ્રાહકનું નામ *",
        mobileNumberLabel = "મોબાઇલ નંબર",
        nextVisitSpecialDiscLabel = "આગળની ખરીદી પર સ્પેશિયલ ડિસ્કાઉન્ટ (%)",
        confirmBillBtn = "બિલ પાક્કું કરો",
        walkInLabel = "રોકડ ગ્રાહક"
    ),
    weight = WeightStrings(
        unitKgMenu = "કિલો (KG)",
        unitGramMenu = "ગ્રામ (Gram)",
        unitDropdownLabel = "વજનનો એકમ (કિલો / ગ્રામ)",
        stockUnitDropdownLabel = "ભાવ અને સ્ટોક એકમ (કિલો / ગ્રામ)",
        restockUnitDropdownLabel = "માલ ઉમેરવાનો એકમ (કિલો / ગ્રામ)",
        activeBhavKg = { r -> "કિલો મુજબ ભાવ: $r / કિલો" },
        activeBhavGram = { g, g100 -> "ગ્રામ મુજબ ભાવ: $g / ગ્રામ  ($g100 / ૧૦૦ ગ્રામ)" },
        weightHintForKg = { gRate -> "૧ ગ્રામ = $gRate • કિલો અથવા ₹ નાખો એટલે આપોઆપ ગણાશે" },
        weightHintForGram = { kgRate -> "૧ કિલો = $kgRate • ગ્રામ અથવા ₹ નાખો એટલે આપોઆપ ગણાશે" },
        weightKgLabel = "વજન (કિલો - KG)",
        weightGramLabel = "વજન (ગ્રામ - Gram)",
        amountInputLabel = "ભાવ / રકમ (₹)",
        autoKg = "આપોઆપ કિલો",
        autoGram = "આપોઆપ ગ્રામ",
        quickWeightTitle = "ઝડપી વજન",
        quickAmountTitle = "ઝડપી રકમ",
        addToBillFormat = { w, amt -> "બિલમાં ઉમેરો: $w • $amt" }
    ),
    stock = StockStrings(
        totalItemsKpi = "કુલ વસ્તુ",
        lowStockKpi = "ઓછો સ્ટોક",
        stockValueKpi = "માલની કિંમત",
        searchStockHint = "નામ અથવા બારકોડથી સ્ટોક શોધો...",
        lowFilter = { c -> "ઓછો ($c)" },
        looseKgFilter = "છૂટક કિલો",
        unitFilter = "પેકેટ",
        noStockFound = "કોઈ સ્ટોક વસ્તુ મળી નથી",
        loadStarterCatalogBtn = "શરૂઆતની કિરાણા યાદી લોડ કરો",
        lowBadge = "ઓછો",
        availableStockPrefix = "હાલનો સ્ટોક: ",
        pcsLabel = "નંગ",
        addNewProductTitle = "નવી વસ્તુ ઉમેરો",
        editProductTitle = "વસ્તુ સુધારો",
        productNameRequired = "વસ્તુનું નામ *",
        barcodeLabel = "બારકોડ",
        perPiecePacket = "નંગ / પેકેટ મુજબ",
        looseKgGram = "છૂટક કિલો / ગ્રામ",
        sellPerPc = "વેચાણ ₹/નંગ *",
        sellPerKg = "વેચાણ ₹/કિલો *",
        sellPerGram = "વેચાણ ₹/ગ્રામ *",
        costPerPc = "ખરીદ ₹/નંગ",
        costPerKg = "ખરીદ ₹/કિલો",
        costPerGram = "ખરીદ ₹/ગ્રામ",
        stockPcs = "સ્ટોક (નંગ) *",
        stockKg = "સ્ટોક (કિલો) *",
        stockGram = "સ્ટોક (ગ્રામ) *",
        lowAlertLabel = "ઓછાની ચેતવણી",
        lowKgLabel = "ઓછો (કિલો)",
        lowGramLabel = "ઓછો (ગ્રામ)",
        categoryHintLabel = "કેટેગરી (વસ્તુનો આઇકન)",
        saveProductBtn = "વસ્તુ સેવ કરો",
        addStockTitle = { n -> "માલ ઉમેરો: $n" },
        currentStockPrefix = "હાલનો સ્ટોક: ",
        qtyToAddLabel = { u -> "ઉમેરવાનો જથ્થો ($u)" },
        unitPieces = "નંગ",
        unitKgShort = "કિલો",
        unitGramsPlural = "ગ્રામ"
    ),
    khata = KhataStrings(
        totalBakiDue = "કુલ બાકી (લેવાના)",
        totalJamaReceived = "કુલ જમા (આવેલ)",
        searchCustomerHint = "ગ્રાહકનું નામ અથવા નંબર શોધો...",
        allCount = { c -> "બધા ($c)" },
        bakiDueFilter = "બાકી લેવાના",
        specialDiscFilter = "સ્પેશિયલ છૂટ",
        noCustomersYet = "હજુ કોઈ ગ્રાહક નથી",
        noCustomersSubtitle = "બાકી-જમા નોંધવા અને આગળની ખરીદીમાં સ્પેશિયલ ડિસ્કાઉન્ટ આપવા ગ્રાહક સેવ કરો.",
        noPhone = "નંબર નથી",
        visitsWord = "ખરીદી",
        spentWord = "કુલ ખર્ચ",
        bakiDueBadge = "બાકી છે",
        advanceBadge = "જમા છે",
        settledBadge = "હિસાબ ચોખ્ખો",
        savedCustomerFallback = "સેવ કરેલ ગ્રાહક",
        currentBakiLabel = "હાલની બાકી",
        specialDiscountLabel = "સ્પેશિયલ ડિસ્કાઉન્ટ",
        gotJamaBtn = "જમા મળ્યા (₹)",
        giveBakiBtn = "બાકી લખો (₹)",
        khataLedgerTitle = "બાકી અને જમા ખાતાવહી",
        noKhataTxYet = "હજુ કોઈ ખાતાની નોંધ નથી.",
        recordJamaTitle = "જમા રકમ નોંધો (મળ્યા)",
        addBakiTitle = "બાકી રકમ નોંધો (આપ્યા)",
        amountRsRequired = "રકમ (₹) *",
        noteOptionalLabel = "નોંધ (વૈકલ્પિક)",
        khataPdfShareTitle = "ખાતાવહી PDF પ્રિન્ટ અને WhatsApp",
        printPdfBtn = { sz -> "PDF પ્રિન્ટ ($sz)" },
        whatsappPdfBtn = "WhatsApp PDF",
        whatsappMsgBtn = "WhatsApp મેસેજ",
        itemsPurchasedTab = { c -> "ખરીદેલ વસ્તુઓ ($c)" },
        ledgerTab = { c -> "બાકી/જમા ($c)" },
        noCustomerBillsYet = "આ ગ્રાહક માટે હજુ કોઈ બિલની ખરીદી નથી.",
        totalPurchasedLabel = "કુલ ખરીદી"
    ),
    reports = ReportsStrings(
        dailyLabel = "દૈનિક",
        weeklyLabel = "સાપ્તાહિક",
        monthlyLabel = "માસિક",
        periodTotalSales = { p -> "$p કુલ વેચાણ" },
        billsCountLabel = { c -> "$c બિલ" },
        estProfitLabel = { p -> "અંદાજિત નફો: $p" },
        printOrShareReportTitle = { p -> "$p બિલ રિપોર્ટ પ્રિન્ટ કે શેર કરો" },
        cashCollectedLabel = "રોકડ આવેલ",
        upiCollectedLabel = "UPI થી આવેલ",
        bakiGivenLabel = "બાકી આપેલ",
        jamaReceivedLabel = "જમા મળેલ",
        discountsGivenLabel = "આપેલ ડિસ્કાઉન્ટ",
        salesTrendTitle = { p -> "$p વેચાણ ગ્રાફ" },
        topSellingProductsTitle = "સૌથી વધુ વેચાતી વસ્તુઓ",
        periodBillsTapTitle = { p, c -> "$p બિલ ($c) — જોવા માટે ટચ કરો" },
        noBillsForPeriod = { p -> "$p સમયગાળામાં હજુ કોઈ બિલ નથી." }
    ),
    shop = ShopSettingsStrings(
        appLanguageCardTitle = "એપની ભાષા (App Language)",
        appLanguageSubtitle = "તમને સરળ લાગે તે ભાષા પસંદ કરો.",
        trialActiveTitle = "૧ મહિનાનો ફ્રી ટ્રાયલ ચાલુ છે",
        proPlanActiveTitle = "દીવાન કિરાણા સ્ટોર પ્રો",
        trialEndedTitle = "ફ્રી ટ્રાયલ પૂર્ણ થયો",
        daysLeftCount = { d -> "$d દિવસ બાકી" },
        subscriptionDesc = "૩૦ દિવસ સંપૂર્ણ ફ્રી વાપરો. ૧ મહિના પછી અનલિમિટેડ બિલિંગ અને ક્લાઉડ બેકઅપ માટે પ્લાન પસંદ કરો:",
        monthlyPlanTitle = "માસિક પ્લાન",
        yearlyPlanTitle = "વાર્ષિક પ્લાન",
        monthlySubtitle = "₹૧૯૯ / મહિનો",
        yearlySubtitle = "₹૧,૪૯૯ / વર્ષ (૩૭% બચત)",
        activeBtn = "ચાલુ છે",
        activateBtn = "ચાલુ કરો",
        shopLogoDetailsTitle = "દુકાનનો લોગો અને બિલ વિગત",
        dukanLogoLabel = "દુકાનનો લોગો (દરેક બિલ પર દેખાશે)",
        changeLogoBtn = "લોગો બદલો",
        dukanNameRequired = "દુકાનનું નામ *",
        shopAddressPrinted = "દુકાનનું સરનામું (બિલ પર આવશે)",
        mobilePrinted = "મોબાઇલ નંબર (બિલ પર આવશે)",
        merchantUpiLabel = "વેપારી UPI આઈડી (QR પેમેન્ટ માટે)",
        gstinOptionalLabel = "GSTIN નંબર (વૈકલ્પિક)",
        defaultGstRateLabel = "ડિફોલ્ટ GST દર (GST ચાલુ કરો ત્યારે)",
        saveShopDetailsBtn = "દુકાનની વિગત સેવ કરો",
        accountAppLockTitle = "એકાઉન્ટ અને લોક",
        askLoginOnOpen = "એપ ખોલતી વખતે લોગિન આઈડી અને પાસવર્ડ પૂછો",
        lockLoginBtn = "લોક / લોગિન",
        signOutBtn = "સાઇન આઉટ"
    ),
    receipt = ReceiptAndScannerStrings(
        billGeneratedTitle = "બિલ તૈયાર છે",
        addShopAddressPrompt = "દુકાન વિભાગમાં સરનામું ઉમેરો",
        addMobilePrompt = "દુકાન વિભાગમાં મોબાઇલ ઉમેરો",
        billNumberPrefix = "બિલ",
        customerPrefix = "ગ્રાહક",
        tableItemCol = "વસ્તુ",
        tableAmountCol = "રકમ",
        netTotalLabel = "કુલ ચૂકવવાપાત્ર",
        paidPrefix = "ચૂકવેલ",
        bakiDueLine = "બાકી (લેવાના)",
        printSizeTitle = { s -> "પ્રિન્ટ સાઇઝ ($s)" },
        printSizedBillBtn = { s -> "$s બિલ પ્રિન્ટ કરો" },
        saveCustomerSpecialBtn = "ગ્રાહક સેવ કરો અને સ્પેશિયલ છૂટ આપો",
        saveCustomerDialogTitle = "ગ્રાહક અને ડિસ્કાઉન્ટ સેવ કરો",
        editCustomerDialogTitle = "ગ્રાહકની વિગત સુધારો",
        whatsappMobileLabel = "વોટ્સએપ / મોબાઇલ નંબર",
        addressAreaLabel = "સરનામું / વિસ્તાર",
        thankYouMessage = "ખરીદી કરવા બદલ આપનો આભાર!",
        scanProductBarcodeTitle = "વસ્તુનો બારકોડ સ્કેન કરો",
        scanForBillTitle = "બિલ માટે વસ્તુ સ્કેન કરો",
        scanForProductTitle = "વસ્તુ માટે બારકોડ સ્કેન કરો",
        pointCameraPrompt = "બારકોડ કે QR સામે કેમેરા રાખો",
        cameraPermissionPrompt = "બારકોડ સ્કેન કરવા માટે કેમેરાની મંજૂરી જરૂરી છે.",
        allowCameraBtn = "કેમેરા ચાલુ કરો",
        manualBarcodeLabel = "અથવા બારકોડ નંબર લખો",
        lookupBtn = "શોધો"
    )
)

val HindiStrings = AppStrings(
    language = AppLanguage.HINDI,
    common = CommonStrings(
        navBilling = "बिलिंग",
        navStock = "स्टॉक",
        navKhata = "खाता",
        navReports = "रिपोर्ट",
        navShop = "दुकान",
        selectLanguageLabel = "भाषा चुनें",
        freeTrialDaysLeft = { d -> "फ्री ट्रायल • $d दिन बाकी" },
        proPlanDaysLeft = { d -> "प्रो प्लान • $d दिन बाकी" },
        trialExpiredBanner = "1 महीने का फ्री ट्रायल पूरा हुआ। प्लान शुरू करने के लिए यहाँ टैप करें।",
        trialExpiredShort = "ट्रायल समाप्त • रिन्यू करें",
        newBarcodePrompt = { code -> "नया बारकोड $code — सामान की जानकारी जोड़ें" },
        save = "सेव करें",
        cancel = "रद्द करें",
        close = "बंद करें",
        done = "हो गया",
        all = "सभी",
        print = "प्रिंट",
        share = "शेयर",
        whatsapp = "व्हाट्सएप",
        addStock = "स्टॉक जोड़ें"
    ),
    auth = AuthStrings(
        storeTagline = "आपकी अपनी दुकान • बिलिंग और खाता",
        tabLogin = "लॉगिन",
        tabRegister = "रजिस्टर",
        tabForgot = "भूल गए?",
        unlockShopCounter = "दुकान काउंटर खोलें",
        shopkeeperLogin = "दुकानदार लॉगिन",
        loginRegisteredSubtitle = "दुकान खोलने के लिए अपना लॉगिन आईडी और पासवर्ड डालें।",
        loginNewSubtitle = "नए हैं? अपनी दुकान रजिस्टर करें या Google से साइन इन करें।",
        loginIdLabel = "लॉगिन आईडी (Login ID)",
        passwordLabel = "पासवर्ड",
        forgotPasswordLink = "पासवर्ड भूल गए?",
        newRegistrationLink = "नया रजिस्ट्रेशन",
        unlockShopBtn = "दुकान खोलें",
        loginSyncBtn = "लॉगिन और क्लाउड सिंक",
        newShopRegTitle = "नई दुकान रजिस्ट्रेशन",
        newShopRegSubtitle = "अपना लॉगिन आईडी और दुकान की जानकारी बनाएं (1 महीना फ्री ट्रायल)।",
        shopNameLabel = "दुकान का नाम *",
        shopAddressForBillLabel = "दुकान का पता (बिल के लिए)",
        mobileLabel = "मोबाइल नंबर *",
        upiIdLabel = "UPI आईडी (पेमेंट QR के लिए)",
        chooseLoginIdLabel = "लॉगिन आईडी चुनें *",
        passwordMinLabel = "पासवर्ड (4+ अक्षर) *",
        recoveryPinLabel = "4-अंकों का रिकवरी PIN (पासवर्ड भूलने पर) *",
        registerAndStartTrialBtn = "रजिस्टर करें और 1-महीना फ्री शुरू करें",
        resetPasswordTitle = "भूला हुआ पासवर्ड बदलें",
        resetPasswordSubtitle = "नया पासवर्ड सेट करने के लिए लॉगिन आईडी, मोबाइल और PIN डालें।",
        registeredLoginIdLabel = "रजिस्टर्ड लॉगिन आईडी *",
        registeredMobileLabel = "रजिस्टर्ड मोबाइल नंबर *",
        recoveryPinShortLabel = "रिकवरी PIN",
        newPasswordMinLabel = "नया पासवर्ड (4+ अक्षर)",
        resetPasswordBtn = "पासवर्ड बदलें",
        cloudConnectedDivider = "  क्लाउड अकाउंट जुड़ा है  ",
        cloudBackupDivider = "  क्लाउड बैकअप और सिंक  ",
        signInWithGoogle = "Google से साइन इन करें",
        switchGoogleAccount = "क्लाउड से जुड़ा है • Google अकाउंट बदलें",
        errNoRegisteredShop = "अभी कोई दुकान रजिस्टर नहीं है। पहले रजिस्टर करें या Google से साइन इन करें।",
        errEnterLoginAndPass = "कृपया लॉगिन आईडी और पासवर्ड दोनों दर्ज करें।",
        errIncorrectLoginOrPass = "गलत लॉगिन आईडी या पासवर्ड।",
        errFillRequiredReg = "दुकान का नाम, लॉगिन आईडी और मोबाइल नंबर भरें।",
        errPasswordTooShort = "पासवर्ड कम से कम 4 अक्षरों का होना चाहिए।",
        errPinTooShort = "4-अंकों का रिकवरी PIN दर्ज करें।",
        msgRegSuccess = "रजिस्ट्रेशन सेव हो गया! अब Google से साइन इन करें।",
        msgResetSuccess = "पासवर्ड सफलतापूर्वक बदल गया! अब लॉगिन करें।"
    ),
    billing = BillingStrings(
        searchProductOrBarcode = "सामान या बारकोड खोजें...",
        scanBtn = "स्कैन",
        filterKgGram = "किलो/ग्राम",
        filterPack = "पैकेट",
        gstOff = "GST बंद",
        gstOnPrefix = "GST",
        walkInCustomerPrompt = "नकद ग्राहक (चुनने के लिए टैप करें)",
        selectCustomerSubtitle = "बाकी या स्पेशल डिस्काउंट के लिए ग्राहक चुनें",
        catalogEmptyTitle = "आपकी सामान सूची खाली है",
        catalogEmptySubtitle = "स्टॉक में सामान जोड़ें, बारकोड स्कैन करें या तुरंत बिलिंग शुरू करने के लिए किराना सामान लोड करें।",
        addProductBtn = "सामान जोड़ें",
        loadKiranaItemsBtn = "किराना सामान लोड करें",
        tapItemToBill = { c -> "बिल बनाने के लिए आइकन या नाम पर टैप करें ($c)" },
        noMatchingItems = { q -> "\"$q\" से मिलता कोई सामान नहीं मिला" },
        currentBillTitle = { c -> "मौजूदा बिल ($c)" },
        scanOrTapPrompt = "बारकोड स्कैन करें या ऊपर से सामान चुनें",
        looseItemsHint = "चीनी, दाल जैसे खुले सामान में किलो/ग्राम के हिसाब से अपने आप दाम बनेगा।",
        discountGstTotalTitle = "डिस्काउंट, GST और कुल राशि",
        flatRs = "₹ सीधा",
        percentOff = "% छूट",
        discountLabel = "डिस्काउंट",
        subtotalLabel = "कुल जोड़",
        customerSpecialDisc = { p -> "ग्राहक स्पेशल ($p%)" },
        billDiscountLabel = "बिल डिस्काउंट",
        payableTotalLabel = "कुल देय राशि",
        payAndGenerateBillBtn = "पेमेंट लें और बिल बनाएं",
        selectCustomerTitle = "ग्राहक चुनें",
        searchNameOrPhone = "नाम या मोबाइल नंबर खोजें",
        noMatchingCustomers = "कोई सेव किया हुआ ग्राहक नहीं मिला।",
        newCustomerBtn = "नया ग्राहक",
        completePaymentTitle = "पेमेंट पूरा करें",
        payableLabel = "देय राशि",
        paidNowLabel = "अभी दिए (₹)",
        remainingBakiLabel = "बची बाकी राशि",
        scanAndPayUpi = "स्कैन करके UPI से पेमेंट करें",
        setUpiTip = "टिप: दुकान प्रोफाइल में अपना UPI आईडी डालें ताकि पैसे सीधे बैंक में आएं।",
        enterCustomerForBaki = "बाकी और स्पेशल डिस्काउंट के लिए ग्राहक की जानकारी डालें:",
        customerNameRequired = "ग्राहक का नाम *",
        mobileNumberLabel = "मोबाइल नंबर",
        nextVisitSpecialDiscLabel = "अगली बार के लिए स्पेशल डिस्काउंट (%)",
        confirmBillBtn = "बिल पक्का करें",
        walkInLabel = "नकद ग्राहक"
    ),
    weight = WeightStrings(
        unitKgMenu = "किलो (KG)",
        unitGramMenu = "ग्राम (Gram)",
        unitDropdownLabel = "वजन की इकाई (किलो / ग्राम)",
        stockUnitDropdownLabel = "भाव और स्टॉक इकाई (किलो / ग्राम)",
        restockUnitDropdownLabel = "स्टॉक जोड़ने की इकाई (किलो / ग्राम)",
        activeBhavKg = { r -> "किलो के हिसाब से भाव: $r / किलो" },
        activeBhavGram = { g, g100 -> "ग्राम के हिसाब से भाव: $g / ग्राम  ($g100 / 100 ग्राम)" },
        weightHintForKg = { gRate -> "1 ग्राम = $gRate • किलो या ₹ डालें, अपने आप हिसाब बनेगा" },
        weightHintForGram = { kgRate -> "1 किलो = $kgRate • ग्राम या ₹ डालें, अपने आप हिसाब बनेगा" },
        weightKgLabel = "वजन (किलो - KG)",
        weightGramLabel = "वजन (ग्राम - Gram)",
        amountInputLabel = "भाव / राशि (₹)",
        autoKg = "ऑटो किलो",
        autoGram = "ऑटो ग्राम",
        quickWeightTitle = "जल्दी वजन चुनें",
        quickAmountTitle = "जल्दी राशि चुनें",
        addToBillFormat = { w, amt -> "बिल में जोड़ें: $w • $amt" }
    ),
    stock = StockStrings(
        totalItemsKpi = "कुल सामान",
        lowStockKpi = "कम स्टॉक",
        stockValueKpi = "स्टॉक मूल्य",
        searchStockHint = "नाम या बारकोड से स्टॉक खोजें...",
        lowFilter = { c -> "कम ($c)" },
        looseKgFilter = "खुला किलो",
        unitFilter = "पीस/पैकेट",
        noStockFound = "कोई स्टॉक सामान नहीं मिला",
        loadStarterCatalogBtn = "शुरुआती किराना लिस्ट लोड करें",
        lowBadge = "कम",
        availableStockPrefix = "उपलब्ध स्टॉक: ",
        pcsLabel = "पीस",
        addNewProductTitle = "नया सामान जोड़ें",
        editProductTitle = "सामान सुधारें",
        productNameRequired = "सामान का नाम *",
        barcodeLabel = "बारकोड",
        perPiecePacket = "पीस / पैकेट के हिसाब से",
        looseKgGram = "खुला किलो / ग्राम",
        sellPerPc = "बिक्री ₹/पीस *",
        sellPerKg = "बिक्री ₹/किलो *",
        sellPerGram = "बिक्री ₹/ग्राम *",
        costPerPc = "खरीद ₹/पीस",
        costPerKg = "खरीद ₹/किलो",
        costPerGram = "खरीद ₹/ग्राम",
        stockPcs = "स्टॉक (पीस) *",
        stockKg = "स्टॉक (किलो) *",
        stockGram = "स्टॉक (ग्राम) *",
        lowAlertLabel = "कम अलर्ट",
        lowKgLabel = "कम (किलो)",
        lowGramLabel = "कम (ग्राम)",
        categoryHintLabel = "श्रेणी (सामान का आइकन)",
        saveProductBtn = "सामान सेव करें",
        addStockTitle = { n -> "स्टॉक जोड़ें: $n" },
        currentStockPrefix = "मौजूदा स्टॉक: ",
        qtyToAddLabel = { u -> "जोड़ने की मात्रा ($u)" },
        unitPieces = "पीस",
        unitKgShort = "किलो",
        unitGramsPlural = "ग्राम"
    ),
    khata = KhataStrings(
        totalBakiDue = "कुल बाकी (लेना है)",
        totalJamaReceived = "कुल जमा (प्राप्त)",
        searchCustomerHint = "ग्राहक का नाम या फोन खोजें...",
        allCount = { c -> "सभी ($c)" },
        bakiDueFilter = "बाकी बकाया",
        specialDiscFilter = "स्पेशल छूट",
        noCustomersYet = "अभी कोई ग्राहक नहीं है",
        noCustomersSubtitle = "बाकी-जमा का हिसाब रखने और अगली बार स्पेशल डिस्काउंट देने के लिए ग्राहक सेव करें।",
        noPhone = "फोन नहीं",
        visitsWord = "बार आए",
        spentWord = "कुल खर्च",
        bakiDueBadge = "बाकी है",
        advanceBadge = "एडवांस जमा",
        settledBadge = "हिसाब साफ",
        savedCustomerFallback = "सेव ग्राहक",
        currentBakiLabel = "मौजूदा बाकी",
        specialDiscountLabel = "स्पेशल डिस्काउंट",
        gotJamaBtn = "जमा मिला (₹)",
        giveBakiBtn = "बाकी लिखें (₹)",
        khataLedgerTitle = "बाकी और जमा खाता",
        noKhataTxYet = "अभी कोई खाता लेनदेन नहीं है।",
        recordJamaTitle = "जमा दर्ज करें (मिला)",
        addBakiTitle = "बाकी जोड़ें (दिया)",
        amountRsRequired = "राशि (₹) *",
        noteOptionalLabel = "नोट (वैकल्पिक)",
        khataPdfShareTitle = "खाता PDF प्रिंट और WhatsApp",
        printPdfBtn = { sz -> "PDF प्रिंट ($sz)" },
        whatsappPdfBtn = "WhatsApp PDF",
        whatsappMsgBtn = "WhatsApp मैसेज",
        itemsPurchasedTab = { c -> "खरीदा सामान ($c)" },
        ledgerTab = { c -> "बाकी/जमा ($c)" },
        noCustomerBillsYet = "इस ग्राहक के लिए अभी कोई बिल खरीद दर्ज नहीं है।",
        totalPurchasedLabel = "कुल खरीद"
    ),
    reports = ReportsStrings(
        dailyLabel = "दैनिक",
        weeklyLabel = "साप्ताहिक",
        monthlyLabel = "मासिक",
        periodTotalSales = { p -> "$p कुल बिक्री" },
        billsCountLabel = { c -> "$c बिल" },
        estProfitLabel = { p -> "अनुमानित लाभ: $p" },
        printOrShareReportTitle = { p -> "$p बिल रिपोर्ट प्रिंट या शेयर करें" },
        cashCollectedLabel = "नकद प्राप्त",
        upiCollectedLabel = "UPI से प्राप्त",
        bakiGivenLabel = "बाकी दिया",
        jamaReceivedLabel = "जमा प्राप्त",
        discountsGivenLabel = "दी गई छूट",
        salesTrendTitle = { p -> "$p बिक्री ग्राफ" },
        topSellingProductsTitle = "सबसे ज्यादा बिकने वाला सामान",
        periodBillsTapTitle = { p, c -> "$p बिल ($c) — रसीद के लिए टैप करें" },
        noBillsForPeriod = { p -> "$p अवधि के लिए अभी कोई बिल नहीं है।" }
    ),
    shop = ShopSettingsStrings(
        appLanguageCardTitle = "ऐप की भाषा (App Language)",
        appLanguageSubtitle = "अपनी पसंद की भाषा चुनें जिसमें आप आसानी से काम कर सकें।",
        trialActiveTitle = "1 महीने का फ्री ट्रायल चालू है",
        proPlanActiveTitle = "दीवान किराना स्टोर प्रो",
        trialEndedTitle = "फ्री ट्रायल समाप्त हुआ",
        daysLeftCount = { d -> "$d दिन बाकी" },
        subscriptionDesc = "30 दिन बिल्कुल मुफ्त इस्तेमाल करें। 1 महीने के बाद अनलिमिटेड बिलिंग और क्लाउड बैकअप के लिए प्लान चुनें:",
        monthlyPlanTitle = "मासिक प्लान",
        yearlyPlanTitle = "वार्षिक प्लान",
        monthlySubtitle = "₹199 / महीना",
        yearlySubtitle = "₹1,499 / साल (37% बचत)",
        activeBtn = "चालू है",
        activateBtn = "शुरू करें",
        shopLogoDetailsTitle = "दुकान लोगो और बिल विवरण",
        dukanLogoLabel = "दुकान लोगो (हर बिल पर दिखेगा)",
        changeLogoBtn = "लोगो बदलें",
        dukanNameRequired = "दुकान का नाम *",
        shopAddressPrinted = "दुकान का पता (बिल पर छपेगा)",
        mobilePrinted = "मोबाइल नंबर (बिल पर छपेगा)",
        merchantUpiLabel = "व्यापारी UPI आईडी (पेमेंट QR के लिए)",
        gstinOptionalLabel = "GSTIN नंबर (वैकल्पिक)",
        defaultGstRateLabel = "डिफ़ॉल्ट GST दर (GST चालू होने पर)",
        saveShopDetailsBtn = "दुकान विवरण सेव करें",
        accountAppLockTitle = "अकाउंट और ऐप लॉक",
        askLoginOnOpen = "ऐप खोलते समय लॉगिन आईडी और पासवर्ड पूछें",
        lockLoginBtn = "लॉक / लॉगिन",
        signOutBtn = "साइन आउट"
    ),
    receipt = ReceiptAndScannerStrings(
        billGeneratedTitle = "बिल बन गया",
        addShopAddressPrompt = "दुकान टैब में पता जोड़ें",
        addMobilePrompt = "दुकान टैब में मोबाइल नंबर जोड़ें",
        billNumberPrefix = "बिल",
        customerPrefix = "ग्राहक",
        tableItemCol = "सामान",
        tableAmountCol = "राशि",
        netTotalLabel = "कुल देय राशि",
        paidPrefix = "दिया गया",
        bakiDueLine = "बाकी (बकाया)",
        printSizeTitle = { s -> "प्रिंट साइज ($s)" },
        printSizedBillBtn = { s -> "$s बिल प्रिंट करें" },
        saveCustomerSpecialBtn = "ग्राहक सेव करें और स्पेशल छूट दें",
        saveCustomerDialogTitle = "ग्राहक और डिस्काउंट सेव करें",
        editCustomerDialogTitle = "ग्राहक विवरण सुधारें",
        whatsappMobileLabel = "व्हाट्सएप / मोबाइल नंबर",
        addressAreaLabel = "पता / क्षेत्र",
        thankYouMessage = "खरीदारी के लिए धन्यवाद!",
        scanProductBarcodeTitle = "सामान का बारकोड स्कैन करें",
        scanForBillTitle = "बिल के लिए सामान स्कैन करें",
        scanForProductTitle = "सामान के लिए बारकोड स्कैन करें",
        pointCameraPrompt = "बारकोड या QR पर कैमरा रखें",
        cameraPermissionPrompt = "बारकोड स्कैन करने के लिए कैमरे की अनुमति जरूरी है।",
        allowCameraBtn = "कैमरा चालू करें",
        manualBarcodeLabel = "या बारकोड नंबर लिखें",
        lookupBtn = "खोजें"
    )
)

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.GUJARATI -> GujaratiStrings
    AppLanguage.HINDI -> HindiStrings
}

@Composable
fun LanguageSelectorRow(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "lang_option"
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_row")
    ) {
        AppLanguage.entries.forEachIndexed { idx, lang ->
            SegmentedButton(
                selected = selectedLanguage == lang,
                onClick = { onLanguageSelected(lang) },
                shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size),
                modifier = Modifier.testTag("${testTagPrefix}_${lang.code}")
            ) {
                Text(
                    text = lang.nativeLabel,
                    fontWeight = if (selectedLanguage == lang) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

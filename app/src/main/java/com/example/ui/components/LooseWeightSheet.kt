package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.AppStrings
import com.example.util.CurrencyAndWeightUtils
import com.example.util.LocalAppStrings
import java.util.Locale

enum class WeightUnitMode(
    val shortLabel: String
) {
    KG("kg"),
    GRAM("g");

    fun label(s: AppStrings): String = when (this) {
        KG -> s.unitKgMenu
        GRAM -> s.unitGramMenu
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightUnitDropdown(
    selectedUnit: WeightUnitMode,
    onUnitSelected: (WeightUnitMode) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    testTag: String = "weight_unit_dropdown"
) {
    val s = LocalAppStrings.current
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedUnit.label(s),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .testTag(testTag)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            WeightUnitMode.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label(s),
                            fontWeight = if (option == selectedUnit) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        expanded = false
                        onUnitSelected(option)
                    },
                    modifier = Modifier.testTag("${testTag}_${option.name.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LooseWeightCalculatorSheet(
    product: Product,
    onAddToBill: (kgQuantity: Double) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedUnit by remember { mutableStateOf(WeightUnitMode.KG) }
    var weightText by remember { mutableStateOf("1") }
    var rupeesText by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.2f",
                CurrencyAndWeightUtils.kgToRupees(1.0, product.pricePerUnit)
            )
        )
    }

    val enteredWeight = weightText.toDoubleOrNull() ?: 0.0
    val kgValue = when (selectedUnit) {
        WeightUnitMode.KG -> enteredWeight
        WeightUnitMode.GRAM -> enteredWeight / 1000.0
    }
    val rupeesValue = rupeesText.toDoubleOrNull() ?: 0.0

    fun recalculatePriceForUnit(rawWeight: Double, unit: WeightUnitMode): Double {
        return when (unit) {
            WeightUnitMode.KG -> CurrencyAndWeightUtils.kgToRupees(rawWeight, product.pricePerUnit)
            WeightUnitMode.GRAM -> CurrencyAndWeightUtils.gramsToRupees(rawWeight, product.pricePerUnit)
        }
    }

    fun formatWeightInput(value: Double, unit: WeightUnitMode): String {
        val clean = value.coerceAtLeast(0.0)
        return when (unit) {
            WeightUnitMode.KG -> {
                if (clean % 1.0 == 0.0) clean.toInt().toString()
                else String.format(Locale.US, "%.3f", clean).trimEnd('0').trimEnd('.')
            }
            WeightUnitMode.GRAM -> {
                if (clean % 1.0 == 0.0) clean.toInt().toString()
                else String.format(Locale.US, "%.1f", clean)
            }
        }
    }

    fun setQuickWeight(value: Double, unit: WeightUnitMode) {
        selectedUnit = unit
        weightText = formatWeightInput(value, unit)
        val price = recalculatePriceForUnit(value, unit)
        rupeesText = String.format(Locale.US, "%.2f", price)
    }

    fun setFromRupees(rupees: Double) {
        val cleanRupees = rupees.coerceAtLeast(0.0)
        rupeesText = if (cleanRupees % 1.0 == 0.0) cleanRupees.toInt().toString()
        else String.format(Locale.US, "%.2f", cleanRupees)
        weightText = when (selectedUnit) {
            WeightUnitMode.KG -> formatWeightInput(
                CurrencyAndWeightUtils.rupeesToKg(cleanRupees, product.pricePerUnit),
                WeightUnitMode.KG
            )
            WeightUnitMode.GRAM -> formatWeightInput(
                CurrencyAndWeightUtils.rupeesToGrams(cleanRupees, product.pricePerUnit),
                WeightUnitMode.GRAM
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Scale,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${s.availableStockPrefix}${CurrencyAndWeightUtils.formatShortWeight(product.stockQuantity)}  •  ${CurrencyAndWeightUtils.formatInr(product.pricePerUnit)}/kg",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = s.close)
                }
            }

            // Unit selector dropdown: KG vs Gram
            WeightUnitDropdown(
                selectedUnit = selectedUnit,
                onUnitSelected = { newUnit ->
                    selectedUnit = newUnit
                    val currentNum = weightText.toDoubleOrNull()
                    if (currentNum != null && currentNum >= 0.0) {
                        val updatedPrice = recalculatePriceForUnit(currentNum, newUnit)
                        rupeesText = String.format(Locale.US, "%.2f", updatedPrice)
                    }
                },
                label = s.unitDropdownLabel,
                testTag = "loose_unit_dropdown"
            )

            // Active Rate Pill reflecting KG or Gram rate
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (selectedUnit == WeightUnitMode.KG) {
                            s.activeBhavKg(CurrencyAndWeightUtils.formatInr(product.pricePerUnit))
                        } else {
                            s.activeBhavGram(
                                CurrencyAndWeightUtils.formatPerGramRate(product.pricePerUnit),
                                CurrencyAndWeightUtils.formatPer100gRate(product.pricePerUnit)
                            )
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = if (selectedUnit == WeightUnitMode.KG) {
                            s.weightHintForKg(CurrencyAndWeightUtils.formatPerGramRate(product.pricePerUnit))
                        } else {
                            s.weightHintForGram(CurrencyAndWeightUtils.formatInr(product.pricePerUnit))
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { input ->
                        weightText = input
                        val num = input.toDoubleOrNull()
                        if (num != null && num >= 0.0) {
                            val p = recalculatePriceForUnit(num, selectedUnit)
                            rupeesText = String.format(Locale.US, "%.2f", p)
                        } else if (input.isBlank()) {
                            rupeesText = ""
                        }
                    },
                    label = {
                        Text(if (selectedUnit == WeightUnitMode.KG) s.weightKgLabel else s.weightGramLabel)
                    },
                    suffix = { Text(selectedUnit.shortLabel) },
                    supportingText = {
                        val altText = if (selectedUnit == WeightUnitMode.KG) {
                            "= ${(kgValue * 1000.0).toInt()} g"
                        } else {
                            String.format(Locale.US, "= %.3f kg", kgValue)
                        }
                        Text(
                            text = altText,
                            fontFamily = JetBrainsMonoFamily
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("loose_grams_input")
                )

                OutlinedTextField(
                    value = rupeesText,
                    onValueChange = { input ->
                        rupeesText = input
                        val r = input.toDoubleOrNull()
                        if (r != null && r >= 0.0) {
                            weightText = when (selectedUnit) {
                                WeightUnitMode.KG -> formatWeightInput(
                                    CurrencyAndWeightUtils.rupeesToKg(r, product.pricePerUnit),
                                    WeightUnitMode.KG
                                )
                                WeightUnitMode.GRAM -> formatWeightInput(
                                    CurrencyAndWeightUtils.rupeesToGrams(r, product.pricePerUnit),
                                    WeightUnitMode.GRAM
                                )
                            }
                        } else if (input.isBlank()) {
                            weightText = ""
                        }
                    },
                    label = { Text(s.amountInputLabel) },
                    prefix = { Text("₹") },
                    supportingText = {
                        Text(
                            text = if (selectedUnit == WeightUnitMode.KG) s.autoKg else s.autoGram,
                            fontFamily = JetBrainsMonoFamily
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("loose_rupees_input")
                )
            }

            Text(
                text = s.quickWeightTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple(100.0, WeightUnitMode.GRAM, "100g"),
                    Triple(250.0, WeightUnitMode.GRAM, "250g"),
                    Triple(500.0, WeightUnitMode.GRAM, "500g"),
                    Triple(1.0, WeightUnitMode.KG, "1 kg"),
                    Triple(2.0, WeightUnitMode.KG, "2 kg"),
                    Triple(5.0, WeightUnitMode.KG, "5 kg")
                ).forEach { (qty, unit, label) ->
                    AssistChip(
                        onClick = { setQuickWeight(qty, unit) },
                        label = { Text(label) }
                    )
                }
            }

            Text(
                text = s.quickAmountTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10, 20, 50, 100, 200).forEach { amt ->
                    AssistChip(
                        onClick = { setFromRupees(amt.toDouble()) },
                        label = { Text("₹$amt") }
                    )
                }
            }

            Button(
                onClick = {
                    if (kgValue > 0.0) {
                        onAddToBill(kgValue)
                    }
                },
                enabled = kgValue > 0.0 && rupeesValue > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("loose_add_to_bill_button")
            ) {
                Text(
                    text = s.addToBillFormat(
                        CurrencyAndWeightUtils.formatWeightFromKg(kgValue),
                        CurrencyAndWeightUtils.formatInr(rupeesValue)
                    ),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

package com.example.ui.screens.workspaces

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PosLineItemEntity
import com.example.ui.MultiAgentUiState
import com.example.ui.components.EmptyWorkspaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.formatCurrency
import com.example.ui.screens.shareTextReport
import com.example.ui.theme.XrAmber
import java.util.Locale
import kotlin.math.roundToLong

private val TAX_PRESETS = listOf(0.0, 5.0, 8.25, 10.0, 15.0)

@Composable
fun PosWorkspace(
    uiState: MultiAgentUiState,
    onAddItem: (sku: String, label: String, qty: Int, unitPriceCents: Long, taxable: Boolean) -> Unit,
    onUpdateQuantity: (PosLineItemEntity, Int) -> Unit,
    onDeleteItem: (PosLineItemEntity) -> Unit,
    onClearRegister: () -> Unit,
    onSetTaxRate: (Double) -> Unit,
    onSendSummary: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var sku by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var taxable by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, XrAmber.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "REGISTER TOTAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCurrency(uiState.posGrandTotalCents),
                                style = MaterialTheme.typography.displaySmall,
                                color = XrAmber
                            )
                        }
                        StatusPill(
                            text = "${uiState.posItems.sumOf { it.quantity }} UNITS",
                            accent = XrAmber
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Subtotal: ${formatCurrency(uiState.posSubtotalCents)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tax (${String.format(Locale.US, "%.2f", uiState.taxRatePercent)}%): ${formatCurrency(uiState.posTaxCents)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TAX_PRESETS.forEach { preset ->
                            FilterChip(
                                selected = uiState.taxRatePercent == preset,
                                onClick = { onSetTaxRate(preset) },
                                label = { Text("${preset}%") }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.ui.components.TintedActionButton(
                            text = "Share",
                            icon = Icons.Rounded.Share,
                            accent = XrAmber,
                            onClick = {
                                if (uiState.posItems.isEmpty()) {
                                    onNotify("Add a SKU line item first")
                                } else {
                                    val receipt = buildString {
                                        appendLine("XR POS RECEIPT SUMMARY")
                                        uiState.posItems.forEach { item ->
                                            appendLine("${item.quantity}x ${item.sku} ${item.label} = ${formatCurrency(item.unitPriceCents * item.quantity)}")
                                        }
                                        appendLine("Subtotal: ${formatCurrency(uiState.posSubtotalCents)}")
                                        appendLine("Tax (${uiState.taxRatePercent}%): ${formatCurrency(uiState.posTaxCents)}")
                                        appendLine("Total: ${formatCurrency(uiState.posGrandTotalCents)}")
                                    }.trim()
                                    shareTextReport(context, "POS Receipt Summary", receipt)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_share_receipt")
                        )
                        com.example.ui.components.GradientGraphicButton(
                            text = "Route to Admin",
                            colors = listOf(XrAmber, com.example.ui.theme.XrOrange),
                            onClick = onSendSummary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_route_summary")
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Add SKU Line Item",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = sku,
                            onValueChange = {
                                sku = it
                                errorText = null
                            },
                            label = { Text("SKU") },
                            placeholder = { Text("XR-101") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.42f)
                                .testTag("pos_sku_input")
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = {
                                priceText = it
                                errorText = null
                            },
                            label = { Text("Unit $") },
                            placeholder = { Text("29.99") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.58f)
                                .testTag("pos_price_input")
                        )
                    }
                    OutlinedTextField(
                        value = label,
                        onValueChange = {
                            label = it
                            errorText = null
                        },
                        label = { Text("Item label") },
                        placeholder = { Text("USB-C Link Cable 5m") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_label_input")
                    )
                    if (errorText != null) {
                        Text(
                            text = errorText.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { taxable = !taxable },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Apply sales tax", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = taxable, onCheckedChange = { taxable = it })
                    }
                    com.example.ui.components.GradientGraphicButton(
                        text = "Add to Register",
                        colors = listOf(XrAmber, com.example.ui.theme.XrOrange),
                        onClick = {
                            val parsed = priceText.toDoubleOrNull()
                            if (sku.isBlank() || label.isBlank() || parsed == null || parsed < 0.0) {
                                errorText = "Enter valid SKU, item label, and numeric price."
                            } else {
                                onAddItem(sku, label, 1, (parsed * 100.0).roundToLong(), taxable)
                                sku = ""
                                label = ""
                                priceText = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_add_item_button")
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "ACTIVE SKUS (${uiState.posItems.size})",
                trailing = {
                    if (uiState.posItems.isNotEmpty()) {
                        TextButton(onClick = onClearRegister) {
                            Text("Clear")
                        }
                    }
                }
            )
        }

        if (uiState.posItems.isEmpty()) {
            item {
                EmptyWorkspaceCard(
                    icon = Icons.Rounded.PointOfSale,
                    title = "Register is empty",
                    message = "Add SKU line items to compute live totals, apply tax presets, and generate receipt summaries.",
                    accent = XrAmber
                )
            }
        } else {
            items(uiState.posItems, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = item.sku,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = XrAmber
                                )
                                if (!item.taxable) {
                                    StatusPill(text = "TAX-FREE", accent = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${formatCurrency(item.unitPriceCents)} ea · Line: ${formatCurrency(item.unitPriceCents * item.quantity)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onUpdateQuantity(item, item.quantity - 1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                        }
                        Text(
                            text = item.quantity.toString(),
                            style = MaterialTheme.typography.titleSmall
                        )
                        IconButton(onClick = { onUpdateQuantity(item, item.quantity + 1) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                        }
                        IconButton(onClick = { onDeleteItem(item) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove line item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

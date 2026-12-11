package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SlipPickEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.ResponsibleDisclaimerCard
import com.example.ui.theme.LocalGoalEdgeColors
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import java.util.Locale

private val CURRENCY_OPTIONS = listOf("$", "UGX", "KES", "€", "£")
private val STAKE_PRESETS = listOf(5.0, 10.0, 25.0, 50.0, 100.0)

@Composable
fun BetSlipScreen(
    slipPicks: List<SlipPickEntity>,
    preferences: UserPreferences,
    onUpdateStake: (Double) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onRemovePick: (String) -> Unit,
    onClearSlip: () -> Unit,
    onAutoBuildBankerSlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalGoalEdgeColors.current

    var stakeInput by remember(preferences.stakeAmount) {
        mutableStateOf(
            if (preferences.stakeAmount % 1.0 == 0.0) {
                preferences.stakeAmount.toInt().toString()
            } else {
                preferences.stakeAmount.toString()
            }
        )
    }

    LaunchedEffect(preferences.stakeAmount) {
        val formatted = if (preferences.stakeAmount % 1.0 == 0.0) {
            preferences.stakeAmount.toInt().toString()
        } else {
            preferences.stakeAmount.toString()
        }
        if (stakeInput.toDoubleOrNull() != preferences.stakeAmount) {
            stakeInput = formatted
        }
    }

    val totalOdds = if (slipPicks.isEmpty()) 0.0 else slipPicks.fold(1.0) { acc, leg -> acc * leg.odds }
    val avgConfidence = if (slipPicks.isEmpty()) 0 else slipPicks.map { it.confidencePercent }.average().toInt()
    val potentialReturn = preferences.stakeAmount * totalOdds

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Quick Auto-Build
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Bet Slip Builder",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${slipPicks.size} selection${if (slipPicks.size == 1) "" else "s"} in accumulator",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (slipPicks.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearSlip,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clear_slip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.clear_slip))
                    }
                }
            }
        }

        // Accumulator Summary & Stake Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                border = BorderStroke(1.dp, semantic.bankerGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "TOTAL ODDS",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (slipPicks.isEmpty()) "0.00" else String.format(Locale.US, "%.2f", totalOdds),
                                style = MonoMetricLarge,
                                color = semantic.bankerGold
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "AVG CONFIDENCE",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (slipPicks.isEmpty()) "--" else "$avgConfidence%",
                                style = MonoMetricLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "EST. PAYOUT",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${preferences.currencySymbol}${String.format(Locale.US, "%.2f", potentialReturn)}",
                                style = MonoMetricLarge,
                                color = semantic.bankerGold
                            )
                        }
                    }

                    // Currency selector
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CURRENCY_OPTIONS) { symbol ->
                            FilterChip(
                                selected = preferences.currencySymbol == symbol,
                                onClick = { onUpdateCurrency(symbol) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("currency_chip_$symbol"),
                                label = { Text(symbol) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = stakeInput,
                        onValueChange = { raw ->
                            stakeInput = raw
                            raw.toDoubleOrNull()?.let { parsed ->
                                if (parsed > 0) onUpdateStake(parsed)
                            }
                        },
                        label = { Text("Stake (${preferences.currencySymbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stake_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(STAKE_PRESETS) { preset ->
                            OutlinedButton(
                                onClick = { onUpdateStake(preset) },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("${preferences.currencySymbol}${preset.toInt()}")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAutoBuildBankerSlip,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("slip_auto_banker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = semantic.bankerGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("2-Fold Banker")
                        }

                        Button(
                            onClick = {
                                val slipText = buildShareSlipText(
                                    picks = slipPicks,
                                    totalOdds = totalOdds,
                                    currency = preferences.currencySymbol,
                                    stake = preferences.stakeAmount,
                                    payout = potentialReturn
                                )
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, slipText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share GoalEdge Slip"))
                            },
                            enabled = slipPicks.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_slip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.share_slip))
                        }
                    }
                }
            }
        }

        // Empty State or Legs
        if (slipPicks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_slip_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Your slip is empty",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap Add to Slip on any daily tip or auto-build today's 2-Fold Banker accumulator.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onAutoBuildBankerSlip,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(stringResource(R.string.build_banker_slip))
                        }
                    }
                }
            }
        } else {
            items(slipPicks, key = { it.tipId }) { leg ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slip_leg_${leg.tipId}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${leg.leagueName} • ${leg.marketTag}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = leg.matchTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${leg.pickLabel} • ${leg.confidencePercent}% conf.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "@%.2f", leg.odds),
                            style = MonoMetricMedium,
                            color = semantic.bankerGold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { onRemovePick(leg.tipId) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("remove_slip_leg_${leg.tipId}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Remove selection",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            ResponsibleDisclaimerCard()
        }
    }
}

private fun buildShareSlipText(
    picks: List<SlipPickEntity>,
    totalOdds: Double,
    currency: String,
    stake: Double,
    payout: Double
): String = buildString {
    appendLine("GoalEdge Daily Accumulator")
    appendLine("--------------------------")
    picks.forEachIndexed { idx, leg ->
        appendLine("${idx + 1}. ${leg.matchTitle} (${leg.leagueName})")
        appendLine("   [${leg.marketTag}] ${leg.pickLabel} @${String.format(Locale.US, "%.2f", leg.odds)} (${leg.confidencePercent}%)")
    }
    appendLine("--------------------------")
    appendLine("Total Odds: ${String.format(Locale.US, "%.2f", totalOdds)}")
    appendLine("Stake: $currency${String.format(Locale.US, "%.2f", stake)} -> Est. Return: $currency${String.format(Locale.US, "%.2f", payout)}")
    appendLine("Data-driven analysis • Play responsibly.")
}

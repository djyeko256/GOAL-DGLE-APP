package com.example.ui.screens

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
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.local.AppThemeMode
import com.example.data.local.UserPreferences
import com.example.data.remote.SUPPORTED_LEAGUES
import com.example.ui.components.CustomerCareCard
import com.example.ui.components.ResponsibleDisclaimerCard
import com.example.ui.viewmodel.MarketFocusFilter

private val CURRENCY_LIST = listOf("$", "UGX", "KES", "€", "£")
private val BANKER_THRESHOLDS = listOf(75, 80, 85)

private enum class ConfirmClearTarget {
    DAILY_CACHE,
    CUSTOM_HISTORY,
    BET_SLIP
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onUpdateStake: (Double) -> Unit,
    onSetDefaultLeague: (String) -> Unit,
    onSetDefaultMarketFocus: (MarketFocusFilter) -> Unit,
    onSetBankerThreshold: (Int) -> Unit,
    onSetBankerOnlyDefault: (Boolean) -> Unit,
    onClearDailyCache: () -> Unit,
    onClearCustomHistory: () -> Unit,
    onClearSlip: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingClear by remember { mutableStateOf<ConfirmClearTarget?>(null) }

    var stakeText by remember(preferences.stakeAmount) {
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
        if (stakeText.toDoubleOrNull() != preferences.stakeAmount) {
            stakeText = formatted
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Customize theme, betting defaults, and cached data",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 1. Appearance
        item {
            SettingsSectionCard(
                title = "Appearance",
                icon = Icons.Filled.Palette
            ) {
                Text(
                    text = "Theme Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                val modes = AppThemeMode.entries
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = preferences.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                            modifier = Modifier.testTag("settings_theme_${mode.name}")
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // 2. Betting & Feed Defaults
        item {
            SettingsSectionCard(
                title = "Betting & Feed Defaults",
                icon = Icons.Filled.Tune
            ) {
                Text(
                    text = "Preferred Currency",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CURRENCY_LIST) { symbol ->
                        FilterChip(
                            selected = preferences.currencySymbol == symbol,
                            onClick = { onUpdateCurrency(symbol) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_currency_$symbol"),
                            label = { Text(symbol) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = stakeText,
                    onValueChange = { raw ->
                        stakeText = raw
                        raw.toDoubleOrNull()?.let { parsed ->
                            if (parsed > 0) onUpdateStake(parsed)
                        }
                    },
                    label = { Text("Default Stake (${preferences.currencySymbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_stake_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Default League Filter",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SUPPORTED_LEAGUES, key = { it.slug }) { league ->
                        FilterChip(
                            selected = preferences.defaultLeague == league.slug,
                            onClick = { onSetDefaultLeague(league.slug) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_league_${league.slug}"),
                            label = { Text(league.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Default Market Focus",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                val markets = MarketFocusFilter.entries
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    markets.forEachIndexed { idx, focus ->
                        SegmentedButton(
                            selected = preferences.defaultMarketFocus == focus.name,
                            onClick = { onSetDefaultMarketFocus(focus) },
                            shape = SegmentedButtonDefaults.itemShape(idx, markets.size),
                            modifier = Modifier.testTag("settings_market_${focus.name}")
                        ) {
                            Text(
                                text = when (focus) {
                                    MarketFocusFilter.ALL -> "All"
                                    MarketFocusFilter.ONE_X_TWO -> "1X2"
                                    MarketFocusFilter.OVERS -> "Overs"
                                    MarketFocusFilter.GOAL_GOAL -> "GG / NG"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Banker Confidence Threshold",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    BANKER_THRESHOLDS.forEachIndexed { idx, pct ->
                        SegmentedButton(
                            selected = preferences.bankerThreshold == pct,
                            onClick = { onSetBankerThreshold(pct) },
                            shape = SegmentedButtonDefaults.itemShape(idx, BANKER_THRESHOLDS.size),
                            modifier = Modifier.testTag("settings_banker_$pct")
                        ) {
                            Text("$pct%+", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Banker Picks Only by Default",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Filter daily slate to ${preferences.bankerThreshold}%+ picks on launch",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = preferences.bankerOnlyDefault,
                        onCheckedChange = onSetBankerOnlyDefault,
                        modifier = Modifier.testTag("settings_banker_only_switch")
                    )
                }
            }
        }

        // 3. Storage & Cache Management
        item {
            SettingsSectionCard(
                title = "Data & Cache",
                icon = Icons.Filled.DeleteSweep
            ) {
                OutlinedButton(
                    onClick = { pendingClear = ConfirmClearTarget.DAILY_CACHE },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_clear_cache_button")
                ) {
                    Text("Refresh & Clear Daily Tips Cache")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { pendingClear = ConfirmClearTarget.CUSTOM_HISTORY },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_clear_history_button")
                ) {
                    Text("Clear Saved Custom Analyses")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { pendingClear = ConfirmClearTarget.BET_SLIP },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_clear_slip_button")
                ) {
                    Text("Clear Active Bet Slip")
                }
            }
        }

        // 4. Customer Care
        item {
            CustomerCareCard(onShowMessage = onShowMessage)
        }

        // 5. About & Responsible Play
        item {
            SettingsSectionCard(
                title = "About GoalEdge",
                icon = Icons.Filled.Info
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "App Version",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = BuildConfig.VERSION_NAME,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Markets Covered",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "1X2 • Overs • Goal Goal",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            ResponsibleDisclaimerCard()
        }
    }

    pendingClear?.let { target ->
        val (title, body) = when (target) {
            ConfirmClearTarget.DAILY_CACHE ->
                "Clear Daily Tips Cache?" to "Unbookmarked daily tips will be cleared and freshly regenerated from live fixtures."
            ConfirmClearTarget.CUSTOM_HISTORY ->
                "Clear Saved Analyses?" to "All saved custom match breakdowns in the Analyze tab will be permanently removed."
            ConfirmClearTarget.BET_SLIP ->
                "Clear Active Bet Slip?" to "All selections currently on your Bet Slip will be removed."
        }
        AlertDialog(
            onDismissRequest = { pendingClear = null },
            title = { Text(title) },
            text = { Text(body) },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (target) {
                            ConfirmClearTarget.DAILY_CACHE -> onClearDailyCache()
                            ConfirmClearTarget.CUSTOM_HISTORY -> onClearCustomHistory()
                            ConfirmClearTarget.BET_SLIP -> onClearSlip()
                        }
                        pendingClear = null
                    },
                    modifier = Modifier.testTag("confirm_clear_dialog_button")
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingClear = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

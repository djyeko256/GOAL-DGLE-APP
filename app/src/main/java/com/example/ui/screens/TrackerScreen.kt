package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyTipEntity
import com.example.ui.components.OutcomeStatusPill
import com.example.ui.components.ResponsibleDisclaimerCard
import com.example.ui.theme.LocalGoalEdgeColors
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import java.util.Locale

private val TRACKER_FILTERS = listOf("ALL", "BOOKMARKED", "WON", "LOST", "PENDING")

@Composable
fun TrackerScreen(
    trackedTips: List<DailyTipEntity>,
    onOpenSettings: () -> Unit,
    onUpdateOutcome: (String, String) -> Unit,
    onOpenTipDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalGoalEdgeColors.current
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }

    val wonCount = trackedTips.count { it.outcomeStatus == "WON" }
    val lostCount = trackedTips.count { it.outcomeStatus == "LOST" }
    val settledCount = wonCount + lostCount
    val winRate = if (settledCount > 0) (wonCount * 100) / settledCount else 0
    val bookmarkedCount = trackedTips.count { it.isBookmarked }

    val filtered = trackedTips.filter { tip ->
        when (selectedFilter) {
            "BOOKMARKED" -> tip.isBookmarked
            "WON" -> tip.outcomeStatus == "WON"
            "LOST" -> tip.outcomeStatus == "LOST"
            "PENDING" -> tip.outcomeStatus == "PENDING"
            else -> true
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Performance & Saved",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Track settled picks and bookmarked tips",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("tracker_open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Open settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiTile(
                    label = "WIN RATE",
                    value = if (settledCount > 0) "$winRate%" else "--",
                    valueColor = semantic.wonBadge,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "WON / LOST",
                    value = "$wonCount / $lostCount",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "SAVED",
                    value = "$bookmarkedCount",
                    valueColor = semantic.bankerGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TRACKER_FILTERS) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tracker_filter_$filter"),
                        label = {
                            Text(
                                filter.lowercase(Locale.US)
                                    .replaceFirstChar { it.uppercase() }
                            )
                        }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_tracker_card"),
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
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = null,
                            tint = semantic.bankerGold,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No tracked picks yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Bookmark daily tips or wait for matches to finish to track your win rate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onOpenTipDetail(tip.id) }
                        .testTag("tracked_card_${tip.matchId}"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${tip.dateKey} • ${tip.leagueName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutcomeStatusPill(status = tip.outcomeStatus)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${tip.homeTeam} vs ${tip.awayTeam}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (tip.homeScore.isNotBlank() && tip.awayScore.isNotBlank()) {
                            Text(
                                text = "Score: ${tip.homeScore} - ${tip.awayScore} (${tip.statusDetail})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tip.recommendedPick,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = String.format(Locale.US, "@%.2f", tip.estimatedOdds),
                                style = MonoMetricMedium,
                                color = semantic.bankerGold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val outcomes = listOf("PENDING", "WON", "LOST")
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            outcomes.forEachIndexed { idx, outcome ->
                                SegmentedButton(
                                    selected = tip.outcomeStatus == outcome,
                                    onClick = { onUpdateOutcome(tip.id, outcome) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, outcomes.size),
                                    modifier = Modifier.testTag("outcome_${tip.matchId}_$outcome")
                                ) {
                                    Text(
                                        text = outcome.lowercase(Locale.US)
                                            .replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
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

@Composable
private fun KpiTile(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MonoMetricLarge,
                color = valueColor
            )
        }
    }
}

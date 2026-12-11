package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailyTipEntity
import com.example.data.local.SlipPickEntity
import com.example.data.remote.SUPPORTED_LEAGUES
import com.example.data.repository.MarketPickType
import com.example.data.repository.dateKeyOffset
import com.example.data.repository.formatReadableDate
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.ResponsibleDisclaimerCard
import com.example.ui.components.TeamCrest
import com.example.ui.components.TipPickCard
import com.example.ui.theme.LocalGoalEdgeColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.viewmodel.MarketFocusFilter
import com.example.ui.viewmodel.RefreshUiState
import java.util.Locale

@Composable
fun TodayTipsScreen(
    tips: List<DailyTipEntity>,
    slipPicks: List<SlipPickEntity>,
    selectedDateOffset: Int,
    selectedLeague: String,
    selectedMarketFocus: MarketFocusFilter,
    bankerOnly: Boolean,
    refreshState: RefreshUiState,
    onSelectDateOffset: (Int) -> Unit,
    onSelectLeague: (String) -> Unit,
    onSelectMarketFocus: (MarketFocusFilter) -> Unit,
    onToggleBankerOnly: () -> Unit,
    onRefreshTips: (Boolean) -> Unit,
    onAutoBuildBankerSlip: () -> Unit,
    onOpenTipDetail: (String) -> Unit,
    onToggleSlip: (DailyTipEntity, MarketPickType, Boolean) -> Unit,
    onToggleBookmark: (DailyTipEntity) -> Unit,
    onNavigateToAnalyze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalGoalEdgeColors.current
    val slipIds = slipPicks.map { it.tipId }.toSet()
    val bankerPicks = tips.filter { it.isBankerOfDay || it.confidencePercent >= 82 }.take(4)
    val avgConfidence = if (tips.isNotEmpty()) tips.map { it.confidencePercent }.average().toInt() else 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Stadium Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_stadium_hero_1796971108883),
                        contentDescription = "Stadium pitch under floodlights",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        semantic.heroScrimBottom.copy(alpha = 0.35f),
                                        semantic.heroScrimBottom.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "1X2 • Overs • Goal Goal",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { onRefreshTips(true) },
                                enabled = refreshState !is RefreshUiState.Loading,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("refresh_tips_button"),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = stringResource(R.string.refresh_tips),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Refresh", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Column {
                            Text(
                                text = "GoalEdge Daily Slate",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatReadableDate(dateKeyOffset(selectedDateOffset))} • ${tips.size} matches${if (avgConfidence > 0) " • Avg $avgConfidence% conf." else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(-1 to "Yesterday", 0 to "Today", 1 to "Tomorrow").forEach { (offset, label) ->
                                    val selected = selectedDateOffset == offset
                                    Surface(
                                        modifier = Modifier
                                            .height(36.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { onSelectDateOffset(offset) }
                                            .testTag("date_pill_$offset"),
                                        color = if (selected) {
                                            semantic.bankerGold
                                        } else {
                                            Color.White.copy(alpha = 0.14f)
                                        },
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) semantic.bankerOnGold else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Market Focus Switcher: All Markets | 1X2 | Overs | Goal Goal (GG)
        item {
            val markets = MarketFocusFilter.entries
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("market_focus_bar")
            ) {
                markets.forEachIndexed { index, focus ->
                    SegmentedButton(
                        selected = selectedMarketFocus == focus,
                        onClick = { onSelectMarketFocus(focus) },
                        shape = SegmentedButtonDefaults.itemShape(index, markets.size),
                        modifier = Modifier.testTag("market_focus_${focus.name}")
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
        }

        // 3. League & Banker Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = bankerOnly,
                        onClick = onToggleBankerOnly,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("filter_banker_only"),
                        label = { Text("Banker 80%+") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = semantic.bankerGoldContainer,
                            selectedLabelColor = semantic.bankerGold,
                            selectedLeadingIconColor = semantic.bankerGold
                        )
                    )
                }
                items(SUPPORTED_LEAGUES, key = { it.slug }) { league ->
                    FilterChip(
                        selected = selectedLeague == league.slug,
                        onClick = { onSelectLeague(league.slug) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("league_chip_${league.slug}"),
                        label = { Text(league.label) }
                    )
                }
            }
        }

        // 4. Loading / Error Banner
        if (refreshState is RefreshUiState.Loading) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Scanning fixtures for 1X2, Overs & Goal Goal...",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Running AI probability checks across today's top matches",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else if (refreshState is RefreshUiState.Error) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tips_error_banner")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = refreshState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onRefreshTips(false) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("retry_tips_button")
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }

        // 5. Banker Spotlight Carousel
        if (bankerPicks.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = semantic.bankerGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.banker_spotlight),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    OutlinedButton(
                        onClick = onAutoBuildBankerSlip,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("auto_build_banker_button")
                    ) {
                        Text("2-Fold Banker", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(bankerPicks, key = { "banker_${it.id}" }) { tip ->
                        BankerSpotlightCard(
                            tip = tip,
                            focusedMarket = selectedMarketFocus,
                            onClick = { onOpenTipDetail(tip.id) }
                        )
                    }
                }
            }
        }

        // 6. Daily Slate Header
        item {
            Text(
                text = when (selectedMarketFocus) {
                    MarketFocusFilter.ALL -> stringResource(R.string.all_daily_tips)
                    MarketFocusFilter.ONE_X_TWO -> "1X2 Match Result Slate"
                    MarketFocusFilter.OVERS -> "Overs / Goals Market Slate"
                    MarketFocusFilter.GOAL_GOAL -> "Goal Goal (GG / NG) Slate"
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 7. Empty State or Tip List
        if (tips.isEmpty() && refreshState !is RefreshUiState.Loading) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_tips_card"),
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
                            imageVector = Icons.Filled.SportsSoccer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (refreshState is RefreshUiState.EmptyFixtures) {
                                "No fixtures scheduled for this filter"
                            } else if (bankerOnly) {
                                "No 80%+ Banker picks match this filter"
                            } else {
                                "No daily tips loaded yet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try switching to All Leagues, checking Tomorrow's slate, or running a custom 1X2/Overs/GG AI analysis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (selectedLeague != "all") {
                                OutlinedButton(
                                    onClick = { onSelectLeague("all") },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("All Leagues")
                                }
                            }
                            Button(
                                onClick = onNavigateToAnalyze,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("empty_go_analyze_button")
                            ) {
                                Text("Analyze Any Match")
                            }
                        }
                    }
                }
            }
        } else {
            items(tips, key = { it.id }) { tip ->
                TipPickCard(
                    tip = tip,
                    slipIds = slipIds,
                    focusedMarket = selectedMarketFocus,
                    onCardClick = { onOpenTipDetail(tip.id) },
                    onToggleSlipMarket = { marketType ->
                        val targetId = "${tip.id}${marketType.idSuffix}"
                        onToggleSlip(tip, marketType, targetId in slipIds)
                    },
                    onToggleBookmark = { onToggleBookmark(tip) }
                )
            }
        }

        item {
            ResponsibleDisclaimerCard()
        }
    }
}

@Composable
private fun BankerSpotlightCard(
    tip: DailyTipEntity,
    focusedMarket: MarketFocusFilter,
    onClick: () -> Unit
) {
    val semantic = LocalGoalEdgeColors.current
    val (pickText, odds, conf) = when (focusedMarket) {
        MarketFocusFilter.ALL -> Triple(tip.recommendedPick, tip.estimatedOdds, tip.confidencePercent)
        MarketFocusFilter.ONE_X_TWO -> Triple(tip.pick1X2, tip.odds1X2, tip.conf1X2)
        MarketFocusFilter.OVERS -> Triple(tip.pickOvers, tip.oddsOvers, tip.confOvers)
        MarketFocusFilter.GOAL_GOAL -> Triple(tip.pickGoalGoal, tip.oddsGoalGoal, tip.confGoalGoal)
    }

    Card(
        modifier = Modifier
            .width(268.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("banker_spotlight_${tip.matchId}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(1.25.dp, semantic.bankerGold.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tip.leagueName,
                    style = MaterialTheme.typography.labelMedium,
                    color = semantic.bankerGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                ConfidenceBadge(confidencePercent = conf, isBanker = true)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TeamCrest(teamName = tip.homeTeam, logoUrl = tip.homeLogoUrl, size = 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${tip.homeTeam} vs ${tip.awayTeam}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pickText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format(Locale.US, "@%.2f", odds),
                    style = MonoMetricMedium,
                    color = semantic.bankerGold
                )
            }
        }
    }
}

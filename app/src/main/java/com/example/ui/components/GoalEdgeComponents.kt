package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.local.DailyTipEntity
import com.example.data.repository.MarketPickType
import com.example.ui.theme.LocalGoalEdgeColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.viewmodel.MarketFocusFilter
import java.util.Locale

@Composable
fun TeamCrest(
    teamName: String,
    logoUrl: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val initials = teamName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "FC" }

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        if (logoUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = logoUrl,
                contentDescription = "$teamName crest",
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(4.dp),
                loading = { CrestFallback(initials) },
                error = { CrestFallback(initials) }
            )
        } else {
            CrestFallback(initials)
        }
    }
}

@Composable
private fun CrestFallback(initials: String) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun ConfidenceBadge(
    confidencePercent: Int,
    isBanker: Boolean,
    modifier: Modifier = Modifier
) {
    val semantic = LocalGoalEdgeColors.current
    val bgColor = when {
        isBanker -> semantic.bankerGoldContainer
        confidencePercent >= 80 -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val fgColor = when {
        isBanker -> semantic.bankerGold
        confidencePercent >= 80 -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isBanker) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Banker pick",
                    tint = fgColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = "$confidencePercent%",
                style = MonoMetricMedium,
                color = fgColor
            )
        }
    }
}

@Composable
fun OutcomeStatusPill(
    status: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalGoalEdgeColors.current
    val (bg, fg, label) = when (status) {
        "WON" -> Triple(MaterialTheme.colorScheme.primaryContainer, semantic.wonBadge, "WON")
        "LOST" -> Triple(MaterialTheme.colorScheme.errorContainer, semantic.lostBadge, "LOST")
        else -> Triple(MaterialTheme.colorScheme.surfaceContainerHigh, semantic.mutedText, "PENDING")
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MarketTrioGrid(
    pick1X2: String,
    odds1X2: Double,
    conf1X2: Int,
    inSlip1X2: Boolean,
    pickOvers: String,
    oddsOvers: Double,
    confOvers: Int,
    inSlipOvers: Boolean,
    pickGoalGoal: String,
    oddsGoalGoal: Double,
    confGoalGoal: Int,
    inSlipGoalGoal: Boolean,
    focusedMarket: MarketFocusFilter = MarketFocusFilter.ALL,
    testTagPrefix: String = "market",
    onToggleMarket: (MarketPickType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MarketOptionTile(
            marketLabel = "1X2",
            pickValue = pick1X2,
            odds = odds1X2,
            confidence = conf1X2,
            isSelectedInSlip = inSlip1X2,
            isFocused = focusedMarket == MarketFocusFilter.ONE_X_TWO,
            onClick = { onToggleMarket(MarketPickType.ONE_X_TWO) },
            modifier = Modifier
                .weight(1f)
                .testTag("${testTagPrefix}_1x2")
        )
        MarketOptionTile(
            marketLabel = "OVERS",
            pickValue = pickOvers,
            odds = oddsOvers,
            confidence = confOvers,
            isSelectedInSlip = inSlipOvers,
            isFocused = focusedMarket == MarketFocusFilter.OVERS,
            onClick = { onToggleMarket(MarketPickType.OVERS) },
            modifier = Modifier
                .weight(1f)
                .testTag("${testTagPrefix}_overs")
        )
        MarketOptionTile(
            marketLabel = "GOAL GOAL",
            pickValue = pickGoalGoal,
            odds = oddsGoalGoal,
            confidence = confGoalGoal,
            isSelectedInSlip = inSlipGoalGoal,
            isFocused = focusedMarket == MarketFocusFilter.GOAL_GOAL,
            onClick = { onToggleMarket(MarketPickType.GOAL_GOAL) },
            modifier = Modifier
                .weight(1f)
                .testTag("${testTagPrefix}_gg")
        )
    }
}

@Composable
private fun MarketOptionTile(
    marketLabel: String,
    pickValue: String,
    odds: Double,
    confidence: Int,
    isSelectedInSlip: Boolean,
    isFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalGoalEdgeColors.current
    val bgColor = when {
        isSelectedInSlip -> MaterialTheme.colorScheme.primaryContainer
        isFocused -> semantic.bankerGoldContainer.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isSelectedInSlip -> MaterialTheme.colorScheme.primary
        isFocused -> semantic.bankerGold
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        border = BorderStroke(if (isSelectedInSlip || isFocused) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = marketLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFocused) semantic.bankerGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                if (isSelectedInSlip) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Added to slip",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = pickValue,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$confidence%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = String.format(Locale.US, "@%.2f", odds),
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.bankerGold
                )
            }
        }
    }
}

@Composable
fun TipPickCard(
    tip: DailyTipEntity,
    slipIds: Set<String>,
    focusedMarket: MarketFocusFilter,
    onCardClick: () -> Unit,
    onToggleSlipMarket: (MarketPickType) -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalGoalEdgeColors.current
    val primaryInSlip = tip.id in slipIds

    val (activePickLabel, activeOdds, activeConf) = when (focusedMarket) {
        MarketFocusFilter.ALL -> Triple(tip.recommendedPick, tip.estimatedOdds, tip.confidencePercent)
        MarketFocusFilter.ONE_X_TWO -> Triple(tip.pick1X2, tip.odds1X2, tip.conf1X2)
        MarketFocusFilter.OVERS -> Triple(tip.pickOvers, tip.oddsOvers, tip.confOvers)
        MarketFocusFilter.GOAL_GOAL -> Triple(tip.pickGoalGoal, tip.oddsGoalGoal, tip.confGoalGoal)
    }
    val activeMarketType = when (focusedMarket) {
        MarketFocusFilter.ALL -> MarketPickType.PRIMARY
        MarketFocusFilter.ONE_X_TWO -> MarketPickType.ONE_X_TWO
        MarketFocusFilter.OVERS -> MarketPickType.OVERS
        MarketFocusFilter.GOAL_GOAL -> MarketPickType.GOAL_GOAL
    }
    val activeInSlip = "${tip.id}${activeMarketType.idSuffix}" in slipIds

    val borderColor by animateColorAsState(
        targetValue = when {
            tip.isBankerOfDay -> semantic.bankerGold.copy(alpha = 0.65f)
            primaryInSlip || activeInSlip -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "tip_card_border"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tip_card_${tip.matchId}")
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onCardClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(if (tip.isBankerOfDay) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = tip.leagueName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (tip.matchStatus == "in" || tip.matchStatus == "post") {
                            "${tip.homeScore}-${tip.awayScore} (${tip.statusDetail})"
                        } else {
                            tip.kickoffDisplay
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tip.matchStatus == "in") {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (tip.outcomeStatus != "PENDING") {
                    OutcomeStatusPill(status = tip.outcomeStatus)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                ConfidenceBadge(
                    confidencePercent = activeConf,
                    isBanker = tip.isBankerOfDay && focusedMarket == MarketFocusFilter.ALL
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamCrest(teamName = tip.homeTeam, logoUrl = tip.homeLogoUrl, size = 34.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${tip.homeTeam} vs ${tip.awayTeam}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (tip.homeForm.isNotBlank() || tip.awayForm.isNotBlank()) {
                        Text(
                            text = "Form: ${tip.homeForm.ifBlank { "-" }}  |  ${tip.awayForm.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                TeamCrest(teamName = tip.awayTeam, logoUrl = tip.awayLogoUrl, size = 34.dp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Recommended Pick Highlight Strip
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (tip.isBankerOfDay && focusedMarket == MarketFocusFilter.ALL) {
                    semantic.bankerGoldContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (focusedMarket == MarketFocusFilter.ALL) {
                                if (tip.isBankerOfDay) "BANKER PICK • ${tip.marketCategory.uppercase(Locale.US)}"
                                else "TOP PICK • ${tip.marketCategory.uppercase(Locale.US)}"
                            } else {
                                "${focusedMarket.label.uppercase(Locale.US)} PICK"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tip.isBankerOfDay) semantic.bankerGold else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activePickLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.2f", activeOdds),
                            style = MonoMetricMedium,
                            color = semantic.bankerGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dedicated 1X2 / Overs / Goal Goal Trio Grid (tap any market to add to slip)
            MarketTrioGrid(
                pick1X2 = tip.pick1X2,
                odds1X2 = tip.odds1X2,
                conf1X2 = tip.conf1X2,
                inSlip1X2 = "${tip.id}${MarketPickType.ONE_X_TWO.idSuffix}" in slipIds,
                pickOvers = tip.pickOvers,
                oddsOvers = tip.oddsOvers,
                confOvers = tip.confOvers,
                inSlipOvers = "${tip.id}${MarketPickType.OVERS.idSuffix}" in slipIds,
                pickGoalGoal = tip.pickGoalGoal,
                oddsGoalGoal = tip.oddsGoalGoal,
                confGoalGoal = tip.confGoalGoal,
                inSlipGoalGoal = "${tip.id}${MarketPickType.GOAL_GOAL.idSuffix}" in slipIds,
                focusedMarket = focusedMarket,
                testTagPrefix = "tip_${tip.matchId}",
                onToggleMarket = onToggleSlipMarket
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { activeConf / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (tip.isBankerOfDay) semantic.bankerGold else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tip.keyReason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Proj: ${tip.predictedScore} • Tap 1X2/Overs/GG to add",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bookmark_button_${tip.matchId}")
                    ) {
                        Icon(
                            imageVector = if (tip.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (tip.isBookmarked) "Remove bookmark" else "Bookmark tip",
                            tint = if (tip.isBookmarked) semantic.bankerGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    FilledTonalButton(
                        onClick = { onToggleSlipMarket(activeMarketType) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_to_slip_button_${tip.matchId}"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (activeInSlip) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (activeInSlip) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    ) {
                        Icon(
                            imageVector = if (activeInSlip) Icons.Filled.Check else Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (activeInSlip) stringResource(R.string.in_slip) else stringResource(R.string.add_to_slip),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResponsibleDisclaimerCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "Responsible betting notice",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.disclaimer_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

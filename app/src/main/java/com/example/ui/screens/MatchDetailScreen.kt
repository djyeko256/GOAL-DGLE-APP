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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailyTipEntity
import com.example.data.repository.MarketPickType
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.MarketTrioGrid
import com.example.ui.components.OutcomeStatusPill
import com.example.ui.components.ResponsibleDisclaimerCard
import com.example.ui.components.TeamCrest
import com.example.ui.theme.LocalGoalEdgeColors
import com.example.ui.theme.MonoMetricLarge
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    tip: DailyTipEntity?,
    slipIds: Set<String>,
    onBack: () -> Unit,
    onToggleSlip: (DailyTipEntity, MarketPickType, Boolean) -> Unit,
    onToggleBookmark: (DailyTipEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalGoalEdgeColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Match Breakdown", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (tip != null) {
                        IconButton(
                            onClick = { onToggleBookmark(tip) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("detail_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (tip.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (tip.isBookmarked) "Remove bookmark" else "Bookmark tip",
                                tint = if (tip.isBookmarked) semantic.bankerGold else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (tip == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tip details not found.",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            return@Scaffold
        }

        val primaryInSlip = tip.id in slipIds

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${tip.leagueName} • ${tip.dateKey}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutcomeStatusPill(status = tip.outcomeStatus)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                TeamCrest(teamName = tip.homeTeam, logoUrl = tip.homeLogoUrl, size = 56.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = tip.homeTeam,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                if (tip.homeForm.isNotBlank()) {
                                    Text(
                                        text = tip.homeForm,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = if (tip.matchStatus == "in" || tip.matchStatus == "post") {
                                        "${tip.homeScore} : ${tip.awayScore}"
                                    } else {
                                        tip.kickoffDisplay
                                    },
                                    style = MonoMetricLarge,
                                    color = semantic.bankerGold
                                )
                                Text(
                                    text = tip.statusDetail,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        text = "Proj: ${tip.predictedScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                TeamCrest(teamName = tip.awayTeam, logoUrl = tip.awayLogoUrl, size = 56.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = tip.awayTeam,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                if (tip.awayForm.isNotBlank()) {
                                    Text(
                                        text = tip.awayForm,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // All 3 Core Markets Card (1X2, Overs, Goal Goal)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "1X2 • OVERS • GOAL GOAL (TAP TO ADD TO SLIP)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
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
                            testTagPrefix = "detail_market",
                            onToggleMarket = { marketType ->
                                val targetId = "${tip.id}${marketType.idSuffix}"
                                onToggleSlip(tip, marketType, targetId in slipIds)
                            }
                        )
                    }
                }
            }

            // Primary Recommended Pick Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (tip.isBankerOfDay) semantic.bankerGold else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (tip.isBankerOfDay) "BANKER PICK • ${tip.marketCategory.uppercase(Locale.US)}"
                                else "${tip.marketCategory.uppercase(Locale.US)} • ${tip.riskLevel.uppercase(Locale.US)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (tip.isBankerOfDay) semantic.bankerGold else MaterialTheme.colorScheme.primary
                            )
                            ConfidenceBadge(
                                confidencePercent = tip.confidencePercent,
                                isBanker = tip.isBankerOfDay
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tip.recommendedPick,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = String.format(Locale.US, "@%.2f", tip.estimatedOdds),
                                style = MonoMetricLarge,
                                color = semantic.bankerGold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { tip.confidencePercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = if (tip.isBankerOfDay) semantic.bankerGold else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Tactical Analysis",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tip.keyReason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "CONSERVATIVE BACKUP SELECTION",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tip.alternativeSafePick,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val shareBody = buildString {
                                appendLine("${tip.homeTeam} vs ${tip.awayTeam} (${tip.leagueName})")
                                appendLine("Banker Pick: ${tip.recommendedPick} @${String.format(Locale.US, "%.2f", tip.estimatedOdds)} (${tip.confidencePercent}%)")
                                appendLine("1X2: ${tip.pick1X2} @${String.format(Locale.US, "%.2f", tip.odds1X2)}")
                                appendLine("Overs: ${tip.pickOvers} @${String.format(Locale.US, "%.2f", tip.oddsOvers)}")
                                appendLine("Goal Goal: ${tip.pickGoalGoal} @${String.format(Locale.US, "%.2f", tip.oddsGoalGoal)}")
                                appendLine("Projected Score: ${tip.predictedScore}")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareBody)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Match Tip"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }

                    Button(
                        onClick = { onToggleSlip(tip, MarketPickType.PRIMARY, primaryInSlip) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_add_slip_button")
                    ) {
                        Icon(
                            imageVector = if (primaryInSlip) Icons.Filled.Check else Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (primaryInSlip) stringResource(R.string.in_slip) else stringResource(R.string.add_to_slip))
                    }
                }
            }

            item {
                ResponsibleDisclaimerCard()
            }
        }
    }
}

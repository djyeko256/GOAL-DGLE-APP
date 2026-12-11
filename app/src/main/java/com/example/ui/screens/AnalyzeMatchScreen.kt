package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CustomAnalysisEntity
import com.example.data.repository.MarketPickType
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.MarketTrioGrid
import com.example.ui.components.ResponsibleDisclaimerCard
import com.example.ui.theme.LocalGoalEdgeColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.viewmodel.CustomAnalyzeUiState
import java.util.Locale

private data class QuickFixturePreset(
    val home: String,
    val away: String,
    val league: String
)

private val PRESET_MATCHUPS = listOf(
    QuickFixturePreset("Arsenal", "Chelsea", "Premier League"),
    QuickFixturePreset("Real Madrid", "Barcelona", "La Liga"),
    QuickFixturePreset("Bayern Munich", "Dortmund", "Bundesliga"),
    QuickFixturePreset("Inter", "AC Milan", "Serie A")
)

@Composable
fun AnalyzeMatchScreen(
    analyzeState: CustomAnalyzeUiState,
    recentAnalyses: List<CustomAnalysisEntity>,
    slipIds: Set<String>,
    onRunAnalysis: (String, String, String, String) -> Unit,
    onAddToSlip: (CustomAnalysisEntity, MarketPickType) -> Unit,
    onDeleteAnalysis: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalGoalEdgeColors.current
    var homeTeam by rememberSaveable { mutableStateOf("") }
    var awayTeam by rememberSaveable { mutableStateOf("") }
    var league by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_match_analytics_1796971108581),
                        contentDescription = "Tactical pitch analytics illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        semantic.heroScrimBottom.copy(alpha = 0.25f),
                                        semantic.heroScrimBottom.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "Custom Match Analyzer",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Instant 1X2, Overs, and Goal Goal (GG) breakdown for any fixture.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PRESET_MATCHUPS) { preset ->
                    AssistChip(
                        onClick = {
                            homeTeam = preset.home
                            awayTeam = preset.away
                            league = preset.league
                        },
                        modifier = Modifier.height(48.dp),
                        label = { Text("${preset.home} vs ${preset.away}") }
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = homeTeam,
                            onValueChange = { homeTeam = it },
                            label = { Text("Home Team") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_team_input")
                        )
                        OutlinedTextField(
                            value = awayTeam,
                            onValueChange = { awayTeam = it },
                            label = { Text("Away Team") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("away_team_input")
                        )
                    }
                    OutlinedTextField(
                        value = league,
                        onValueChange = { league = it },
                        label = { Text("League / Competition (optional)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("league_input")
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Form, injuries, or derby context (optional)") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_input")
                    )

                    Button(
                        onClick = { onRunAnalysis(homeTeam, awayTeam, league, notes) },
                        enabled = analyzeState !is CustomAnalyzeUiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("run_analysis_button")
                    ) {
                        if (analyzeState is CustomAnalyzeUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing 1X2, Overs & GG...")
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.run_analysis))
                        }
                    }
                }
            }
        }

        if (analyzeState is CustomAnalyzeUiState.Error) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analyze_error_banner")
                ) {
                    Text(
                        text = analyzeState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else if (analyzeState is CustomAnalyzeUiState.Success) {
            item {
                AnalysisResultCard(
                    analysis = analyzeState.result,
                    slipIds = slipIds,
                    onAddToSlip = { market -> onAddToSlip(analyzeState.result, market) },
                    onDelete = null
                )
            }
        }

        if (recentAnalyses.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Saved Breakdowns",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(recentAnalyses, key = { it.id }) { analysis ->
                AnalysisResultCard(
                    analysis = analysis,
                    slipIds = slipIds,
                    onAddToSlip = { market -> onAddToSlip(analysis, market) },
                    onDelete = { onDeleteAnalysis(analysis.id) }
                )
            }
        }

        item {
            ResponsibleDisclaimerCard()
        }
    }
}

@Composable
private fun AnalysisResultCard(
    analysis: CustomAnalysisEntity,
    slipIds: Set<String>,
    onAddToSlip: (MarketPickType) -> Unit,
    onDelete: (() -> Unit)?
) {
    val semantic = LocalGoalEdgeColors.current
    val baseId = "custom_${analysis.id}"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analysis_card_${analysis.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = analysis.leagueName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${analysis.homeTeam} vs ${analysis.awayTeam}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                ConfidenceBadge(
                    confidencePercent = analysis.confidencePercent,
                    isBanker = analysis.confidencePercent >= 80
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SAFEST BANKER PICK",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = analysis.safestPick,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Projected Score: ${analysis.predictedScore}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "@%.2f", analysis.estimatedOdds),
                        style = MonoMetricMedium,
                        color = semantic.bankerGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            MarketTrioGrid(
                pick1X2 = analysis.pick1X2,
                odds1X2 = analysis.odds1X2,
                conf1X2 = analysis.conf1X2,
                inSlip1X2 = "${baseId}${MarketPickType.ONE_X_TWO.idSuffix}" in slipIds,
                pickOvers = analysis.pickOvers,
                oddsOvers = analysis.oddsOvers,
                confOvers = analysis.confOvers,
                inSlipOvers = "${baseId}${MarketPickType.OVERS.idSuffix}" in slipIds,
                pickGoalGoal = analysis.pickGoalGoal,
                oddsGoalGoal = analysis.oddsGoalGoal,
                confGoalGoal = analysis.confGoalGoal,
                inSlipGoalGoal = "${baseId}${MarketPickType.GOAL_GOAL.idSuffix}" in slipIds,
                testTagPrefix = "analysis_${analysis.id}",
                onToggleMarket = onAddToSlip
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = analysis.tacticalSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (analysis.riskFactors.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = "Risk watch",
                        tint = semantic.bankerGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = analysis.riskFactors,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onAddToSlip(MarketPickType.PRIMARY) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("analysis_add_slip_${analysis.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.add_to_slip))
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete saved breakdown",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

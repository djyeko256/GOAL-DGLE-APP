package com.example.data.ai

import android.util.Log
import com.example.data.remote.FixtureItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GoalEdgeAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiDailyTipResult(
    val matchId: String,
    val recommendedPick: String,
    val marketCategory: String,
    val confidencePercent: Int,
    val riskLevel: String,
    val estimatedOdds: Double,
    val isBankerOfDay: Boolean,
    val keyReason: String,
    val alternativeSafePick: String,
    val predictedScore: String,
    val pick1X2: String,
    val odds1X2: Double,
    val conf1X2: Int,
    val pickOvers: String,
    val oddsOvers: Double,
    val confOvers: Int,
    val pickGoalGoal: String,
    val oddsGoalGoal: Double,
    val confGoalGoal: Int
)

data class CustomAnalysisResult(
    val safestPick: String,
    val confidencePercent: Int,
    val estimatedOdds: Double,
    val pick1X2: String,
    val odds1X2: Double,
    val conf1X2: Int,
    val pickOvers: String,
    val oddsOvers: Double,
    val confOvers: Int,
    val pickGoalGoal: String,
    val oddsGoalGoal: Double,
    val confGoalGoal: Int,
    val predictedScore: String,
    val tacticalSummary: String,
    val riskFactors: String
)

class GoalEdgeAiService {

    private val dailyTipsSchema = Schema.obj(
        properties = mapOf(
            "tips" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "matchId" to Schema.string(description = "Exact matchId from input fixture"),
                        "recommendedPick" to Schema.string(description = "Overall strongest Banker pick chosen from 1X2, Overs, or Goal Goal"),
                        "marketCategory" to Schema.enumeration(
                            values = listOf("1X2", "Overs", "Goal Goal"),
                            description = "Which of the three markets is the strongest Banker pick"
                        ),
                        "confidencePercent" to Schema.integer(description = "Confidence percentage 65 to 94 for the primary recommendedPick"),
                        "riskLevel" to Schema.enumeration(
                            values = listOf("Low Risk", "Balanced", "Value Pick"),
                            description = "Risk tier for the primary pick"
                        ),
                        "estimatedOdds" to Schema.double(description = "Decimal odds for the primary recommendedPick"),
                        "isBankerOfDay" to Schema.boolean(description = "True only for the 1 or 2 strongest, lowest-risk fixtures of the day"),
                        "keyReason" to Schema.string(description = "Concise 1-2 sentence tactical rationale covering result, goals total, and BTTS angle"),
                        "alternativeSafePick" to Schema.string(description = "Conservative backup selection e.g. Over 1.5 Goals or 1X"),
                        "predictedScore" to Schema.string(description = "Projected scoreline e.g. 2 - 1"),
                        "pick1X2" to Schema.string(description = "1X2 or Double Chance prediction e.g. Home (1), Draw (X), Away (2), 1X, or X2"),
                        "odds1X2" to Schema.double(description = "Realistic decimal odds for pick1X2"),
                        "conf1X2" to Schema.integer(description = "Confidence 55 to 94 for pick1X2"),
                        "pickOvers" to Schema.string(description = "Goals Over/Under prediction e.g. Over 1.5, Over 2.5, Under 2.5, or Under 3.5"),
                        "oddsOvers" to Schema.double(description = "Realistic decimal odds for pickOvers"),
                        "confOvers" to Schema.integer(description = "Confidence 55 to 94 for pickOvers"),
                        "pickGoalGoal" to Schema.string(description = "Goal Goal / BTTS prediction: GG (Both Score) or NG (No Goal)"),
                        "oddsGoalGoal" to Schema.double(description = "Realistic decimal odds for pickGoalGoal"),
                        "confGoalGoal" to Schema.integer(description = "Confidence 55 to 94 for pickGoalGoal")
                    )
                ),
                description = "Structured 1X2, Overs, and Goal Goal tips for each input fixture"
            )
        )
    )

    private val customAnalysisSchema = Schema.obj(
        properties = mapOf(
            "safestPick" to Schema.string(description = "Highest-probability conservative pick across 1X2, Overs, or GG"),
            "confidencePercent" to Schema.integer(description = "Confidence score 62 to 93 for safestPick"),
            "estimatedOdds" to Schema.double(description = "Realistic decimal odds for safestPick"),
            "pick1X2" to Schema.string(description = "1X2 or Double Chance call e.g. Home (1), 1X, X2, or Away (2)"),
            "odds1X2" to Schema.double(description = "Decimal odds for pick1X2"),
            "conf1X2" to Schema.integer(description = "Confidence 55 to 94 for pick1X2"),
            "pickOvers" to Schema.string(description = "Goals Over/Under call e.g. Over 1.5, Over 2.5, or Under 2.5"),
            "oddsOvers" to Schema.double(description = "Decimal odds for pickOvers"),
            "confOvers" to Schema.integer(description = "Confidence 55 to 94 for pickOvers"),
            "pickGoalGoal" to Schema.string(description = "Goal Goal call: GG (Both Score) or NG (No Goal)"),
            "oddsGoalGoal" to Schema.double(description = "Decimal odds for pickGoalGoal"),
            "confGoalGoal" to Schema.integer(description = "Confidence 55 to 94 for pickGoalGoal"),
            "predictedScore" to Schema.string(description = "Projected scoreline e.g. 2 - 1"),
            "tacticalSummary" to Schema.string(description = "2-3 sentences covering 1X2 edge, goal tempo for Overs, and BTTS/GG outlook"),
            "riskFactors" to Schema.string(description = "1-2 sentences highlighting upset or variance risks")
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are GoalEdge, a disciplined football betting analyst covering three core markets on every match:
            1) 1X2 (Home Win 1, Draw X, Away Win 2, or safe Double Chance 1X / X2)
            2) Overs (Over 1.5, Over 2.5, Under 2.5, Under 3.5 Goals)
            3) Goal Goal (GG = Both Teams to Score Yes, NG = Both Teams to Score No)

            Rules:
            - Always populate pick1X2, pickOvers, and pickGoalGoal consistently with predictedScore (for example, if predictedScore is "2 - 1", Overs should align with Over 2.5 or Over 1.5 and Goal Goal should be "GG (Both Score)"; if "2 - 0", Goal Goal should be "NG (No Goal)").
            - Never claim 100% certainty; keep confidence realistic between 55 and 94.
            - Set recommendedPick to the single highest-probability pick across the three markets and set marketCategory to "1X2", "Overs", or "Goal Goal".
            - Use exact matchId values provided in the prompt.
            """.trimIndent()
        )
    }

    private fun dailyTipsConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dailyTipsSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun customAnalysisConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = customAnalysisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryDailyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = dailyTipsConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackDailyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = dailyTipsConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private val primaryCustomModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = customAnalysisConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackCustomModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = customAnalysisConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateDailyTips(
        dateKey: String,
        fixtures: List<FixtureItem>
    ): List<AiDailyTipResult> {
        if (fixtures.isEmpty()) return emptyList()

        val fixtureSummary = fixtures.joinToString(separator = "\n") { f ->
            buildString {
                append("- matchId=${f.matchId} | league=${f.leagueName} | ")
                append("${f.homeTeam} vs ${f.awayTeam} | kickoff=${f.kickoffDisplay}")
                if (f.homeForm.isNotBlank() || f.awayForm.isNotBlank()) {
                    append(" | form/record: home=${f.homeForm.ifBlank { "N/A" }}, away=${f.awayForm.ifBlank { "N/A" }}")
                }
                if (f.marketLine.isNotBlank()) {
                    append(" | marketLine=${f.marketLine}")
                }
            }
        }

        val prompt = """
            Analyze these real football fixtures for $dateKey and generate 1X2, Overs, and Goal Goal (GG/NG) predictions for every match.
            Mark only the 1 or 2 strongest, lowest-risk fixtures with isBankerOfDay = true.
            Fixtures:
            $fixtureSummary
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryDailyModel,
            fallback = fallbackDailyModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response while generating daily tips.")
        }

        val root = JSONObject(jsonString)
        val array = root.getJSONArray("tips")
        val results = mutableListOf<AiDailyTipResult>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            results.add(
                AiDailyTipResult(
                    matchId = obj.getString("matchId"),
                    recommendedPick = obj.getString("recommendedPick"),
                    marketCategory = obj.optString("marketCategory", "1X2"),
                    confidencePercent = obj.optInt("confidencePercent", 76).coerceIn(55, 96),
                    riskLevel = obj.optString("riskLevel", "Balanced"),
                    estimatedOdds = obj.optDouble("estimatedOdds", 1.55).coerceIn(1.10, 12.0),
                    isBankerOfDay = obj.optBoolean("isBankerOfDay", false),
                    keyReason = obj.optString("keyReason", ""),
                    alternativeSafePick = obj.optString("alternativeSafePick", "Over 1.5"),
                    predictedScore = obj.optString("predictedScore", "2 - 1"),
                    pick1X2 = obj.optString("pick1X2", "1X"),
                    odds1X2 = obj.optDouble("odds1X2", 1.45).coerceIn(1.10, 12.0),
                    conf1X2 = obj.optInt("conf1X2", 75).coerceIn(55, 96),
                    pickOvers = obj.optString("pickOvers", "Over 1.5"),
                    oddsOvers = obj.optDouble("oddsOvers", 1.35).coerceIn(1.10, 12.0),
                    confOvers = obj.optInt("confOvers", 78).coerceIn(55, 96),
                    pickGoalGoal = obj.optString("pickGoalGoal", "GG (Both Score)"),
                    oddsGoalGoal = obj.optDouble("oddsGoalGoal", 1.75).coerceIn(1.10, 12.0),
                    confGoalGoal = obj.optInt("confGoalGoal", 70).coerceIn(55, 96)
                )
            )
        }
        return results
    }

    suspend fun analyzeCustomMatch(
        homeTeam: String,
        awayTeam: String,
        league: String,
        notes: String
    ): CustomAnalysisResult {
        val prompt = buildString {
            append("Analyze this football fixture across 1X2, Overs (Goals), and Goal Goal (GG/NG):\n")
            append("Home Team: $homeTeam\n")
            append("Away Team: $awayTeam\n")
            if (league.isNotBlank()) append("Competition: $league\n")
            if (notes.isNotBlank()) append("Additional context: $notes\n")
            append("Provide safestPick, pick1X2, pickOvers, pickGoalGoal with odds and confidence for each, plus projected scoreline, tactical summary, and risk factors.")
        }

        val jsonString = runWithFallback(
            primary = primaryCustomModel,
            fallback = fallbackCustomModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty match analysis.")
        }

        val obj = JSONObject(jsonString)
        return CustomAnalysisResult(
            safestPick = obj.getString("safestPick"),
            confidencePercent = obj.optInt("confidencePercent", 78).coerceIn(55, 95),
            estimatedOdds = obj.optDouble("estimatedOdds", 1.48).coerceIn(1.10, 12.0),
            pick1X2 = obj.optString("pick1X2", "1X"),
            odds1X2 = obj.optDouble("odds1X2", 1.45).coerceIn(1.10, 12.0),
            conf1X2 = obj.optInt("conf1X2", 76).coerceIn(55, 95),
            pickOvers = obj.optString("pickOvers", "Over 1.5"),
            oddsOvers = obj.optDouble("oddsOvers", 1.35).coerceIn(1.10, 12.0),
            confOvers = obj.optInt("confOvers", 80).coerceIn(55, 95),
            pickGoalGoal = obj.optString("pickGoalGoal", "GG (Both Score)"),
            oddsGoalGoal = obj.optDouble("oddsGoalGoal", 1.72).coerceIn(1.10, 12.0),
            confGoalGoal = obj.optInt("confGoalGoal", 72).coerceIn(55, 95),
            predictedScore = obj.optString("predictedScore", "2 - 1"),
            tacticalSummary = obj.optString("tacticalSummary", ""),
            riskFactors = obj.optString("riskFactors", "")
        )
    }
}

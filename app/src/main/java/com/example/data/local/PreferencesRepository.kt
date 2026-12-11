package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "goaledge_preferences")

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

data class UserPreferences(
    val stakeAmount: Double = 10.0,
    val currencySymbol: String = "$",
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val defaultLeague: String = "all",
    val defaultMarketFocus: String = "ALL",
    val bankerThreshold: Int = 80,
    val bankerOnlyDefault: Boolean = false
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val STAKE_AMOUNT = doublePreferencesKey("stake_amount")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DARK_THEME_LEGACY = booleanPreferencesKey("dark_theme")
        val DEFAULT_LEAGUE = stringPreferencesKey("default_league")
        val DEFAULT_MARKET_FOCUS = stringPreferencesKey("default_market_focus")
        val BANKER_THRESHOLD = intPreferencesKey("banker_threshold")
        val BANKER_ONLY_DEFAULT = booleanPreferencesKey("banker_only_default")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val savedTheme = prefs[Keys.THEME_MODE]
        val resolvedTheme = when {
            savedTheme != null -> runCatching { AppThemeMode.valueOf(savedTheme) }
                .getOrDefault(AppThemeMode.DARK)
            prefs[Keys.DARK_THEME_LEGACY] == false -> AppThemeMode.LIGHT
            else -> AppThemeMode.DARK
        }

        UserPreferences(
            stakeAmount = prefs[Keys.STAKE_AMOUNT] ?: 10.0,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "$",
            themeMode = resolvedTheme,
            defaultLeague = prefs[Keys.DEFAULT_LEAGUE] ?: "all",
            defaultMarketFocus = prefs[Keys.DEFAULT_MARKET_FOCUS] ?: "ALL",
            bankerThreshold = prefs[Keys.BANKER_THRESHOLD] ?: 80,
            bankerOnlyDefault = prefs[Keys.BANKER_ONLY_DEFAULT] ?: false
        )
    }

    suspend fun updateStakeAmount(amount: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STAKE_AMOUNT] = amount.coerceAtLeast(1.0)
        }
    }

    suspend fun updateCurrencySymbol(symbol: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setDefaultLeague(leagueSlug: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_LEAGUE] = leagueSlug
        }
    }

    suspend fun setDefaultMarketFocus(marketFocusName: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_MARKET_FOCUS] = marketFocusName
        }
    }

    suspend fun setBankerThreshold(threshold: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BANKER_THRESHOLD] = threshold.coerceIn(70, 90)
        }
    }

    suspend fun setBankerOnlyDefault(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BANKER_ONLY_DEFAULT] = enabled
        }
    }
}

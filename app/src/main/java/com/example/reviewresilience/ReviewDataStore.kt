package com.example.reviewresilience

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "review_prefs")

class ReviewDataStore(private val context: Context) {
    companion object {
        val DRAFT_CONTENT = stringPreferencesKey("draft_content")
        val DRAFT_RATING = floatPreferencesKey("draft_rating")
    }

    val draftFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[DRAFT_CONTENT] ?: ""
    }
    
    val draftRatingFlow: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[DRAFT_RATING] ?: 1f
    }

    suspend fun saveDraft(draft: String, rating: Float) {
        context.dataStore.edit { preferences ->
            preferences[DRAFT_CONTENT] = draft
            preferences[DRAFT_RATING] = rating
        }
    }
}

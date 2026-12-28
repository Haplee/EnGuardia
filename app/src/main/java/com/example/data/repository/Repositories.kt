package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.ScanHistoryDao
import com.example.data.local.ScanHistoryEntity
import com.example.forensics.ScanAnalysisResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.enGuardiaDataStore by preferencesDataStore(name = "enguardia_prefs")

class ScanHistoryRepository(private val dao: ScanHistoryDao) {
    val historyFlow: Flow<List<ScanHistoryEntity>> = dao.observeAll()

    suspend fun saveAnalysis(result: ScanAnalysisResult) {
        val categories = result.findings.map { it.layer.labelEs.substringAfter("· ").trim() }
            .distinct()
            .joinToString(" · ")
        dao.insert(
            ScanHistoryEntity(
                rawText = result.rawText,
                skeletonText = result.skeletonText,
                score = result.score,
                riskLevelName = result.riskLevel.name,
                headlineEs = result.headlineEs,
                explanationEs = result.explanationEs,
                recommendationEs = result.recommendationEs,
                categoriesSummary = categories,
                anomalyCount = result.characterAnomalies.size,
                createdAtMillis = result.analyzedAtMillis
            )
        )
    }

    suspend fun deleteScan(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}

class OnboardingPreferencesRepository(private val context: Context) {
    private val onboardingDoneKey = booleanPreferencesKey("enguardia_onboarding_done")

    val onboardingDoneFlow: Flow<Boolean?> = context.enGuardiaDataStore.data.map { prefs ->
        prefs[onboardingDoneKey] ?: false
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.enGuardiaDataStore.edit { prefs ->
            prefs[onboardingDoneKey] = done
        }
    }
}

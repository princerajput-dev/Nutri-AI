package com.example.nutri

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.nutri.data.ai.AssistantRepository
import com.example.nutri.data.ai.FirebaseAiAssistantRepository
import com.example.nutri.data.ai.ImageCompressor
import com.example.nutri.data.local.NutriDatabase
import com.example.nutri.data.repository.AgendaRepository
import com.example.nutri.data.repository.GoalsRepository
import com.example.nutri.data.repository.MealsRepository
import com.example.nutri.data.repository.RoomAgendaRepository
import com.example.nutri.data.repository.RoomGoalsRepository
import com.example.nutri.data.repository.RoomMealsRepository
import com.example.nutri.data.repository.RoomWaterRepository
import com.example.nutri.data.repository.WaterRepository
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize

/**
 * Lightweight manual dependency container owned by [NutriApplication].
 *
 * Lives for the entire app process so Room and repositories survive Activity
 * recreation and configuration changes without adding Hilt/Dagger complexity.
 */
class AppContainer(context: Context) {

    /**
     * Scopes all local rows to a single user.
     * In Phase 3, Firebase Auth will provide the real authenticated `uid`.
     */
    val currentUserId: String = LOCAL_USER_ID

    private val database: NutriDatabase by lazy {
        NutriDatabase.getInstance(context)
    }

    val mealsRepository: MealsRepository by lazy {
        RoomMealsRepository(mealDao = database.mealDao())
    }

    val goalsRepository: GoalsRepository by lazy {
        RoomGoalsRepository(goalDao = database.nutritionGoalDao())
    }

    val waterRepository: WaterRepository by lazy {
        RoomWaterRepository(waterEntryDao = database.waterEntryDao())
    }

    val agendaRepository: AgendaRepository by lazy {
        RoomAgendaRepository(agendaItemDao = database.agendaItemDao())
    }

    val imageCompressor: ImageCompressor by lazy {
        ImageCompressor(context.applicationContext)
    }

    /**
     * Swap to `FirebaseAiAssistantRepository` once `app/google-services.json` is added
     * and Firebase AI Logic + App Check are enabled in the Firebase Console.
     */
    val assistantRepository: AssistantRepository by lazy {
        FirebaseAiAssistantRepository()
    }

    companion object {
        const val LOCAL_USER_ID = "local_user"
    }
}

class NutriApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        Firebase.initialize(context = this)
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        }
        container = AppContainer(this)
    }
}

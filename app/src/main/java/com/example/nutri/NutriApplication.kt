package com.example.nutri

import android.app.Application
import android.content.Context
import com.example.nutri.data.local.NutriDatabase
import com.example.nutri.data.repository.AgendaRepository
import com.example.nutri.data.repository.GoalsRepository
import com.example.nutri.data.repository.MealsRepository
import com.example.nutri.data.repository.RoomAgendaRepository
import com.example.nutri.data.repository.RoomGoalsRepository
import com.example.nutri.data.repository.RoomMealsRepository
import com.example.nutri.data.repository.RoomWaterRepository
import com.example.nutri.data.repository.WaterRepository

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

    companion object {
        const val LOCAL_USER_ID = "local_user"
    }
}

class NutriApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

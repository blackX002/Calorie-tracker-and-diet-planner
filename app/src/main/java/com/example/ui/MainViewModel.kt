package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed interface DietPlanUiState {
  object Idle : DietPlanUiState
  object Loading : DietPlanUiState
  data class Success(val plan: StructuredDietPlan, val isAiGenerated: Boolean) : DietPlanUiState
  data class Error(val message: String) : DietPlanUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val database = AppDatabase.getDatabase(application)
  private val dao = database.appDao()
  private val dietPlanRepository = DietPlanRepository()

  // Selected date for logging meals (defaults to today "yyyy-MM-dd")
  private val _selectedDate = MutableStateFlow(getCurrentDateString())
  val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

  // Active meals list for the selected date
  val mealsList: StateFlow<List<Meal>> = _selectedDate
    .flatMapLatest { date -> dao.getMealsByDate(date) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // User profile flow
  private val _userProfile = MutableStateFlow(UserProfile())
  val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

  // Diet plan state
  private val _dietPlanState = MutableStateFlow<DietPlanUiState>(DietPlanUiState.Idle)
  val dietPlanState: StateFlow<DietPlanUiState> = _dietPlanState.asStateFlow()

  // Checks if active Gemini API key is configured
  val isApiKeyConnected: Boolean
    get() {
      val key = BuildConfig.GEMINI_API_KEY
      return key.isNotEmpty() && key != "MY_GEMINI_API_KEY"
    }

  init {
    viewModelScope.launch {
      // Collect user profile from database, or save and seed a default one if it doesn't exist
      dao.getUserProfile().collect { dbProfile ->
        if (dbProfile != null) {
          _userProfile.value = dbProfile
          // If diet plan is idle, load the initial plan (either local or AI generated)
          if (_dietPlanState.value is DietPlanUiState.Idle) {
            loadInitialDietPlan(dbProfile)
          }
        } else {
          val defaultProfile = UserProfile()
          dao.saveUserProfile(defaultProfile)
          _userProfile.value = defaultProfile
          loadInitialDietPlan(defaultProfile)
        }
      }
    }
  }

  // Set the current selected tracking date
  fun setSelectedDate(dateString: String) {
    _selectedDate.value = dateString
  }

  // Prepopulate standard starter meals for a fresh user to make the UI look alive and gorgeous
  fun seedSampleMealsIfEmpty() {
    viewModelScope.launch {
      val date = _selectedDate.value
      dao.getMealsByDate(date).first().let { meals ->
        if (meals.isEmpty()) {
          dao.insertMeal(Meal(name = "Avocado Toast & Eggs", mealType = "Breakfast", calories = 420, protein = 22, carbs = 32, fat = 24, dateString = date))
          dao.insertMeal(Meal(name = "Chicken Caesar Salad", mealType = "Lunch", calories = 540, protein = 38, carbs = 15, fat = 34, dateString = date))
        }
      }
    }
  }

  private fun loadInitialDietPlan(profile: UserProfile) {
    viewModelScope.launch {
      _dietPlanState.value = DietPlanUiState.Loading
      try {
        if (isApiKeyConnected) {
          val plan = dietPlanRepository.generateDietPlan(profile)
          _dietPlanState.value = DietPlanUiState.Success(plan, isAiGenerated = true)
        } else {
          val fallback = dietPlanRepository.getFallbackPlan(profile.goal)
          _dietPlanState.value = DietPlanUiState.Success(fallback, isAiGenerated = false)
        }
      } catch (e: Exception) {
        val fallback = dietPlanRepository.getFallbackPlan(profile.goal)
        _dietPlanState.value = DietPlanUiState.Success(fallback, isAiGenerated = false)
      }
    }
  }

  // Regenerate diet plan, optionally with a custom user prompt (e.g. "high fiber", "no sea food")
  fun refreshDietPlan(customPrompt: String? = null) {
    viewModelScope.launch {
      _dietPlanState.value = DietPlanUiState.Loading
      try {
        val profile = _userProfile.value
        val plan = dietPlanRepository.generateDietPlan(profile, customPrompt)
        _dietPlanState.value = DietPlanUiState.Success(plan, isAiGenerated = isApiKeyConnected)
      } catch (e: Exception) {
        _dietPlanState.value = DietPlanUiState.Error(e.message ?: "Unknown error generating diet plan")
      }
    }
  }

  // Log a new meal
  fun addMeal(name: String, mealType: String, calories: Int, protein: Int, carbs: Int, fat: Int) {
    viewModelScope.launch {
      val meal = Meal(
        name = name,
        mealType = mealType,
        calories = calories,
        protein = protein,
        carbs = carbs,
        fat = fat,
        dateString = _selectedDate.value
      )
      dao.insertMeal(meal)
    }
  }

  // Update an existing meal
  fun updateMeal(meal: Meal) {
    viewModelScope.launch {
      dao.updateMeal(meal)
    }
  }

  // Delete a meal
  fun deleteMeal(meal: Meal) {
    viewModelScope.launch {
      dao.deleteMeal(meal)
    }
  }

  // Update selected goal and recalculate profile targets
  fun updateGoal(goal: String) {
    viewModelScope.launch {
      val current = _userProfile.value
      val updated = current.copy(goal = goal)
      val calculated = recalculateTargets(updated)
      dao.saveUserProfile(calculated)
      // Automatically refresh the diet plan to match the new goal
      loadInitialDietPlan(calculated)
    }
  }

  // Update complete user profile details
  fun updateProfile(
    name: String,
    weightKg: Float,
    heightCm: Float,
    age: Int,
    activityLevel: String,
    customCalorie: Int? = null,
    customProtein: Int? = null,
    customCarbs: Int? = null,
    customFat: Int? = null
  ) {
    viewModelScope.launch {
      val current = _userProfile.value
      var updated = current.copy(
        name = name,
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        activityLevel = activityLevel
      )

      if (customCalorie != null && customProtein != null && customCarbs != null && customFat != null) {
        updated = updated.copy(
          dailyCalorieTarget = customCalorie,
          dailyProteinTarget = customProtein,
          dailyCarbsTarget = customCarbs,
          dailyFatTarget = customFat
        )
      } else {
        updated = recalculateTargets(updated)
      }

      dao.saveUserProfile(updated)
    }
  }

  // Mifflin-St Jeor formula calculation
  private fun recalculateTargets(profile: UserProfile): UserProfile {
    // BMR estimate
    val bmr = (10 * profile.weightKg) + (6.25f * profile.heightCm) - (5 * profile.age) + 5
    
    // TDEE multiplier
    val multiplier = when (profile.activityLevel.lowercase()) {
      "sedentary" -> 1.2f
      "light" -> 1.375f
      "moderate" -> 1.55f
      "heavy" -> 1.725f
      else -> 1.55f
    }
    
    val tdee = (bmr * multiplier).toInt()
    
    val (calories, protein, carbs, fat) = when (profile.goal.lowercase()) {
      "cutting" -> {
        val targetCals = tdee - 500
        val p = (targetCals * 0.35f / 4f).toInt()
        val c = (targetCals * 0.35f / 4f).toInt()
        val f = (targetCals * 0.30f / 9f).toInt()
        Quadruple(targetCals.coerceAtLeast(1200), p, c, f)
      }
      "bulking" -> {
        val targetCals = tdee + 350
        val p = (targetCals * 0.25f / 4f).toInt()
        val c = (targetCals * 0.50f / 4f).toInt()
        val f = (targetCals * 0.25f / 9f).toInt()
        Quadruple(targetCals, p, c, f)
      }
      else -> { // Maintaining
        val targetCals = tdee
        val p = (targetCals * 0.30f / 4f).toInt()
        val c = (targetCals * 0.40f / 4f).toInt()
        val f = (targetCals * 0.30f / 9f).toInt()
        Quadruple(targetCals, p, c, f)
      }
    }

    return profile.copy(
      dailyCalorieTarget = calories,
      dailyProteinTarget = protein,
      dailyCarbsTarget = carbs,
      dailyFatTarget = fat
    )
  }

  data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

  fun getCurrentDateString(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Calendar.getInstance().time)
  }

  fun getFormattedDateDisplay(): String {
    val formatter = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    return formatter.format(Calendar.getInstance().time)
  }
}

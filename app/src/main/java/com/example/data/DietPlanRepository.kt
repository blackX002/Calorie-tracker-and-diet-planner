package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DietPlanRepository {

  suspend fun generateDietPlan(
    profile: UserProfile,
    customPrompt: String? = null
  ): StructuredDietPlan = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
      Log.i("DietPlanRepository", "Using local fallback plan because API key is placeholder")
      return@withContext getFallbackPlan(profile.goal)
    }

    val goalDescription = when (profile.goal.lowercase()) {
      "cutting" -> "Cutting (lose body fat while maintaining muscle, caloric deficit)"
      "bulking" -> "Bulking (gain muscle mass and strength, caloric surplus)"
      else -> "Maintaining weight (stay active, balance calories, maintain energy)"
    }

    val systemPrompt = """
      You are an expert sports nutritionist and dietitian.
      Generate a customized diet plan for a user with the following profile:
      - Goal: $goalDescription
      - Current Weight: ${profile.weightKg} kg
      - Height: ${profile.heightCm} cm
      - Age: ${profile.age} years old
      - Activity Level: ${profile.activityLevel}
      
      Additional context: ${customPrompt ?: "None"}

      You MUST respond with a single valid JSON object. Do not include any markdown styling like ```json or any explanation outside the JSON. The JSON schema must strictly match:
      {
        "goal": "${profile.goal}",
        "dailyTargetCalories": 1800,
        "proteinTargetG": 135,
        "carbsTargetG": 180,
        "fatTargetG": 60,
        "dailyAdvice": "A paragraph of highly motivational, practical diet advice tailored to this user's stats and goal.",
        "meals": [
          {
            "name": "Specific delicious, healthy meal name",
            "mealType": "Breakfast",
            "calories": 400,
            "protein": 25,
            "carbs": 40,
            "fat": 12
          }
        ]
      }
      
      Ensure you output exactly 4 meal suggestions (one for each mealType: 'Breakfast', 'Lunch', 'Dinner', 'Snack'). Ensure the sum of calories and macros of the 4 suggested meals closely align with the recommended dailyTargetCalories and protein/carbs/fat targets.
    """.trimIndent()

    try {
      val request = GeminiRequest(
        contents = listOf(Content(parts = listOf(Part(text = systemPrompt)))),
        generationConfig = GenerationConfig(
          responseMimeType = "application/json",
          temperature = 0.7f
        )
      )

      val response = GeminiClient.service.generateContent(apiKey, request)
      val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
      
      if (jsonText != null) {
        val cleanedJson = cleanJsonString(jsonText)
        val adapter = GeminiClient.moshiInstance.adapter(StructuredDietPlan::class.java)
        val plan = adapter.fromJson(cleanedJson)
        if (plan != null) {
          return@withContext plan
        }
      }
      throw Exception("Failed to parse Gemini response")
    } catch (e: Exception) {
      Log.e("DietPlanRepository", "Error calling Gemini API: ${e.message}", e)
      return@withContext getFallbackPlan(profile.goal)
    }
  }

  private fun cleanJsonString(rawJson: String): String {
    var text = rawJson.trim()
    if (text.startsWith("```json")) {
      text = text.removePrefix("```json")
    } else if (text.startsWith("```")) {
      text = text.removePrefix("```")
    }
    if (text.endsWith("```")) {
      text = text.removeSuffix("```")
    }
    return text.trim()
  }

  fun getFallbackPlan(goal: String): StructuredDietPlan {
    return when (goal.lowercase()) {
      "cutting" -> StructuredDietPlan(
        goal = "Cutting",
        dailyTargetCalories = 1700,
        proteinTargetG = 145,
        carbsTargetG = 135,
        fatTargetG = 50,
        dailyAdvice = "Prioritize lean proteins to satisfy hunger and prevent muscle breakdown. Focus on high-volume vegetables to stay full while in a moderate caloric deficit.",
        meals = listOf(
          DietMealSuggestion("Veggie Omelette with Mushrooms & Spinach", "Breakfast", 320, 24, 8, 20),
          DietMealSuggestion("Grilled Chicken Caesar Salad (Light Dressing)", "Lunch", 450, 38, 12, 24),
          DietMealSuggestion("Seared Salmon with Steamed Broccoli", "Dinner", 550, 42, 10, 35),
          DietMealSuggestion("Greek Yogurt with Blueberries & Chia Seeds", "Snack", 180, 16, 18, 4)
        )
      )
      "bulking" -> StructuredDietPlan(
        goal = "Bulking",
        dailyTargetCalories = 2800,
        proteinTargetG = 165,
        carbsTargetG = 340,
        fatTargetG = 85,
        dailyAdvice = "Maintain a consistent caloric surplus. Increase healthy carbohydrate intake to fuel heavy lifting sessions and optimize recovery and glycogen replenishment.",
        meals = listOf(
          DietMealSuggestion("Banana Peanut Butter Oatmeal with Whey", "Breakfast", 680, 35, 85, 20),
          DietMealSuggestion("Turkey & Cream Cheese Sandwich on Whole Wheat", "Lunch", 720, 44, 68, 25),
          DietMealSuggestion("Beef Sirloin Bowl with Brown Rice & Avocado", "Dinner", 880, 52, 105, 30),
          DietMealSuggestion("Mixed Nuts, Raisins & Protein Shake", "Snack", 520, 34, 32, 18)
        )
      )
      else -> StructuredDietPlan(
        goal = "Maintaining",
        dailyTargetCalories = 2200,
        proteinTargetG = 140,
        carbsTargetG = 240,
        fatTargetG = 75,
        dailyAdvice = "Aim for nutritional balance. Keep consistent meal timings and adjust carbohydrate intake based on physical exercise levels to maintain healthy weight.",
        meals = listOf(
          DietMealSuggestion("Scrambled Eggs on Whole Wheat Toast", "Breakfast", 450, 24, 30, 22),
          DietMealSuggestion("Mediterranean Quinoa & Chickpea Bowl", "Lunch", 580, 20, 75, 20),
          DietMealSuggestion("Grilled Chicken Breast with Sweet Potato Mash", "Dinner", 680, 48, 55, 18),
          DietMealSuggestion("Almond Butter on Toast with Apple Slices", "Snack", 390, 11, 40, 20)
        )
      )
    }
  }
}

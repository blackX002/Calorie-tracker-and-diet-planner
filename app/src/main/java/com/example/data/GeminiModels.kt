package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
  val contents: List<Content>,
  val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Content(
  val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
  val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
  val responseMimeType: String? = null,
  val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
  val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
  val content: Content?
)

// The structured response we request from Gemini
@JsonClass(generateAdapter = true)
data class StructuredDietPlan(
  val goal: String,
  val dailyTargetCalories: Int,
  val proteinTargetG: Int,
  val carbsTargetG: Int,
  val fatTargetG: Int,
  val dailyAdvice: String,
  val meals: List<DietMealSuggestion>
)

@JsonClass(generateAdapter = true)
data class DietMealSuggestion(
  val name: String,
  val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snack"
  val calories: Int,
  val protein: Int,
  val carbs: Int,
  val fat: Int
)

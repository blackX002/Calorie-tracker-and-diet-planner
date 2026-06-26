package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meals")
data class Meal(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snack"
  val calories: Int,
  val protein: Int, // in grams
  val carbs: Int,   // in grams
  val fat: Int,     // in grams
  val dateString: String // "yyyy-MM-dd" format for simple querying
)

@Entity(tableName = "user_profile")
data class UserProfile(
  @PrimaryKey val id: Int = 1,
  val name: String = "Marcus",
  val goal: String = "Cutting", // "Cutting", "Maintaining", "Bulking"
  val weightKg: Float = 75.0f,
  val heightCm: Float = 175.0f,
  val age: Int = 25,
  val activityLevel: String = "Moderate", // "Sedentary", "Light", "Moderate", "Heavy"
  val dailyCalorieTarget: Int = 1800,
  val dailyProteinTarget: Int = 135,
  val dailyCarbsTarget: Int = 180,
  val dailyFatTarget: Int = 60
)

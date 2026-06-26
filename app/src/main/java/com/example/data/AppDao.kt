package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
  // Meals operations
  @Query("SELECT * FROM meals ORDER BY id DESC")
  fun getAllMeals(): Flow<List<Meal>>

  @Query("SELECT * FROM meals WHERE dateString = :date ORDER BY id DESC")
  fun getMealsByDate(date: String): Flow<List<Meal>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMeal(meal: Meal)

  @Update
  suspend fun updateMeal(meal: Meal)

  @Delete
  suspend fun deleteMeal(meal: Meal)

  @Query("DELETE FROM meals WHERE dateString = :date")
  suspend fun clearMealsForDate(date: String)

  // Profile operations
  @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
  fun getUserProfile(): Flow<UserProfile?>

  @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
  suspend fun getUserProfileDirect(): UserProfile?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveUserProfile(profile: UserProfile)
}

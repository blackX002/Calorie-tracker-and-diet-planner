package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Meal
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val meals by viewModel.mealsList.collectAsState()
  val profile by viewModel.userProfile.collectAsState()
  
  var showAddMealDialog by remember { mutableStateFlowOf(false) }
  var mealToEdit by remember { mutableStateFlowOf<Meal?>(null) }

  // Seed sample meals if none are present on launch to provide immediate visual polish
  LaunchedEffect(Unit) {
    viewModel.seedSampleMealsIfEmpty()
  }

  // Derived calculations for calories & macros
  val totalCalories = meals.sumOf { it.calories }
  val totalProtein = meals.sumOf { it.protein }
  val totalCarbs = meals.sumOf { it.carbs }
  val totalFat = meals.sumOf { it.fat }

  val remainingCalories = (profile.dailyCalorieTarget - totalCalories).coerceAtLeast(0)
  val progressPercent = if (profile.dailyCalorieTarget > 0) {
    (totalCalories.toFloat() / profile.dailyCalorieTarget.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
    ) {
      // 1. Greeting Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = viewModel.getFormattedDateDisplay().uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = TextMedium,
              fontWeight = FontWeight.Medium,
              letterSpacing = 1.5.sp
            )
            Text(
              text = "Hello, ${profile.name}",
              style = MaterialTheme.typography.headlineMedium,
              color = TextDark,
              fontWeight = FontWeight.Bold
            )
          }
          // Avatar
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(PurpleContainer)
              .border(1.dp, PurplePrimary.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = profile.name.take(1).uppercase(),
              style = MaterialTheme.typography.titleMedium,
              color = PurpleOnContainer,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      // 2. Remaining Calories Summary Card
      item {
        Card(
          shape = RoundedCornerShape(28.dp),
          colors = CardDefaults.cardColors(containerColor = PurpleContainer),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("calories_summary_card")
        ) {
          Column(modifier = Modifier.padding(24.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "Remaining Calories",
                  style = MaterialTheme.typography.labelLarge,
                  color = PurpleOnContainer,
                  fontWeight = FontWeight.Medium
                )
                Row(
                  verticalAlignment = Alignment.Bottom,
                  modifier = Modifier.padding(top = 4.dp)
                ) {
                  Text(
                    text = String.format("%,d", remainingCalories),
                    style = MaterialTheme.typography.displayMedium,
                    color = PurpleOnContainer,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = " kcal",
                    style = MaterialTheme.typography.titleMedium,
                    color = PurpleOnContainer.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                  )
                }
              }

              // Circular Progress Ring
              Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
              ) {
                CircularProgressIndicator(
                  progress = { 1f },
                  modifier = Modifier.fillMaxSize(),
                  color = PurplePrimary.copy(alpha = 0.15f),
                  strokeWidth = 6.dp,
                )
                CircularProgressIndicator(
                  progress = { progressPercent },
                  modifier = Modifier.fillMaxSize(),
                  color = PurplePrimary,
                  strokeWidth = 6.dp,
                )
                Text(
                  text = "${(progressPercent * 100).toInt()}%",
                  style = MaterialTheme.typography.labelSmall,
                  color = PurplePrimary,
                  fontWeight = FontWeight.Bold
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Macro targets divider line
            HorizontalDivider(color = PurplePrimary.copy(alpha = 0.2f), thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            // Macro details columns
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly
            ) {
              MacroColumn(
                label = "Prot",
                current = totalProtein,
                target = profile.dailyProteinTarget,
                modifier = Modifier.weight(1f)
              )
              Box(
                modifier = Modifier
                  .height(32.dp)
                  .width(1.dp)
                  .background(PurplePrimary.copy(alpha = 0.2f))
                  .align(Alignment.CenterVertically)
              )
              MacroColumn(
                label = "Carbs",
                current = totalCarbs,
                target = profile.dailyCarbsTarget,
                modifier = Modifier.weight(1f)
              )
              Box(
                modifier = Modifier
                  .height(32.dp)
                  .width(1.dp)
                  .background(PurplePrimary.copy(alpha = 0.2f))
                  .align(Alignment.CenterVertically)
              )
              MacroColumn(
                label = "Fat",
                current = totalFat,
                target = profile.dailyFatTarget,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      // 3. Goal Segmented Switcher
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Active Goal Target",
            style = MaterialTheme.typography.titleSmall,
            color = TextDark,
            fontWeight = FontWeight.SemiBold
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(LightSurface, RoundedCornerShape(100))
              .border(1.dp, BorderLight, RoundedCornerShape(100))
              .padding(4.dp)
          ) {
            val goals = listOf("Cutting", "Maintaining", "Bulking")
            goals.forEach { g ->
              val isSelected = profile.goal.lowercase() == g.lowercase()
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(100))
                  .background(if (isSelected) SelectedButtonBg else Color.Transparent)
                  .clickable { viewModel.updateGoal(g) }
                  .padding(vertical = 10.dp)
                  .testTag("goal_button_${g.lowercase()}"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = g,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (isSelected) SelectedButtonText else TextMedium,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
              }
            }
          }
        }
      }

      // 4. Meal list title and header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Today's Logged Meals",
            style = MaterialTheme.typography.titleMedium,
            color = TextDark,
            fontWeight = FontWeight.SemiBold
          )
          TextButton(
            onClick = { showAddMealDialog = true },
            modifier = Modifier.testTag("add_meal_button")
          ) {
            Icon(Icons.Default.Add, contentDescription = "Add Meal", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Meal", fontWeight = FontWeight.Bold, color = PurplePrimary)
          }
        }
      }

      // 5. Scrollable Meal List items
      if (meals.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("🍽️", fontSize = 44.sp)
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "No meals logged for today yet",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMedium
              )
            }
          }
        }
      } else {
        items(meals, key = { it.id }) { meal ->
          MealItemCard(
            meal = meal,
            onEdit = { mealToEdit = meal },
            onDelete = { viewModel.deleteMeal(meal) },
            modifier = Modifier.testTag("meal_item_card_${meal.id}")
          )
        }
      }
    }
  }

  // Add / Edit Dialog Integration
  if (showAddMealDialog) {
    MealEntryDialog(
      onDismiss = { showAddMealDialog = false },
      onSave = { name, type, cal, p, c, f ->
        viewModel.addMeal(name, type, cal, p, c, f)
        showAddMealDialog = false
      }
    )
  }

  if (mealToEdit != null) {
    MealEntryDialog(
      meal = mealToEdit,
      onDismiss = { mealToEdit = null },
      onSave = { name, type, cal, p, c, f ->
        mealToEdit?.let {
          viewModel.updateMeal(it.copy(name = name, mealType = type, calories = cal, protein = p, carbs = c, fat = f))
        }
        mealToEdit = null
      }
    )
  }
}

@Composable
fun MacroColumn(
  label: String,
  current: Int,
  target: Int,
  modifier: Modifier = Modifier
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
  ) {
    Text(
      text = label.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = TextMedium,
      fontWeight = FontWeight.Medium
    )
    Text(
      text = "${current}g / ${target}g",
      style = MaterialTheme.typography.titleSmall,
      color = PurpleOnContainer,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(top = 2.dp)
    )
  }
}

@Composable
fun MealItemCard(
  meal: Meal,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  val emoji = when (meal.mealType.lowercase()) {
    "breakfast" -> "🍳"
    "lunch" -> "🥗"
    "dinner" -> "🥩"
    else -> "🍎"
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, MealCardBorder, RoundedCornerShape(16.dp)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Meal Emoji Box
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(LightSurface),
        contentAlignment = Alignment.Center
      ) {
        Text(text = emoji, fontSize = 24.sp)
      }

      Spacer(modifier = Modifier.width(12.dp))

      // Meal Info
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = meal.name,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color = TextDark
        )
        Text(
          text = "${meal.mealType} • P: ${meal.protein}g | C: ${meal.carbs}g | F: ${meal.fat}g",
          style = MaterialTheme.typography.bodySmall,
          color = TextMedium
        )
      }

      // Calories text & Actions
      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = "${meal.calories}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PurplePrimary
          )
          Text(
            text = " kcal",
            style = MaterialTheme.typography.labelSmall,
            color = TextMedium,
            modifier = Modifier.padding(bottom = 2.dp)
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.size(24.dp)
          ) {
            Icon(
              Icons.Default.Edit,
              contentDescription = "Edit Meal",
              tint = TextMedium,
              modifier = Modifier.size(16.dp)
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.size(24.dp)
          ) {
            Icon(
              Icons.Default.Delete,
              contentDescription = "Delete Meal",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
fun MealEntryDialog(
  meal: Meal? = null,
  onDismiss: () -> Unit,
  onSave: (String, String, Int, Int, Int, Int) -> Unit
) {
  var name by remember { mutableStateOf(meal?.name ?: "") }
  var mealType by remember { mutableStateOf(meal?.mealType ?: "Breakfast") }
  var caloriesText by remember { mutableStateOf(meal?.calories?.toString() ?: "") }
  var proteinText by remember { mutableStateOf(meal?.protein?.toString() ?: "") }
  var carbsText by remember { mutableStateOf(meal?.carbs?.toString() ?: "") }
  var fatText by remember { mutableStateOf(meal?.fat?.toString() ?: "") }

  var showError by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      Button(
        onClick = {
          val calories = caloriesText.toIntOrNull()
          val protein = proteinText.toIntOrNull()
          val carbs = carbsText.toIntOrNull()
          val fat = fatText.toIntOrNull()

          if (name.isBlank() || calories == null || protein == null || carbs == null || fat == null) {
            showError = true
          } else {
            onSave(name, mealType, calories, protein, carbs, fat)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
        modifier = Modifier.testTag("save_meal_button")
      ) {
        Text("Save", color = Color.White)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = PurplePrimary)
      }
    },
    title = {
      Text(
        text = if (meal == null) "Log New Meal" else "Edit Meal Log",
        fontWeight = FontWeight.Bold,
        color = TextDark
      )
    },
    text = {
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        item {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Meal Name") },
            placeholder = { Text("e.g. Chicken Caesar Salad") },
            modifier = Modifier.fillMaxWidth().testTag("meal_name_input"),
            singleLine = true,
            isError = showError && name.isBlank()
          )
        }

        item {
          Text(text = "Meal Type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            listOf("Breakfast", "Lunch", "Dinner", "Snack").forEach { type ->
              val isSelected = mealType == type
              FilterChip(
                selected = isSelected,
                onClick = { mealType = type },
                label = { Text(type) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = SelectedButtonBg,
                  selectedLabelColor = SelectedButtonText
                )
              )
            }
          }
        }

        item {
          OutlinedTextField(
            value = caloriesText,
            onValueChange = { caloriesText = it },
            label = { Text("Calories (kcal)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("meal_calories_input"),
            singleLine = true,
            isError = showError && caloriesText.toIntOrNull() == null
          )
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = proteinText,
              onValueChange = { proteinText = it },
              label = { Text("Protein (g)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f).testTag("meal_protein_input"),
              singleLine = true,
              isError = showError && proteinText.toIntOrNull() == null
            )
            OutlinedTextField(
              value = carbsText,
              onValueChange = { carbsText = it },
              label = { Text("Carbs (g)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f).testTag("meal_carbs_input"),
              singleLine = true,
              isError = showError && carbsText.toIntOrNull() == null
            )
            OutlinedTextField(
              value = fatText,
              onValueChange = { fatText = it },
              label = { Text("Fat (g)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f).testTag("meal_fat_input"),
              singleLine = true,
              isError = showError && fatText.toIntOrNull() == null
            )
          }
        }

        if (showError) {
          item {
            Text(
              text = "Please complete all fields with valid numbers",
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }
    }
  )
}

// Utility state helper to make code cleaner
fun <T> mutableStateFlowOf(value: T): MutableState<T> = mutableStateOf(value)

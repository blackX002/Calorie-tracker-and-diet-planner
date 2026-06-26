package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun StatsScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val meals by viewModel.mealsList.collectAsState()
  val profile by viewModel.userProfile.collectAsState()

  // Derived meal math
  val totalCalories = meals.sumOf { it.calories }
  val totalProtein = meals.sumOf { it.protein }
  val totalCarbs = meals.sumOf { it.carbs }
  val totalFat = meals.sumOf { it.fat }

  // Calculation of active macro energy splits (P: 4kcal/g, C: 4kcal/g, F: 9kcal/g)
  val proteinCals = totalProtein * 4
  val carbsCals = totalCarbs * 4
  val fatCals = totalFat * 9
  val totalMacroCals = proteinCals + carbsCals + fatCals

  val pPercent = if (totalMacroCals > 0) proteinCals.toFloat() / totalMacroCals.toFloat() else 0f
  val cPercent = if (totalMacroCals > 0) carbsCals.toFloat() / totalMacroCals.toFloat() else 0f
  val fPercent = if (totalMacroCals > 0) fatCals.toFloat() / totalMacroCals.toFloat() else 0f

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
  ) {
    // Header
    item {
      Column {
        Text(
          text = "Macro & Weight Insights",
          style = MaterialTheme.typography.headlineMedium,
          color = TextDark,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Analyze your macro distribution and track weight progression.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMedium
        )
      }
    }

    // 1. Macro Breakdown Progress Visualizer
    item {
      Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MealCardBorder, RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(
            text = "Today's Calorie Split by Macro",
            style = MaterialTheme.typography.titleMedium,
            color = TextDark,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(16.dp))

          if (totalMacroCals == 0) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Log some meals to visualize macro distributions",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMedium,
                textAlign = TextAlign.Center
              )
            }
          } else {
            // Stacked custom macro bar chart
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(RoundedCornerShape(100))
                .background(LightSurface)
            ) {
              if (pPercent > 0) {
                Box(
                  modifier = Modifier
                    .fillMaxHeight()
                    .weight(pPercent.coerceAtLeast(0.01f))
                    .background(Color(0xFF6750A4)) // Primary Purple
                )
              }
              if (cPercent > 0) {
                Box(
                  modifier = Modifier
                    .fillMaxHeight()
                    .weight(cPercent.coerceAtLeast(0.01f))
                    .background(Color(0xFFFFB74D)) // Warning Orange/Carb Gold
                )
              }
              if (fPercent > 0) {
                Box(
                  modifier = Modifier
                    .fillMaxHeight()
                    .weight(fPercent.coerceAtLeast(0.01f))
                    .background(Color(0xFF4DB6AC)) // Teal Fat Green
                )
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Macro details mapping
            MacroLegendRow(
              color = Color(0xFF6750A4),
              name = "Protein (g & energy %)",
              amount = "${totalProtein}g",
              percent = "${(pPercent * 100).toInt()}%"
            )
            Spacer(modifier = Modifier.height(8.dp))
            MacroLegendRow(
              color = Color(0xFFFFB74D),
              name = "Carbohydrates (g & energy %)",
              amount = "${totalCarbs}g",
              percent = "${(cPercent * 100).toInt()}%"
            )
            Spacer(modifier = Modifier.height(8.dp))
            MacroLegendRow(
              color = Color(0xFF4DB6AC),
              name = "Fat (g & energy %)",
              amount = "${totalFat}g",
              percent = "${(fPercent * 100).toInt()}%"
            )
          }
        }
      }
    }

    // 2. Interactive Weight Target progression tracker
    item {
      Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PurpleContainer),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              Icons.Default.Info,
              contentDescription = "Weight Log",
              tint = PurpleOnContainer
            )
            Text(
              text = "Weight Progression Target",
              style = MaterialTheme.typography.titleMedium,
              color = PurpleOnContainer,
              fontWeight = FontWeight.Bold
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          val currentWeight = profile.weightKg
          val targetWeight = profile.targetWeightKgOverride()

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Current Weight",
                style = MaterialTheme.typography.labelSmall,
                color = PurpleOnContainer.copy(alpha = 0.7f)
              )
              Text(
                text = "${currentWeight} kg",
                style = MaterialTheme.typography.headlineMedium,
                color = PurpleOnContainer,
                fontWeight = FontWeight.Bold
              )
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "Target Goal Weight",
                style = MaterialTheme.typography.labelSmall,
                color = PurpleOnContainer.copy(alpha = 0.7f)
              )
              Text(
                text = "${targetWeight} kg",
                style = MaterialTheme.typography.headlineMedium,
                color = PurpleOnContainer,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Weight modifier sliders
          Text(
            text = "Adjust Current Weight:",
            style = MaterialTheme.typography.labelMedium,
            color = PurpleOnContainer,
            fontWeight = FontWeight.Medium
          )
          Slider(
            value = currentWeight,
            onValueChange = { newWeight ->
              viewModel.updateProfile(
                name = profile.name,
                weightKg = Math.round(newWeight * 10f) / 10f,
                heightCm = profile.heightCm,
                age = profile.age,
                activityLevel = profile.activityLevel
              )
            },
            valueRange = 40f..150f,
            colors = SliderDefaults.colors(
              thumbColor = PurplePrimary,
              activeTrackColor = PurplePrimary,
              inactiveTrackColor = PurplePrimary.copy(alpha = 0.24f)
            ),
            modifier = Modifier.testTag("current_weight_slider")
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Friendly progress quote
          val weightDelta = Math.abs(currentWeight - targetWeight)
          val planText = when {
            profile.goal.lowercase() == "cutting" && currentWeight > targetWeight -> {
              "You are ${String.format("%.1f", weightDelta)} kg away from your target lean weight. Keep grinding!"
            }
            profile.goal.lowercase() == "bulking" && currentWeight < targetWeight -> {
              "Feed those muscles! Only ${String.format("%.1f", weightDelta)} kg left to hit your bulk milestone."
            }
            else -> {
              "Holding steady! Maintain consistency to sustain healthy performance ratios."
            }
          }

          Text(
            text = planText,
            style = MaterialTheme.typography.bodySmall,
            color = PurpleOnContainer.copy(alpha = 0.8f),
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }
  }
}

@Composable
fun MacroLegendRow(
  color: Color,
  name: String,
  amount: String,
  percent: String
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(12.dp)
        .clip(RoundedCornerShape(3.dp))
        .background(color)
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = name,
      style = MaterialTheme.typography.bodyMedium,
      color = TextMedium,
      modifier = Modifier.weight(1f)
    )
    Text(
      text = "$amount ($percent)",
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Bold,
      color = TextDark
    )
  }
}

// Extension to safely compute target weights for representation
fun com.example.data.UserProfile.targetWeightKgOverride(): Float {
  return when (this.goal.lowercase()) {
    "cutting" -> this.weightKg - 5f
    "bulking" -> this.weightKg + 5f
    else -> this.weightKg
  }
}

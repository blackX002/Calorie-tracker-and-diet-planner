package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DietMealSuggestion
import com.example.data.StructuredDietPlan
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietPlanScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val dietPlanState by viewModel.dietPlanState.collectAsState()
  val profile by viewModel.userProfile.collectAsState()
  val isKeyConnected = viewModel.isApiKeyConnected

  var userQuery by remember { mutableStateOf("") }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  Box(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      Spacer(modifier = Modifier.height(16.dp))

      // Header Title
      Text(
        text = "Your Personalized Diet Plan",
        style = MaterialTheme.typography.headlineMedium,
        color = TextDark,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "AI-powered recommendations aligned with your active ${profile.goal} goal.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextMedium,
        modifier = Modifier.padding(bottom = 12.dp)
      )

      // API Key warning if not connected
      if (!isKeyConnected) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = LightSurface),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Icon(
              Icons.Default.Info,
              contentDescription = "Info",
              tint = PurplePrimary
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Standard Curated Plan Enabled",
                style = MaterialTheme.typography.labelLarge,
                color = TextDark,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Add a GEMINI_API_KEY inside the Secrets panel of AI Studio to activate full smart AI customizations.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMedium
              )
            }
          }
        }
      }

      // Main UI State Switcher
      Box(modifier = Modifier.weight(1f)) {
        when (val state = dietPlanState) {
          is DietPlanUiState.Loading -> {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = PurplePrimary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                  text = "Generating customized diet plan via Gemini...",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextMedium,
                  textAlign = TextAlign.Center
                )
              }
            }
          }
          is DietPlanUiState.Success -> {
            DietPlanDetails(
              plan = state.plan,
              isAi = state.isAiGenerated,
              onAddMeal = { meal ->
                viewModel.addMeal(
                  name = meal.name,
                  mealType = meal.mealType,
                  calories = meal.calories,
                  protein = meal.protein,
                  carbs = meal.carbs,
                  fat = meal.fat
                )
              },
              userQuery = userQuery,
              onQueryChange = { userQuery = it },
              onRegenerate = {
                viewModel.refreshDietPlan(userQuery)
              }
            )
          }
          is DietPlanUiState.Error -> {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
              ) {
                Text(text = "⚠️", fontSize = 44.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Generation Error",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.error
                )
                Text(
                  text = state.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = TextMedium,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 8.dp)
                )
                Button(
                  onClick = { viewModel.refreshDietPlan() },
                  colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                  Text("Try Again", color = Color.White)
                }
              }
            }
          }
          else -> {
            // Idle fallback
          }
        }
      }
    }
  }
}

@Composable
fun DietPlanDetails(
  plan: StructuredDietPlan,
  isAi: Boolean,
  onAddMeal: (DietMealSuggestion) -> Unit,
  userQuery: String,
  onQueryChange: (String) -> Unit,
  onRegenerate: () -> Unit
) {
  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 88.dp)
  ) {
    // 1. Featured Suggestions Card
    item {
      Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = PurplePrimary),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("ai_plan_suggestion_card")
      ) {
        Column(modifier = Modifier.padding(24.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .background(PurpleContainer, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = if (isAi) "AI GENERATED PLAN" else "CURATED SUGGESTION",
                style = MaterialTheme.typography.labelSmall,
                color = PurpleOnContainer,
                fontWeight = FontWeight.Bold
              )
            }
            Text(
              text = "For ${plan.goal} Phase",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.8f),
              fontStyle = FontStyle.Italic,
              fontWeight = FontWeight.Light
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = plan.dailyAdvice,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            lineHeight = 20.sp
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Mini Target macro chips inside suggested card
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            TargetBadge("Calories", "${plan.dailyTargetCalories} kcal")
            TargetBadge("Protein", "${plan.proteinTargetG}g")
            TargetBadge("Carbs", "${plan.carbsTargetG}g")
            TargetBadge("Fat", "${plan.fatTargetG}g")
          }
        }
      }
    }

    // 2. AI Prompters Option (Only useful with AI Key)
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MealCardBorder, RoundedCornerShape(20.dp))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Fine-tune Diet Preferences",
            style = MaterialTheme.typography.titleSmall,
            color = TextDark,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Specify options like 'High Fiber', 'Keto', 'Vegetarian', or 'No nuts'.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMedium,
            modifier = Modifier.padding(bottom = 8.dp)
          )

          OutlinedTextField(
            value = userQuery,
            onValueChange = onQueryChange,
            placeholder = { Text("e.g. Vegetarian diet with extra dairy") },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ai_diet_custom_prompt_input"),
            singleLine = true,
            trailingIcon = {
              IconButton(
                onClick = onRegenerate,
                modifier = Modifier.testTag("submit_ai_diet_button")
              ) {
                Icon(
                  Icons.Default.Check,
                  contentDescription = "Personalize",
                  tint = PurplePrimary
                )
              }
            }
          )
        }
      }
    }

    // 3. Recommended Meal suggestions list
    item {
      Text(
        text = "Suggested Meals Plan",
        style = MaterialTheme.typography.titleMedium,
        color = TextDark,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
      )
    }

    items(plan.meals) { meal ->
      SuggestedMealItem(
        meal = meal,
        onAdd = { onAddMeal(meal) }
      )
    }
  }
}

@Composable
fun TargetBadge(label: String, value: String) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(Color.White.copy(alpha = 0.15f))
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.7f)
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold
      )
    }
  }
}

@Composable
fun SuggestedMealItem(
  meal: DietMealSuggestion,
  onAdd: () -> Unit
) {
  var isAdded by remember { mutableStateOf(false) }

  val emoji = when (meal.mealType.lowercase()) {
    "breakfast" -> "🍳"
    "lunch" -> "🥗"
    "dinner" -> "🥩"
    else -> "🍎"
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MealCardBorder, RoundedCornerShape(16.dp)),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Meal Emoji
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(LightSurface),
        contentAlignment = Alignment.Center
      ) {
        Text(text = emoji, fontSize = 22.sp)
      }

      Spacer(modifier = Modifier.width(12.dp))

      // Content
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

      Spacer(modifier = Modifier.width(8.dp))

      // Calories & Quick Add Button
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "${meal.calories}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PurplePrimary
          )
          Text(
            text = "kcal",
            style = MaterialTheme.typography.labelSmall,
            color = TextMedium
          )
        }

        IconButton(
          onClick = {
            onAdd()
            isAdded = true
          },
          enabled = !isAdded,
          modifier = Modifier.testTag("quick_add_${meal.mealType.lowercase()}")
        ) {
          Icon(
            imageVector = if (isAdded) Icons.Default.Check else Icons.Default.AddCircle,
            contentDescription = "Log Suggestion",
            tint = if (isAdded) GreenSuccess else PurplePrimary,
            modifier = Modifier.size(28.dp)
          )
        }
      }
    }
  }
}

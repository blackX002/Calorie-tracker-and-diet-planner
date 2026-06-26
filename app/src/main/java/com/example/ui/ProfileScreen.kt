package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val profile by viewModel.userProfile.collectAsState()
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  // Component form inputs
  var name by remember { mutableStateOf(profile.name) }
  var weightText by remember { mutableStateOf(profile.weightKg.toString()) }
  var heightText by remember { mutableStateOf(profile.heightCm.toString()) }
  var ageText by remember { mutableStateOf(profile.age.toString()) }
  var activityLevel by remember { mutableStateOf(profile.activityLevel) }

  // Custom Target override toggle
  var useCustomTargets by remember { mutableStateOf(false) }
  var customCalorieText by remember { mutableStateOf(profile.dailyCalorieTarget.toString()) }
  var customProteinText by remember { mutableStateOf(profile.dailyProteinTarget.toString()) }
  var customCarbsText by remember { mutableStateOf(profile.dailyCarbsTarget.toString()) }
  var customFatText by remember { mutableStateOf(profile.dailyFatTarget.toString()) }

  // Sync state whenever DB profile changes
  LaunchedEffect(profile) {
    name = profile.name
    weightText = profile.weightKg.toString()
    heightText = profile.heightCm.toString()
    ageText = profile.age.toString()
    activityLevel = profile.activityLevel
  }

  var activityExpanded by remember { mutableStateOf(false) }
  val activities = listOf("Sedentary", "Light", "Moderate", "Heavy")

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    containerColor = Color.Transparent,
    modifier = modifier.fillMaxSize()
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
    ) {
      // Header
      item {
        Column {
          Text(
            text = "User Profile Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = TextDark,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Fine-tune baseline physical attributes to auto-calculate dynamic daily calorie & macro targets.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMedium
          )
        }
      }

      // 1. Profile Core Details Cards
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MealCardBorder, RoundedCornerShape(20.dp))
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = "Personal Dimensions",
              style = MaterialTheme.typography.titleSmall,
              color = TextDark,
              fontWeight = FontWeight.Bold
            )

            // Name
            OutlinedTextField(
              value = name,
              onValueChange = { name = it },
              label = { Text("Display Name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              // Weight
              OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("profile_weight_input")
              )

              // Height
              OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it },
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("profile_height_input")
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              // Age
              OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it },
                label = { Text("Age (years)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("profile_age_input")
              )

              // Activity Dropdown
              Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                  value = activityLevel,
                  onValueChange = {},
                  label = { Text("Activity Level") },
                  readOnly = true,
                  trailingIcon = {
                    IconButton(onClick = { activityExpanded = !activityExpanded }) {
                      Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Activity")
                    }
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activityExpanded = !activityExpanded }
                    .testTag("profile_activity_dropdown")
                )

                DropdownMenu(
                  expanded = activityExpanded,
                  onDismissRequest = { activityExpanded = false }
                ) {
                  activities.forEach { level ->
                    DropdownMenuItem(
                      text = { Text(level) },
                      onClick = {
                        activityLevel = level
                        activityExpanded = false
                      }
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 2. Custom override Section
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MealCardBorder, RoundedCornerShape(20.dp))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Manual Target Override",
                  style = MaterialTheme.typography.titleSmall,
                  color = TextDark,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "Specify custom daily nutritional values manually instead of auto calculations.",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextMedium
                )
              }
              Switch(
                checked = useCustomTargets,
                onCheckedChange = { useCustomTargets = it },
                colors = SwitchDefaults.colors(checkedThumbColor = PurplePrimary)
              )
            }

            AnimatedVisibility(visible = useCustomTargets) {
              Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 16.dp)
              ) {
                OutlinedTextField(
                  value = customCalorieText,
                  onValueChange = { customCalorieText = it },
                  label = { Text("Calorie Target (kcal)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedTextField(
                    value = customProteinText,
                    onValueChange = { customProteinText = it },
                    label = { Text("Protein (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                  )
                  OutlinedTextField(
                    value = customCarbsText,
                    onValueChange = { customCarbsText = it },
                    label = { Text("Carbs (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                  )
                  OutlinedTextField(
                    value = customFatText,
                    onValueChange = { customFatText = it },
                    label = { Text("Fat (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                  )
                }
              }
            }
          }
        }
      }

      // 3. Save Changes Button
      item {
        Button(
          onClick = {
            val weight = weightText.toFloatOrNull() ?: profile.weightKg
            val height = heightText.toFloatOrNull() ?: profile.heightCm
            val age = ageText.toIntOrNull() ?: profile.age

            if (useCustomTargets) {
              val customCal = customCalorieText.toIntOrNull()
              val customProt = customProteinText.toIntOrNull()
              val customCarbs = customCarbsText.toIntOrNull()
              val customFat = customFatText.toIntOrNull()

              viewModel.updateProfile(
                name = name,
                weightKg = weight,
                heightCm = height,
                age = age,
                activityLevel = activityLevel,
                customCalorie = customCal,
                customProtein = customProt,
                customCarbs = customCarbs,
                customFat = customFat
              )
            } else {
              viewModel.updateProfile(
                name = name,
                weightKg = weight,
                heightCm = height,
                age = age,
                activityLevel = activityLevel
              )
            }

            scope.launch {
              snackbarHostState.showSnackbar("Profile updated successfully!")
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("save_profile_button")
        ) {
          Icon(Icons.Default.Check, contentDescription = "Save Profile", tint = Color.White)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Save Changes", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

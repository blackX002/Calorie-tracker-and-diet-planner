package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainAppScreen()
      }
    }
  }
}

@Composable
fun MainAppScreen() {
  val viewModel: MainViewModel = viewModel()
  var selectedTab by remember { mutableStateOf(0) }

  Scaffold(
    bottomBar = {
      CustomBottomNavigationBar(
        selectedTab = selectedTab,
        onTabSelected = { selectedTab = it }
      )
    },
    containerColor = BackgroundLight,
    modifier = Modifier.fillMaxSize()
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(BackgroundLight)
        .padding(innerPadding)
    ) {
      when (selectedTab) {
        0 -> DashboardScreen(viewModel = viewModel)
        1 -> DietPlanScreen(viewModel = viewModel)
        2 -> StatsScreen(viewModel = viewModel)
        3 -> ProfileScreen(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun CustomBottomNavigationBar(
  selectedTab: Int,
  onTabSelected: (Int) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(80.dp)
      .background(LightSurface)
      .border(1.dp, BorderLight.copy(alpha = 0.5f))
      .padding(bottom = 12.dp, top = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceAround
  ) {
    val items = listOf(
      NavigationItem("Dashboard", "🏠", 0, "tab_dashboard"),
      NavigationItem("Diet Plan", "📅", 1, "tab_diet_plan"),
      NavigationItem("Stats", "📊", 2, "tab_stats"),
      NavigationItem("Profile", "👤", 3, "tab_profile")
    )

    items.forEach { item ->
      val isSelected = selectedTab == item.index
      Column(
        modifier = Modifier
          .weight(1f)
          .clickable { onTabSelected(item.index) }
          .testTag(item.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(100))
            .background(if (isSelected) SelectedButtonBg else Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 4.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = item.icon,
            fontSize = 20.sp,
            color = if (isSelected) SelectedButtonText else TextMedium
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = item.label,
          fontSize = 11.sp,
          color = if (isSelected) SelectedButtonText else TextMedium,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
      }
    }
  }
}

data class NavigationItem(
  val label: String,
  val icon: String,
  val index: Int,
  val tag: String
)

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Hello $name!", modifier = modifier)
}

package com.riverrocks.landingresort

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.riverrocks.landingresort.ui.screens.*
import com.riverrocks.landingresort.ui.theme.RiverRocksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RiverRocksTheme {
                RiverRocksMain()
            }
        }
    }
}

@Composable
fun RiverRocksMain(viewModel: ResortViewModel = viewModel()) {
    val tabs = listOf(
        TabItem(AppTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        TabItem(AppTab.DINING, "Dining", Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
        TabItem(AppTab.BOOKINGS, "Bookings", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
        TabItem(AppTab.MAP, "SafetyLinq", Icons.Filled.Map, Icons.Outlined.Map),
        TabItem(AppTab.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = NavigationBarDefaults.Elevation,
            ) {
                tabs.forEach { tab ->
                    val selected = viewModel.selectedTab == tab.tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectedTab = tab.tab },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (viewModel.selectedTab) {
                AppTab.HOME -> HomeScreen(viewModel)
                AppTab.DINING -> DiningScreen(viewModel)
                AppTab.BOOKINGS -> BookingsScreen(viewModel)
                AppTab.MAP -> SafetyLinqScreen(viewModel)
                AppTab.PROFILE -> ProfileScreen(viewModel)
            }
        }
    }
}

data class TabItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)
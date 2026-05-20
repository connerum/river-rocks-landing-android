package com.riverrocks.landingresort.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.AppTab
import com.riverrocks.landingresort.BookingSection
import com.riverrocks.landingresort.DiningSection
import com.riverrocks.landingresort.ResortViewModel
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun HomeScreen(vm: ResortViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
    ) {
        HomeHeader(vm)
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            GateAccessWidget(vm)
            QuickLinksSection(vm)
            TodaysEventsSection(vm)
            WeatherWidget(vm)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HomeHeader(vm: ResortViewModel) {
    val userType = vm.currentUser?.userType ?: ResortUserType.GUEST

    val gradientColors = when (userType) {
        ResortUserType.GUEST -> listOf(SlateGray, Color(0xFF6E8089))
        ResortUserType.LONG_TERM_GUEST -> listOf(DeepBlue, RiverBlue)
        ResortUserType.RESORT_PASS_MEMBER -> listOf(Color(0xFF946B21), GoldAccent)
        ResortUserType.WORK_CAMPER -> listOf(ForestGreen, Color(0xFF478B61))
    }

    val meshColors = when (userType) {
        ResortUserType.GUEST -> listOf(SlateGray, Color(0xFF6E8089), SlateGray)
        ResortUserType.LONG_TERM_GUEST -> listOf(DeepBlue, RiverBlue, DeepBlue)
        ResortUserType.RESORT_PASS_MEMBER -> listOf(Color(0xFF946B21), GoldAccent, Color(0xFF946B21))
        ResortUserType.WORK_CAMPER -> listOf(ForestGreen, Color(0xFF478B61), ForestGreen)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = meshColors.map { it.copy(alpha = 0.3f) },
                        center = Offset(300f, 80f),
                        radius = 400f,
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "Welcome back,",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                vm.currentUser?.firstName ?: "Guest",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statusText = when (vm.currentUser?.stayStatus) {
                    StayStatus.RESORT_PASS_ACTIVE -> "Resort Pass Active"
                    StayStatus.LONG_TERM_GUEST -> "Long Term Guest"
                    StayStatus.WORK_CAMPER -> "Work Camper"
                    else -> "Visiting"
                }
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (userType == ResortUserType.RESORT_PASS_MEMBER) Color.White else GoldAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(statusText, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                Text("·", color = Color.White.copy(alpha = 0.5f))
                Text(
                    userType.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (userType == ResortUserType.RESORT_PASS_MEMBER) Color.White else GoldAccent
                )
            }
        }
        IconButton(
            onClick = { },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(40.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape)
        ) {
            Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = Color.White)
        }
    }
}

@Composable
private fun GateAccessWidget(vm: ResortViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Resort Gate Access", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.weight(1f))
                if (vm.isGateOpen) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF34A853), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Open", style = MaterialTheme.typography.labelMedium, color = Color(0xFF34A853))
                    }
                }
            }

            if (!vm.isAuthenticated) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sign in to open the resort gate.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Button(
                        onClick = { vm.selectedTab = AppTab.PROFILE },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue)
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign In")
                    }
                }
            } else if (vm.isGateOpen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, tint = Color(0xFF34A853), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Gate is Open", style = MaterialTheme.typography.titleMedium, color = Color(0xFF34A853))
                        Text("Auto-closes in 5 seconds", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            } else {
                GateSlider(vm)
            }
        }
    }
}

@Composable
private fun GateSlider(vm: ResortViewModel) {
    var sliderOffset by remember { mutableFloatStateOf(0f) }
    val maxOffset = 224f
    val knobSize = 56f

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(((knobSize + 8).roundToInt()).dp)
                .clip(RoundedCornerShape(((knobSize + 8) / 2).roundToInt().dp))
                .background(DeepBlue.copy(alpha = 0.1f))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(((knobSize + 8).roundToInt()).dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Slide to Open Gate", style = MaterialTheme.typography.bodyMedium, color = DeepBlue.copy(alpha = 0.5f))
        }
        Box(
            modifier = Modifier
                .offset { IntOffset((sliderOffset + 4).roundToInt(), 0) }
                .size(knobSize.dp)
                .background(DeepBlue, CircleShape)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            sliderOffset = (sliderOffset + dragAmount).coerceIn(0f, maxOffset)
                        },
                        onDragEnd = {
                            if (sliderOffset > maxOffset * 0.85f) {
                                sliderOffset = maxOffset
                                vm.openGate()
                            }
                            sliderOffset = 0f
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.ChevronRight, contentDescription = "Slide", tint = Color.White)
        }
    }
}

@Composable
private fun QuickLinksSection(vm: ResortViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickLinkCard(
                icon = Icons.Filled.Restaurant,
                title = "Restaurant",
                subtitle = "View Menu",
                color = RiverBlue,
                modifier = Modifier.weight(1f),
                onClick = { vm.selectedDiningSection = DiningSection.RESTAURANT; vm.selectedTab = AppTab.DINING }
            )
            QuickLinkCard(
                icon = Icons.Filled.ShoppingBag,
                title = "Meal Prep",
                subtitle = "Order To-Go",
                color = ForestGreen,
                modifier = Modifier.weight(1f),
                onClick = { vm.selectedDiningSection = DiningSection.MEAL_PREP; vm.selectedTab = AppTab.DINING }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickLinkCard(
                icon = Icons.Filled.Sailing,
                title = "Rentals",
                subtitle = "Book Now",
                color = GoldAccent,
                modifier = Modifier.weight(1f),
                onClick = { vm.selectedBookingSection = BookingSection.VEHICLES; vm.selectedTab = AppTab.BOOKINGS }
            )
            QuickLinkCard(
                icon = Icons.Filled.ConfirmationNumber,
                title = "Events",
                subtitle = "Today's Schedule",
                color = Color(0xFFFF9800),
                modifier = Modifier.weight(1f),
                onClick = { vm.selectedBookingSection = BookingSection.EVENTS; vm.selectedTab = AppTab.BOOKINGS }
            )
        }
    }
}

@Composable
private fun QuickLinkCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(color, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun TodaysEventsSection(vm: ResortViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Upcoming Events", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { vm.selectedBookingSection = BookingSection.EVENTS; vm.selectedTab = AppTab.BOOKINGS }) {
                Text("See All", color = RiverBlue)
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(vm.todaysEvents) { event ->
                EventMiniCard(event)
            }
        }
    }
}

@Composable
private fun EventMiniCard(event: ResortEvent) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(170.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(RiverBlue, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (event.category) {
                            EventCategory.RECREATION -> Icons.Filled.DirectionsRun
                            EventCategory.ENTERTAINMENT -> Icons.Filled.MusicNote
                            EventCategory.EDUCATION -> Icons.Filled.School
                            EventCategory.DINING -> Icons.Filled.Restaurant
                            EventCategory.NATURE -> Icons.Filled.Park
                            EventCategory.COMMUNITY -> Icons.Filled.Groups
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (event.isFree) {
                    Text("FREE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34A853), modifier = Modifier.background(Color(0xFF34A853).copy(alpha = 0.12f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Text(event.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(event.time, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Text(event.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun WeatherWidget(vm: ResortViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resort Weather", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = TextSecondary)
                Text("${vm.currentWeather?.temperatureFahrenheit ?: "--"}°F", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text(vm.currentWeather?.condition ?: "Loading...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                if (vm.currentWeather != null) {
                    Text("Feels like ${vm.currentWeather!!.feelsLikeFahrenheit}°", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = when (vm.currentWeather?.symbolName) {
                        "sun.max.fill" -> Icons.Filled.WbSunny
                        "cloud.fill" -> Icons.Filled.Cloud
                        "cloud.rain.fill" -> Icons.Filled.WaterDrop
                        else -> Icons.Filled.Cloud
                    },
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = RiverBlue
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Air, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${vm.currentWeather?.windSpeedMPH ?: "--"} mph", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${vm.currentWeather?.humidityPercent ?: "--"}%", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}
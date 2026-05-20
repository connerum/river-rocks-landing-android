package com.riverrocks.landingresort.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.AppTab
import com.riverrocks.landingresort.BookingSection
import com.riverrocks.landingresort.ResortViewModel
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.ui.theme.*

@Composable
fun BookingsScreen(vm: ResortViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        // Tab picker at top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBackground)
                .padding(horizontal = 16.dp)
        ) {
            BookingSection.entries.forEach { section ->
                val selected = vm.selectedBookingSection == section
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { vm.selectedBookingSection = section }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (section) {
                                BookingSection.STAYS -> Icons.Filled.Bed
                                BookingSection.VEHICLES -> Icons.Filled.Sailing
                                BookingSection.EVENTS -> Icons.Filled.ConfirmationNumber
                            },
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (selected) DeepBlue else TextSecondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            section.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) DeepBlue else TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .fillMaxWidth()
                            .background(if (selected) DeepBlue else Color.Transparent)
                    )
                }
            }
        }

        // Content based on selected section
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (vm.selectedBookingSection) {
                BookingSection.STAYS -> {
                    items(vm.accommodations) { accommodation ->
                        AccommodationCard(accommodation)
                    }
                }
                BookingSection.VEHICLES -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DeepBlue.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = RiverBlue, modifier = Modifier.size(18.dp))
                            Text("Rental buttons open the live River Rocks booking flow.", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(18.dp))
                            Text("Kayak rentals by phone 256-543-7111", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    val categories = vm.rentalVehicles.groupBy { it.category }
                    categories.forEach { (category, vehicles) ->
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.DirectionsBoat, contentDescription = null, tint = RiverBlue, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(category.rawValue, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        items(vehicles) { vehicle ->
                            VehicleCard(vehicle)
                        }
                    }
                }
                BookingSection.EVENTS -> {
                    items(vm.events.sortedBy { it.date }) { event ->
                        EventCard(event)
                    }
                }
                else -> { /* no-op */ }
            }
        }
    }
}

@Composable
private fun AccommodationCard(accommodation: Accommodation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(RiverBlue, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (accommodation.type) {
                            AccommodationType.CABIN -> Icons.Filled.Home
                            AccommodationType.COTTAGE -> Icons.Filled.Apartment
                            AccommodationType.RV_SITE -> Icons.Filled.DirectionsCar
                            AccommodationType.TENT_SITE -> Icons.Filled.Forest
                            AccommodationType.LODGE -> Icons.Filled.Bed
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(accommodation.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(accommodation.type.rawValue, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                accommodation.sleeps?.let {
                    Label(it, Icons.Filled.Person)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(accommodation.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 3)
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(accommodation.amenities) { amenity ->
                    Text(amenity, style = MaterialTheme.typography.labelSmall, color = DeepBlue, modifier = Modifier.background(DeepBlue.copy(alpha = 0.06f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("View Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = DeepBlue, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun VehicleCard(vehicle: RentalVehicle) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(GoldAccent, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (vehicle.category) {
                            VehicleCategory.KAYAK -> Icons.Filled.DirectionsBoat
                            VehicleCategory.PADDLEBOARD -> Icons.Filled.Skateboarding
                            VehicleCategory.MOTOR_BOAT -> Icons.Filled.Sailing
                            VehicleCategory.JET_SKI -> Icons.Filled.Waves
                            VehicleCategory.TUBE -> Icons.Filled.Circle
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row {
                        Text(vehicle.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (vehicle.requiresWaiver) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(vehicle.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 3)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            vehicle.capacityText?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = DeepBlue)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                vehicle.ageRequirementText?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFFF9800))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF9800))
                    }
                }
            }
            if (vehicle.rateOptions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    vehicle.rateOptions.take(4).forEach { option ->
                        RateTag(option, modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("View Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = DeepBlue, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun RateTag(option: RentalRateOption, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = DeepBlue.copy(alpha = 0.04f))
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(option.priceText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepBlue)
            Text(option.label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
private fun EventCard(event: ResortEvent) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(36.dp).background(RiverBlue, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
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
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${event.date} · ${event.time}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(event.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                if (event.isFree) {
                    Text("FREE", style = MaterialTheme.typography.labelMedium, color = Color(0xFF34A853), modifier = Modifier.background(Color(0xFF34A853).copy(alpha = 0.12f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
                } else {
                    Text("$${String.format("%.0f", event.price)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepBlue)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(event.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
        }
    }
}

@Composable
private fun Label(text: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(DeepBlue.copy(alpha = 0.06f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = DeepBlue)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = DeepBlue, fontWeight = FontWeight.SemiBold)
    }
}
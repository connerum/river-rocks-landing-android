package com.riverrocks.landingresort.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.DiningSection
import com.riverrocks.landingresort.ResortViewModel
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.ui.theme.*

@Composable
fun DiningScreen(vm: ResortViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        DiningSectionPicker(vm)
        when (vm.selectedDiningSection) {
            DiningSection.RESTAURANT -> RestaurantMenu(vm)
            DiningSection.MEAL_PREP -> MealPrepView(vm)
        }
    }
}

@Composable
private fun DiningSectionPicker(vm: ResortViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBackground)
            .padding(horizontal = 16.dp)
    ) {
        listOf(DiningSection.RESTAURANT to "Restaurant", DiningSection.MEAL_PREP to "Meal Prep To-Go").forEach { (section, title) ->
            val selected = vm.selectedDiningSection == section
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { vm.selectedDiningSection = section }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) DeepBlue else TextSecondary
                )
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
}

@Composable
private fun RestaurantMenu(vm: ResortViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(vm.restaurantMenuSections) { section ->
            Text(
                section.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            section.items.forEach { item ->
                MenuItemCard(item)
            }
        }
    }
}

@Composable
private fun MenuItemCard(item: MenuItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (item.isPopular) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Popular", style = MaterialTheme.typography.labelSmall, color = GoldAccent, modifier = Modifier.background(GoldAccent.copy(alpha = 0.15f), RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                        if (item.isNew) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New", style = MaterialTheme.typography.labelSmall, color = ForestGreen, modifier = Modifier.background(ForestGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 3)
                    if (item.isGF || item.containsNuts) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (item.isGF) Text("GF", style = MaterialTheme.typography.labelSmall, color = ForestGreen, modifier = Modifier.background(ForestGreen.copy(alpha = 0.1f), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                            if (item.containsNuts) Text("Contains Nuts", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE65100), modifier = Modifier.background(Color(0xFFE65100).copy(alpha = 0.1f), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Text("$${String.format("%.2f", item.price)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepBlue)
            }
        }
    }
}

@Composable
private fun MealPrepView(vm: ResortViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (vm.cartItems.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = DeepBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cart (${vm.cartItems.size})", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = { vm.clearCart() }) {
                    Text("Clear")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val categories = vm.mealPrepItems.groupBy { it.category }
            categories.forEach { (category, items) ->
                item {
                    Text(category.rawValue, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(items) { item ->
                    MealPrepItemCard(item, vm)
                }
            }
        }
    }
}

@Composable
private fun MealPrepItemCard(item: MealPrepItem, vm: ResortViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                Text("$${String.format("%.2f", item.price)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepBlue)
            }
            IconButton(onClick = { vm.addToCart(item) }) {
                Icon(Icons.Filled.AddCircle, contentDescription = "Add to cart", tint = ForestGreen, modifier = Modifier.size(32.dp))
            }
        }
    }
}
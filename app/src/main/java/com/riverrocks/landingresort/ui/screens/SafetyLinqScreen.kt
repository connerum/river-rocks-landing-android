package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.riverrocks.landingresort.ResortViewModel
import com.riverrocks.landingresort.ui.theme.*

@Composable
fun SafetyLinqScreen(vm: ResortViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (vm.isLoadingSafetyLinq) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator(color = DeepBlue)
                    Text("Loading SafetyLinq...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        } else if (vm.isSafetyLinqEnabled) {
            SafetyLinqActiveContent(vm)
        } else {
            SafetyLinqUnavailableContent(vm)
        }
    }
}

@Composable
private fun SafetyLinqActiveContent(vm: ResortViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active rental card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.1f))
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("SafetyLinq Active", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                    vm.activeSafetyLinqRental?.expiresAt?.let {
                        Text("Expires: $it", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        // Bracelets section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("My Bracelets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                if (vm.bracelets.isEmpty()) {
                    Text("No bracelets linked yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                } else {
                    vm.bracelets.forEach { bracelet ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (bracelet.isLinked) Icons.Filled.Watch else Icons.Filled.Watch,
                                contentDescription = null,
                                tint = if (bracelet.isLinked) ForestGreen else TextSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(bracelet.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (bracelet.isLinked) Icons.Filled.CheckCircle else Icons.Filled.Help,
                                contentDescription = null,
                                tint = if (bracelet.isLinked) ForestGreen else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Safe zones
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Safe Zones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                if (vm.safeZones.isEmpty()) {
                    Text("No active safe zones.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                } else {
                    vm.safeZones.forEach { zone ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = RiverBlue)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(zone.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(zone.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyLinqUnavailableContent(vm: ResortViewModel) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(64.dp))
            Text("SafetyLinq Unavailable", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(vm.safetyLinqAccessMessage, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}
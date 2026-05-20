package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.ResortViewModel
import com.riverrocks.landingresort.data.models.ResortUserType
import com.riverrocks.landingresort.ui.theme.*

@Composable
fun ProfileScreen(vm: ResortViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
    ) {
        ProfileHeader(vm)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (vm.isAuthenticated) {
                AuthenticatedProfile(vm)
            } else {
                AuthenticationView(vm)
            }
        }
    }
}

@Composable
private fun ProfileHeader(vm: ResortViewModel) {
    val userType = vm.currentUser?.userType ?: ResortUserType.GUEST

    val gradientColors = when (userType) {
        ResortUserType.GUEST -> listOf(SlateGray, Color(0xFF6E8089))
        ResortUserType.LONG_TERM_GUEST -> listOf(DeepBlue, RiverBlue)
        ResortUserType.RESORT_PASS_MEMBER -> listOf(Color(0xFF946B21), GoldAccent)
        ResortUserType.WORK_CAMPER -> listOf(ForestGreen, Color(0xFF478B61))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = gradientColors,
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                vm.currentUser?.displayName ?: "Guest",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            vm.currentUser?.let { user ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(user.userType.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                    if (user.resortPassActive == true) {
                        Text("·", color = Color.White.copy(alpha = 0.5f))
                        Text("Resort Pass Active", style = MaterialTheme.typography.bodyMedium, color = GoldAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedProfile(vm: ResortViewModel) {
    // Account section
    ProfileSection(title = "Account") {
        vm.currentUser?.let { user ->
            ProfileRow(icon = Icons.Filled.Person, label = "Name", value = "${user.firstName} ${user.lastName}")
            ProfileRow(icon = Icons.Filled.Email, label = "Email", value = user.email)
            user.phoneNumber?.let { ProfileRow(icon = Icons.Filled.Phone, label = "Phone", value = it) }
            ProfileRow(icon = Icons.Filled.Badge, label = "Username", value = user.username)
        }
    }

    // Resort Pass section
    vm.currentUser?.let { user ->
        if (user.resortPassActive == true) {
            ProfileSection(title = "Resort Pass") {
                user.resortPassType?.let { ProfileRow(icon = Icons.Filled.CardMembership, label = "Type", value = it) }
                user.resortPassExpires?.let { ProfileRow(icon = Icons.Filled.CalendarMonth, label = "Expires", value = it) }
                if (user.resortPassGuestPasses > 0) {
                    ProfileRow(icon = Icons.Filled.ConfirmationNumber, label = "Guest Passes", value = "${user.resortPassGuestPasses}")
                }
                if (user.resortPassDiscountPercent > 0) {
                    ProfileRow(icon = Icons.Filled.Percent, label = "Discount", value = "${user.resortPassDiscountPercent}%")
                }
            }
        }
    }

    // Sign out
    Button(
        onClick = { vm.logout() },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
    ) {
        Icon(Icons.Filled.Logout, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Sign Out")
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ProfileRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun AuthenticationView(vm: ResortViewModel) {
    var isLogin by mutableStateOf(true)
    var firstName by mutableStateOf("")
    var lastName by mutableStateOf("")
    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var accessCode by mutableStateOf("")
    var isLoading by mutableStateOf(false)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(if (isLogin) "Sign In" else "Create Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(if (isLogin) "Sign in to access your resort account" else "Join River Rocks Landing", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(modifier = Modifier.height(20.dp))

            if (!isLogin) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!isLogin) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!isLogin) {
                OutlinedTextField(
                    value = accessCode,
                    onValueChange = { accessCode = it },
                    label = { Text("Access Code (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            vm.authError?.let { error ->
                Text(error, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE53935))
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    isLoading = true
                    if (isLogin) {
                        vm.login(username, password)
                    } else {
                        vm.register(firstName, lastName, username, email, password, accessCode.takeIf { it.isNotBlank() })
                    }
                    isLoading = false
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                enabled = !isLoading && username.isNotBlank() && password.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text(if (isLogin) "Sign In" else "Create Account")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = {
                    isLogin = !isLogin
                    vm.clearAuthError()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (isLogin) "Don't have an account? Sign up" else "Already have an account? Sign in")
            }
        }
    }
}
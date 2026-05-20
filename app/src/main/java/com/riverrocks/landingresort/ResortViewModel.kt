package com.riverrocks.landingresort

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.data.services.PocketBaseAuthService
import kotlinx.coroutines.launch

enum class AppTab { HOME, DINING, BOOKINGS, MAP, PROFILE }

enum class DiningSection { RESTAURANT, MEAL_PREP }

enum class BookingSection { STAYS, VEHICLES, EVENTS }

class ResortViewModel : ViewModel() {
    // Auth
    var currentUser by mutableStateOf<User?>(null)
        private set
    var isAuthenticated by mutableStateOf(false)
        private set
    var isRestoringSession by mutableStateOf(true)
        private set
    var authError by mutableStateOf<String?>(null)
        private set

    // Navigation
    var selectedTab by mutableStateOf(AppTab.HOME)
    var selectedDiningSection by mutableStateOf(DiningSection.RESTAURANT)
    var selectedBookingSection by mutableStateOf(BookingSection.STAYS)

    // App Data
    var accommodations by mutableStateOf<List<Accommodation>>(emptyList())
    var rentalVehicles by mutableStateOf<List<RentalVehicle>>(emptyList())
    var events by mutableStateOf<List<ResortEvent>>(emptyList())
    var isLoadingEvents by mutableStateOf(false)
    var currentWeather by mutableStateOf<WeatherSnapshot?>(null)
    var isLoadingWeather by mutableStateOf(false)
    var weatherError by mutableStateOf<String?>(null)
    var restaurantMenuSections by mutableStateOf<List<RestaurantMenuSection>>(emptyList())
    var mealPrepItems by mutableStateOf<List<MealPrepItem>>(emptyList())
    var activeSafetyLinqRental by mutableStateOf<SafetyLinqRental?>(null)
    var bracelets by mutableStateOf<List<SafetyLinqBracelet>>(emptyList())
    var safeZones by mutableStateOf<List<SafeZone>>(emptyList())
    var isLoadingSafetyLinq by mutableStateOf(false)
    var safetyLinqError by mutableStateOf<String?>(null)
    var cartItems by mutableStateOf<List<CartItem>>(emptyList())

    // Gate
    var isGateOpen by mutableStateOf(false)

    // Services
    private val authService = PocketBaseAuthService()

    init {
        loadSampleData()
    }

    val isSafetyLinqEnabled: Boolean
        get() = activeSafetyLinqRental?.isCurrentlyActive == true

    val safetyLinqAccessMessage: String
        get() = when {
            !safetyLinqError.isNullOrEmpty() -> safetyLinqError!!
            !isAuthenticated -> "Sign in to see whether SafetyLinq is active on your account."
            else -> "SafetyLinq is only available when you have an active rental for this system."
        }

    val todaysEvents: List<ResortEvent>
        get() = events.take(5)

    fun login(username: String, password: String) {
        viewModelScope.launch {
            authError = null
            authService.login(username, password).fold(
                onSuccess = { user ->
                    currentUser = user
                    isAuthenticated = true
                    authError = null
                },
                onFailure = { e ->
                    authError = e.message ?: "Login failed"
                }
            )
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        username: String,
        email: String,
        password: String,
        accessCode: String?,
    ) {
        viewModelScope.launch {
            authError = null
            authService.register(firstName, lastName, username, email, password, accessCode).fold(
                onSuccess = { user ->
                    currentUser = user
                    isAuthenticated = true
                    authError = null
                },
                onFailure = { e ->
                    authError = e.message ?: "Registration failed"
                }
            )
        }
    }

    fun logout() {
        currentUser = null
        isAuthenticated = false
    }

    fun openGate() {
        isGateOpen = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(5000)
            isGateOpen = false
        }
    }

    fun addToCart(item: MealPrepItem) {
        val existing = cartItems.find { it.item.id == item.id }
        if (existing != null) {
            cartItems = cartItems.map {
                if (it.item.id == item.id) it.copy(quantity = it.quantity + 1) else it
            }
        } else {
            cartItems = cartItems + CartItem(id = item.id, item = item)
        }
    }

    fun removeFromCart(itemId: String) {
        cartItems = cartItems.filter { it.item.id != itemId }
    }

    fun clearCart() {
        cartItems = emptyList()
    }

    fun clearAuthError() {
        authError = null
    }

    private fun loadSampleData() {
        accommodations = listOf(
            Accommodation(
                id = "1",
                name = "River's Edge Cabin",
                type = AccommodationType.CABIN,
                description = "A cozy cabin overlooking the Coosa River with stunning water views, private deck, and modern amenities. Perfect for couples or small families.",
                sleeps = "4",
                amenities = listOf("WiFi", "AC", "Kitchen", "Deck", "River View"),
                isAvailable = true,
                bookingURL = "https://riverrockslanding.com/book/cabin"
            ),
            Accommodation(
                id = "2",
                name = "Family Lodge Suite",
                type = AccommodationType.LODGE,
                description = "Spacious lodge suite with multiple bedrooms, full kitchen, and scenic porch. Accommodates up to 8 guests with premium furnishings.",
                sleeps = "8",
                amenities = listOf("WiFi", "AC", "Kitchen", "Porch", "Washer/Dryer"),
                isAvailable = true,
                bookingURL = "https://riverrockslanding.com/book/lodge"
            ),
        )

        rentalVehicles = listOf(
            RentalVehicle(
                id = "1",
                name = "Single Kayak",
                description = "Perfect for solo adventurers exploring the Coosa River. Includes life jacket and paddle.",
                category = VehicleCategory.KAYAK,
                capacityText = "Up to 300 lbs",
                ageRequirementText = "12+ years",
                requiresWaiver = true,
                rateOptions = listOf(
                    RentalRateOption("1", "4 Hour", 40.0, "4 hours"),
                    RentalRateOption("2", "Full Day", 65.0, "day"),
                )
            ),
            RentalVehicle(
                id = "2",
                name = "Tandem Kayak",
                description = "Share the experience with a partner. Includes two life jackets and paddles.",
                category = VehicleCategory.KAYAK,
                capacityText = "Up to 500 lbs",
                ageRequirementText = "All ages",
                requiresWaiver = true,
                rateOptions = listOf(
                    RentalRateOption("3", "4 Hour", 60.0, "4 hours"),
                    RentalRateOption("4", "Full Day", 95.0, "day"),
                )
            ),
            RentalVehicle(
                id = "3",
                name = "Stand-Up Paddleboard",
                description = "Balance and fun on the water. Includes life jacket, paddle, and standing handle.",
                category = VehicleCategory.PADDLEBOARD,
                capacityText = "Up to 275 lbs",
                ageRequirementText = "16+ years",
                requiresWaiver = true,
                rateOptions = listOf(
                    RentalRateOption("5", "4 Hour", 45.0, "4 hours"),
                    RentalRateOption("6", "Full Day", 70.0, "day"),
                )
            ),
            RentalVehicle(
                id = "4",
                name = " Pontoon Boat",
                description = "Luxury pontoon boat for group river excursions. Perfect for fishing or sightseeing.",
                category = VehicleCategory.MOTOR_BOAT,
                capacityText = "Up to 10 passengers",
                ageRequirementText = "21+ with valid license",
                requiresWaiver = true,
                rateOptions = listOf(
                    RentalRateOption("7", "4 Hour", 295.0, "4 hours"),
                    RentalRateOption("8", "Full Day", 395.0, "day"),
                )
            ),
        )

        events = listOf(
            ResortEvent(
                id = "1",
                title = "Morning Yoga by the River",
                description = "Start your day with a rejuvenating yoga session overlooking the Coosa River. All levels welcome.",
                date = "2026-05-20",
                time = "08:00",
                location = "Riverside Pavilion",
                category = EventCategory.RECREATION,
                isFree = true,
            ),
            ResortEvent(
                id = "2",
                title = "Kayak Safety Workshop",
                description = "Learn essential kayaking skills and safety protocols from our certified instructors.",
                date = "2026-05-20",
                time = "10:00",
                location = "Boat House",
                category = EventCategory.EDUCATION,
                isFree = false,
                price = 25.0,
            ),
            ResortEvent(
                id = "3",
                title = "Live Music at the Pavilion",
                description = "Enjoy local acoustic performances every evening at sunset.",
                date = "2026-05-20",
                time = "18:00",
                location = "Main Pavilion",
                category = EventCategory.ENTERTAINMENT,
                isFree = true,
            ),
            ResortEvent(
                id = "4",
                title = "Community Cookout",
                description = "Weekly community cookout with live entertainment. Burgers, hot dogs, and more.",
                date = "2026-05-21",
                time = "17:00",
                location = "Community Center",
                category = EventCategory.DINING,
                isFree = false,
                price = 10.0,
            ),
        )

        restaurantMenuSections = listOf(
            RestaurantMenuSection(
                id = "1",
                name = "Appetizers",
                items = listOf(
                    MenuItem("m1", "Loaded Nachos", "Tortilla chips with cheese, jalapeños, sour cream, and salsa", 12.99, MenuCategory.APPETIZER, isPopular = true),
                    MenuItem("m2", "Calamari", "Crispy fried calamari with marinara sauce", 14.99, MenuCategory.APPETIZER),
                )
            ),
            RestaurantMenuSection(
                id = "2",
                name = "Main Courses",
                items = listOf(
                    MenuItem("m3", "River Burger", "1/3 lb beef patty with lettuce, tomato, and special sauce", 16.99, MenuCategory.MAIN, isPopular = true),
                    MenuItem("m4", "Grilled Salmon", "Fresh Atlantic salmon with seasonal vegetables", 24.99, MenuCategory.MAIN),
                    MenuItem("m5", "Fish & Chips", "Beer-battered cod with fries and tartar sauce", 18.99, MenuCategory.MAIN, isNew = true),
                )
            ),
            RestaurantMenuSection(
                id = "3",
                name = "Salads",
                items = listOf(
                    MenuItem("m6", "Caesar Salad", "Romaine, parmesan, croutons, caesar dressing", 12.99, MenuCategory.SALAD),
                    MenuItem("m7", "House Salad", "Mixed greens, tomato, cucumber, ranch dressing", 10.99, MenuCategory.SALAD),
                )
            ),
        )

        mealPrepItems = listOf(
            MealPrepItem("mp1", "Breakfast Box", "Scrambled eggs, sausage, fruit, and toast", 12.99, MealPrepCategory.BREAKFAST),
            MealPrepItem("mp2", "Lunch Wrap", "Grilled chicken, lettuce, tomato, wrap", 10.99, MealPrepCategory.LUNCH),
            MealPrepItem("mp3", "Dinner Box", "Grilled protein, rice, vegetables", 15.99, MealPrepCategory.DINNER),
        )
    }
}
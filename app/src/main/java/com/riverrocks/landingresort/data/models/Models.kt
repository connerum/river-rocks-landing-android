package com.riverrocks.landingresort.data.models

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String? = null,
    val accessCode: String? = null,
    val userType: ResortUserType = ResortUserType.GUEST,
    val resortPassActive: Boolean = false,
    val resortPassType: String? = null,
    val resortPassExpires: String? = null,
    val resortPassGuestPasses: Int = 0,
    val resortPassDiscountPercent: Int = 0,
    val resortPassStatus: String? = null,
) {
    val displayName: String
        get() = listOfNotNull(
            firstName.takeIf { it.isNotBlank() },
            lastName.takeIf { it.isNotBlank() }
        ).joinToString(" ").ifEmpty { username }

    val stayStatus: StayStatus
        get() = when {
            resortPassActive == true && resortPassStatus == "active" -> StayStatus.RESORT_PASS_ACTIVE
            userType == ResortUserType.LONG_TERM_GUEST -> StayStatus.LONG_TERM_GUEST
            userType == ResortUserType.WORK_CAMPER -> StayStatus.WORK_CAMPER
            else -> StayStatus.VISITING
        }
}

@Serializable
enum class ResortUserType {
    GUEST,
    LONG_TERM_GUEST,
    RESORT_PASS_MEMBER,
    WORK_CAMPER
}

@Serializable
enum class StayStatus {
    RESORT_PASS_ACTIVE,
    LONG_TERM_GUEST,
    WORK_CAMPER,
    VISITING
}

@Serializable
data class ResortEvent(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val category: EventCategory,
    val isFree: Boolean = false,
    val price: Double = 0.0,
    val imageURL: String? = null,
)

@Serializable
enum class EventCategory(val icon: String) {
    COMMUNITY("person.3.fill"),
    RECREATION("figure.run"),
    EDUCATION("book.fill"),
    ENTERTAINMENT("music.note"),
    DINING("fork.knife"),
    NATURE("leaf.fill"),
}

@Serializable
data class Accommodation(
    val id: String,
    val name: String,
    val type: AccommodationType,
    val description: String,
    val sleeps: String? = null,
    val amenities: List<String> = emptyList(),
    val imageURL: String? = null,
    val bookingURL: String = "",
    val isAvailable: Boolean = false,
) {
    val bookingButtonTitle: String
        get() = if (isAvailable) "Book Now" else "View Availability"
}

@Serializable
enum class AccommodationType(val rawValue: String, val icon: String) {
    CABIN("Cabin", "house.fill"),
    COTTAGE("Cottage", "building.2.fill"),
    RV_SITE("RV Site", "car.fill"),
    TENT_SITE("Tent Site", "tent.fill"),
    LODGE("Lodge", "bed.double.fill"),
}

@Serializable
data class RentalVehicle(
    val id: String,
    val name: String,
    val description: String,
    val category: VehicleCategory,
    val capacityText: String? = null,
    val ageRequirementText: String? = null,
    val requiresWaiver: Boolean = false,
    val rateOptions: List<RentalRateOption> = emptyList(),
    val imageURL: String? = null,
)

@Serializable
enum class VehicleCategory(val rawValue: String, val icon: String) {
    KAYAK("Kayak", "figure.kayak"),
    PADDLEBOARD("Paddleboard", "figure.stand"),
    MOTOR_BOAT("Motor Boat", "sailboat.fill"),
    JET_SKI("Jet Ski", "waveform.path.ecg"),
    TUBE("Tube", "circle.fill"),
}

@Serializable
data class RentalRateOption(
    val id: String,
    val label: String,
    val price: Double,
    val unit: String,
) {
    val priceText: String
        get() = "$${String.format("%.0f", price)}"

    val isBestValue: Boolean
        get() = label.contains("Day", ignoreCase = true)
}

@Serializable
data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: MenuCategory,
    val imageURL: String? = null,
    val isPopular: Boolean = false,
    val isNew: Boolean = false,
    val containsNuts: Boolean = false,
    val isGF: Boolean = false,
)

@Serializable
enum class MenuCategory(val rawValue: String) {
    APPETIZER("Appetizer"),
    MAIN("Main"),
    SALAD("Salad"),
    SANDWICH("Sandwich"),
    KID("Kids"),
    SIDES("Sides"),
    BEVERAGE("Beverage"),
    DESSERT("Dessert"),
}

@Serializable
data class MealPrepItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: MealPrepCategory,
    val imageURL: String? = null,
)

@Serializable
enum class MealPrepCategory(val rawValue: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack"),
    BEVERAGE("Beverage"),
}

@Serializable
data class CartItem(
    val id: String,
    val item: MealPrepItem,
    val quantity: Int = 1,
)

@Serializable
data class WeatherSnapshot(
    val temperatureFahrenheit: Int,
    val feelsLikeFahrenheit: Int,
    val condition: String,
    val symbolName: String,
    val windSpeedMPH: Int,
    val humidityPercent: Int,
    val precipitationInches: Double = 0.0,
)

@Serializable
data class SafetyLinqRental(
    val id: String,
    val name: String,
    val isCurrentlyActive: Boolean = false,
    val expiresAt: String? = null,
)

@Serializable
data class SafetyLinqBracelet(
    val id: String,
    val name: String,
    val isLinked: Boolean = false,
)

@Serializable
data class SafeZone(
    val id: String,
    val name: String,
    val description: String,
)

@Serializable
data class RestaurantMenuSection(
    val id: String,
    val name: String,
    val items: List<MenuItem>,
)

@Serializable
data class RestaurantInfo(
    val name: String = "River Rocks Restaurant",
    val phoneNumber: String = "256-543-7111",
    val hours: String = "7am - 9pm Daily",
)

@Serializable
data class Invoice(
    val id: String,
    val total: Double,
    val status: String,
    val createdAt: String,
)

@Serializable
data class VehicleBooking(
    val id: String,
    val vehicleName: String,
    val startDate: String,
    val endDate: String,
    val status: String,
)

@Serializable
data class MealPrepOrder(
    val id: String,
    val items: List<CartItem>,
    val total: Double,
    val status: String,
    val createdAt: String,
)
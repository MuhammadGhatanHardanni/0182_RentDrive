package com.example.rentdrive.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val CUSTOMER_CATALOG = "customer/catalog"
    const val CUSTOMER_RENTALS = "customer/rentals"
    const val CUSTOMER_ARCHIVE = "customer/archive"
    const val CUSTOMER_PROFILE = "customer/profile"

    const val ADMIN_DASHBOARD = "admin/dashboard"
    const val ADMIN_VEHICLES = "admin/vehicles"
    const val ADMIN_RENTALS = "admin/rentals"
    const val ADMIN_RETURNS = "admin/returns"
    const val ADMIN_CATEGORIES = "admin/categories"
    const val ADMIN_USERS = "admin/users"
    const val ADMIN_ARCHIVE = "admin/archive"
    const val ADMIN_PROFILE = "admin/profile"

    const val VEHICLE_DETAIL = "vehicle/{vehicleId}"
    const val BOOKING_FORM = "booking/{vehicleId}"
    const val RENTAL_DETAIL = "rental/{rentalId}"

    fun vehicleDetail(vehicleId: Int) = "vehicle/$vehicleId"
    fun bookingForm(vehicleId: Int) = "booking/$vehicleId"
    fun rentalDetail(rentalId: Int) = "rental/$rentalId"
}

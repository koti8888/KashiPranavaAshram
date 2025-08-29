package com.example.kashipranavaashram.business

import com.example.kashipranavaashram.data.network.models.AccommodationResponse
import com.example.kashipranavaashram.data.network.models.ApiResponse
import com.example.kashipranavaashram.data.repository.AshramRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class BookingManager(private val repository: AshramRepository) {
    private val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.US)

    sealed class BookingValidation {
        object Valid : BookingValidation()
        data class Invalid(val message: String) : BookingValidation()
    }

    fun validateBookingDates(checkIn: Date, checkOut: Date, roomType: String): BookingValidation {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val checkInCal = Calendar.getInstance().apply { time = checkIn }
        val checkOutCal = Calendar.getInstance().apply { time = checkOut }
        
        // Calculate days from today
        val diffDaysFromToday = ((checkIn.time - today.timeInMillis) / (24L * 60 * 60 * 1000)).toInt()

        when (roomType) {
            "Regular" -> {
                if (diffDaysFromToday <= 31) {
                    return BookingValidation.Invalid("Regular rooms can only be booked for dates after one month from today")
                }
            }
            "9Months" -> {
                if (diffDaysFromToday <= 92) {
                    return BookingValidation.Invalid("9 months stay can only be booked for dates starting at least three months from today")
                }

                // Calculate stay duration
                val months = monthDiff(checkIn, checkOut)
                if (months != 9) {
                    return BookingValidation.Invalid("9 months stay must be exactly 9 months")
                }
            }
        }

        return BookingValidation.Valid
    }

    fun validateBookingDetails(
        guestName: String?,
        guestAge: Int?,
        guestPhone: String?,
        guestAddress: String?
    ): BookingValidation {
        if (guestName.isNullOrBlank()) {
            return BookingValidation.Invalid("Guest name is required")
        }
        if (guestAge == null || guestAge < 18) {
            return BookingValidation.Invalid("Guest must be at least 18 years old")
        }
        if (guestPhone.isNullOrBlank() || !isValidPhoneNumber(guestPhone)) {
            return BookingValidation.Invalid("Valid phone number is required")
        }
        if (guestAddress.isNullOrBlank()) {
            return BookingValidation.Invalid("Address is required")
        }
        return BookingValidation.Valid
    }

    suspend fun processBooking(
        room: AccommodationResponse,
        checkIn: String,
        checkOut: String,
        guestName: String,
        guestAge: Int,
        guestPhone: String,
        guestAddress: String
    ): Flow<ApiResponse<AccommodationResponse>> {
        val updatedRoom = room.copy(
            checkInDate = checkIn,
            checkOutDate = checkOut,
            guestName = guestName,
            guestAge = guestAge,
            guestPhone = guestPhone,
            guestAddress = guestAddress,
            bookingStatus = "BOOKED",
            totalPrice = calculateTotalPrice(room, checkIn, checkOut),
            advancePaid = calculateAdvanceAmount(room, checkIn, checkOut),
            bookedBy = "SELF"  // This could be updated based on user authentication
        )
        
        return repository.updateRoom(updatedRoom).map { response ->
            if (response.status) {
                // You could add additional business logic here like:
                // - Sending confirmation emails
                // - Creating payment records
                // - Updating room availability calendar
                response
            } else {
                ApiResponse(
                    status = false,
                    message = response.message ?: "Booking failed",
                    data = null
                )
            }
        }
    }

    private fun calculateTotalPrice(room: AccommodationResponse, checkIn: String, checkOut: String): Double {
        return if (room.roomType == "Regular") {
            val days = daysBetween(checkIn, checkOut)
            room.pricePerDay * days
        } else {
            room.totalPrice // For 9 months stay, price is fixed
        }
    }

    private fun calculateAdvanceAmount(room: AccommodationResponse, checkIn: String, checkOut: String): Double {
        return if (room.roomType == "Regular") {
            calculateTotalPrice(room, checkIn, checkOut) // 100% advance for regular rooms
        } else {
            room.pricePerDay * 60 // 2 months rent for 9 months stay
        }
    }

    private fun monthDiff(start: Date, end: Date): Int {
        val c1 = Calendar.getInstance().apply { time = start }
        val c2 = Calendar.getInstance().apply { time = end }
        val years = c2.get(Calendar.YEAR) - c1.get(Calendar.YEAR)
        val months = c2.get(Calendar.MONTH) - c1.get(Calendar.MONTH)
        val days = c2.get(Calendar.DAY_OF_MONTH) - c1.get(Calendar.DAY_OF_MONTH)
        var total = years * 12 + months
        if (days < 0) total -= 1
        return total
    }

    private fun daysBetween(start: String, end: String): Int {
        val startDate = dateFormat.parse(start)
        val endDate = dateFormat.parse(end)
        return ((endDate.time - startDate.time) / (1000 * 60 * 60 * 24)).toInt()
    }

    private fun isValidPhoneNumber(phone: String): Boolean {
        // Basic validation: 10 digits, optionally starting with +91
        return phone.matches(Regex("^(\\+91)?[6-9]\\d{9}$"))
    }
}

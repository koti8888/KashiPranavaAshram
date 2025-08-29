package com.example.kashipranavaashram.data.network.models

data class ApiResponse<T>(
    val status: Boolean,
    val message: String?,
    val data: T?
)

data class AccommodationResponse(
    val id: Int,
    val roomNumber: String,
    val roomType: String,
    val checkInDate: String,
    val checkOutDate: String?,
    val noOfPeople: Int,
    val pricePerDay: Double,
    val totalPrice: Double,
    val advancePaid: Double,
    val bookingStatus: String,
    val createdDate: String,
    val bookedBy: String?,
    val guestName: String?,
    val guestAge: Int?,
    val guestAddress: String?,
    val guestPhone: String?
)

data class SevaResponse(
    val id: Int,
    val sevaType: String,
    val date: String,
    val noOfPeople: Int,
    val donationAmount: Double,
    val bookingStatus: String
)

data class ErrorResponse(
    val status: Boolean,
    val message: String,
    val errorCode: String?
)

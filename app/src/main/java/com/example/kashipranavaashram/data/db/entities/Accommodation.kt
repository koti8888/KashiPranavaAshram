package com.example.kashipranavaashram.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "accommodations")
data class Accommodation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomNumber: String,
    val roomType: String,         // "Regular" or "9Months"
    val checkInDate: String,
    val checkOutDate: String?,
    val noOfPeople: Int,
    val pricePerDay: Double,     // Daily rate for regular rooms
    val totalPrice: Double,      // Total price (daily rate * days) or 9-month package price
    val advancePaid: Double,
    val bookingStatus: String,    // "AVAILABLE", "BOOKED", "CANCELLED", "COMPLETED"
    val createdDate: String,
    val bookedBy: String? = null,
    val guestName: String? = null,
    val guestAge: Int? = null,
    val guestAddress: String? = null,
    val guestPhone: String? = null
)
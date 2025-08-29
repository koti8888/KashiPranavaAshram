package com.example.kashipranavaashram.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingType: String,   // "Accommodation" or "Seva"
    val bookingId: Int,
    val amountPaid: Double,
    val paymentMethod: String, // "UPI"
    val transactionId: String,
    val paymentDate: String
)
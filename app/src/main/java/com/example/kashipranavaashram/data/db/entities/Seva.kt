package com.example.kashipranavaashram.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sevas")
data class Seva(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sevaType: String,      // "Rudrabhishekam", "Chandi Homam", etc.
    val date: String,
    val noOfPeople: Int?,
    val donationAmount: Double?,
    val bookingStatus: String
)
package com.example.kashipranavaashram.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.kashipranavaashram.data.db.dao.*
import com.example.kashipranavaashram.data.db.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@Database(
    entities = [
        Accommodation::class,
        Seva::class,
        Payment::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accommodationDao(): AccommodationDao
    abstract fun sevaDao(): SevaDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null
        
        fun get(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ashram.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Populate with sample data on a background thread
                        CoroutineScope(Dispatchers.IO).launch {
                            instance?.let { database ->
                                // Add sample sevas
                                val sampleSevas = listOf(
                                    Seva(sevaType = "Rudrabhishekam", date = "2025-08-28", noOfPeople = 1, donationAmount = 1116.0, bookingStatus = "AVAILABLE"),
                                    Seva(sevaType = "Chandi Homam", date = "2025-08-29", noOfPeople = 2, donationAmount = 2116.0, bookingStatus = "AVAILABLE"),
                                    Seva(sevaType = "Navagraha Homam", date = "2025-08-30", noOfPeople = 1, donationAmount = 1516.0, bookingStatus = "AVAILABLE"),
                                    Seva(sevaType = "Satyanarayana Vratam", date = "2025-08-31", noOfPeople = 4, donationAmount = 516.0, bookingStatus = "AVAILABLE"),
                                    Seva(sevaType = "Lakshmi Homam", date = "2025-09-01", noOfPeople = 1, donationAmount = 1016.0, bookingStatus = "AVAILABLE")
                                )
                                database.sevaDao().insertAll(sampleSevas)

                                // Add sample accommodations
                                val currentDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                                val sampleAccommodations = listOf(
                                    // Regular Rooms
                                    Accommodation(
                                        roomNumber = "101",
                                        roomType = "Regular",
                                        checkInDate = "2025-08-28",
                                        checkOutDate = null,
                                        noOfPeople = 2,
                                        pricePerDay = 500.0,
                                        totalPrice = 500.0,
                                        advancePaid = 0.0,
                                        bookingStatus = "AVAILABLE",
                                        createdDate = currentDate
                                    ),
                                    Accommodation(
                                        roomNumber = "102",
                                        roomType = "Regular",
                                        checkInDate = "2025-08-28",
                                        checkOutDate = null,
                                        noOfPeople = 2,
                                        pricePerDay = 500.0,
                                        totalPrice = 500.0,
                                        advancePaid = 0.0,
                                        bookingStatus = "AVAILABLE",
                                        createdDate = currentDate
                                    ),
                                    Accommodation(
                                        roomNumber = "103",
                                        roomType = "Regular",
                                        checkInDate = "2025-08-28",
                                        checkOutDate = null,
                                        noOfPeople = 3,
                                        pricePerDay = 750.0,
                                        totalPrice = 750.0,
                                        advancePaid = 0.0,
                                        bookingStatus = "AVAILABLE",
                                        createdDate = currentDate
                                    ),
                                    // 9 Months Stay Rooms
                                    Accommodation(
                                        roomNumber = "201",
                                        roomType = "9Months",
                                        checkInDate = "2025-09-01",
                                        checkOutDate = "2026-05-31",
                                        noOfPeople = 1,
                                        pricePerDay = 8000.0,  // Monthly rent
                                        totalPrice = 72000.0,  // Total for 9 months
                                        advancePaid = 0.0,
                                        bookingStatus = "AVAILABLE",
                                        createdDate = currentDate
                                    ),
                                    Accommodation(
                                        roomNumber = "202",
                                        roomType = "9Months",
                                        checkInDate = "2025-09-01",
                                        checkOutDate = "2026-05-31",
                                        noOfPeople = 2,
                                        pricePerDay = 12000.0, // Monthly rent
                                        totalPrice = 108000.0, // Total for 9 months
                                        advancePaid = 0.0,
                                        bookingStatus = "AVAILABLE",
                                        createdDate = currentDate
                                    )
                                )
                                database.accommodationDao().insertAll(sampleAccommodations)
                            }
                        }
                    }
                }).build().also { instance = it }
            }
        }
    }
}
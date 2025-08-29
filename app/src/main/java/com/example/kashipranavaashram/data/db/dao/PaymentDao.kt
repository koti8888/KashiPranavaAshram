package com.example.kashipranavaashram.data.db.dao

import androidx.room.*
import com.example.kashipranavaashram.data.db.entities.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: Payment)

    @Query("SELECT * FROM payments WHERE bookingId = :bookingId AND bookingType = :bookingType")
    fun getPaymentsForBooking(bookingId: Int, bookingType: String): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY paymentDate DESC")
    fun getAllPayments(): Flow<List<Payment>>
}
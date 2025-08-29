package com.example.kashipranavaashram.data.db.dao

import androidx.room.*
import com.example.kashipranavaashram.data.db.entities.Accommodation
import kotlinx.coroutines.flow.Flow

@Dao
interface AccommodationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(accommodation: Accommodation)

    @Update
    suspend fun update(accommodation: Accommodation)

    @Delete
    suspend fun delete(accommodation: Accommodation)

    @Query("SELECT * FROM accommodations WHERE bookingStatus = :status")
    fun getBookingsByStatus(status: String): Flow<List<Accommodation>>

    @Query("SELECT * FROM accommodations ORDER BY createdDate DESC")
    fun getAllBookings(): Flow<List<Accommodation>>

    @Query("SELECT * FROM accommodations WHERE id = :id")
    fun getBookingById(id: Int): Flow<Accommodation?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accommodations: List<Accommodation>)
}
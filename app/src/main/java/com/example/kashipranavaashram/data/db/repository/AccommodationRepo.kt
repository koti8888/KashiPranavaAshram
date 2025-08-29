package com.example.kashipranavaashram.data.db.repository

import com.example.kashipranavaashram.data.db.dao.AccommodationDao
import com.example.kashipranavaashram.data.db.entities.Accommodation

class AccommodationRepo(private val dao: AccommodationDao) {

    suspend fun insert(accommodation: Accommodation) = dao.insert(accommodation)
    suspend fun update(accommodation: Accommodation) = dao.update(accommodation)
    suspend fun delete(accommodation: Accommodation) = dao.delete(accommodation)
    fun getAllBookings() = dao.getAllBookings()
    fun getBookingsByStatus(status: String) = dao.getBookingsByStatus(status)
}
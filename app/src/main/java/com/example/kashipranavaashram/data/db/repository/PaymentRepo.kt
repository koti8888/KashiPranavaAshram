package com.example.kashipranavaashram.data.db.repository


import com.example.kashipranavaashram.data.db.dao.PaymentDao
import com.example.kashipranavaashram.data.db.entities.Payment

class PaymentRepo(private val dao: PaymentDao) {

    suspend fun insert(payment: Payment) = dao.insert(payment)
    fun getAllPayments() = dao.getAllPayments()
    fun getPaymentsForBooking(bookingId: Int, bookingType: String) = dao.getPaymentsForBooking(bookingId, bookingType)
}
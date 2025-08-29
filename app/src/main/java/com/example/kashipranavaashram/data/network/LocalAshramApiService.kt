package com.example.kashipranavaashram.data.network

import android.content.Context
import com.example.kashipranavaashram.data.db.AppDatabase
import com.example.kashipranavaashram.data.db.entities.Accommodation
import com.example.kashipranavaashram.data.db.entities.Seva
import com.example.kashipranavaashram.data.network.models.AccommodationResponse
import com.example.kashipranavaashram.data.network.models.ApiResponse
import com.example.kashipranavaashram.data.network.models.SevaResponse
import com.example.kashipranavaashram.data.network.models.QuoteResponse
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Locale

class LocalAshramApiService(context: Context) : AshramApiService {
    private val db = AppDatabase.get(context)
    private val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.US)

    override suspend fun getAllAccommodations(): Flow<ApiResponse<List<AccommodationResponse>>> {
        return db.accommodationDao().getAllBookings().map { rooms ->
            ApiResponse(
                status = true,
                message = "Success",
                data = rooms.map { it.toApiResponse() }
            )
        }
    }

    override suspend fun getAvailableRooms(
        checkIn: String,
        checkOut: String,
        type: String,
        people: Int
    ): Flow<ApiResponse<List<AccommodationResponse>>> {
        return db.accommodationDao().getAllBookings().map { rooms ->
            val available = rooms.filter { room ->
                room.roomType == type &&
                room.noOfPeople >= people &&
                room.bookingStatus == "AVAILABLE"
            }
            ApiResponse(
                status = true,
                message = "Success",
                data = available.map { it.toApiResponse() }
            )
        }
    }

    override suspend fun getQuotes(): Flow<ApiResponse<List<QuoteResponse>>> {
        // For now, return hardcoded quotes. In future, this will come from a database or API
        val quotes = listOf(
            QuoteResponse(1, "Spirituality is not a matter of knowing scriptures and engaging in philosophical discussions. It is a matter of heart culture."),
            QuoteResponse(2, "The purpose of meditation is to create an inner climate where divinity can blossom."),
            QuoteResponse(3, "True devotion is a state of mind where ego dissolves and divine consciousness prevails."),
            QuoteResponse(4, "Service to humanity is service to divinity.")
        )
        return kotlinx.coroutines.flow.flow {
            emit(ApiResponse(true, "Success", quotes))
        }
    }

    override suspend fun updateRoom(room: AccommodationResponse): Flow<ApiResponse<AccommodationResponse>> {
        val dbRoom = Accommodation(
            id = room.id,
            roomNumber = room.roomNumber,
            roomType = room.roomType,
            checkInDate = room.checkInDate,
            checkOutDate = room.checkOutDate,
            noOfPeople = room.noOfPeople,
            pricePerDay = room.pricePerDay,
            totalPrice = room.totalPrice,
            advancePaid = room.advancePaid,
            bookingStatus = room.bookingStatus,
            createdDate = room.createdDate,
            bookedBy = room.bookedBy,
            guestName = room.guestName,
            guestAge = room.guestAge,
            guestAddress = room.guestAddress,
            guestPhone = room.guestPhone
        )
        return kotlinx.coroutines.flow.flow {
            db.accommodationDao().update(dbRoom)
            emit(ApiResponse(true, "Room updated successfully", room))
        }
    }

    override suspend fun getBookingsForDate(date: String): Flow<ApiResponse<List<AccommodationResponse>>> {
        return db.accommodationDao().getAllBookings().map { rooms ->
            val bookings = rooms.filter { it.checkInDate == date && it.bookingStatus == "BOOKED" }
            ApiResponse(
                status = true,
                message = "Success",
                data = bookings.map { it.toApiResponse() }
            )
        }
    }

    override suspend fun bookRoom(
        roomId: Int,
        checkIn: String,
        checkOut: String,
        guestName: String,
        guestAge: Int,
        guestPhone: String,
        guestAddress: String
    ): Flow<ApiResponse<AccommodationResponse>> {
        return db.accommodationDao().getBookingById(roomId).map { room ->
            room?.let {
                val updatedRoom = it.copy(
                    checkInDate = checkIn,
                    checkOutDate = checkOut,
                    guestName = guestName,
                    guestAge = guestAge,
                    guestPhone = guestPhone,
                    guestAddress = guestAddress,
                    bookingStatus = "BOOKED"
                )
                db.accommodationDao().update(updatedRoom)
                ApiResponse(
                    status = true,
                    message = "Booking successful",
                    data = updatedRoom.toApiResponse()
                )
            } ?: ApiResponse(
                status = false,
                message = "Room not found",
                data = null
            )
        }
    }

    override suspend fun getAllSevas(): Flow<ApiResponse<List<SevaResponse>>> {
        return db.sevaDao().getAllSevas().map { sevas ->
            ApiResponse(
                status = true,
                message = "Success",
                data = sevas.map { it.toApiResponse() }
            )
        }
    }

    override suspend fun getAvailableSevas(date: String): Flow<ApiResponse<List<SevaResponse>>> {
        return db.sevaDao().getAllSevas().map { sevas ->
            val available = sevas.filter { seva ->
                seva.bookingStatus == "AVAILABLE"
            }
            ApiResponse(
                status = true,
                message = "Success",
                data = available.map { it.toApiResponse() }
            )
        }
    }

    override suspend fun bookSeva(
        sevaId: Int,
        date: String,
        people: Int,
        name: String,
        phone: String
    ): Flow<ApiResponse<SevaResponse>> {
        return db.sevaDao().getBookingById(sevaId).map { seva ->
            seva?.let {
                val updatedSeva = it.copy(
                    date = date,
                    noOfPeople = people,
                    bookingStatus = "BOOKED"
                )
                db.sevaDao().update(updatedSeva)
                ApiResponse(
                    status = true,
                    message = "Seva booking successful",
                    data = updatedSeva.toApiResponse()
                )
            } ?: ApiResponse(
                status = false,
                message = "Seva not found",
                data = null
            )
        }
    }

    // Extension functions to convert DB entities to API responses
    private fun Accommodation.toApiResponse() = AccommodationResponse(
        id = id,
        roomNumber = roomNumber,
        roomType = roomType,
        checkInDate = checkInDate,
        checkOutDate = checkOutDate,
        noOfPeople = noOfPeople,
        pricePerDay = pricePerDay,
        totalPrice = totalPrice,
        advancePaid = advancePaid,
        bookingStatus = bookingStatus,
        createdDate = createdDate,
        bookedBy = bookedBy,
        guestName = guestName,
        guestAge = guestAge,
        guestAddress = guestAddress,
        guestPhone = guestPhone
    )

    private fun com.example.kashipranavaashram.data.db.entities.Seva.toApiResponse() = SevaResponse(
        id = id,
        sevaType = sevaType,
        date = date ?: "",
        noOfPeople = noOfPeople ?: 0,
        donationAmount = donationAmount ?: 0.0,
        bookingStatus = bookingStatus
    )
}

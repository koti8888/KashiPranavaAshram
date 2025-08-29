package com.example.kashipranavaashram.data.repository

import com.example.kashipranavaashram.data.network.AshramApiService
import com.example.kashipranavaashram.data.network.models.AccommodationResponse
import com.example.kashipranavaashram.data.network.models.ApiResponse
import com.example.kashipranavaashram.data.network.models.QuoteResponse
import com.example.kashipranavaashram.data.network.models.SevaResponse
import kotlinx.coroutines.flow.Flow

class AshramRepository(private val apiService: AshramApiService) {
    
    suspend fun getAllAccommodations(): Flow<ApiResponse<List<AccommodationResponse>>> {
        return apiService.getAllAccommodations()
    }
    
    suspend fun getQuotes(): Flow<ApiResponse<List<QuoteResponse>>> {
        return apiService.getQuotes()
    }
    
    suspend fun getBookingsForDate(date: String): Flow<ApiResponse<List<AccommodationResponse>>> {
        return apiService.getBookingsForDate(date)
    }
    
    suspend fun updateRoom(room: AccommodationResponse): Flow<ApiResponse<AccommodationResponse>> {
        return apiService.updateRoom(room)
    }

    suspend fun getAvailableRooms(
        checkIn: String,
        checkOut: String,
        type: String,
        people: Int
    ): Flow<ApiResponse<List<AccommodationResponse>>> {
        return apiService.getAvailableRooms(checkIn, checkOut, type, people)
    }

    suspend fun bookRoom(
        roomId: Int,
        checkIn: String,
        checkOut: String,
        guestName: String,
        guestAge: Int,
        guestPhone: String,
        guestAddress: String
    ): Flow<ApiResponse<AccommodationResponse>> {
        return apiService.bookRoom(roomId, checkIn, checkOut, guestName, guestAge, guestPhone, guestAddress)
    }

    suspend fun getAllSevas(): Flow<ApiResponse<List<SevaResponse>>> {
        return apiService.getAllSevas()
    }

    suspend fun getAvailableSevas(date: String): Flow<ApiResponse<List<SevaResponse>>> {
        return apiService.getAvailableSevas(date)
    }

    suspend fun bookSeva(
        sevaId: Int,
        date: String,
        people: Int,
        name: String,
        phone: String
    ): Flow<ApiResponse<SevaResponse>> {
        return apiService.bookSeva(sevaId, date, people, name, phone)
    }
}

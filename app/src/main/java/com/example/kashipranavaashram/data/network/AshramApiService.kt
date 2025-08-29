package com.example.kashipranavaashram.data.network

import com.example.kashipranavaashram.data.network.models.AccommodationResponse
import com.example.kashipranavaashram.data.network.models.ApiResponse
import com.example.kashipranavaashram.data.network.models.QuoteResponse
import com.example.kashipranavaashram.data.network.models.SevaResponse
import kotlinx.coroutines.flow.Flow

interface AshramApiService {
    // Quotes API
    suspend fun getQuotes(): Flow<ApiResponse<List<QuoteResponse>>>

    // Accommodation APIs
    suspend fun getAllAccommodations(): Flow<ApiResponse<List<AccommodationResponse>>>
    suspend fun getAvailableRooms(
        checkIn: String,
        checkOut: String,
        type: String,
        people: Int
    ): Flow<ApiResponse<List<AccommodationResponse>>>
    
    suspend fun bookRoom(
        roomId: Int,
        checkIn: String,
        checkOut: String,
        guestName: String,
        guestAge: Int,
        guestPhone: String,
        guestAddress: String
    ): Flow<ApiResponse<AccommodationResponse>>
    
    suspend fun getBookingsForDate(date: String): Flow<ApiResponse<List<AccommodationResponse>>>
    suspend fun updateRoom(room: AccommodationResponse): Flow<ApiResponse<AccommodationResponse>>

    // Seva APIs
    suspend fun getAllSevas(): Flow<ApiResponse<List<SevaResponse>>>
    suspend fun getAvailableSevas(date: String): Flow<ApiResponse<List<SevaResponse>>>
    suspend fun bookSeva(
        sevaId: Int,
        date: String,
        people: Int,
        name: String,
        phone: String
    ): Flow<ApiResponse<SevaResponse>>
}

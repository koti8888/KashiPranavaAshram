package com.example.kashipranavaashram.data.db.dao

import androidx.room.*
import com.example.kashipranavaashram.data.db.entities.Seva
import kotlinx.coroutines.flow.Flow

@Dao
interface SevaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(seva: Seva)

    @Update
    suspend fun update(seva: Seva)

    @Delete
    suspend fun delete(seva: Seva)

    @Query("SELECT * FROM sevas WHERE sevaType = :sevaType")
    fun getSevasByType(sevaType: String): Flow<List<Seva>>

    @Query("SELECT * FROM sevas ORDER BY date ASC")
    fun getAllSevas(): Flow<List<Seva>>

    @Query("SELECT * FROM sevas WHERE id = :id")
    fun getBookingById(id: Int): Flow<Seva?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sevas: List<Seva>)
}
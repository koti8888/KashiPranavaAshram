package com.example.kashipranavaashram.data.db.repository


import com.example.kashipranavaashram.data.db.dao.SevaDao
import com.example.kashipranavaashram.data.db.entities.Seva

class SevaRepo(private val dao: SevaDao) {

    suspend fun insert(seva: Seva) = dao.insert(seva)
    suspend fun update(seva: Seva) = dao.update(seva)
    suspend fun delete(seva: Seva) = dao.delete(seva)
    fun getAllSevas() = dao.getAllSevas()
    fun getSevasByType(type: String) = dao.getSevasByType(type)
}
package com.a.server.data.local.room.call

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CallDao {

    @Query("SELECT * FROM call ORDER BY timeStamp DESC")
    fun getCalls(): Flow<List<CallEntity>>

    @Upsert
    suspend fun upsertCall(callEntity: CallEntity)

    @Query("DELETE FROM call WHERE id IN (:ids)")
    suspend fun deleteCall(ids: List<String>)

    @Query("DELETE FROM call")
    suspend fun clearCall()

}
package com.a.server.data.local.room.token

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionTokenDao {

    @Query("SELECT * FROM refresh_token")
    fun getRefreshTokens(): Flow<List<SessionTokenEntity>>

    @Query("SELECT * FROM refresh_token WHERE `id` = :id")
    fun getRefreshToken(id: String): Flow<SessionTokenEntity?>

    @Upsert
    suspend fun upsertRefreshTokens(refreshTokenEntities: List<SessionTokenEntity>)

    @Query("DELETE FROM refresh_token WHERE id IN (:ids)")
    suspend fun deleteRefreshTokens(ids: List<String>)

    @Query("DELETE FROM refresh_token WHERE userId = :id")
    suspend fun deleteRefreshTokenByAuthId(id: String)

}
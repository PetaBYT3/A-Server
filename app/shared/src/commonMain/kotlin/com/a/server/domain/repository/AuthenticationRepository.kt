package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.authentication.AuthJwt
import com.a.server.domain.model.authentication.AuthResult
import com.a.server.domain.model.authentication.AuthenticationModel
import com.auth0.jwt.JWTVerifier
import kotlinx.coroutines.flow.Flow

interface AuthenticationRepository {

    fun getJwtConfiguration(): Flow<Either<String, AuthJwt>>
    fun setJwtConfiguration(authJwt: AuthJwt): Flow<Either<String, String>>

    fun getList(): Flow<Either<String, List<AuthenticationModel>>>
    fun getSingle(authenticationId: String): Flow<Either<String, AuthenticationModel>>
    fun delete(ids: Set<String>): Flow<Either<String, String>>

    fun signIn(email: String, password: String): Flow<Either<String, AuthResult>>
    fun signUp(email: String, password: String): Flow<Either<String, AuthResult>>
    fun changePassword(email: String, oldPassword: String, newPassword: String): Flow<Either<String, String>>

    suspend fun getVerifier(): JWTVerifier
    suspend fun generateToken(userId: String): String

}
package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.authentication.AuthResult
import com.a.server.domain.model.authentication.CurrentModel
import com.a.server.domain.model.authentication.JwtConfigurationModel
import com.a.server.domain.model.authentication.UserModel
import com.auth0.jwt.JWTVerifier
import io.ktor.server.auth.jwt.JWTCredential
import io.ktor.server.auth.jwt.JWTPrincipal
import kotlinx.coroutines.flow.Flow

interface AuthenticationRepository {

    fun getJwtConfiguration(): Flow<Either<String, JwtConfigurationModel>>
    fun upsertJwtConfiguration(jwtConfigurationModel: JwtConfigurationModel): Flow<Either<String, String>>
    suspend fun getVerifier(): JWTVerifier
    suspend fun getValidator(jwtCredential: JWTCredential): JWTPrincipal?
    fun getClaim(jwtPrincipal: JWTPrincipal?): Flow<Either<String, CurrentModel>>

    fun getUsers(): Flow<Either<String, List<UserModel>>>
    fun getUser(authenticationId: String): Flow<Either<String, UserModel>>
    fun deleteUsers(ids: Set<String>): Flow<Either<String, String>>

    fun signIn(email: String, password: String): Flow<Either<String, AuthResult>>
    fun signUp(email: String, password: String): Flow<Either<String, AuthResult>>
    fun changePassword(email: String, oldPassword: String, newPassword: String): Flow<Either<String, String>>

}
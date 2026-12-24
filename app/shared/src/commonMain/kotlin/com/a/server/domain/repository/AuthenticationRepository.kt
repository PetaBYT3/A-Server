package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.authentication.AuthResultModel
import com.a.server.domain.model.authentication.CurrentModel
import com.a.server.domain.model.authentication.UserModel
import com.a.server.domain.model.dashboard.AuthenticationInfoModel
import com.auth0.jwt.JWTVerifier
import io.ktor.server.auth.jwt.JWTCredential
import io.ktor.server.auth.jwt.JWTPrincipal
import kotlinx.coroutines.flow.Flow

interface AuthenticationRepository {

    fun getJwtConfiguration(): Flow<Either<String, AuthenticationInfoModel>>
    fun upsertJwtConfiguration(authenticationInfoModel: AuthenticationInfoModel): Flow<Either<String, String>>
    suspend fun getVerifier(): JWTVerifier
    suspend fun getValidator(jwtCredential: JWTCredential): JWTPrincipal?
    fun getClaim(jwtPrincipal: JWTPrincipal?): Flow<Either<String, CurrentModel>>

    fun getUsers(): Flow<Either<String, List<UserModel>>>
    fun getUser(authenticationId: String): Flow<Either<String, UserModel>>
    fun deleteUsers(ids: Set<String>): Flow<Either<String, String>>

    fun signIn(email: String, password: String): Flow<Either<String, AuthResultModel>>
    fun signUp(email: String, password: String): Flow<Either<String, AuthResultModel>>
    fun changePassword(email: String, oldPassword: String, newPassword: String): Flow<Either<String, String>>

}
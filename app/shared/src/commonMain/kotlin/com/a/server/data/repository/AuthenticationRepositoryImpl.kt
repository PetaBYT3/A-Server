package com.a.server.data.repository

import arrow.core.Either
import at.favre.lib.crypto.bcrypt.BCrypt
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.jwt.JwtApiImpl
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.room.authentication.AuthenticationEntity
import com.a.server.data.local.room.token.SessionTokenEntity
import com.a.server.data.mapper.toModel
import com.a.server.domain.model.authentication.AuthJwt
import com.a.server.domain.model.authentication.AuthResult
import com.a.server.domain.model.authentication.AuthenticationModel
import com.a.server.domain.model.authentication.TokenType
import com.a.server.domain.repository.AuthenticationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single
import ulid.ULID
import kotlin.time.Clock

@Single
class AuthenticationRepositoryImpl(
    private val applicationDatabase: ApplicationDatabase,
    private val settingsApi: SettingsApi
): AuthenticationRepository {

    override fun getJwtConfiguration(): Flow<Either<String, AuthJwt>> {
        return flow {
            combine(
                settingsApi.jwtSecret,
                settingsApi.jwtIssuer,
                settingsApi.jwtAudience
            ) { secret, issuer, audience ->
                AuthJwt(
                    secret = secret,
                    issuer = issuer,
                    audience = audience
                )
            }.collect { authJwt ->
                emit(Either.Right(authJwt))
            }
        }.catchAndDispatch()
    }

    override fun setJwtConfiguration(authJwt: AuthJwt): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            settingsApi.setJwtSecret(
                secret = authJwt.secret
            )
            settingsApi.setJwtIssuer(
                issuer = authJwt.issuer
            )
            settingsApi.setJwtAudience(
                audience = authJwt.audience
            )

            emit(Either.Right("JWT Config Saved"))
        }.catchAndDispatch()
    }

    override fun getList(): Flow<Either<String, List<AuthenticationModel>>> {
        return flow<Either<String, List<AuthenticationModel>>> {
            applicationDatabase.authenticationDao.getList().collect { authenticationEntities ->
                val authenticationModels = authenticationEntities.map { it.toModel() }
                emit(Either.Right(authenticationModels))
            }
        }.catchAndDispatch()
    }

    override fun getSingle(authenticationId: String): Flow<Either<String, AuthenticationModel>> {
        return flow {
            applicationDatabase.authenticationDao.getSingle(authenticationId).collect { authenticationEntity ->
                if (authenticationEntity != null) {
                    val authenticationModel = authenticationEntity.toModel()
                    emit(Either.Right(authenticationModel))
                } else {
                    emit(Either.Left("Authentication Not Found"))
                }
            }
        }.catchAndDispatch()
    }

    override fun delete(ids: Set<String>): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            applicationDatabase.authenticationDao.delete(
                ids = ids
            )
            emit(Either.Right("${ids.size} Users Deleted Successfully"))
        }.catchAndDispatch()
    }

    private suspend fun getJwtApi(): JwtApiImpl {
        val secret = settingsApi.jwtSecret.first()
        val issuer = settingsApi.jwtIssuer.first()
        val audience = settingsApi.jwtAudience.first()

        return JwtApiImpl(
            secret = secret,
            issuer = issuer,
            audience = audience
        )
    }

    override fun signIn(
        email: String,
        password: String
    ): Flow<Either<String, AuthResult>> {
        return flow {
            val currentAuth = applicationDatabase.authenticationDao.getSingleByEmail(
                email = email
            ).first()

            if (currentAuth == null) {
                emit(Either.Left("Email or password incorrect"))
                return@flow
            }

            val userId = currentAuth.id
            val passwordVerifier = BCrypt.verifyer().verify(
                password.toCharArray(),
                currentAuth.password
            )

            if (passwordVerifier.verified) {
                val jwtApi = getJwtApi()
                val sessionToken = jwtApi.generateToken(userId, TokenType.SESSION)

                applicationDatabase.sessionTokenDao.upsertRefreshTokens(
                    refreshTokenEntities = listOf(
                        SessionTokenEntity(
                            userId = userId,
                            tokenHash = sessionToken,
                            expiresAt = TokenType.SESSION.duration,
                            createAt = Clock.System.now().toEpochMilliseconds()
                        )
                    )
                )

                val authResult = AuthResult(
                    message = "Sign in success",
                    token = sessionToken
                )
                emit(Either.Right(authResult))
            } else {
                emit(Either.Left("Email or password incorrect"))
            }
        }.catchAndDispatch()
    }

    override fun signUp(
        email: String,
        password: String
    ): Flow<Either<String, AuthResult>> {
        return flow {
            val currentAuth = applicationDatabase.authenticationDao.getSingleByEmail(
                email = email
            ).first()

            if (currentAuth != null) {
                emit(Either.Left("Email already been used"))
                return@flow
            }

            val userId = ULID.randomULID()

            applicationDatabase.authenticationDao.upsert(
                authenticationEntity = AuthenticationEntity(
                    id = userId,
                    email = email,
                    password = BCrypt.withDefaults().hashToString(12, password.toCharArray()),
                    createdAt = Clock.System.now().toEpochMilliseconds()
                )
            )

            val jwtApi = getJwtApi()
            val sessionToken = jwtApi.generateToken(userId, TokenType.SESSION)

            applicationDatabase.sessionTokenDao.upsertRefreshTokens(
                refreshTokenEntities = listOf(
                    SessionTokenEntity(
                        userId = userId,
                        tokenHash = sessionToken,
                        expiresAt = TokenType.SESSION.duration,
                        createAt = Clock.System.now().toEpochMilliseconds()
                    )
                )
            )

            val result = AuthResult(
                message = "Sign up success",
                token = sessionToken
            )
            emit(Either.Right(result))
        }.catchAndDispatch()
    }

    override fun changePassword(
        email: String,
        oldPassword: String,
        newPassword: String
    ): Flow<Either<String, String>> {
        return flow {
            val currentAuth = applicationDatabase.authenticationDao.getSingleByEmail(
                email = email
            ).first()

            if (currentAuth == null) {
                emit(Either.Left("Email or old password incorrect"))
                return@flow
            }

            val passwordVerifier = BCrypt.verifyer().verify(
                oldPassword.toCharArray(),
                currentAuth.password
            )

            if (passwordVerifier.verified) {
                applicationDatabase.authenticationDao.upsert(
                    authenticationEntity = currentAuth.copy(
                        password = BCrypt.withDefaults().hashToString(12, newPassword.toCharArray())
                    )
                )
                emit(Either.Right("Password changed"))
            } else {
                emit(Either.Left("Email or password incorrect"))
            }
        }.catchAndDispatch()
    }

}
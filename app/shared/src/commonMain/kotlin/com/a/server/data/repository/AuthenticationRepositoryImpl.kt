package com.a.server.data.repository

import arrow.core.Either
import at.favre.lib.crypto.bcrypt.BCrypt
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.room.authentication.AuthenticationEntity
import com.a.server.data.mapper.toModel
import com.a.server.domain.model.authentication.AuthJwt
import com.a.server.domain.model.authentication.AuthResult
import com.a.server.domain.model.authentication.AuthenticationModel
import com.a.server.domain.repository.AuthenticationRepository
import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single
import ulid.ULID
import java.util.Date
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

            val passwordVerifier = BCrypt.verifyer().verify(
                password.toCharArray(),
                currentAuth.password
            )

            if (passwordVerifier.verified) {
                val authResult = AuthResult(
                    message = "Sign in success",
                    token = generateToken(currentAuth.id)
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

            val result = AuthResult(
                message = "Sign up success",
                token = generateToken(userId)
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

    private fun algorithm(secret: String): Algorithm {
        return Algorithm.HMAC256(secret)
    }

    override suspend fun getVerifier(): JWTVerifier {
        val secret = settingsApi.jwtSecret.first()
        val issuer = settingsApi.jwtIssuer.first()
        val audience = settingsApi.jwtAudience.first()

        return JWT
            .require(algorithm(secret))
            .withIssuer(issuer)
            .withAudience(audience)
            .build()
    }

    override suspend fun generateToken(userId: String): String {
        val secret = settingsApi.jwtSecret.first()
        val issuer = settingsApi.jwtIssuer.first()
        val audience = settingsApi.jwtAudience.first()
        val now = Clock.System.now().toEpochMilliseconds()

        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId)
            .withExpiresAt(Date(now + 0L))
            .sign(algorithm(secret))
    }

}
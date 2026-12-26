package com.a.server.data.repository

import arrow.core.Either
import at.favre.lib.crypto.bcrypt.BCrypt
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.room.authentication.AuthenticationEntity
import com.a.server.data.mapper.toModel
import com.a.server.data.util.catchAndDispatch
import com.a.server.domain.model.authentication.AuthResultModel
import com.a.server.domain.model.authentication.CurrentModel
import com.a.server.domain.model.authentication.UserModel
import com.a.server.domain.model.dashboard.AuthenticationInfoModel
import com.a.server.domain.repository.AuthenticationRepository
import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.auth.jwt.JWTCredential
import io.ktor.server.auth.jwt.JWTPrincipal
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

    override fun getJwtConfiguration(): Flow<Either<String, AuthenticationInfoModel>> {
        return flow {
            combine(
                settingsApi.secret,
                settingsApi.issuer,
                settingsApi.audience
            ) { secret, issuer, audience ->
                AuthenticationInfoModel(
                    secret = secret,
                    issuer = issuer,
                    audience = audience
                )
            }.collect { authJwt ->
                emit(Either.Right(authJwt))
            }
        }.catchAndDispatch()
    }

    override fun upsertJwtConfiguration(authenticationInfoModel: AuthenticationInfoModel): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            settingsApi.setSecret(
                secret = authenticationInfoModel.secret
            )
            settingsApi.setIssuer(
                issuer = authenticationInfoModel.issuer
            )
            settingsApi.setAudience(
                audience = authenticationInfoModel.audience
            )

            emit(Either.Right("JWT Config Saved"))
        }.catchAndDispatch()
    }

    override suspend fun getVerifier(): JWTVerifier {
        return JWT
            .require(Algorithm.HMAC256(settingsApi.secret.first()))
            .withIssuer(settingsApi.issuer.first())
            .withAudience(settingsApi.audience.first())
            .build()
    }

    override suspend fun getValidator(jwtCredential: JWTCredential): JWTPrincipal? {
        return if (jwtCredential.payload.audience.contains(settingsApi.audience.first())) {
            JWTPrincipal(jwtCredential.payload)
        } else null
    }

    override fun getClaim(jwtPrincipal: JWTPrincipal?): Flow<Either<String, CurrentModel>> {
        return flow {
            if (jwtPrincipal == null) {
                emit(Either.Left("Unauthenticated"))
                return@flow
            }

            val userId = jwtPrincipal.payload.getClaim("userId").asString()
            val userEmail = jwtPrincipal.payload.getClaim("email").asString()

            if (userId.isNullOrBlank() || userEmail.isNullOrBlank()) {
                emit(Either.Left("Unauthenticated"))
                return@flow
            }

            val current = CurrentModel(
                id = userId,
                email = userEmail
            )
            emit(Either.Right(current))
        }.catchAndDispatch()
    }


    override fun getUsers(): Flow<Either<String, List<UserModel>>> {
        return flow<Either<String, List<UserModel>>> {
            applicationDatabase.authenticationDao.getList().collect { authenticationEntities ->
                val authenticationModels = authenticationEntities.map { it.toModel() }
                emit(Either.Right(authenticationModels))
            }
        }.catchAndDispatch()
    }

    override fun getUser(authenticationId: String): Flow<Either<String, UserModel>> {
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

    override fun deleteUsers(ids: Set<String>): Flow<Either<String, String>> {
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
    ): Flow<Either<String, AuthResultModel>> {
        return flow {
            val currentAuth = applicationDatabase.authenticationDao.getSingleByEmail(
                email = email
            ).first()

            if (currentAuth == null) {
                emit(Either.Left("Email or password incorrect"))
                return@flow
            }

            if (verifyPassword(currentAuth.password)) {
                val authResultModel = AuthResultModel(
                    message = "Sign in success",
                    token = generateToken(currentAuth.id, currentAuth.email)
                )
                emit(Either.Right(authResultModel))
            } else {
                emit(Either.Left("Email or password incorrect"))
            }
        }.catchAndDispatch()
    }

    override fun signUp(
        email: String,
        password: String
    ): Flow<Either<String, AuthResultModel>> {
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
                    password = hashPassword(password),
                    createdAt = Clock.System.now().toEpochMilliseconds()
                )
            )

            val result = AuthResultModel(
                message = "Sign up success",
                token = generateToken(userId, email)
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

            if (verifyPassword(oldPassword)) {
                applicationDatabase.authenticationDao.upsert(
                    authenticationEntity = currentAuth.copy(
                        password = hashPassword(newPassword)
                    )
                )
                emit(Either.Right("Password changed"))
            } else {
                emit(Either.Left("Email or password incorrect"))
            }
        }.catchAndDispatch()
    }

    suspend fun generateToken(userId: String, email: String): String {
        return JWT.create()
            .withIssuer(settingsApi.issuer.first())
            .withAudience(settingsApi.audience.first())
            .withClaim("userId", userId)
            .withClaim("email", email)
            .withExpiresAt(Date(Clock.System.now().toEpochMilliseconds() + 365L * 86_400_000L))
            .sign(Algorithm.HMAC256(settingsApi.secret.first()))
    }

    private fun verifyPassword(password: String): Boolean {
        return BCrypt.verifyer().verify(
            password.toCharArray(),
            password
        ).verified
    }

    private fun hashPassword(password: String): String {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray())
    }

}
package com.a.server.data.repository

import arrow.core.Either
import at.favre.lib.crypto.bcrypt.BCrypt
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.room.authentication.AuthenticationEntity
import com.a.server.data.mapper.toModel
import com.a.server.domain.model.authentication.AuthenticationModel
import com.a.server.domain.repository.AuthenticationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single
import ulid.ULID
import kotlin.time.Clock

@Single
class AuthenticationRepositoryImpl(
    private val applicationDatabase: ApplicationDatabase
): AuthenticationRepository {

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
    ): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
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
                emit(Either.Right("Sign in success"))
            } else {
                emit(Either.Left("Email or password incorrect"))
            }
        }.catchAndDispatch()
    }

    override fun signUp(
        email: String,
        password: String
    ): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            val currentAuth = applicationDatabase.authenticationDao.getSingleByEmail(
                email = email
            ).first()

            if (currentAuth != null) {
                emit(Either.Left("Email already been used"))
                return@flow
            }

            applicationDatabase.authenticationDao.upsert(
                authenticationEntity = AuthenticationEntity(
                    id = ULID.randomULID(),
                    email = email,
                    password = BCrypt.withDefaults().hashToString(12, password.toCharArray()),
                    createdAt = Clock.System.now().toEpochMilliseconds()
                )
            )
            emit(Either.Right("Sign up success"))
        }.catchAndDispatch()
    }

}
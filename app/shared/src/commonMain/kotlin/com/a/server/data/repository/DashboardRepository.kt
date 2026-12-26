package com.a.server.data.repository

import arrow.core.Either
import com.a.server.data.local.binary.TunnelApi
import com.a.server.data.local.file.FileApi
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.server.ServerApi
import com.a.server.data.mapper.toFormattedDuration
import com.a.server.data.mapper.toHex
import com.a.server.data.mapper.toModel
import com.a.server.data.mapper.toReadableSize
import com.a.server.data.mapper.urlRegex
import com.a.server.data.util.JobManagerUtil
import com.a.server.data.util.catchAndDispatch
import com.a.server.data.util.generateRandomSecureBytes
import com.a.server.domain.model.dashboard.AuthenticationInfoModel
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.domain.model.dashboard.DatabaseInfoModel
import com.a.server.domain.model.dashboard.MainConfigModel
import com.a.server.domain.model.dashboard.MainInfoModel
import com.a.server.domain.model.dashboard.StorageInfoModel
import com.a.server.domain.repository.DashboardRepository
import io.ktor.server.engine.EmbeddedServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.core.annotation.Single
import java.io.File
import kotlin.time.Duration.Companion.seconds

@Single
class DashboardRepository(
    private val applicationDatabase: ApplicationDatabase,
    private val settingsApi: SettingsApi,
    private val serverApi: ServerApi,
    private val tunnelApi: TunnelApi,
    private val fileApi: FileApi
): DashboardRepository {

    private companion object {
        const val COUNT_JOB = "countJob"
        const val SERVER_JOB = "serverJob"
        const val TUNNEL_JOB = "tunnelJob"
    }

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = JobManagerUtil(repositoryScope)

    private val _mainInfo = MutableStateFlow(MainInfoModel.createInitial())
    override val mainInfo: Flow<MainInfoModel> = combine(
        settingsApi.apiKey,
        _mainInfo
    ) { apiKey, mainInfo ->
        MainInfoModel(
            uptime = mainInfo.uptime,
            isServerOnline = mainInfo.isServerOnline,
            isTunnelOnline = mainInfo.isTunnelOnline,
            localUrl = mainInfo.localUrl,
            publicUrl = mainInfo.publicUrl,
            apiKey = apiKey
        )
    }.flowOn(Dispatchers.IO)

    private var serverInstance: EmbeddedServer<*, *>? = null

    override fun toggleServer(): Flow<Either<String, String>> {
        return callbackFlow<Either<String, String>> {
            if (serverInstance != null) {
                stopServer()
                send(Either.Right("Server stopped"))
                close()
                return@callbackFlow
            }

            val host = settingsApi.serverHost.first()
            val port = settingsApi.serverPort.first()
            val apiKey = settingsApi.apiKey.first()

            serverInstance = serverApi.getEngine(
                host = host,
                port = port,
                apiKey = apiKey
            )
            jobs.launchJob(SERVER_JOB) {
                serverInstance?.start(false)
            }
            _mainInfo.update { currentState ->
                currentState.copy(
                    isServerOnline = true,
                    localUrl = "http://$host:$port"
                )
            }

            startUptime()
            send(Either.Right("Server started"))
            close()

            awaitClose()
        }.catch { throwable ->
            stopServer()
            emit(Either.Left(throwable.message ?: "Unknown Error"))
        }.flowOn(Dispatchers.IO)
    }

    private suspend fun stopServer() {
        serverInstance?.stop(gracePeriodMillis = 1_000, timeoutMillis = 10_000)
        serverInstance = null
        jobs.stopJob(SERVER_JOB)
        jobs.stopJob(COUNT_JOB)

        _mainInfo.update { currentState ->
            currentState.copy(
                isServerOnline = false,
                localUrl = null
            )
        }
    }

    private fun startUptime() {
        val startTime = System.currentTimeMillis()
        jobs.launchJob(COUNT_JOB) {
            while (isActive) {
                _mainInfo.update { currentState ->
                    currentState.copy(
                        uptime = (System.currentTimeMillis() - startTime).toFormattedDuration()
                    )
                }
                delay(1.seconds)
            }
        }
    }

    private var tunnelProcess: Process? = null

    override fun toggleTunnel(): Flow<Either<String, String>> {
        return callbackFlow {
            if (tunnelProcess != null) {
                stopTunnel()
                trySend(Either.Right("Tunnel stopped"))
                close()
                return@callbackFlow
            }

            val process = tunnelApi.generateProcessBuilder(
                host = settingsApi.serverHost.first(),
                port = settingsApi.serverPort.first().toString()
            )

            if (process == null) {
                trySend(Either.Left("Failed to generate process builder for tunnel"))
                close()
                return@callbackFlow
            }

            tunnelProcess = process.redirectErrorStream(true).start()

            jobs.launchJob(TUNNEL_JOB) {
                var urlSent = false
                tunnelProcess!!.inputStream.bufferedReader().useLines { lines ->
                    for (line in lines) {
                        println("Tunnel Log: $line")
                        if (!urlSent) {
                            val match = urlRegex.find(line)?.value
                            if (match != null) {
                                urlSent = true
                                _mainInfo.update { currentState ->
                                    currentState.copy(
                                        isTunnelOnline = true,
                                        publicUrl = match
                                    )
                                }
                                trySend(Either.Right("Tunnel Started"))
                            }
                        }
                    }
                }
                val exitCode = runCatching { tunnelProcess!!.waitFor() }.getOrElse { -1 }
                if (!urlSent) {
                    trySend(Either.Left("Tunnel exited before URL appeared (code=$exitCode)"))
                }

                stopTunnel()
                close()
            }

            awaitClose {
                repositoryScope.launch {
                    stopTunnel()
                }
            }
        }.catch { throwable ->
            stopTunnel()
            emit(Either.Left(throwable.message ?: "Unknown error"))
        }.flowOn(Dispatchers.IO)
    }

    private suspend fun stopTunnel() {
        tunnelProcess?.destroy()
        tunnelProcess = null

        jobs.stopJob(TUNNEL_JOB)

        _mainInfo.update { currentState ->
            currentState.copy(
                isTunnelOnline = false,
                publicUrl = null
            )
        }
    }

    override fun getMainConfig(): Flow<MainConfigModel> {
        return combine(
            settingsApi.serverHost,
            settingsApi.serverPort,
            settingsApi.apiKey
        ) { host, port, apiKey ->
            MainConfigModel(
                host = host,
                port = port.toString(),
                apiKey = apiKey
            )
        }.flowOn(Dispatchers.IO)
    }

    override fun setMainConfig(mainConfigModel: MainConfigModel): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            settingsApi.setServerHost(mainConfigModel.host)
            settingsApi.setServerPort(mainConfigModel.port.toInt())
            settingsApi.setApiKey(mainConfigModel.apiKey)

            emit(Either.Right("Main configuration saved"))
        }.catchAndDispatch()
    }

    override fun getAuthenticationInfo(): Flow<AuthenticationInfoModel> {
        return combine(
            settingsApi.secret,
            settingsApi.issuer,
            settingsApi.audience
        ) { secret, issuer, audience ->
            AuthenticationInfoModel(
                secret = secret,
                issuer = issuer,
                audience = audience,
            )
        }.flowOn(Dispatchers.IO)
    }

    override fun setAuthenticationConfig(authenticationConfig: AuthenticationInfoModel): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            settingsApi.setSecret(authenticationConfig.secret)
            settingsApi.setIssuer(authenticationConfig.issuer)
            settingsApi.setAudience(authenticationConfig.audience)

            emit(Either.Right("Authentication config saved"))
        }.catchAndDispatch()
    }

    override fun getDatabaseInfo(): Flow<DatabaseInfoModel> {
        return combine(
            applicationDatabase.tableDao.getList(),
            settingsApi.databaseOperation
        ) { tableWithFieldsEntities, operations ->
            DatabaseInfoModel(
                tables = tableWithFieldsEntities.size,
                operations = operations,
                size = File(fileApi.getServerDatabaseFilePath()).length().toReadableSize()
            )
        }.flowOn(Dispatchers.IO)
    }

    override fun getStorageInfo(): Flow<StorageInfoModel> {
        return flow {
            val storagePath = settingsApi.storagePath.first()

            while (currentCoroutineContext().isActive) {
                val fullSize = fileApi.getStorageFullSize()
                val freeSize = fileApi.getStorageFreeSize()

                val storage = StorageInfoModel(
                    storagePath = storagePath,
                    totalSize = fullSize.toReadableSize(),
                    usedSize = (fullSize - freeSize).toReadableSize()
                )

                emit(storage)
            }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun generateRandomKey(): String {
        return generateRandomSecureBytes().toHex()
    }

    override fun getCalls(): Flow<Either<String, List<CallModel>>> {
        return flow<Either<String, List<CallModel>>> {
            applicationDatabase.callDao.getCalls().collect { callEntities ->
                val callModel = callEntities.map { callEntity ->
                    callEntity.toModel()
                }
                emit(Either.Right(callModel))
            }
        }.catchAndDispatch()
    }

    override fun deleteCall(ids: List<String>): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            applicationDatabase.callDao.deleteCall(
                ids = ids
            )

            emit(Either.Right("Call log deleted"))
        }.catchAndDispatch()
    }

}
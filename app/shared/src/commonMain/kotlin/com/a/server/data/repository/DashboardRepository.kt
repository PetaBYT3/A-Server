package com.a.server.data.repository

import arrow.core.Either
import com.a.server.core.manager.JobManager
import com.a.server.core.util.catchAndDispatch
import com.a.server.core.util.toReadableSize
import com.a.server.core.util.urlRegex
import com.a.server.data.local.binary.TunnelApi
import com.a.server.data.local.file.FileApi
import com.a.server.data.local.preferences.SettingsApi
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.local.server.ServerApi
import com.a.server.data.mapper.toModel
import com.a.server.domain.model.dashboard.CallModel
import com.a.server.domain.model.dashboard.DatabaseInfo
import com.a.server.domain.model.server.ServerModel
import com.a.server.domain.model.tunnel.TunnelModel
import com.a.server.domain.repository.DashboardRepository
import io.ktor.server.engine.EmbeddedServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
        const val SERVER_JOB = "serverJob"
        const val COUNT_JOB = "countJob"
    }

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = JobManager(repositoryScope)

    private val _serverState = MutableStateFlow(ServerModel())
    override val serverState: Flow<ServerModel> = _serverState.asStateFlow()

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
            _serverState.update { currentState ->
                currentState.copy(
                    isRunning = true,
                    url = "http://$host:$port"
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

        _serverState.update { currentState ->
            currentState.copy(
                isRunning = false,
                url = null
            )
        }
    }

    private fun startUptime() {
        val startTime = System.currentTimeMillis()
        jobs.launchJob(COUNT_JOB) {
            while (isActive) {
                _serverState.update { currentState ->
                    currentState.copy(uptime = System.currentTimeMillis() - startTime)
                }
                delay(1.seconds)
            }
        }
    }

    private val _tunnelState = MutableStateFlow(TunnelModel())
    override val tunnelState: Flow<TunnelModel> = _tunnelState.asStateFlow()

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

            val readerJob = launch(Dispatchers.IO) {
                var urlSent = false
                tunnelProcess!!.inputStream.bufferedReader().useLines { lines ->
                    for (line in lines) {
                        println("Tunnel Log: $line")
                        if (!urlSent) {
                            val match = urlRegex.find(line)?.value
                            if (match != null) {
                                urlSent = true
                                _tunnelState.update { it.copy(isRunning = true, publicUrl = match) }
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
                readerJob.cancel()
                stopTunnel()
            }
        }.catch { throwable ->
            stopTunnel()
            emit(Either.Left(throwable.message ?: "Unknown error"))
        }.flowOn(Dispatchers.IO)
    }

    private fun stopTunnel() {
        tunnelProcess?.destroy()
        tunnelProcess = null

        _tunnelState.update { currentState ->
            currentState.copy(
                isRunning = false,
                publicUrl = null
            )
        }
    }

    override fun getDatabaseInfo(): Flow<DatabaseInfo> {
        return combine(
            applicationDatabase.tableDao.getList(),
            settingsApi.databaseOperation
        ) { tableWithFieldsEntities, operations ->
            DatabaseInfo(
                tables = tableWithFieldsEntities.size,
                operations = operations,
                size = File(fileApi.getServerDatabaseFilePath()).length().toReadableSize()
            )
        }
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
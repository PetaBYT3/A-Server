@file:OptIn(ExperimentalCoroutinesApi::class)

package com.a.server.data.repository

import arrow.core.Either
import com.a.server.core.manager.SystemManager
import com.a.server.core.util.catchAndDispatch
import com.a.server.data.local.room.ApplicationDatabase
import com.a.server.data.mapper.toEntity
import com.a.server.data.mapper.toFileModel
import com.a.server.data.mapper.toModel
import com.a.server.data.mapper.toSortedFileModel
import com.a.server.domain.model.storage.FileModel
import com.a.server.domain.model.storage.FolderModel
import com.a.server.domain.model.storage.StorageModel
import com.a.server.domain.repository.SettingsRepository
import com.a.server.domain.repository.StorageRepository
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.jvm.javaio.copyTo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.isActive
import org.koin.core.annotation.Single
import java.io.File
import kotlin.time.Duration.Companion.seconds

@Single
class StorageRepositoryImpl(
    private val settingsRepository: SettingsRepository,
    private val applicationDatabase: ApplicationDatabase
): StorageRepository {

    private val folderInvalidations = MutableSharedFlow<String?>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    override val storageState: Flow<StorageModel> = flow {
        val systemManager = SystemManager()

        while (currentCoroutineContext().isActive) {
            val storagePath = settingsRepository.storagePath.first()
            val totalSpace = systemManager.getTotalSize()
            val freeSpace = systemManager.getFreeSize()
            val usedSpace = totalSpace - freeSpace

            val storageModel = StorageModel(
                storagePath = storagePath,
                totalSpace = totalSpace,
                freeSpace = freeSpace,
                usedSpace = usedSpace
            )
            emit(storageModel)

            delay(5.seconds)
        }
    }

    override fun createFolder(folderName: String): Flow<Either<String, String>> {
        return flow {
            val rootPath = settingsRepository.storagePath.first()
            val targetFolder = File(rootPath, folderName)

            if (targetFolder.exists()) {
                emit(Either.Left("Folder Already Exists"))
                return@flow
            }

            targetFolder.mkdirs()
            emit(Either.Right("Folder Created"))
        }.catchAndDispatch()
    }

    override fun getFolders(): Flow<Either<String, List<FolderModel>>> {
        return flow<Either<String, List<FolderModel>>> {
            applicationDatabase.folderDao.getList().collect { folderEntities ->
                val folderModels = folderEntities.map { folderEntity ->
                    folderEntity.toModel()
                }
                emit(Either.Right(folderModels))
            }
        }.catchAndDispatch()
    }

    override fun getFolder(folderName: String): Flow<Either<String, FolderModel>> {
        return flow {
            applicationDatabase.folderDao.getSingle(
                name = folderName
            ).collect { folderEntity ->
                if (folderEntity != null) {
                    emit(Either.Right(folderEntity.toModel()))
                } else {
                    emit(Either.Left("Folder Does Not Exist"))
                }
            }
        }.catchAndDispatch()
    }

    override fun upsertFolders(folderModels: List<FolderModel>): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            applicationDatabase.folderDao.upsertList(
                folders = folderModels.map { folderEntity ->
                    folderEntity.toEntity()
                }
            )

            val storagePath = settingsRepository.storagePath.first()
            folderModels.forEach { folderModel ->
                File(storagePath, folderModel.name).apply {
                    if (!exists()) mkdirs()
                }
            }

            emit(Either.Right("Folders Created"))
        }.catchAndDispatch()
    }

    override fun deleteFolders(folderNames: List<String>): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            applicationDatabase.folderDao.deleteList(
                names = folderNames
            )

            val storagePath = settingsRepository.storagePath.first()
            folderNames.forEach { folderName ->
                File(storagePath, folderName).apply {
                    if (exists()) deleteRecursively()
                }
            }

            folderInvalidations.tryEmit(null)
            emit(Either.Right("Folders Deleted"))
        }.catchAndDispatch()
    }

    override fun getFiles(folderName: String): Flow<Either<String, List<FileModel>>> {
        return folderInvalidations.filter { targetFolder ->
            targetFolder == null || targetFolder == folderName
        }.onStart {
            emit(folderName)
        }.flatMapLatest {
            flow<Either<String, List<FileModel>>> {
                val storagePath = settingsRepository.storagePath.first()
                val fileList = File(storagePath, folderName).listFiles().toSortedFileModel()
                emit(Either.Right(fileList))
            }.catchAndDispatch()
        }
    }

    override fun getFile(filePath: String): Flow<Either<String, FileModel>> {
        return flow<Either<String, FileModel>> {
            val storagePath = settingsRepository.storagePath.first()
            val file = File(storagePath, filePath).toFileModel()

            emit(Either.Right(file))
        }.catchAndDispatch()
    }

    override fun deleteFiles(
        folderName: String,
        fileNames: List<String>
    ): Flow<Either<String, String>> {
        return flow<Either<String, String>> {
            val targetFolder = File(settingsRepository.storagePath.first(), folderName)

            if (!targetFolder.exists()) {
                emit(Either.Left("Folder doesn't exist"))
                return@flow
            }

            fileNames.forEach { file ->
                File(targetFolder, file).apply {
                    if (exists()) delete()
                }
            }

            folderInvalidations.tryEmit(null)
            emit(Either.Right("Files deleted"))
        }.catchAndDispatch()
    }

    override fun downloadFile(
        folderName: String,
        fileName: String
    ): Flow<Either<String, File>> {
        return flow<Either<String, File>> {
            val targetFile = File(
                settingsRepository.storagePath.first(),
                folderName + File.separator + fileName
            )

            if (targetFile.exists() && targetFile.isFile) {
                emit(Either.Right(targetFile))
            } else {
                emit(Either.Left("File doesn't exist"))
            }
        }.catchAndDispatch()
    }

    override fun uploadFile(
        folderName: String,
        fileName: String,
        byteReadChannel: ByteReadChannel?
    ): Flow<Either<String, String>> {
        return flow {
            if (byteReadChannel == null) {
                emit(Either.Left("No file attached"))
                return@flow
            }

            val targetFile = File(
                settingsRepository.storagePath.first(),
                folderName + File.separator + fileName
            )

            targetFile.outputStream().use { outputStream ->
                byteReadChannel.copyTo(outputStream)
            }

            emit(Either.Right("File uploaded"))
        }.catchAndDispatch()
    }

}
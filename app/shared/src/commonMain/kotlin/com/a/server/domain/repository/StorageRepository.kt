package com.a.server.domain.repository

import arrow.core.Either
import com.a.server.domain.model.storage.FileModel
import com.a.server.domain.model.storage.FolderModel
import com.a.server.domain.model.storage.StorageModel
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.flow.Flow
import java.io.File

interface StorageRepository {
    val storageState: Flow<StorageModel>

    fun createFolder(folderName: String): Flow<Either<String, String>>
    fun getFolders(): Flow<Either<String, List<FolderModel>>>
    fun getFolder(folderName: String): Flow<Either<String, FolderModel>>
    fun upsertFolders(folderModels: List<FolderModel>): Flow<Either<String, String>>
    fun deleteFolders(folderNames: List<String>): Flow<Either<String, String>>

    fun getFiles(folderName: String): Flow<Either<String, List<FileModel>>>
    fun getFile(filePath: String): Flow<Either<String, FileModel>>
    fun deleteFiles(folderName: String, fileNames: List<String>): Flow<Either<String, String>>
    fun downloadFile(folderName: String, fileName: String): Flow<Either<String, File>>
    fun uploadFile(folderName: String, fileName: String, byteReadChannel: ByteReadChannel?): Flow<Either<String, String>>
}
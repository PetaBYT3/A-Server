package com.a.server.data.local.server.controller

import com.a.server.data.local.server.request.DeleteFileRequest
import com.a.server.data.local.server.request.DownloadFileRequest
import com.a.server.data.local.server.request.UploadFileRequest
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.data.mapper.toByteReadChannel
import com.a.server.data.mapper.toJson
import com.a.server.domain.repository.StorageRepository
import io.ktor.http.ContentDisposition
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receive
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondFile
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Single

@Single
class StorageController(
    private val storageRepository: StorageRepository
): Controller {

    override fun registerRoutes(application: Application) {
        application.routing {
            route("/storage") {
                get("/download") {
                    val request = call.receive<DownloadFileRequest>()

                    storageRepository.downloadFile(
                        folderName = request.folderName,
                        fileName = request.fileName
                    ).first().onRight { file ->
                        call.response.header(
                            name = HttpHeaders.ContentDisposition,
                            value = ContentDisposition.Attachment.withParameter(
                                key = ContentDisposition.Parameters.FileName,
                                value = file.name
                            ).toString()
                        )
                        call.respondFile(file)
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.NotFound,
                            message = BasicResponse(
                                success = false,
                                message = message
                            )
                        )
                    }
                }

                post("/upload") {
                    val multipart = call.receiveMultipart()
                    val request = multipart.toJson<UploadFileRequest>()
                    val byteReadChannel = multipart.toByteReadChannel()

                    storageRepository.uploadFile(
                        folderName = request?.folderName ?: "",
                        fileName = request?.fileName ?: "",
                        byteReadChannel = byteReadChannel
                    ).first().onRight { message ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = BasicResponse(
                                success = true,
                                message = message

                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.BadRequest,
                            message = BasicResponse(
                                success = false,
                                message = message
                            )
                        )
                    }
                }

                post("/delete") {
                    val request = call.receive<DeleteFileRequest>()

                    storageRepository.deleteFiles(
                        folderName = request.folderName,
                        fileNames = request.files
                    ).first().onRight { message ->
                        call.respond(
                            status = HttpStatusCode.OK,
                            message = BasicResponse(
                                success = true,
                                message = message
                            )
                        )
                    }.onLeft { message ->
                        call.respond(
                            status = HttpStatusCode.NotFound,
                            message = BasicResponse(
                                success = false,
                                message = message
                            )
                        )
                    }
                }
            }
        }
    }

}
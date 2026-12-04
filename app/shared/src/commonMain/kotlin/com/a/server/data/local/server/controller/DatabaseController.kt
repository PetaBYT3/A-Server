package com.a.server.data.local.server.controller

import arrow.core.getOrElse
import com.a.server.data.local.server.request.DeleteDataRequest
import com.a.server.data.local.server.request.ExecuteDataRequest
import com.a.server.data.local.server.request.GetDataRequest
import com.a.server.data.local.server.request.UpsertDataRequest
import com.a.server.data.local.server.response.BasicResponse
import com.a.server.data.local.server.response.DataResponse
import com.a.server.data.mapper.toEntity
import com.a.server.data.mapper.toJsonObject
import com.a.server.data.mapper.toRowModel
import com.a.server.domain.repository.DatabaseRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Single

@Single
class DatabaseController(
    private val databaseRepository: DatabaseRepository
): Controller {

    override fun registerRoutes(application: Application) {
        application.routing {
            route("/database") {
                post("/get") {
                    val request = call.receive<GetDataRequest>()
                    val tableName = request.tableName

                    if (request.withRelation) {
                        databaseRepository.getRowsWithRelation(
                            tableName = tableName
                        ).first().onRight { mixedRowModels ->
                            call.respond(
                                status = HttpStatusCode.OK,
                                message = DataResponse(
                                    success = true,
                                    message = "Query Success",
                                    data = mixedRowModels.map { it.toJsonObject() }
                                )
                            )
                        }.onLeft { message ->
                            call.respond(
                                status = HttpStatusCode.NotFound,
                                message = DataResponse(
                                    success = false,
                                    message = message,
                                    data = emptyList()
                                )
                            )
                        }
                    } else {
                        databaseRepository.getTable(
                            name = tableName
                        ).first().onRight { tableCompleteModel ->
                            call.respond(
                                status = HttpStatusCode.OK,
                                message = DataResponse(
                                    success = true,
                                    message = "Query Success",
                                    data = tableCompleteModel.rows.map { it.toJsonObject() }
                                )
                            )
                        }.onLeft { message ->
                            call.respond(
                                status = HttpStatusCode.NotFound,
                                message = DataResponse(
                                    success = false,
                                    message = message,
                                    data = emptyList()
                                )
                            )
                        }
                    }
                }

                post("/upsert") {
                    val request = call.receive<UpsertDataRequest>()
                    val tableName = request.tableName

                    val tableWithFieldsEntity = databaseRepository.getTable(
                        name = tableName
                    ).first().getOrElse { message ->
                        call.respond(
                            status = HttpStatusCode.NotFound,
                            message = BasicResponse(
                                success = false,
                                message = message
                            )
                        )
                        return@post
                    }

                    databaseRepository.upsertRow(
                        tableName = tableName,
                        rows = request.data.map {
                            it.toRowModel(tableWithFieldsEntity.tableWithFields.toEntity())
                        }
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
                            status = HttpStatusCode.OK,
                            message = BasicResponse(
                                success = false,
                                message = message
                            )
                        )
                    }
                }

                post("/delete") {
                    val request = call.receive<DeleteDataRequest>()
                    val tableName = request.tableName

                    databaseRepository.deleteRow(
                        tableName = tableName,
                        columnName = request.columnName,
                        values = request.values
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

                post("/execute") {
                    val request = call.receive<ExecuteDataRequest>()

                    databaseRepository.executeSql(
                        query = request.query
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
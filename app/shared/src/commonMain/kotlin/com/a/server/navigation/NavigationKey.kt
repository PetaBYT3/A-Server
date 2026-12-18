package com.a.server.navigation

import androidx.navigation3.runtime.NavKey
import com.a.server.domain.model.documentation.Api
import kotlinx.serialization.Serializable

@Serializable
sealed interface NavigationKey: NavKey {

    //Dashboard
    @Serializable
    data object DashboardMain: NavigationKey


    //Authentication
    @Serializable
    data object AuthenticationList: NavigationKey

    @Serializable
    data class AuthenticationDetail(val authId: String): NavigationKey

    @Serializable
    data object AuthenticationDocs: NavigationKey


    //Database
    @Serializable
    data object TableListScreen: NavigationKey

    @Serializable
    data class TableDetailScreen(val tableName: String): NavigationKey

    @Serializable
    data object SchemaScreen: NavigationKey

    @Serializable
    data object DatabaseDocumentationScreen: NavigationKey

    @Serializable
    data object ExecuteSqlScreen: NavigationKey


    //Storage
    @Serializable
    data object FolderListScreen: NavigationKey

    @Serializable
    data class FileListScreen(val folderName: String): NavigationKey

    @Serializable
    data class FileDetailScreen(val filePath: String): NavigationKey


    //Documentation
    @Serializable
    data object ApiListScreen: NavigationKey

    @Serializable
    data class ApiDetailScreen(val api: Api): NavigationKey

}
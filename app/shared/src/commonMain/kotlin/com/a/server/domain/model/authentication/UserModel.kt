package com.a.server.domain.model.authentication

data class UserModel(
    val id: String,
    val email: String,
    val password: String,
    val createdAt: String
) {
    companion object {
        fun createInitial(): UserModel {
            return UserModel(
                id = "",
                email = "",
                password = "",
                createdAt = ""
            )
        }
    }
}

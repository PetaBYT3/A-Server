package com.a.server.domain.model.authentication

enum class TokenType(
    val duration: Long
) {
    SESSION(30L * 24 * 60 * 60 * 1000L),
    REFRESH(30L * 24 * 60 * 60 * 1000L),
    ACCESS(60 * 60 * 1000L),
}
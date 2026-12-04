package com.a.server.domain.model.sqlite

enum class Action(
    val raw: String
) {
    CASCADE("CASCADE"),
    RESTRICT("RESTRICT"),
    SET_NULL("SET NULL")
}
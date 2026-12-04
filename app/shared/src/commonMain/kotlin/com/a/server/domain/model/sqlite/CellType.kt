package com.a.server.domain.model.sqlite

sealed interface CellType {
    data class Raw(val cell: RawCellModel?): CellType
    data class Object(val cell: ObjectCellModel?): CellType
}
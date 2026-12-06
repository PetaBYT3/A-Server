package com.a.server.presentation.database.tablelist

import com.a.server.domain.model.sqlite.Action
import com.a.server.domain.model.sqlite.DataType
import com.a.server.domain.model.sqlite.TableWithFieldsModel

sealed interface TableListAction {
    data class SearchVisibility(val isVisible: Boolean): TableListAction
    data class SearchTextField(val newKey: String): TableListAction

    data object ShowUpsertTableDialog: TableListAction
    data object DismissUpsertTableDialog: TableListAction
    data class TableNameTextField(val newName: String): TableListAction
    data class FieldRoleToggle(val id: String): TableListAction
    data class FieldNameTextField(val id: String, val newName: String): TableListAction
    data class FieldTypeTextField(val id: String, val newType: DataType): TableListAction
    data class FieldTableReferenceTextField(val id: String, val tableWithFieldsModel: TableWithFieldsModel, val newTable: String): TableListAction
    data class FieldColumnReferenceTextField(val id: String, val newColumn: String): TableListAction
    data class FieldOnDeleteTextField(val id: String, val newAction: Action): TableListAction
    data class RemoveField(val id: String): TableListAction
    data object AddField: TableListAction
    data object UpsertTable: TableListAction

    data class ShowDeleteTableDialog(val tableWithFieldsModel: TableWithFieldsModel): TableListAction
    data object DismissDeleteTableDialog: TableListAction
    data object DeleteTable: TableListAction
}
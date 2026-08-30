package com.rest.server.domain.admin.dto.response;

import java.util.List;

public record AdminDatabaseSchemaResponse(
        List<Table> tables,
        List<ForeignKey> foreignKeys) {

    public record Table(
            String schema,
            String name,
            List<Column> columns) {
    }

    public record Column(
            String name,
            String dataType,
            boolean nullable,
            boolean primaryKey) {
    }

    public record ForeignKey(
            String name,
            String sourceTable,
            String sourceColumn,
            String targetTable,
            String targetColumn) {
    }
}

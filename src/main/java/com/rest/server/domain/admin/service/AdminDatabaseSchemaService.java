package com.rest.server.domain.admin.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.admin.dto.response.AdminDatabaseSchemaResponse;
import com.rest.server.domain.admin.dto.response.AdminDatabaseSchemaResponse.Column;
import com.rest.server.domain.admin.dto.response.AdminDatabaseSchemaResponse.ForeignKey;
import com.rest.server.domain.admin.dto.response.AdminDatabaseSchemaResponse.Table;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDatabaseSchemaService {

    private static final String TABLES_SQL = """
            select namespace.nspname as schema_name,
                   relation.relname as table_name,
                   attribute.attname as column_name,
                   format_type(attribute.atttypid, attribute.atttypmod) as data_type,
                   not attribute.attnotnull as nullable,
                   exists (
                       select 1
                       from pg_index table_index
                       where table_index.indrelid = relation.oid
                         and table_index.indisprimary
                         and attribute.attnum = any (table_index.indkey)
                   ) as primary_key
            from pg_class relation
            join pg_namespace namespace on namespace.oid = relation.relnamespace
            join pg_attribute attribute on attribute.attrelid = relation.oid
            where namespace.nspname = current_schema()
              and relation.relkind = 'r'
              and attribute.attnum > 0
              and not attribute.attisdropped
            order by relation.relname, attribute.attnum
            """;

    private static final String FOREIGN_KEYS_SQL = """
            select foreign_key.conname as constraint_name,
                   source_relation.relname as source_table,
                   source_attribute.attname as source_column,
                   target_relation.relname as target_table,
                   target_attribute.attname as target_column
            from pg_constraint foreign_key
            join pg_class source_relation on source_relation.oid = foreign_key.conrelid
            join pg_namespace source_namespace on source_namespace.oid = source_relation.relnamespace
            join pg_class target_relation on target_relation.oid = foreign_key.confrelid
            join pg_namespace target_namespace on target_namespace.oid = target_relation.relnamespace
            join lateral unnest(foreign_key.conkey) with ordinality as source_key(attribute_number, position)
                on true
            join lateral unnest(foreign_key.confkey) with ordinality as target_key(attribute_number, position)
                on target_key.position = source_key.position
            join pg_attribute source_attribute
                on source_attribute.attrelid = source_relation.oid
               and source_attribute.attnum = source_key.attribute_number
            join pg_attribute target_attribute
                on target_attribute.attrelid = target_relation.oid
               and target_attribute.attnum = target_key.attribute_number
            where foreign_key.contype = 'f'
              and source_namespace.nspname = current_schema()
              and target_namespace.nspname = current_schema()
            order by foreign_key.conname, source_key.position
            """;

    private final AdminAccessService adminAccessService;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public AdminDatabaseSchemaResponse getSchema(Long userId) {
        adminAccessService.requireAdmin(userId);

        Map<String, TableRows> tableRows = new LinkedHashMap<>();
        jdbcTemplate.query(TABLES_SQL, resultSet -> {
            String schema = resultSet.getString("schema_name");
            String name = resultSet.getString("table_name");
            String key = schema + "." + name;
            TableRows table = tableRows.computeIfAbsent(key, ignored -> new TableRows(schema, name));
            table.columns.add(new Column(
                    resultSet.getString("column_name"),
                    resultSet.getString("data_type"),
                    resultSet.getBoolean("nullable"),
                    resultSet.getBoolean("primary_key")));
        });

        List<ForeignKey> foreignKeys = jdbcTemplate.query(FOREIGN_KEYS_SQL, (resultSet, rowNumber) ->
                new ForeignKey(
                        resultSet.getString("constraint_name"),
                        resultSet.getString("source_table"),
                        resultSet.getString("source_column"),
                        resultSet.getString("target_table"),
                        resultSet.getString("target_column")));

        List<Table> tables = tableRows.values().stream()
                .map(table -> new Table(table.schema, table.name, List.copyOf(table.columns)))
                .toList();
        return new AdminDatabaseSchemaResponse(tables, foreignKeys);
    }

    private static class TableRows {

        private final String schema;
        private final String name;
        private final List<Column> columns = new ArrayList<>();

        private TableRows(String schema, String name) {
            this.schema = schema;
            this.name = name;
        }
    }
}

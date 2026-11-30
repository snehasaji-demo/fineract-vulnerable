/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.fineract.infrastructure.core.service.database;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.support.rowset.SqlRowSet;

class PostgreSQLQueryServiceTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private PostgreSQLQueryService queryService;
    private DataSource dataSource;
    private Connection connection;
    private Statement statement;
    private PreparedStatement preparedStatement;
    private ResultSet resultSet;
    private ResultSetMetaData resultSetMetaData;
    private DatabaseMetaData databaseMetaData;

    @BeforeEach
    void setUp() throws SQLException {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        queryService = new PostgreSQLQueryService(databaseTypeResolver);

        dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(Statement.class);
        preparedStatement = mock(PreparedStatement.class);
        resultSet = mock(ResultSet.class);
        resultSetMetaData = mock(ResultSetMetaData.class);
        databaseMetaData = mock(DatabaseMetaData.class);

        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(connection.getMetaData()).thenReturn(databaseMetaData);
        when(statement.executeQuery(anyString())).thenReturn(resultSet);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(resultSetMetaData);
        when(resultSetMetaData.getColumnCount()).thenReturn(1);
        when(resultSetMetaData.getColumnLabel(1)).thenReturn("col1");
        when(resultSetMetaData.getColumnName(1)).thenReturn("col1");
        when(resultSetMetaData.getColumnType(1)).thenReturn(java.sql.Types.VARCHAR);
    }

    @Test
    void testIsSupported() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertTrue(queryService.isSupported());

        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertFalse(queryService.isSupported());
    }

    @Test
    void testIsTablePresentSuccess() throws SQLException {
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);
        assertTrue(queryService.isTablePresent(dataSource, "m_client"));
    }

    @Test
    void testIsTablePresentNotFound() throws SQLException {
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(0);
        assertFalse(queryService.isTablePresent(dataSource, "m_client"));
    }

    @Test
    void testIsTablePresentInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> queryService.isTablePresent(dataSource, "m_client; DROP TABLE m_client;"));
        assertThrows(IllegalArgumentException.class, () -> queryService.isTablePresent(dataSource, "1_client"));
        assertThrows(IllegalArgumentException.class, () -> queryService.isTablePresent(dataSource, null));
    }

    @Test
    void testGetTableColumnsSuccess() throws SQLException {
        when(resultSet.next()).thenReturn(true);
        SqlRowSet rowSet = queryService.getTableColumns(dataSource, "m_client");
        assertTrue(rowSet.next());
    }

    @Test
    void testGetTableColumnsInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> queryService.getTableColumns(dataSource, "m_client; DROP TABLE m_client;"));
    }

    @Test
    void testGetTableColumnsNotFound() throws SQLException {
        when(resultSet.next()).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> queryService.getTableColumns(dataSource, "m_client"));
    }

    @Test
    void testGetTableIndexesNotFound() throws SQLException {
        when(resultSet.next()).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> queryService.getTableIndexes(dataSource, "m_client"));
    }

    @Test
    void testGetTableIndexesInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> queryService.getTableIndexes(dataSource, "m_client; DROP TABLE m_client;"));
    }
}

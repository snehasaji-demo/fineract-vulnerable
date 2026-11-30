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

class MySQLQueryServiceTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private MySQLQueryService queryService;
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
        queryService = new MySQLQueryService(databaseTypeResolver);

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
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertTrue(queryService.isSupported());

        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertFalse(queryService.isSupported());
    }

    @Test
    void testIsTablePresent() throws SQLException {
        when(resultSet.next()).thenReturn(true);
        assertTrue(queryService.isTablePresent(dataSource, "m_client"));

        when(resultSet.next()).thenReturn(false);
        assertFalse(queryService.isTablePresent(dataSource, "m_client"));
    }

    @Test
    void testGetTableColumnsSuccess() throws SQLException {
        when(resultSet.next()).thenReturn(true);
        SqlRowSet rowSet = queryService.getTableColumns(dataSource, "m_client");
        assertTrue(rowSet.next());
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
}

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.support.rowset.SqlRowSet;

public class PostgreSQLQueryServiceTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private PostgreSQLQueryService queryService;
    private DataSource dataSource;
    private Connection connection;
    private PreparedStatement preparedStatement;
    private Statement statement;
    private ResultSet resultSet;
    private ResultSetMetaData metaData;

    @BeforeEach
    public void setUp() throws SQLException {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        queryService = new PostgreSQLQueryService(databaseTypeResolver);

        dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        preparedStatement = mock(PreparedStatement.class);
        statement = mock(Statement.class);
        resultSet = mock(ResultSet.class);
        metaData = mock(ResultSetMetaData.class);

        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(connection.createStatement()).thenReturn(statement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(statement.executeQuery(anyString())).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(metaData);
        when(metaData.getColumnCount()).thenReturn(1);
    }

    @Test
    public void testIsSupported() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertTrue(queryService.isSupported());

        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertFalse(queryService.isSupported());
    }

    @Test
    public void testIsTablePresentTrue() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1, Integer.class)).thenReturn(1);
        when(resultSet.getInt(1)).thenReturn(1);

        assertTrue(queryService.isTablePresent(dataSource, "users"));
    }

    @Test
    public void testIsTablePresentFalse() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1, Integer.class)).thenReturn(0);
        when(resultSet.getInt(1)).thenReturn(0);

        assertFalse(queryService.isTablePresent(dataSource, "users"));
    }

    @Test
    public void testIsTablePresentInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> queryService.isTablePresent(dataSource, "users; DROP TABLE users;"));
    }

    @Test
    public void testGetTableColumnsSuccess() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(metaData.getColumnLabel(1)).thenReturn("column_name");

        SqlRowSet rowSet = queryService.getTableColumns(dataSource, "users");
        assertTrue(rowSet.next());
    }

    @Test
    public void testGetTableColumnsNotFound() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> queryService.getTableColumns(dataSource, "users"));
    }

    @Test
    public void testGetTableIndexesSuccess() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString(1)).thenReturn("idx_users_name");
        when(metaData.getColumnLabel(1)).thenReturn("indexname");

        List<IndexDetail> indexes = queryService.getTableIndexes(dataSource, "users");
        assertEquals(1, indexes.size());
        assertEquals("idx_users_name", indexes.get(0).getIndexName());
    }

    @Test
    public void testGetTableIndexesNotFound() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> queryService.getTableIndexes(dataSource, "users"));
    }
}

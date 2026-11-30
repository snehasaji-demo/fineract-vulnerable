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
import static org.mockito.ArgumentMatchers.anyString;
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
    private PostgreSQLQueryService service;
    private DataSource mockDataSource;
    private Connection mockConnection;
    private Statement mockStatement;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;
    private ResultSetMetaData mockMetaData;

    @BeforeEach
    public void setUp() throws SQLException {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        service = new PostgreSQLQueryService(databaseTypeResolver);

        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockStatement = mock(Statement.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        mockMetaData = mock(ResultSetMetaData.class);

        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(1);
    }

    @Test
    public void testIsSupported() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertTrue(service.isSupported());

        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertFalse(service.isSupported());
    }

    @Test
    public void testIsTablePresentTrue() throws SQLException {
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getObject(1, Integer.class)).thenReturn(1);
        when(mockResultSet.getInt(1)).thenReturn(1);
        when(mockResultSet.wasNull()).thenReturn(false);

        assertTrue(service.isTablePresent(mockDataSource, "test_table"));
    }

    @Test
    public void testIsTablePresentFalse() throws SQLException {
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getObject(1, Integer.class)).thenReturn(0);
        when(mockResultSet.getInt(1)).thenReturn(0);
        when(mockResultSet.wasNull()).thenReturn(false);

        assertFalse(service.isTablePresent(mockDataSource, "test_table"));
    }

    @Test
    public void testIsTablePresentInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> service.isTablePresent(mockDataSource, "invalid; name"));
    }

    @Test
    public void testGetTableColumnsSuccess() throws SQLException {
        when(mockResultSet.next()).thenReturn(true);
        SqlRowSet rowSet = service.getTableColumns(mockDataSource, "test_table");
        assertTrue(rowSet.next());
    }

    @Test
    public void testGetTableColumnsNotFound() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.getTableColumns(mockDataSource, "test_table"));
    }

    @Test
    public void testGetTableIndexesSuccess() throws SQLException {
        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getString(1)).thenReturn("idx_test");

        List<IndexDetail> indexes = service.getTableIndexes(mockDataSource, "test_table");
        assertEquals(1, indexes.size());
        assertEquals("idx_test", indexes.get(0).getIndexName());
    }

    @Test
    public void testGetTableIndexesNotFound() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.getTableIndexes(mockDataSource, "test_table"));
    }
}

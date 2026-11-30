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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.support.rowset.SqlRowSet;

public class DatabaseIndependentQueryServiceTest {

    private DatabaseQueryService mockQueryService;
    private DataSource mockDataSource;
    private Connection mockConnection;
    private DatabaseMetaData mockMetaData;

    @BeforeEach
    public void setUp() throws SQLException {
        mockQueryService = mock(DatabaseQueryService.class);
        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockMetaData = mock(DatabaseMetaData.class);

        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getURL()).thenReturn("jdbc:mockdb://localhost");
    }

    @Test
    public void testIsSupported() {
        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Collections.emptyList());
        assertTrue(service.isSupported());
    }

    @Test
    public void testIsTablePresent() {
        when(mockQueryService.isSupported()).thenReturn(true);
        when(mockQueryService.isTablePresent(mockDataSource, "test_table")).thenReturn(true);

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Arrays.asList(mockQueryService));
        assertTrue(service.isTablePresent(mockDataSource, "test_table"));
    }

    @Test
    public void testGetTableColumns() {
        SqlRowSet mockRowSet = mock(SqlRowSet.class);
        when(mockQueryService.isSupported()).thenReturn(true);
        when(mockQueryService.getTableColumns(mockDataSource, "test_table")).thenReturn(mockRowSet);

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Arrays.asList(mockQueryService));
        assertEquals(mockRowSet, service.getTableColumns(mockDataSource, "test_table"));
    }

    @Test
    public void testGetTableIndexes() {
        List<IndexDetail> mockIndexes = Arrays.asList(mock(IndexDetail.class));
        when(mockQueryService.isSupported()).thenReturn(true);
        when(mockQueryService.getTableIndexes(mockDataSource, "test_table")).thenReturn(mockIndexes);

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Arrays.asList(mockQueryService));
        assertEquals(mockIndexes, service.getTableIndexes(mockDataSource, "test_table"));
    }

    @Test
    public void testChooseThrowsWhenNoSupportedService() {
        when(mockQueryService.isSupported()).thenReturn(false);

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Arrays.asList(mockQueryService));
        assertThrows(IllegalStateException.class, () -> service.isTablePresent(mockDataSource, "test_table"));
    }

    @Test
    public void testChooseThrowsOnSqlException() throws SQLException {
        when(mockQueryService.isSupported()).thenReturn(false);
        when(mockDataSource.getConnection()).thenThrow(new SQLException("DB Error"));

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Arrays.asList(mockQueryService));
        assertThrows(RuntimeException.class, () -> service.isTablePresent(mockDataSource, "test_table"));
    }
}

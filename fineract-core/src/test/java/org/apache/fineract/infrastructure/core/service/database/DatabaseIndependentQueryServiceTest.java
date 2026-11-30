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

    private DatabaseQueryService mockService1;
    private DatabaseQueryService mockService2;
    private DataSource mockDataSource;
    private DatabaseIndependentQueryService independentQueryService;

    @BeforeEach
    public void setUp() {
        mockService1 = mock(DatabaseQueryService.class);
        mockService2 = mock(DatabaseQueryService.class);
        mockDataSource = mock(DataSource.class);

        independentQueryService = new DatabaseIndependentQueryService(Arrays.asList(mockService1, mockService2));
    }

    @Test
    public void testIsSupported() {
        assertTrue(independentQueryService.isSupported());
    }

    @Test
    public void testIsTablePresent() {
        when(mockService1.isSupported()).thenReturn(false);
        when(mockService2.isSupported()).thenReturn(true);
        when(mockService2.isTablePresent(mockDataSource, "users")).thenReturn(true);

        assertTrue(independentQueryService.isTablePresent(mockDataSource, "users"));
    }

    @Test
    public void testGetTableColumns() {
        when(mockService1.isSupported()).thenReturn(true);
        SqlRowSet mockRowSet = mock(SqlRowSet.class);
        when(mockService1.getTableColumns(mockDataSource, "users")).thenReturn(mockRowSet);

        assertEquals(mockRowSet, independentQueryService.getTableColumns(mockDataSource, "users"));
    }

    @Test
    public void testGetTableIndexes() {
        when(mockService1.isSupported()).thenReturn(true);
        List<IndexDetail> mockIndexes = Collections.emptyList();
        when(mockService1.getTableIndexes(mockDataSource, "users")).thenReturn(mockIndexes);

        assertEquals(mockIndexes, independentQueryService.getTableIndexes(mockDataSource, "users"));
    }

    @Test
    public void testNoSupportedServiceThrowsException() throws SQLException {
        when(mockService1.isSupported()).thenReturn(false);
        when(mockService2.isSupported()).thenReturn(false);

        Connection mockConnection = mock(Connection.class);
        DatabaseMetaData mockMetaData = mock(DatabaseMetaData.class);
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getURL()).thenReturn("jdbc:unsupported://localhost");

        assertThrows(IllegalStateException.class, () -> independentQueryService.isTablePresent(mockDataSource, "users"));
    }
}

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.support.rowset.SqlRowSet;

class DatabaseIndependentQueryServiceTest {

    @Test
    void testIsSupported() {
        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Collections.emptyList());
        assertTrue(service.isSupported());
    }

    @Test
    void testIsTablePresent() {
        DataSource dataSource = mock(DataSource.class);
        DatabaseQueryService mockSubService = mock(DatabaseQueryService.class);
        when(mockSubService.isSupported()).thenReturn(true);
        when(mockSubService.isTablePresent(dataSource, "test_table")).thenReturn(true);

        List<DatabaseQueryService> subServices = List.of(mockSubService);
        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(subServices);

        assertTrue(service.isTablePresent(dataSource, "test_table"));
    }

    @Test
    void testGetTableColumns() {
        DataSource dataSource = mock(DataSource.class);
        DatabaseQueryService mockSubService = mock(DatabaseQueryService.class);
        SqlRowSet mockRowSet = mock(SqlRowSet.class);
        when(mockSubService.isSupported()).thenReturn(true);
        when(mockSubService.getTableColumns(dataSource, "test_table")).thenReturn(mockRowSet);

        List<DatabaseQueryService> subServices = List.of(mockSubService);
        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(subServices);

        assertEquals(mockRowSet, service.getTableColumns(dataSource, "test_table"));
    }

    @Test
    void testGetTableIndexes() {
        DataSource dataSource = mock(DataSource.class);
        DatabaseQueryService mockSubService = mock(DatabaseQueryService.class);
        List<IndexDetail> mockIndexes = new ArrayList<>();
        when(mockSubService.isSupported()).thenReturn(true);
        when(mockSubService.getTableIndexes(dataSource, "test_table")).thenReturn(mockIndexes);

        List<DatabaseQueryService> subServices = List.of(mockSubService);
        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(subServices);

        assertEquals(mockIndexes, service.getTableIndexes(dataSource, "test_table"));
    }

    @Test
    void testChooseThrowsExceptionWhenNoSupportedService() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        DatabaseMetaData metaData = mock(DatabaseMetaData.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(metaData);
        when(metaData.getURL()).thenReturn("jdbc:unsupported://localhost");

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Collections.emptyList());

        assertThrows(IllegalStateException.class, () -> service.isTablePresent(dataSource, "test_table"));
    }

    @Test
    void testChooseThrowsRuntimeExceptionOnSqlException() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        when(dataSource.getConnection()).thenThrow(new SQLException("DB Error"));

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Collections.emptyList());

        assertThrows(RuntimeException.class, () -> service.isTablePresent(dataSource, "test_table"));
    }
}

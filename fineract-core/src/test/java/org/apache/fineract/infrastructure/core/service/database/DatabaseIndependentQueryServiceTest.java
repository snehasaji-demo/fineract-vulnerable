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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.support.rowset.SqlRowSet;

class DatabaseIndependentQueryServiceTest {

    @Test
    void testDelegation() {
        DataSource dataSource = mock(DataSource.class);
        DatabaseQueryService mockService = mock(DatabaseQueryService.class);
        when(mockService.isSupported()).thenReturn(true);

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(Collections.singletonList(mockService));

        // isSupported
        assertTrue(service.isSupported());

        // isTablePresent
        when(mockService.isTablePresent(dataSource, "test_table")).thenReturn(true);
        assertTrue(service.isTablePresent(dataSource, "test_table"));

        // getTableColumns
        SqlRowSet mockRowSet = mock(SqlRowSet.class);
        when(mockService.getTableColumns(dataSource, "test_table")).thenReturn(mockRowSet);
        assertEquals(mockRowSet, service.getTableColumns(dataSource, "test_table"));

        // getTableIndexes
        List<IndexDetail> mockIndexes = Collections.emptyList();
        when(mockService.getTableIndexes(dataSource, "test_table")).thenReturn(mockIndexes);
        assertEquals(mockIndexes, service.getTableIndexes(dataSource, "test_table"));
    }
}

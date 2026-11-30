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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DatabaseSpecificSQLGeneratorCoverageTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private DatabaseSpecificSQLGenerator generator;

    @BeforeEach
    void setUp() {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        generator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);
        
        FineractPlatformTenant tenant = mock(FineractPlatformTenant.class);
        when(tenant.getTimezoneId()).thenReturn("UTC");
        ThreadLocalContextUtil.setTenant(tenant);
    }

    @AfterEach
    void tearDown() {
        ThreadLocalContextUtil.clearTenant();
    }

    @Test
    void testCurrentTenantDateMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String sql = generator.currentTenantDate();
        org.junit.jupiter.api.Assertions.assertTrue(sql.startsWith("DATE('") && sql.endsWith("')"));
    }

    @Test
    void testCurrentTenantDatePostgreSQL() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String sql = generator.currentTenantDate();
        org.junit.jupiter.api.Assertions.assertTrue(sql.startsWith("DATE '") && sql.endsWith("'"));
    }

    @Test
    void testCurrentTenantDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(DatabaseType.POSTGRESQL);
        assertThrows(IllegalStateException.class, () -> generator.currentTenantDate());
    }

    @Test
    void testCurrentTenantDateTimeMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String sql = generator.currentTenantDateTime();
        org.junit.jupiter.api.Assertions.assertTrue(sql.startsWith("TIMESTAMP('") && sql.endsWith("')"));
    }

    @Test
    void testCurrentTenantDateTimePostgreSQL() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String sql = generator.currentTenantDateTime();
        org.junit.jupiter.api.Assertions.assertTrue(sql.startsWith("TIMESTAMP '") && sql.endsWith("'"));
    }

    @Test
    void testCurrentTenantDateTimeUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> generator.currentTenantDateTime());
    }

    @Test
    void testFormatValue() {
        assertEquals("'val'", generator.formatValue(JdbcJavaType.VARCHAR, "val"));
        assertEquals("'2023-01-01'", generator.formatValue(JdbcJavaType.DATE, "2023-01-01"));
        assertEquals("123", generator.formatValue(JdbcJavaType.INTEGER, "123"));
    }

    @Test
    void testGroupConcatMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("GROUP_CONCAT(col)", generator.groupConcat("col"));
    }

    @Test
    void testGroupConcatPostgreSQL() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("STRING_AGG(col::varchar, ',')", generator.groupConcat("col"));
    }

    @Test
    void testGroupConcatUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(DatabaseType.POSTGRESQL);
        assertThrows(IllegalStateException.class, () -> generator.groupConcat("col"));
    }

    @Test
    void testCalcFoundRowsMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", generator.calcFoundRows());
    }

    @Test
    void testCalcFoundRowsPostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", generator.calcFoundRows());
    }

    @Test
    void testCountLastExecutedQueryResultMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", generator.countLastExecutedQueryResult("SELECT * FROM t"));
    }

    @Test
    void testCountLastExecutedQueryResultPostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("SELECT COUNT(*) FROM (SELECT * FROM t) AS temp", generator.countLastExecutedQueryResult("SELECT * FROM t"));
    }
}

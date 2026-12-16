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
import org.apache.fineract.infrastructure.core.service.DateUtils;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DatabaseSpecificSQLGeneratorCoverageTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private DatabaseSpecificSQLGenerator sqlGenerator;

    @BeforeEach
    public void setUp() {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        sqlGenerator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);

        // Set up a tenant context for DateUtils
        FineractPlatformTenant tenant = new FineractPlatformTenant(1L, "default", "Default Tenant", "Asia/Kolkata", null);
        ThreadLocalContextUtil.setTenant(tenant);
    }

    @AfterEach
    public void tearDown() {
        ThreadLocalContextUtil.clearTenant();
    }

    @Test
    public void testFormatValue() {
        // String type
        assertEquals("'test'", sqlGenerator.formatValue(JdbcJavaType.VARCHAR, "test"));
        // Date type
        assertEquals("'2023-01-01'", sqlGenerator.formatValue(JdbcJavaType.DATE, "2023-01-01"));
        // Numeric type
        assertEquals("123", sqlGenerator.formatValue(JdbcJavaType.INTEGER, "123"));
    }

    @Test
    public void testGroupConcatMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);

        assertEquals("GROUP_CONCAT(name)", sqlGenerator.groupConcat("name"));
    }

    @Test
    public void testGroupConcatPostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);

        assertEquals("STRING_AGG(name::varchar, ',')", sqlGenerator.groupConcat("name"));
    }

    @Test
    public void testGroupConcatUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);

        assertThrows(IllegalStateException.class, () -> sqlGenerator.groupConcat("name"));
    }

    @Test
    public void testCalcFoundRowsMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", sqlGenerator.calcFoundRows());
    }

    @Test
    public void testCalcFoundRowsPostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", sqlGenerator.calcFoundRows());
    }

    @Test
    public void testCountLastExecutedQueryResultMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", sqlGenerator.countLastExecutedQueryResult("SELECT * FROM users"));
    }

    @Test
    public void testCountLastExecutedQueryResultPostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        String sql = "SELECT * FROM users LIMIT 10 OFFSET 5";
        assertEquals("SELECT COUNT(*) FROM (SELECT * FROM users) AS temp", sqlGenerator.countLastExecutedQueryResult(sql));
    }

    @Test
    public void testCurrentTenantDateMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);

        String expectedDate = DateUtils.getLocalDateOfTenant().format(DateUtils.DEFAULT_DATE_FORMATTER);
        assertEquals("DATE('" + expectedDate + "')", sqlGenerator.currentTenantDate());
    }

    @Test
    public void testCurrentTenantDatePostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);

        String expectedDate = DateUtils.getLocalDateOfTenant().format(DateUtils.DEFAULT_DATE_FORMATTER);
        assertEquals("DATE '" + expectedDate + "'", sqlGenerator.currentTenantDate());
    }

    @Test
    public void testCurrentTenantDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);

        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentTenantDate());
    }

    @Test
    public void testCurrentTenantDateTimeMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);

        String expectedDateTime = DateUtils.getLocalDateTimeOfSystem().format(DateUtils.DEFAULT_DATETIME_FORMATTER);
        assertEquals("TIMESTAMP('" + expectedDateTime + "')", sqlGenerator.currentTenantDateTime());
    }

    @Test
    public void testCurrentTenantDateTimePostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);

        String expectedDateTime = DateUtils.getLocalDateTimeOfSystem().format(DateUtils.DEFAULT_DATETIME_FORMATTER);
        assertEquals("TIMESTAMP '" + expectedDateTime + "'", sqlGenerator.currentTenantDateTime());
    }

    @Test
    public void testCurrentTenantDateTimeUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);

        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentTenantDateTime());
    }
}

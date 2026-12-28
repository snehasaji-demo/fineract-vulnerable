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

class DatabaseSpecificSQLGeneratorCoverageTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private DatabaseSpecificSQLGenerator sqlGenerator;

    @BeforeEach
    void setUp() {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        sqlGenerator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);

        FineractPlatformTenant tenant = mock(FineractPlatformTenant.class);
        when(tenant.getTimezoneId()).thenReturn("UTC");
        ThreadLocalContextUtil.setTenant(tenant);
    }

    @AfterEach
    void tearDown() {
        ThreadLocalContextUtil.clearTenant();
    }

    @Test
    void testFormatValue() {
        assertEquals("'abc'", sqlGenerator.formatValue(JdbcJavaType.VARCHAR, "abc"));
        assertEquals("123", sqlGenerator.formatValue(JdbcJavaType.INTEGER, "123"));
        assertEquals("'2023-01-01'", sqlGenerator.formatValue(JdbcJavaType.DATE, "2023-01-01"));
    }

    @Test
    void testGroupConcatMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("GROUP_CONCAT(name)", sqlGenerator.groupConcat("name"));
    }

    @Test
    void testGroupConcatPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("STRING_AGG(name::varchar, ',')", sqlGenerator.groupConcat("name"));
    }

    @Test
    void testGroupConcatUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.groupConcat("name"));
    }

    @Test
    void testCalcFoundRowsMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", sqlGenerator.calcFoundRows());
    }

    @Test
    void testCalcFoundRowsPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", sqlGenerator.calcFoundRows());
    }

    @Test
    void testCountLastExecutedQueryResultMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", sqlGenerator.countLastExecutedQueryResult("SELECT * FROM users"));
    }

    @Test
    void testCountLastExecutedQueryResultPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("SELECT COUNT(*) FROM (SELECT * FROM users) AS temp", sqlGenerator.countLastExecutedQueryResult("SELECT * FROM users"));
    }

    @Test
    void testCurrentTenantDateMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String expectedDate = DateUtils.getLocalDateOfTenant().format(DateUtils.DEFAULT_DATE_FORMATTER);
        assertEquals("DATE('" + expectedDate + "')", sqlGenerator.currentTenantDate());
    }

    @Test
    void testCurrentTenantDatePostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String expectedDate = DateUtils.getLocalDateOfTenant().format(DateUtils.DEFAULT_DATE_FORMATTER);
        assertEquals("DATE '" + expectedDate + "'", sqlGenerator.currentTenantDate());
    }

    @Test
    void testCurrentTenantDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentTenantDate());
    }

    @Test
    void testCurrentTenantDateTimeMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String expectedDateTime = DateUtils.getLocalDateTimeOfSystem().format(DateUtils.DEFAULT_DATETIME_FORMATTER);
        assertEquals("TIMESTAMP('" + expectedDateTime + "')", sqlGenerator.currentTenantDateTime());
    }

    @Test
    void testCurrentTenantDateTimePostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String expectedDateTime = DateUtils.getLocalDateTimeOfSystem().format(DateUtils.DEFAULT_DATETIME_FORMATTER);
        assertEquals("TIMESTAMP '" + expectedDateTime + "'", sqlGenerator.currentTenantDateTime());
    }

    @Test
    void testCurrentTenantDateTimeUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentTenantDateTime());
    }
}

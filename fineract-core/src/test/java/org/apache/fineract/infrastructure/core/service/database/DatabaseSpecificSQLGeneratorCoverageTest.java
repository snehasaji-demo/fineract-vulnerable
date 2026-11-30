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

import java.time.LocalDate;
import java.util.HashMap;
import org.apache.fineract.infrastructure.businessdate.domain.BusinessDateType;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DatabaseSpecificSQLGeneratorCoverageTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private DatabaseSpecificSQLGenerator generator;

    @BeforeEach
    public void setUp() {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        generator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);

        // Setup tenant and business date
        FineractPlatformTenant tenant = mock(FineractPlatformTenant.class);
        when(tenant.getTimezoneId()).thenReturn("UTC");
        ThreadLocalContextUtil.setTenant(tenant);

        HashMap<BusinessDateType, LocalDate> dates = new HashMap<>();
        dates.put(BusinessDateType.BUSINESS_DATE, LocalDate.of(2023, 10, 15));
        ThreadLocalContextUtil.setBusinessDates(dates);
    }

    @AfterEach
    public void tearDown() {
        ThreadLocalContextUtil.reset();
    }

    @Test
    public void testFormatValue() {
        assertEquals("'test'", generator.formatValue(JdbcJavaType.VARCHAR, "test"));
        assertEquals("123", generator.formatValue(JdbcJavaType.INTEGER, "123"));
    }

    @Test
    public void testGroupConcatMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("GROUP_CONCAT(col)", generator.groupConcat("col"));
    }

    @Test
    public void testGroupConcatPostgres() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("STRING_AGG(col::varchar, ',')", generator.groupConcat("col"));
    }

    @Test
    public void testGroupConcatUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> generator.groupConcat("col"));
    }

    @Test
    public void testCalcFoundRowsMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", generator.calcFoundRows());
    }

    @Test
    public void testCalcFoundRowsPostgres() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", generator.calcFoundRows());
    }

    @Test
    public void testCountLastExecutedQueryResultMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", generator.countLastExecutedQueryResult("SELECT * FROM test"));
    }

    @Test
    public void testCountLastExecutedQueryResultPostgres() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("SELECT COUNT(*) FROM (SELECT * FROM test) AS temp", generator.countLastExecutedQueryResult("SELECT * FROM test"));
    }

    @Test
    public void testCurrentBusinessDateMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("DATE('2023-10-15')", generator.currentBusinessDate());
    }

    @Test
    public void testCurrentBusinessDatePostgres() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("DATE '2023-10-15'", generator.currentBusinessDate());
    }

    @Test
    public void testCurrentBusinessDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> generator.currentBusinessDate());
    }

    @Test
    public void testCurrentTenantDateMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        // Since tenant timezone is UTC, LocalDate.now(ZoneId.of("UTC")) is used.
        // We can just assert that it returns a valid DATE format.
        String result = generator.currentTenantDate();
        org.junit.jupiter.api.Assertions.assertTrue(result.startsWith("DATE('") && result.endsWith("')"));
    }

    @Test
    public void testCurrentTenantDatePostgres() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String result = generator.currentTenantDate();
        org.junit.jupiter.api.Assertions.assertTrue(result.startsWith("DATE '") && result.endsWith("'"));
    }

    @Test
    public void testCurrentTenantDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> generator.currentTenantDate());
    }
}

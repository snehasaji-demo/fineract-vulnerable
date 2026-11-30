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
    private DatabaseSpecificSQLGenerator sqlGenerator;

    @BeforeEach
    public void setUp() {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        sqlGenerator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);

        // Setup ThreadLocal context for DateUtils
        FineractPlatformTenant tenant = mock(FineractPlatformTenant.class);
        when(tenant.getTimezoneId()).thenReturn("UTC");
        ThreadLocalContextUtil.setTenant(tenant);

        HashMap<BusinessDateType, LocalDate> businessDates = new HashMap<>();
        businessDates.put(BusinessDateType.BUSINESS_DATE, LocalDate.of(2023, 10, 15));
        ThreadLocalContextUtil.setBusinessDates(businessDates);
    }

    @AfterEach
    public void tearDown() {
        ThreadLocalContextUtil.reset();
    }

    @Test
    public void testFormatValue() {
        assertEquals("'test'", sqlGenerator.formatValue(JdbcJavaType.VARCHAR, "test"));
        assertEquals("123", sqlGenerator.formatValue(JdbcJavaType.INTEGER, "123"));
        assertEquals("'2023-10-15'", sqlGenerator.formatValue(JdbcJavaType.DATE, "2023-10-15"));
    }

    @Test
    public void testGroupConcatMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("GROUP_CONCAT(name)", sqlGenerator.groupConcat("name"));
    }

    @Test
    public void testGroupConcatPostgreSQL() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("STRING_AGG(name::varchar, ',')", sqlGenerator.groupConcat("name"));
    }

    @Test
    public void testGroupConcatUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(DatabaseType.MYSQL); // fallback or any
        assertThrows(IllegalStateException.class, () -> sqlGenerator.groupConcat("name"));
    }

    @Test
    public void testCalcFoundRows() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", sqlGenerator.calcFoundRows());

        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", sqlGenerator.calcFoundRows());
    }

    @Test
    public void testCountLastExecutedQueryResultMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", sqlGenerator.countLastExecutedQueryResult("SELECT * FROM users LIMIT 10"));
    }

    @Test
    public void testCountLastExecutedQueryResultPostgreSQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("SELECT COUNT(*) FROM (SELECT * FROM users) AS temp", sqlGenerator.countLastExecutedQueryResult("SELECT * FROM users LIMIT 10"));
    }

    @Test
    public void testCurrentBusinessDateMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("DATE('2023-10-15')", sqlGenerator.currentBusinessDate());
    }

    @Test
    public void testCurrentBusinessDatePostgreSQL() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("DATE '2023-10-15'", sqlGenerator.currentBusinessDate());
    }

    @Test
    public void testCurrentBusinessDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentBusinessDate());
    }

    @Test
    public void testCurrentTenantDateMySQL() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String expected = "DATE('" + LocalDate.now(java.time.ZoneOffset.UTC).toString() + "')";
        assertEquals(expected, sqlGenerator.currentTenantDate());
    }

    @Test
    public void testCurrentTenantDatePostgreSQL() {
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String expected = "DATE '" + LocalDate.now(java.time.ZoneOffset.UTC).toString() + "'";
        assertEquals(expected, sqlGenerator.currentTenantDate());
    }

    @Test
    public void testCurrentTenantDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentTenantDate());
    }
}

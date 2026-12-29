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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import com.zaxxer.hikari.HikariConfig;
import java.time.LocalDate;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DatabaseSpecificSQLGeneratorCoverageTest {

    private final DatabaseTypeResolver databaseTypeResolver = mock(DatabaseTypeResolver.class);
    private final DatabaseSpecificSQLGenerator generator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);

    @BeforeEach
    void setUp() {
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
        assertEquals("'test'", generator.formatValue(JdbcJavaType.VARCHAR, "test"));
        assertEquals("123", generator.formatValue(JdbcJavaType.INTEGER, "123"));
    }

    @Test
    void testGroupConcatMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("GROUP_CONCAT(col)", generator.groupConcat("col"));
    }

    @Test
    void testGroupConcatPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("STRING_AGG(col::varchar, ',')", generator.groupConcat("col"));
    }

    @Test
    void testGroupConcatUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> generator.groupConcat("col"));
    }

    @Test
    void testCalcFoundRowsMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", generator.calcFoundRows());
    }

    @Test
    void testCalcFoundRowsPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", generator.calcFoundRows());
    }

    @Test
    void testCountLastExecutedQueryResultMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", generator.countLastExecutedQueryResult("SELECT * FROM t"));
    }

    @Test
    void testCountLastExecutedQueryResultPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("SELECT COUNT(*) FROM (SELECT * FROM t) AS temp", generator.countLastExecutedQueryResult("SELECT * FROM t"));
    }

    @Test
    void testCurrentTenantDateMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String expected = "DATE('" + LocalDate.now(java.time.ZoneId.of("UTC")).toString() + "')";
        assertEquals(expected, generator.currentTenantDate());
    }

    @Test
    void testCurrentTenantDatePostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String expected = "DATE '" + LocalDate.now(java.time.ZoneId.of("UTC")).toString() + "'";
        assertEquals(expected, generator.currentTenantDate());
    }

    @Test
    void testCurrentTenantDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> generator.currentTenantDate());
    }

    @Test
    void testCurrentTenantDateTimeMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String expectedStart = "TIMESTAMP('";
        String actual = generator.currentTenantDateTime();
        assertEquals(true, actual.startsWith(expectedStart));
    }

    @Test
    void testCurrentTenantDateTimePostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String expectedStart = "TIMESTAMP '";
        String actual = generator.currentTenantDateTime();
        assertEquals(true, actual.startsWith(expectedStart));
    }

    @Test
    void testCurrentTenantDateTimeUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> generator.currentTenantDateTime());
    }

    @Test
    void testDatabaseTypeResolver() throws Exception {
        HikariConfig config = mock(HikariConfig.class);
        when(config.getDriverClassName()).thenReturn("org.mariadb.jdbc.Driver");

        DatabaseTypeResolver resolver = new DatabaseTypeResolver(config);
        resolver.afterPropertiesSet();

        assertEquals(DatabaseType.MYSQL, resolver.databaseType());
        assertTrue(resolver.isMySQL());
        assertFalse(resolver.isPostgreSQL());
    }

    @Test
    void testDatabaseIndependentQueryService() throws Exception {
        DatabaseQueryService subService = mock(DatabaseQueryService.class);
        when(subService.isSupported()).thenReturn(true);

        DatabaseIndependentQueryService service = new DatabaseIndependentQueryService(java.util.List.of(subService));

        javax.sql.DataSource ds = mock(javax.sql.DataSource.class);
        service.isTablePresent(ds, "test");
        service.getTableColumns(ds, "test");
        service.getTableIndexes(ds, "test");

        verify(subService).isTablePresent(ds, "test");
        verify(subService).getTableColumns(ds, "test");
        verify(subService).getTableIndexes(ds, "test");
    }
}

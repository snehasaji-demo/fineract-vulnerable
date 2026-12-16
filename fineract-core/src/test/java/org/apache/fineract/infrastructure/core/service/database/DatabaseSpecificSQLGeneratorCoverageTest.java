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

import com.zaxxer.hikari.HikariConfig;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import javax.sql.DataSource;
import org.apache.fineract.infrastructure.businessdate.domain.BusinessDateType;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DatabaseSpecificSQLGeneratorCoverageTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private DatabaseSpecificSQLGenerator sqlGenerator;
    private String expectedDateStr;

    @BeforeEach
    public void setUp() {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        sqlGenerator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);

        FineractPlatformTenant tenant = mock(FineractPlatformTenant.class);
        when(tenant.getTimezoneId()).thenReturn("UTC");
        ThreadLocalContextUtil.setTenant(tenant);

        HashMap<BusinessDateType, LocalDate> dates = new HashMap<>();
        dates.put(BusinessDateType.BUSINESS_DATE, LocalDate.of(2023, 10, 15));
        ThreadLocalContextUtil.setBusinessDates(dates);

        expectedDateStr = LocalDate.now(java.time.ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    @AfterEach
    public void tearDown() {
        ThreadLocalContextUtil.reset();
    }

    @Test
    public void testCurrentTenantDateMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = sqlGenerator.currentTenantDate();
        assertEquals("DATE('" + expectedDateStr + "')", result);
    }

    @Test
    public void testCurrentTenantDatePostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String result = sqlGenerator.currentTenantDate();
        assertEquals("DATE '" + expectedDateStr + "'", result);
    }

    @Test
    public void testCurrentTenantDateUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(DatabaseType.POSTGRESQL);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentTenantDate());
    }

    @Test
    public void testCurrentTenantDateTimeMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = sqlGenerator.currentTenantDateTime();
        org.assertj.core.api.Assertions.assertThat(result).startsWith("TIMESTAMP('").endsWith("')");
    }

    @Test
    public void testCurrentTenantDateTimePostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String result = sqlGenerator.currentTenantDateTime();
        org.assertj.core.api.Assertions.assertThat(result).startsWith("TIMESTAMP '");
    }

    @Test
    public void testCurrentTenantDateTimeUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(DatabaseType.POSTGRESQL);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.currentTenantDateTime());
    }

    @Test
    public void testFormatValue() {
        String resultString = sqlGenerator.formatValue(JdbcJavaType.VARCHAR, "test");
        assertEquals("'test'", resultString);

        String resultInt = sqlGenerator.formatValue(JdbcJavaType.INTEGER, "123");
        assertEquals("123", resultInt);
    }

    @Test
    public void testGroupConcatMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = sqlGenerator.groupConcat("col");
        assertEquals("GROUP_CONCAT(col)", result);
    }

    @Test
    public void testGroupConcatPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String result = sqlGenerator.groupConcat("col");
        assertEquals("STRING_AGG(col::varchar, ',')", result);
    }

    @Test
    public void testGroupConcatUnsupported() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        when(databaseTypeResolver.databaseType()).thenReturn(DatabaseType.POSTGRESQL);
        assertThrows(IllegalStateException.class, () -> sqlGenerator.groupConcat("col"));
    }

    @Test
    public void testCalcFoundRowsMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", sqlGenerator.calcFoundRows());
    }

    @Test
    public void testCalcFoundRowsPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", sqlGenerator.calcFoundRows());
    }

    @Test
    public void testCountLastExecutedQueryResultMySql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", sqlGenerator.countLastExecutedQueryResult("SELECT * FROM test"));
    }

    @Test
    public void testCountLastExecutedQueryResultPostgreSql() {
        when(databaseTypeResolver.isMySQL()).thenReturn(false);
        String sql = "SELECT * FROM test";
        String result = sqlGenerator.countLastExecutedQueryResult(sql);
        assertEquals("SELECT COUNT(*) FROM (" + sql + ") AS temp", result);
    }

    // DatabaseTypeResolver Tests
    @Test
    public void testPostgreSqlDriver() throws Exception {
        HikariConfig config = mock(HikariConfig.class);
        when(config.getDriverClassName()).thenReturn("org.postgresql.Driver");

        DatabaseTypeResolver resolver = new DatabaseTypeResolver(config);
        resolver.afterPropertiesSet();

        assertEquals(DatabaseType.POSTGRESQL, resolver.databaseType());
        assertTrue(resolver.isPostgreSQL());
        assertFalse(resolver.isMySQL());
    }

    @Test
    public void testMySqlDriver() throws Exception {
        HikariConfig config = mock(HikariConfig.class);
        when(config.getDriverClassName()).thenReturn("com.mysql.cj.jdbc.Driver");

        DatabaseTypeResolver resolver = new DatabaseTypeResolver(config);
        resolver.afterPropertiesSet();

        assertEquals(DatabaseType.MYSQL, resolver.databaseType());
        assertFalse(resolver.isPostgreSQL());
        assertTrue(resolver.isMySQL());
    }

    @Test
    public void testUnsupportedDriver() {
        HikariConfig config = mock(HikariConfig.class);
        when(config.getDriverClassName()).thenReturn("org.h2.Driver");

        DatabaseTypeResolver resolver = new DatabaseTypeResolver(config);
        assertThrows(IllegalArgumentException.class, () -> resolver.afterPropertiesSet());
    }

    // RoutingDataSource Tests
    @Test
    public void testRoutingDataSource() throws Exception {
        RoutingDataSource routingDataSource = new RoutingDataSource();
        RoutingDataSourceServiceFactory factory = mock(RoutingDataSourceServiceFactory.class);
        RoutingDataSourceService service = mock(RoutingDataSourceService.class);
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);

        when(factory.determineDataSourceService()).thenReturn(service);
        when(service.retrieveDataSource()).thenReturn(dataSource);
        when(dataSource.getConnection()).thenReturn(connection);
        when(dataSource.getConnection("user", "pass")).thenReturn(connection);

        java.lang.reflect.Field field = RoutingDataSource.class.getDeclaredField("dataSourceServiceFactory");
        field.setAccessible(true);
        field.set(routingDataSource, factory);

        assertEquals(dataSource, routingDataSource.determineTargetDataSource());
        assertEquals(connection, routingDataSource.getConnection());
        assertEquals(connection, routingDataSource.getConnection("user", "pass"));
    }
}

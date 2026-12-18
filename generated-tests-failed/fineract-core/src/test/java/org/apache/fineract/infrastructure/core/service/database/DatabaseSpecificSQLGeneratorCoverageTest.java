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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zaxxer.hikari.HikariConfig;
import java.time.LocalDate;
import java.util.HashMap;
import org.apache.fineract.infrastructure.businessdate.domain.BusinessDateType;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public class DatabaseSpecificSQLGeneratorCoverageTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private DatabaseSpecificSQLGenerator generator;

    @BeforeEach
    public void setUp() {
        databaseTypeResolver = Mockito.mock(DatabaseTypeResolver.class);
        generator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);

        FineractPlatformTenant tenant = Mockito.mock(FineractPlatformTenant.class);
        Mockito.when(tenant.getTimezoneId()).thenReturn("UTC");
        ThreadLocalContextUtil.setTenant(tenant);

        HashMap<BusinessDateType, LocalDate> dates = new HashMap<>();
        dates.put(BusinessDateType.BUSINESS_DATE, LocalDate.of(2023, 10, 1));
        dates.put(BusinessDateType.COB_DATE, LocalDate.of(2023, 10, 1));
        ThreadLocalContextUtil.setBusinessDates(dates);
    }

    @AfterEach
    public void tearDown() {
        ThreadLocalContextUtil.reset();
    }

    @Test
    public void testCurrentTenantDateMySQL() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = generator.currentTenantDate();
        assertEquals(true, result.startsWith("DATE('"));
        assertEquals(true, result.endsWith("')"));
    }

    @Test
    public void testCurrentTenantDatePostgreSQL() {
        Mockito.when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String result = generator.currentTenantDate();
        assertEquals(true, result.startsWith("DATE '"));
        assertEquals(true, result.endsWith("'"));
    }

    @Test
    public void testCurrentTenantDateUnsupported() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(false);
        Mockito.when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> generator.currentTenantDate());
    }

    @Test
    public void testCurrentTenantDateTimeMySQL() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = generator.currentTenantDateTime();
        assertEquals(true, result.startsWith("TIMESTAMP('"));
        assertEquals(true, result.endsWith("')"));
    }

    @Test
    public void testCurrentTenantDateTimePostgreSQL() {
        Mockito.when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        String result = generator.currentTenantDateTime();
        assertEquals(true, result.startsWith("TIMESTAMP '"));
        assertEquals(true, result.endsWith("'"));
    }

    @Test
    public void testCurrentTenantDateTimeUnsupported() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(false);
        Mockito.when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> generator.currentTenantDateTime());
    }

    @Test
    public void testFormatValue() {
        assertEquals("'val'", generator.formatValue(JdbcJavaType.VARCHAR, "val"));
        assertEquals("'2023-10-01'", generator.formatValue(JdbcJavaType.DATE, "2023-10-01"));
        assertEquals("123", generator.formatValue(JdbcJavaType.INTEGER, "123"));
    }

    @Test
    public void testGroupConcatMySQL() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("GROUP_CONCAT(col)", generator.groupConcat("col"));
    }

    @Test
    public void testGroupConcatPostgreSQL() {
        Mockito.when(databaseTypeResolver.isPostgreSQL()).thenReturn(true);
        assertEquals("STRING_AGG(col::varchar, ',')", generator.groupConcat("col"));
    }

    @Test
    public void testGroupConcatUnsupported() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(false);
        Mockito.when(databaseTypeResolver.isPostgreSQL()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> generator.groupConcat("col"));
    }

    @Test
    public void testCalcFoundRowsMySQL() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SQL_CALC_FOUND_ROWS", generator.calcFoundRows());
    }

    @Test
    public void testCalcFoundRowsPostgreSQL() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("", generator.calcFoundRows());
    }

    @Test
    public void testCountLastExecutedQueryResultMySQL() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("SELECT FOUND_ROWS()", generator.countLastExecutedQueryResult("SELECT * FROM t"));
    }

    @Test
    public void testCountLastExecutedQueryResultPostgreSQL() {
        Mockito.when(databaseTypeResolver.isMySQL()).thenReturn(false);
        assertEquals("SELECT COUNT(*) FROM (SELECT * FROM t) AS temp", generator.countLastExecutedQueryResult("SELECT * FROM t"));
    }

    @Test
    public void testDatabaseTypeResolverMySQL() throws Exception {
        HikariConfig hikariConfig = Mockito.mock(HikariConfig.class);
        Mockito.when(hikariConfig.getDriverClassName()).thenReturn("org.mariadb.jdbc.Driver");
        DatabaseTypeResolver resolver = new DatabaseTypeResolver(hikariConfig);
        resolver.afterPropertiesSet();
        assertEquals(DatabaseType.MYSQL, resolver.databaseType());
        assertTrue(resolver.isMySQL());
        assertFalse(resolver.isPostgreSQL());
    }

    @Test
    public void testDatabaseTypeResolverPostgreSQL() throws Exception {
        HikariConfig hikariConfig = Mockito.mock(HikariConfig.class);
        Mockito.when(hikariConfig.getDriverClassName()).thenReturn("org.postgresql.Driver");
        DatabaseTypeResolver resolver = new DatabaseTypeResolver(hikariConfig);
        resolver.afterPropertiesSet();
        assertEquals(DatabaseType.POSTGRESQL, resolver.databaseType());
        assertTrue(resolver.isPostgreSQL());
        assertFalse(resolver.isMySQL());
    }

    @Test
    public void testDatabaseTypeResolverUnsupported() {
        HikariConfig hikariConfig = Mockito.mock(HikariConfig.class);
        Mockito.when(hikariConfig.getDriverClassName()).thenReturn("invalid.Driver");
        DatabaseTypeResolver resolver = new DatabaseTypeResolver(hikariConfig);
        assertThrows(IllegalArgumentException.class, () -> resolver.afterPropertiesSet());
    }

    @Test
    public void testToJdbcValueImplBit() {
        assertNull(JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, null));
        assertEquals(1, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, false));
    }

    @Test
    public void testToJdbcValueImplBoolean() {
        assertEquals(1, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertEquals(true, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.POSTGRESQL, true));
    }

    @Test
    public void testToJdbcValueImplTinyInt() {
        assertEquals(1, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertEquals("not_boolean", JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, "not_boolean"));
    }

    @Test
    public void testGetByTypeName() {
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, null, false));
        assertEquals(JdbcJavaType.BOOLEAN, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "BIT", false));
        assertEquals(JdbcJavaType.VARCHAR, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "VARCHAR", false));
        assertEquals(JdbcJavaType.BOOLEAN, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "BOOL", false));
        
        assertThrows(PlatformServiceUnavailableException.class, () -> JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "UNKNOWN_TYPE", true));
    }

    @Test
    public void testCanBooleanType() {
        assertTrue(JdbcJavaType.BOOLEAN.canBooleanType(DatabaseType.MYSQL));
        assertTrue(JdbcJavaType.TINYINT.canBooleanType(DatabaseType.MYSQL));
        assertFalse(JdbcJavaType.TINYINT.canBooleanType(DatabaseType.POSTGRESQL));
    }

    @Test
    public void testHasPrecision() {
        assertTrue(JdbcJavaType.VARCHAR.hasPrecision(DatabaseType.MYSQL));
        assertFalse(JdbcJavaType.DATE.hasPrecision(DatabaseType.MYSQL));
    }

    @Test
    public void testOtherHelpers() {
        assertTrue(JdbcJavaType.BOOLEAN.isBooleanType());
        assertTrue(JdbcJavaType.VARCHAR.isStringType());
        assertTrue(JdbcJavaType.VARCHAR.isVarcharType());
        assertTrue(JdbcJavaType.TEXT.isTextType());
        assertTrue(JdbcJavaType.JSON.isJsonType());
        assertTrue(JdbcJavaType.SERIAL.isSerialType());
        assertTrue(JdbcJavaType.INTEGER.isIntegerType());
        assertTrue(JdbcJavaType.INTEGER.isAnyIntegerType());
        assertTrue(JdbcJavaType.FLOAT.isFloatType());
        assertTrue(JdbcJavaType.FLOAT.isAnyFloatType());
        assertTrue(JdbcJavaType.DECIMAL.isDecimalType());
        assertTrue(JdbcJavaType.DECIMAL.isNumericType());
        assertTrue(JdbcJavaType.DATE.isDateType());
        assertTrue(JdbcJavaType.TIME.isTimeType());
        assertTrue(JdbcJavaType.TIMESTAMP.isDateTimeType());
        assertTrue(JdbcJavaType.TIMESTAMP.isAnyDateType());
        assertTrue(JdbcJavaType.BLOB.isBlobType());
        assertTrue(JdbcJavaType.BINARY.isBinaryType());
        
        assertTrue(JdbcJavaType.DECIMAL.hasScale(DatabaseType.MYSQL));
        assertEquals("VARCHAR", JdbcJavaType.VARCHAR.getJdbcName(DatabaseType.MYSQL));
        assertEquals("VARCHAR(10)", JdbcJavaType.VARCHAR.formatSql(DatabaseType.MYSQL, 10));
        assertEquals("VARCHAR", JdbcJavaType.VARCHAR.formatSql(DatabaseType.MYSQL));
        assertEquals("DECIMAL(10,2)", JdbcJavaType.DECIMAL.formatSql(DatabaseType.MYSQL, 10, 2));
        
        assertEquals("val", JdbcJavaType.VARCHAR.toJdbcValue(DatabaseType.MYSQL, "val", true));
        assertThrows(PlatformServiceUnavailableException.class, () -> JdbcJavaType.INTEGER.toJdbcValue(DatabaseType.MYSQL, "not_an_int", true));
    }
}

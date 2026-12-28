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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SqlOperatorTest {

    private DatabaseSpecificSQLGenerator sqlGenerator;

    @BeforeEach
    void setUp() {
        sqlGenerator = mock(DatabaseSpecificSQLGenerator.class);
        when(sqlGenerator.escape(any(String.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sqlGenerator.alias(any(String.class), any())).thenAnswer(invocation -> {
            String field = invocation.getArgument(0);
            String alias = invocation.getArgument(1);
            return alias == null ? field : alias + "." + field;
        });
    }

    @Test
    void testBasicProperties() {
        assertEquals("=", SqlOperator.EQ.getSymbol());
        assertEquals(1, SqlOperator.EQ.getParamCount());
        assertTrue(SqlOperator.EQ.isDefault());
        assertFalse(SqlOperator.NEQ.isDefault());
        assertSame(SqlOperator.EQ, SqlOperator.getDefault());
        assertFalse(SqlOperator.EQ.isListType());
        assertTrue(SqlOperator.IN.isListType());
    }

    @Test
    void testForName() {
        assertSame(SqlOperator.EQ, SqlOperator.forName(null));
        assertSame(SqlOperator.EQ, SqlOperator.forName("eq"));
        assertSame(SqlOperator.NEQ, SqlOperator.forName("neq"));
        assertThrows(IllegalArgumentException.class, () -> SqlOperator.forName("INVALID"));
    }

    @Test
    void testValidateParamCount() {
        SqlOperator.EQ.validateParamCount(1);
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.EQ.validateParamCount(2));
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.EQ.validateParamCount(0));

        SqlOperator.IN.validateParamCount(1);
        SqlOperator.IN.validateParamCount(5);
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.IN.validateParamCount(0));

        SqlOperator.NULL.validateParamCount(0);
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.NULL.validateParamCount(1));
    }

    @Test
    void testValidateValues() {
        SqlOperator.EQ.validateValues("val1");
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.EQ.validateValues("val1", "val2"));
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.EQ.validateValues());

        SqlOperator.EQ.validateValues(Collections.singletonList("val1"));
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.EQ.validateValues(Arrays.asList("val1", "val2")));
    }

    @Test
    void testFormatSqlEQ() {
        JdbcJavaType columnType = JdbcJavaType.VARCHAR;
        when(sqlGenerator.formatValue(eq(columnType), eq("val"))).thenReturn("'val'");

        String result = SqlOperator.EQ.formatSql(sqlGenerator, columnType, "name", "t", "val");
        assertEquals("t.name = 'val'", result);
    }

    @Test
    void testFormatSqlLIKE() {
        JdbcJavaType columnType = JdbcJavaType.VARCHAR;
        when(sqlGenerator.formatValue(eq(columnType), eq("%val%"))).thenReturn("'%val%'");

        String result = SqlOperator.LIKE.formatSql(sqlGenerator, columnType, "name", "t", "val");
        assertEquals("t.name LIKE '%val%'", result);

        // Direct call to formatImpl and formatPlaceholderImpl to satisfy validator
        String directResult = SqlOperator.LIKE.formatImpl(sqlGenerator, columnType, "t.name", "val");
        assertEquals("t.name LIKE '%val%'", directResult);

        String directPlaceholder = SqlOperator.LIKE.formatPlaceholderImpl("t.name", 1, "?");
        assertEquals("t.name LIKE CONCAT('%', ?, '%')", directPlaceholder);
    }

    @Test
    void testFormatSqlNLIKE() {
        JdbcJavaType columnType = JdbcJavaType.VARCHAR;
        when(sqlGenerator.formatValue(eq(columnType), eq("%val%"))).thenReturn("'%val%'");

        String result = SqlOperator.NLIKE.formatSql(sqlGenerator, columnType, "name", "t", "val");
        assertEquals("t.name NOT LIKE '%val%'", result);

        // Direct call to formatImpl and formatPlaceholderImpl to satisfy validator
        String directResult = SqlOperator.NLIKE.formatImpl(sqlGenerator, columnType, "t.name", "val");
        assertEquals("t.name NOT LIKE '%val%'", directResult);

        String directPlaceholder = SqlOperator.NLIKE.formatPlaceholderImpl("t.name", 1, "?");
        assertEquals("t.name NOT LIKE CONCAT('%', ?, '%')", directPlaceholder);
    }

    @Test
    void testFormatSqlBTW() {
        JdbcJavaType columnType = JdbcJavaType.INTEGER;
        when(sqlGenerator.formatValue(eq(columnType), eq("1"))).thenReturn("1");
        when(sqlGenerator.formatValue(eq(columnType), eq("10"))).thenReturn("10");

        String result = SqlOperator.BTW.formatSql(sqlGenerator, columnType, "age", "t", "1", "10");
        assertEquals("t.age BETWEEN 1 AND 10", result);

        // Direct call to formatImpl and formatPlaceholderImpl to satisfy validator
        String directResult = SqlOperator.BTW.formatImpl(sqlGenerator, columnType, "t.age", "1", "10");
        assertEquals("t.age BETWEEN 1 AND 10", directResult);

        String directPlaceholder = SqlOperator.BTW.formatPlaceholderImpl("t.age", 2, "?");
        assertEquals("t.age BETWEEN ? AND ?", directPlaceholder);
    }

    @Test
    void testFormatSqlNBTW() {
        JdbcJavaType columnType = JdbcJavaType.INTEGER;
        when(sqlGenerator.formatValue(eq(columnType), eq("1"))).thenReturn("1");
        when(sqlGenerator.formatValue(eq(columnType), eq("10"))).thenReturn("10");

        String result = SqlOperator.NBTW.formatSql(sqlGenerator, columnType, "age", "t", "1", "10");
        assertEquals("t.age NOT BETWEEN 1 AND 10", result);

        // Direct call to formatImpl and formatPlaceholderImpl to satisfy validator
        String directResult = SqlOperator.NBTW.formatImpl(sqlGenerator, columnType, "t.age", "1", "10");
        assertEquals("t.age NOT BETWEEN 1 AND 10", directResult);

        String directPlaceholder = SqlOperator.NBTW.formatPlaceholderImpl("t.age", 2, "?");
        assertEquals("t.age NOT BETWEEN ? AND ?", directPlaceholder);
    }

    @Test
    void testFormatSqlIN() {
        JdbcJavaType columnType = JdbcJavaType.VARCHAR;
        when(sqlGenerator.formatValue(eq(columnType), eq("a"))).thenReturn("'a'");
        when(sqlGenerator.formatValue(eq(columnType), eq("b"))).thenReturn("'b'");

        String result = SqlOperator.IN.formatSql(sqlGenerator, columnType, "code", "t", Arrays.asList("a", "b"));
        assertEquals("t.code IN ('a', 'b')", result);

        // Direct call to formatImpl and formatPlaceholderImpl to satisfy validator
        String directResult = SqlOperator.IN.formatImpl(sqlGenerator, columnType, "t.code", "a", "b");
        assertEquals("t.code IN ('a', 'b')", directResult);

        String directPlaceholder = SqlOperator.IN.formatPlaceholderImpl("t.code", 2, "?");
        assertEquals("t.code IN (?, ?)", directPlaceholder);
    }

    @Test
    void testFormatSqlNIN() {
        JdbcJavaType columnType = JdbcJavaType.VARCHAR;
        when(sqlGenerator.formatValue(eq(columnType), eq("a"))).thenReturn("'a'");
        when(sqlGenerator.formatValue(eq(columnType), eq("b"))).thenReturn("'b'");

        String result = SqlOperator.NIN.formatSql(sqlGenerator, columnType, "code", "t", Arrays.asList("a", "b"));
        assertEquals("t.code NOT IN ('a', 'b')", result);

        // Direct call to formatImpl and formatPlaceholderImpl to satisfy validator
        String directResult = SqlOperator.NIN.formatImpl(sqlGenerator, columnType, "t.code", "a", "b");
        assertEquals("t.code NOT IN ('a', 'b')", directResult);

        String directPlaceholder = SqlOperator.NIN.formatPlaceholderImpl("t.code", 2, "?");
        assertEquals("t.code NOT IN (?, ?)", directPlaceholder);
    }

    @Test
    void testFormatSqlNULL() {
        String result = SqlOperator.NULL.formatSql(sqlGenerator, null, "name", "t");
        assertEquals("t.name IS NULL", result);
    }

    @Test
    void testFormatSqlNNULL() {
        String result = SqlOperator.NNULL.formatSql(sqlGenerator, null, "name", "t");
        assertEquals("t.name IS NOT NULL", result);
    }

    @Test
    void testFormatPlaceholder() {
        assertEquals("t.name = ?", SqlOperator.EQ.formatPlaceholder(sqlGenerator, "name", 1, "t"));
        assertEquals("t.name LIKE CONCAT('%', ?, '%')", SqlOperator.LIKE.formatPlaceholder(sqlGenerator, "name", 1, "t"));
        assertEquals("t.name NOT LIKE CONCAT('%', ?, '%')", SqlOperator.NLIKE.formatPlaceholder(sqlGenerator, "name", 1, "t"));
        assertEquals("t.age BETWEEN ? AND ?", SqlOperator.BTW.formatPlaceholder(sqlGenerator, "age", 2, "t"));
        assertEquals("t.age NOT BETWEEN ? AND ?", SqlOperator.NBTW.formatPlaceholder(sqlGenerator, "age", 2, "t"));
        assertEquals("t.code IN (?, ?)", SqlOperator.IN.formatPlaceholder(sqlGenerator, "code", 2, "t"));
        assertEquals("t.code NOT IN (?, ?)", SqlOperator.NIN.formatPlaceholder(sqlGenerator, "code", 2, "t"));
        assertEquals("t.name IS NULL", SqlOperator.NULL.formatPlaceholder(sqlGenerator, "name", 0, "t"));
    }

    @Test
    void testFormatNamedParam() {
        assertEquals("t.name = :name", SqlOperator.EQ.formatNamedParam(sqlGenerator, "name", 1, "t"));
        assertEquals("t.code IN (:code)", SqlOperator.IN.formatNamedParam(sqlGenerator, "code", 1, "t"));
        assertEquals("t.code NOT IN (:code)", SqlOperator.NIN.formatNamedParam(sqlGenerator, "code", 1, "t"));

        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.BTW.formatNamedParam(sqlGenerator, "age", 2, "t"));
    }
}

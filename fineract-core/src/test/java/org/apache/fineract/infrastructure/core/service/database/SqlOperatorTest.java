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
        when(sqlGenerator.alias(any(), any())).thenAnswer(invocation -> {
            String field = invocation.getArgument(0);
            String alias = invocation.getArgument(1);
            return alias == null ? field : alias + "." + field;
        });
        when(sqlGenerator.escape(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(sqlGenerator.formatValue(any(), any())).thenAnswer(invocation -> {
            Object val = invocation.getArgument(1);
            return val == null ? "null" : "'" + val + "'";
        });
    }

    @Test
    void testForName() {
        assertEquals(SqlOperator.EQ, SqlOperator.forName("eq"));
        assertEquals(SqlOperator.EQ, SqlOperator.forName(null));
        assertEquals(SqlOperator.NEQ, SqlOperator.forName("NEQ"));
    }

    @Test
    void testIsDefault() {
        assertTrue(SqlOperator.EQ.isDefault());
        assertFalse(SqlOperator.NEQ.isDefault());
        assertEquals(SqlOperator.EQ, SqlOperator.getDefault());
    }

    @Test
    void testIsListType() {
        assertTrue(SqlOperator.IN.isListType());
        assertTrue(SqlOperator.NIN.isListType());
        assertFalse(SqlOperator.EQ.isListType());
    }

    @Test
    void testFormatSql() {
        // EQ
        String sqlEq = SqlOperator.EQ.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "t", "value");
        assertEquals("t.name = 'value'", sqlEq);

        // LIKE
        String sqlLike = SqlOperator.LIKE.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "t", "value");
        assertEquals("t.name LIKE '%value%'", sqlLike);

        // NLIKE
        String sqlNlike = SqlOperator.NLIKE.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "t", "value");
        assertEquals("t.name NOT LIKE '%value%'", sqlNlike);

        // BTW
        String sqlBtw = SqlOperator.BTW.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "age", "t", "18", "30");
        assertEquals("t.age BETWEEN '18' AND '30'", sqlBtw);

        // NBTW
        String sqlNbtw = SqlOperator.NBTW.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "age", "t", "18", "30");
        assertEquals("t.age NOT BETWEEN '18' AND '30'", sqlNbtw);

        // IN
        String sqlIn = SqlOperator.IN.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "t", "1", "2", "3");
        assertEquals("t.id IN ('1', '2', '3')", sqlIn);

        // NIN
        String sqlNin = SqlOperator.NIN.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "t", "1", "2", "3");
        assertEquals("t.id NOT IN ('1', '2', '3')", sqlNin);

        // NULL
        String sqlNull = SqlOperator.NULL.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "t");
        assertEquals("t.id IS NULL", sqlNull);

        // NNULL
        String sqlNnull = SqlOperator.NNULL.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "t");
        assertEquals("t.id IS NOT NULL", sqlNnull);
    }

    @Test
    void testFormatSqlWithList() {
        String sqlIn = SqlOperator.IN.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "t", Arrays.asList("1", "2"));
        assertEquals("t.id IN ('1', '2')", sqlIn);
    }

    @Test
    void testFormatPlaceholder() {
        assertEquals("t.name = ?", SqlOperator.EQ.formatPlaceholder(sqlGenerator, "name", 1, "t"));
        assertEquals("t.name LIKE CONCAT('%', ?, '%')", SqlOperator.LIKE.formatPlaceholder(sqlGenerator, "name", 1, "t"));
        assertEquals("t.name NOT LIKE CONCAT('%', ?, '%')", SqlOperator.NLIKE.formatPlaceholder(sqlGenerator, "name", 1, "t"));
        assertEquals("t.age BETWEEN ? AND ?", SqlOperator.BTW.formatPlaceholder(sqlGenerator, "age", 2, "t"));
        assertEquals("t.age NOT BETWEEN ? AND ?", SqlOperator.NBTW.formatPlaceholder(sqlGenerator, "age", 2, "t"));
        assertEquals("t.id IN (?, ?)", SqlOperator.IN.formatPlaceholder(sqlGenerator, "id", 2, "t"));
        assertEquals("t.id NOT IN (?, ?)", SqlOperator.NIN.formatPlaceholder(sqlGenerator, "id", 2, "t"));
        assertEquals("t.id IS NULL", SqlOperator.NULL.formatPlaceholder(sqlGenerator, "id", 0, "t"));
    }

    @Test
    void testFormatNamedParam() {
        assertEquals("t.name = :name", SqlOperator.EQ.formatNamedParam(sqlGenerator, "name", 1, "t"));
        assertEquals("t.id IN (:id)", SqlOperator.IN.formatNamedParam(sqlGenerator, "id", 1, "t"));
        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.BTW.formatNamedParam(sqlGenerator, "age", 2, "t");
        });
    }

    @Test
    void testValidateValues() {
        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.EQ.validateValues("val1", "val2");
        });
        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.EQ.validateValues(Collections.emptyList());
        });
    }

    @Test
    void testDirectProtectedCalls() {
        // Call formatImpl directly
        String res1 = SqlOperator.LIKE.formatImpl(sqlGenerator, JdbcJavaType.VARCHAR, "name", "value");
        assertEquals("name LIKE '%value%'", res1);

        // Call formatPlaceholderImpl directly
        String res2 = SqlOperator.LIKE.formatPlaceholderImpl("name", 1, "?");
        assertEquals("name LIKE CONCAT('%', ?, '%')", res2);
    }
}

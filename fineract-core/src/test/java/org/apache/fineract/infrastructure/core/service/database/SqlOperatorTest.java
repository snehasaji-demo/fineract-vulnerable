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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SqlOperatorTest {

    private DatabaseSpecificSQLGenerator sqlGenerator;

    @BeforeEach
    public void setUp() {
        sqlGenerator = mock(DatabaseSpecificSQLGenerator.class);
        // Mock escape and alias to return simple values
        when(sqlGenerator.escape(any(String.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sqlGenerator.alias(any(String.class), any())).thenAnswer(invocation -> {
            String field = invocation.getArgument(0);
            String alias = invocation.getArgument(1);
            return alias == null ? field : alias + "." + field;
        });
        // Mock formatValue to return single quotes around string values
        when(sqlGenerator.formatValue(any(), any(String.class))).thenAnswer(invocation -> {
            String val = invocation.getArgument(1);
            return "'" + val + "'";
        });
    }

    @Test
    public void testDefaultAndForName() {
        assertTrue(SqlOperator.EQ.isDefault());
        assertFalse(SqlOperator.NEQ.isDefault());
        assertEquals(SqlOperator.EQ, SqlOperator.getDefault());
        assertEquals(SqlOperator.GTE, SqlOperator.forName("GTE"));
        assertEquals(SqlOperator.EQ, SqlOperator.forName(null));
    }

    @Test
    public void testIsListType() {
        assertTrue(SqlOperator.IN.isListType());
        assertTrue(SqlOperator.NIN.isListType());
        assertFalse(SqlOperator.EQ.isListType());
    }

    @Test
    public void testLikeOperator() {
        SqlOperator op = SqlOperator.LIKE;
        String result = op.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "t", "john");
        assertEquals("t.name LIKE '%john%'", result);

        String placeholder = op.formatPlaceholder(sqlGenerator, "name", 1, "t");
        assertEquals("t.name LIKE CONCAT('%', ?, '%')", placeholder);
    }

    @Test
    public void testNotLikeOperator() {
        SqlOperator op = SqlOperator.NLIKE;
        String result = op.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "t", "john");
        assertEquals("t.name NOT LIKE '%john%'", result);

        String placeholder = op.formatPlaceholder(sqlGenerator, "name", 1, "t");
        assertEquals("t.name NOT LIKE CONCAT('%', ?, '%')", placeholder);
    }

    @Test
    public void testBetweenOperator() {
        SqlOperator op = SqlOperator.BTW;
        String result = op.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "age", "t", "18", "30");
        assertEquals("t.age BETWEEN '18' AND '30'", result);

        String placeholder = op.formatPlaceholder(sqlGenerator, "age", 2, "t");
        assertEquals("t.age BETWEEN ? AND ?", placeholder);
    }

    @Test
    public void testNotBetweenOperator() {
        SqlOperator op = SqlOperator.NBTW;
        String result = op.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "age", "t", "18", "30");
        assertEquals("t.age NOT BETWEEN '18' AND '30'", result);

        String placeholder = op.formatPlaceholder(sqlGenerator, "age", 2, "t");
        assertEquals("t.age NOT BETWEEN ? AND ?", placeholder);
    }

    @Test
    public void testInOperator() {
        SqlOperator op = SqlOperator.IN;
        String result = op.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "t", Arrays.asList("1", "2", "3"));
        assertEquals("t.id IN ('1', '2', '3')", result);

        String placeholder = op.formatPlaceholder(sqlGenerator, "id", 3, "t");
        assertEquals("t.id IN (?, ?, ?)", placeholder);

        String namedParam = op.formatNamedParam(sqlGenerator, "id", 1, "t");
        assertEquals("t.id IN (:id)", namedParam);
    }

    @Test
    public void testNotInOperator() {
        SqlOperator op = SqlOperator.NIN;
        String result = op.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "t", Arrays.asList("1", "2", "3"));
        assertEquals("t.id NOT IN ('1', '2', '3')", result);

        String placeholder = op.formatPlaceholder(sqlGenerator, "id", 3, "t");
        assertEquals("t.id NOT IN (?, ?, ?)", placeholder);

        String namedParam = op.formatNamedParam(sqlGenerator, "id", 1, "t");
        assertEquals("t.id NOT IN (:id)", namedParam);
    }

    @Test
    public void testNullOperators() {
        assertEquals("t.name IS NULL", SqlOperator.NULL.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "t"));
        assertEquals("t.name IS NOT NULL", SqlOperator.NNULL.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "t"));
    }

    @Test
    public void testValidationExceptions() {
        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.EQ.validateValues("1", "2");
        });
        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.BTW.validateValues("1");
        });
        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.BTW.formatNamedParam(sqlGenerator, "age", 2, "t");
        });
    }

    @Test
    public void testDirectFormatImpl() {
        SqlOperator op = SqlOperator.LIKE;
        String res1 = op.formatImpl(sqlGenerator, JdbcJavaType.VARCHAR, "name", "john");
        assertEquals("name LIKE '%john%'", res1);

        String res2 = op.formatPlaceholderImpl("name", 1, "?");
        assertEquals("name LIKE CONCAT('%', ?, '%')", res2);
    }
}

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

import java.util.Arrays;
import java.util.List;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SqlOperatorTest {

    private DatabaseTypeResolver databaseTypeResolver;
    private DatabaseSpecificSQLGenerator sqlGenerator;

    @BeforeEach
    public void setUp() {
        databaseTypeResolver = mock(DatabaseTypeResolver.class);
        sqlGenerator = new DatabaseSpecificSQLGenerator(databaseTypeResolver);
    }

    @Test
    public void testDirectFormatImpl() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String res1 = SqlOperator.LIKE.formatImpl(sqlGenerator, JdbcJavaType.VARCHAR, "name", "val");
        assertEquals("name LIKE '%val%'", res1);

        String res2 = SqlOperator.LIKE.formatPlaceholderImpl("name", 1, "?");
        assertEquals("name LIKE CONCAT('%', ?, '%')", res2);

        String res3 = SqlOperator.NLIKE.formatImpl(sqlGenerator, JdbcJavaType.VARCHAR, "name", "val");
        assertEquals("name NOT LIKE '%val%'", res3);

        String res4 = SqlOperator.NLIKE.formatPlaceholderImpl("name", 1, "?");
        assertEquals("name NOT LIKE CONCAT('%', ?, '%')", res4);

        String res5 = SqlOperator.BTW.formatImpl(sqlGenerator, JdbcJavaType.INTEGER, "age", "18", "30");
        assertEquals("age BETWEEN 18 AND 30", res5);

        String res6 = SqlOperator.BTW.formatPlaceholderImpl("age", 2, "?");
        assertEquals("age BETWEEN ? AND ?", res6);

        String res7 = SqlOperator.NBTW.formatImpl(sqlGenerator, JdbcJavaType.INTEGER, "age", "18", "30");
        assertEquals("age NOT BETWEEN 18 AND 30", res7);

        String res8 = SqlOperator.NBTW.formatPlaceholderImpl("age", 2, "?");
        assertEquals("age NOT BETWEEN ? AND ?", res8);

        String res9 = SqlOperator.IN.formatImpl(sqlGenerator, JdbcJavaType.INTEGER, "id", "1", "2");
        assertEquals("id IN (1, 2)", res9);

        String res10 = SqlOperator.IN.formatPlaceholderImpl("id", 2, "?");
        assertEquals("id IN (?, ?)", res10);

        String res11 = SqlOperator.NIN.formatImpl(sqlGenerator, JdbcJavaType.INTEGER, "id", "1", "2");
        assertEquals("id NOT IN (1, 2)", res11);

        String res12 = SqlOperator.NIN.formatPlaceholderImpl("id", 2, "?");
        assertEquals("id NOT IN (?, ?)", res12);
    }

    @Test
    public void testLikeOperator() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = SqlOperator.LIKE.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "alias", "val");
        assertEquals("alias.`name` LIKE '%val%'", result);

        String placeholder = SqlOperator.LIKE.formatPlaceholder(sqlGenerator, "name", 1, "alias", "?");
        assertEquals("alias.`name` LIKE CONCAT('%', ?, '%')", placeholder);
    }

    @Test
    public void testNotLikeOperator() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = SqlOperator.NLIKE.formatSql(sqlGenerator, JdbcJavaType.VARCHAR, "name", "alias", "val");
        assertEquals("alias.`name` NOT LIKE '%val%'", result);

        String placeholder = SqlOperator.NLIKE.formatPlaceholder(sqlGenerator, "name", 1, "alias", "?");
        assertEquals("alias.`name` NOT LIKE CONCAT('%', ?, '%')", placeholder);
    }

    @Test
    public void testBtwOperator() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = SqlOperator.BTW.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "age", "alias", "18", "30");
        assertEquals("alias.`age` BETWEEN 18 AND 30", result);

        String placeholder = SqlOperator.BTW.formatPlaceholder(sqlGenerator, "age", 2, "alias", "?");
        assertEquals("alias.`age` BETWEEN ? AND ?", placeholder);
    }

    @Test
    public void testNotBtwOperator() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = SqlOperator.NBTW.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "age", "alias", "18", "30");
        assertEquals("alias.`age` NOT BETWEEN 18 AND 30", result);

        String placeholder = SqlOperator.NBTW.formatPlaceholder(sqlGenerator, "age", 2, "alias", "?");
        assertEquals("alias.`age` NOT BETWEEN ? AND ?", placeholder);
    }

    @Test
    public void testInOperator() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = SqlOperator.IN.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1", "2", "3");
        assertEquals("alias.`id` IN (1, 2, 3)", result);

        String placeholder = SqlOperator.IN.formatPlaceholder(sqlGenerator, "id", 3, "alias", "?");
        assertEquals("alias.`id` IN (?, ?, ?)", placeholder);

        String namedParam = SqlOperator.IN.formatNamedParam(sqlGenerator, "id", 1, "alias");
        assertEquals("alias.`id` IN (:id)", namedParam);
    }

    @Test
    public void testNotInOperator() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = SqlOperator.NIN.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1", "2", "3");
        assertEquals("alias.`id` NOT IN (1, 2, 3)", result);

        String placeholder = SqlOperator.NIN.formatPlaceholder(sqlGenerator, "id", 3, "alias", "?");
        assertEquals("alias.`id` NOT IN (?, ?, ?)", placeholder);

        String namedParam = SqlOperator.NIN.formatNamedParam(sqlGenerator, "id", 1, "alias");
        assertEquals("alias.`id` NOT IN (:id)", namedParam);
    }

    @Test
    public void testOtherOperators() {
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        assertEquals("alias.`id` = 1", SqlOperator.EQ.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1"));
        assertEquals("alias.`id` <> 1", SqlOperator.NEQ.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1"));
        assertEquals("alias.`id` >= 1", SqlOperator.GTE.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1"));
        assertEquals("alias.`id` <= 1", SqlOperator.LTE.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1"));
        assertEquals("alias.`id` > 1", SqlOperator.GT.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1"));
        assertEquals("alias.`id` < 1", SqlOperator.LT.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", "1"));
        assertEquals("alias.`id` IS NULL", SqlOperator.NULL.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias"));
        assertEquals("alias.`id` IS NOT NULL", SqlOperator.NNULL.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias"));
    }

    @Test
    public void testHelperMethods() {
        assertTrue(SqlOperator.EQ.isDefault());
        assertFalse(SqlOperator.NEQ.isDefault());
        assertEquals(SqlOperator.EQ, SqlOperator.getDefault());
        assertTrue(SqlOperator.IN.isListType());
        assertFalse(SqlOperator.EQ.isListType());

        assertEquals(SqlOperator.EQ, SqlOperator.forName("eq"));
        assertEquals(SqlOperator.EQ, SqlOperator.forName(null));

        List<String> values = Arrays.asList("1", "2");
        when(databaseTypeResolver.isMySQL()).thenReturn(true);
        String result = SqlOperator.IN.formatSql(sqlGenerator, JdbcJavaType.INTEGER, "id", "alias", values);
        assertEquals("alias.`id` IN (1, 2)", result);
    }

    @Test
    public void testValidationExceptions() {
        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.EQ.validateValues("1", "2");
        });

        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.EQ.validateValues(Arrays.asList("1", "2"));
        });

        assertThrows(PlatformServiceUnavailableException.class, () -> {
            SqlOperator.EQ.formatNamedParam(sqlGenerator, "id", 2, "alias");
        });
    }
}

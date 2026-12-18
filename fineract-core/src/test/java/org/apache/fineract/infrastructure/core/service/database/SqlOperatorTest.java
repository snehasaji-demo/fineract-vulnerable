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

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.Arrays;
import javax.sql.DataSource;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;

public class SqlOperatorTest {

    private DatabaseSpecificSQLGenerator sqlGenerator;

    @BeforeEach
    public void setUp() {
        sqlGenerator = Mockito.mock(DatabaseSpecificSQLGenerator.class);
        Mockito.when(sqlGenerator.formatValue(Mockito.any(), Mockito.anyString())).thenAnswer(inv -> inv.getArgument(1));
        Mockito.when(sqlGenerator.alias(Mockito.anyString(), Mockito.anyString())).thenAnswer(inv -> {
            String field = inv.getArgument(0);
            String alias = inv.getArgument(1);
            return alias == null ? field : alias + "." + field;
        });
        Mockito.when(sqlGenerator.escape(Mockito.anyString())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    public void testDirectFormatImpl() {
        String res1 = SqlOperator.LIKE.formatImpl(sqlGenerator, null, "field", "val");
        assertEquals("field LIKE %val%", res1);

        String res2 = SqlOperator.LIKE.formatPlaceholderImpl("field", 1, "?");
        assertEquals("field LIKE CONCAT('%', ?, '%')", res2);

        String res3 = SqlOperator.NLIKE.formatImpl(sqlGenerator, null, "field", "val");
        assertEquals("field NOT LIKE %val%", res3);

        String res4 = SqlOperator.NLIKE.formatPlaceholderImpl("field", 1, "?");
        assertEquals("field NOT LIKE CONCAT('%', ?, '%')", res4);

        String res5 = SqlOperator.BTW.formatImpl(sqlGenerator, null, "field", "val1", "val2");
        assertEquals("field BETWEEN val1 AND val2", res5);

        String res6 = SqlOperator.BTW.formatPlaceholderImpl("field", 2, "?");
        assertEquals("field BETWEEN ? AND ?", res6);

        String res7 = SqlOperator.NBTW.formatImpl(sqlGenerator, null, "field", "val1", "val2");
        assertEquals("field NOT BETWEEN val1 AND val2", res7);

        String res8 = SqlOperator.NBTW.formatPlaceholderImpl("field", 2, "?");
        assertEquals("field NOT BETWEEN ? AND ?", res8);

        String res9 = SqlOperator.IN.formatImpl(sqlGenerator, null, "field", "val1", "val2");
        assertEquals("field IN (val1, val2)", res9);

        String res10 = SqlOperator.IN.formatPlaceholderImpl("field", 2, "?");
        assertEquals("field IN (?, ?)", res10);

        String res11 = SqlOperator.NIN.formatImpl(sqlGenerator, null, "field", "val1", "val2");
        assertEquals("field NOT IN (val1, val2)", res11);

        String res12 = SqlOperator.NIN.formatPlaceholderImpl("field", 2, "?");
        assertEquals("field NOT IN (?, ?)", res12);
    }

    @Test
    public void testForName() {
        assertEquals(SqlOperator.EQ, SqlOperator.forName("eq"));
        assertEquals(SqlOperator.EQ, SqlOperator.forName(null));
        assertEquals(SqlOperator.LIKE, SqlOperator.forName("LIKE"));
    }

    @Test
    public void testIsDefault() {
        assertTrue(SqlOperator.EQ.isDefault());
        assertFalse(SqlOperator.LIKE.isDefault());
    }

    @Test
    public void testIsListType() {
        assertTrue(SqlOperator.IN.isListType());
        assertFalse(SqlOperator.EQ.isListType());
    }

    @Test
    public void testValidateParamCount() {
        SqlOperator.EQ.validateParamCount(1);
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.EQ.validateParamCount(2));
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.EQ.validateParamCount(0));

        SqlOperator.BTW.validateParamCount(2);
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.BTW.validateParamCount(1));

        SqlOperator.IN.validateParamCount(1);
        SqlOperator.IN.validateParamCount(5);
        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.IN.validateParamCount(0));
    }

    @Test
    public void testFormatSqlEQ() {
        String result = SqlOperator.EQ.formatSql(sqlGenerator, null, "field", "a", "val");
        assertEquals("a.field = val", result);
    }

    @Test
    public void testFormatSqlLIKE() {
        String result = SqlOperator.LIKE.formatSql(sqlGenerator, null, "field", "a", "val");
        assertEquals("a.field LIKE %val%", result);
    }

    @Test
    public void testFormatSqlNLIKE() {
        String result = SqlOperator.NLIKE.formatSql(sqlGenerator, null, "field", "a", "val");
        assertEquals("a.field NOT LIKE %val%", result);
    }

    @Test
    public void testFormatSqlBTW() {
        String result = SqlOperator.BTW.formatSql(sqlGenerator, null, "field", "a", "val1", "val2");
        assertEquals("a.field BETWEEN val1 AND val2", result);
    }

    @Test
    public void testFormatSqlNBTW() {
        String result = SqlOperator.NBTW.formatSql(sqlGenerator, null, "field", "a", "val1", "val2");
        assertEquals("a.field NOT BETWEEN val1 AND val2", result);
    }

    @Test
    public void testFormatSqlIN() {
        String result = SqlOperator.IN.formatSql(sqlGenerator, null, "field", "a", "val1", "val2");
        assertEquals("a.field IN (val1, val2)", result);

        String resultList = SqlOperator.IN.formatSql(sqlGenerator, null, "field", "a", Arrays.asList("val1", "val2"));
        assertEquals("a.field IN (val1, val2)", resultList);
    }

    @Test
    public void testFormatSqlNIN() {
        String result = SqlOperator.NIN.formatSql(sqlGenerator, null, "field", "a", "val1", "val2");
        assertEquals("a.field NOT IN (val1, val2)", result);
    }

    @Test
    public void testFormatSqlNULL() {
        String result = SqlOperator.NULL.formatSql(sqlGenerator, null, "field", "a");
        assertEquals("a.field IS NULL", result);
    }

    @Test
    public void testFormatSqlNNULL() {
        String result = SqlOperator.NNULL.formatSql(sqlGenerator, null, "field", "a");
        assertEquals("a.field IS NOT NULL", result);
    }

    @Test
    public void testFormatPlaceholderEQ() {
        String result = SqlOperator.EQ.formatPlaceholder(sqlGenerator, "field", 1, "a");
        assertEquals("a.field = ?", result);
    }

    @Test
    public void testFormatPlaceholderLIKE() {
        String result = SqlOperator.LIKE.formatPlaceholder(sqlGenerator, "field", 1, "a");
        assertEquals("a.field LIKE CONCAT('%', ?, '%')", result);
    }

    @Test
    public void testFormatPlaceholderNLIKE() {
        String result = SqlOperator.NLIKE.formatPlaceholder(sqlGenerator, "field", 1, "a");
        assertEquals("a.field NOT LIKE CONCAT('%', ?, '%')", result);
    }

    @Test
    public void testFormatPlaceholderBTW() {
        String result = SqlOperator.BTW.formatPlaceholder(sqlGenerator, "field", 2, "a");
        assertEquals("a.field BETWEEN ? AND ?", result);
    }

    @Test
    public void testFormatPlaceholderNBTW() {
        String result = SqlOperator.NBTW.formatPlaceholder(sqlGenerator, "field", 2, "a");
        assertEquals("a.field NOT BETWEEN ? AND ?", result);
    }

    @Test
    public void testFormatPlaceholderIN() {
        String result = SqlOperator.IN.formatPlaceholder(sqlGenerator, "field", 3, "a");
        assertEquals("a.field IN (?, ?, ?)", result);
    }

    @Test
    public void testFormatPlaceholderNIN() {
        String result = SqlOperator.NIN.formatPlaceholder(sqlGenerator, "field", 3, "a");
        assertEquals("a.field NOT IN (?, ?, ?)", result);
    }

    @Test
    public void testFormatNamedParam() {
        String result = SqlOperator.EQ.formatNamedParam(sqlGenerator, "field", 1, "a");
        assertEquals("a.field = :field", result);

        assertThrows(PlatformServiceUnavailableException.class, () -> SqlOperator.BTW.formatNamedParam(sqlGenerator, "field", 2, "a"));
    }

    @Test
    public void testRoutingDataSourceServiceFactory() throws Exception {
        ApplicationContext context = Mockito.mock(ApplicationContext.class);
        RoutingDataSourceService service = Mockito.mock(RoutingDataSourceService.class);
        Mockito.when(context.getBean(Mockito.anyString(), Mockito.eq(RoutingDataSourceService.class))).thenReturn(service);

        RoutingDataSourceServiceFactory factory = new RoutingDataSourceServiceFactory();
        Field field = RoutingDataSourceServiceFactory.class.getDeclaredField("applicationContext");
        field.setAccessible(true);
        field.set(factory, context);

        ThreadLocalContextUtil.setDataSourceContext("default");
        assertEquals(service, factory.determineDataSourceService());
        Mockito.verify(context).getBean("tomcatJdbcDataSourcePerTenantService", RoutingDataSourceService.class);

        ThreadLocalContextUtil.setDataSourceContext(ThreadLocalContextUtil.CONTEXT_TENANTS);
        assertEquals(service, factory.determineDataSourceService());
        Mockito.verify(context).getBean("dataSourceForTenants", RoutingDataSourceService.class);

        ThreadLocalContextUtil.reset();
    }

    @Test
    public void testRoutingDataSource() throws Exception {
        RoutingDataSourceServiceFactory factory = Mockito.mock(RoutingDataSourceServiceFactory.class);
        RoutingDataSourceService service = Mockito.mock(RoutingDataSourceService.class);
        DataSource dataSource = Mockito.mock(DataSource.class);
        Connection connection = Mockito.mock(Connection.class);

        Mockito.when(factory.determineDataSourceService()).thenReturn(service);
        Mockito.when(service.retrieveDataSource()).thenReturn(dataSource);
        Mockito.when(dataSource.getConnection()).thenReturn(connection);
        Mockito.when(dataSource.getConnection("user", "pass")).thenReturn(connection);

        RoutingDataSource routingDataSource = new RoutingDataSource();
        Field field = RoutingDataSource.class.getDeclaredField("dataSourceServiceFactory");
        field.setAccessible(true);
        field.set(routingDataSource, factory);

        assertEquals(dataSource, routingDataSource.determineTargetDataSource());
        assertEquals(connection, routingDataSource.getConnection());
        assertEquals(connection, routingDataSource.getConnection("user", "pass"));
    }
}

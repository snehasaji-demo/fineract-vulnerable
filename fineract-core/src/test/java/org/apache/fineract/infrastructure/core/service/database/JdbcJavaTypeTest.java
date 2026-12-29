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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.Test;

public class JdbcJavaTypeTest {

    @Test
    public void testGetByTypeName() {
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, null, false));
        assertEquals(JdbcJavaType.VARCHAR, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "VARCHAR", false));
        assertEquals(JdbcJavaType.BOOLEAN, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "TINYINT", false));
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "NON_EXISTENT", false));
        assertThrows(PlatformServiceUnavailableException.class, () -> JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "NON_EXISTENT", true));
    }

    @Test
    public void testCanBooleanType() {
        assertTrue(JdbcJavaType.BOOLEAN.canBooleanType(DatabaseType.MYSQL));
        assertTrue(JdbcJavaType.TINYINT.canBooleanType(DatabaseType.MYSQL));
        assertFalse(JdbcJavaType.TINYINT.canBooleanType(DatabaseType.POSTGRESQL));
        assertFalse(JdbcJavaType.INTEGER.canBooleanType(DatabaseType.MYSQL));
    }

    @Test
    public void testHasPrecision() {
        assertTrue(JdbcJavaType.VARCHAR.hasPrecision(DatabaseType.MYSQL));
        assertFalse(JdbcJavaType.DATE.hasPrecision(DatabaseType.MYSQL));
    }

    @Test
    public void testToJdbcValueImpl() {
        assertEquals(1, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertNull(JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, null));

        assertEquals(1, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(true, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.POSTGRESQL, true));

        assertEquals(1, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(123, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, 123));
    }

    @Test
    public void testRoutingDataSource() throws Exception {
        RoutingDataSource routingDataSource = new RoutingDataSource();
        RoutingDataSourceServiceFactory factory = mock(RoutingDataSourceServiceFactory.class);
        RoutingDataSourceService service = mock(RoutingDataSourceService.class);
        javax.sql.DataSource ds = mock(javax.sql.DataSource.class);
        java.sql.Connection conn = mock(java.sql.Connection.class);

        when(factory.determineDataSourceService()).thenReturn(service);
        when(service.retrieveDataSource()).thenReturn(ds);
        when(ds.getConnection()).thenReturn(conn);
        when(ds.getConnection("user", "pass")).thenReturn(conn);

        java.lang.reflect.Field field = RoutingDataSource.class.getDeclaredField("dataSourceServiceFactory");
        field.setAccessible(true);
        field.set(routingDataSource, factory);

        assertEquals(ds, routingDataSource.determineTargetDataSource());
        assertEquals(conn, routingDataSource.getConnection());
        assertEquals(conn, routingDataSource.getConnection("user", "pass"));
    }

    @Test
    public void testMySQLQueryService() throws Exception {
        DatabaseTypeResolver resolver = mock(DatabaseTypeResolver.class);
        when(resolver.isMySQL()).thenReturn(true);

        MySQLQueryService service = new MySQLQueryService(resolver);
        assertTrue(service.isSupported());

        javax.sql.DataSource ds = mock(javax.sql.DataSource.class);
        java.sql.Connection conn = mock(java.sql.Connection.class);
        java.sql.PreparedStatement stmt = mock(java.sql.PreparedStatement.class);
        java.sql.ResultSet rs = mock(java.sql.ResultSet.class);
        java.sql.ResultSetMetaData metaData = mock(java.sql.ResultSetMetaData.class);

        when(ds.getConnection()).thenReturn(conn);
        when(conn.prepareStatement(org.mockito.ArgumentMatchers.anyString())).thenReturn(stmt);
        when(conn.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);
        when(stmt.executeQuery(org.mockito.ArgumentMatchers.anyString())).thenReturn(rs);
        when(rs.getMetaData()).thenReturn(metaData);
        when(metaData.getColumnCount()).thenReturn(1);
        when(metaData.getColumnLabel(1)).thenReturn("col");
        when(metaData.getColumnName(1)).thenReturn("col");
        when(metaData.getColumnType(1)).thenReturn(java.sql.Types.VARCHAR);

        // For isTablePresent
        when(rs.next()).thenReturn(true);
        assertTrue(service.isTablePresent(ds, "test_table"));

        // For getTableColumns
        when(rs.next()).thenReturn(true, false);
        org.springframework.jdbc.support.rowset.SqlRowSet columns = service.getTableColumns(ds, "test_table");
        assertTrue(columns.next());

        // For getTableIndexes
        when(rs.next()).thenReturn(true, false);
        when(rs.getString(1)).thenReturn("idx_test");
        java.util.List<IndexDetail> indexes = service.getTableIndexes(ds, "test_table");
        assertFalse(indexes.isEmpty());
        assertEquals("idx_test", indexes.get(0).getIndexName());
    }
}

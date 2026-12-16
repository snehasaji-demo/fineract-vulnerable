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
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.ResultSet;
import javax.sql.DataSource;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.support.rowset.SqlRowSet;

public class JdbcJavaTypeTest {

    @Test
    public void testToJdbcValueImpl() {
        // BIT
        assertNull(JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, null));
        assertEquals(1, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, false));

        // BOOLEAN
        assertEquals(1, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertEquals(true, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.POSTGRESQL, true));

        // TINYINT
        assertEquals(1, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertEquals("not_boolean", JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, "not_boolean"));
    }

    @Test
    public void testGetByTypeName() {
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, null, false));
        assertEquals(JdbcJavaType.VARCHAR, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "VARCHAR", false));
        assertEquals(JdbcJavaType.BOOLEAN, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "TINYINT", false)); // canBooleanType is true for TINYINT on MySQL
        assertEquals(JdbcJavaType.SMALLINT, JdbcJavaType.getByTypeName(DatabaseType.POSTGRESQL, "INT2", false));

        assertThrows(PlatformServiceUnavailableException.class, () -> {
            JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "UNKNOWN_TYPE", true);
        });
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

    // Helper to mock JDBC DataSource
    private DataSource mockDataSource(boolean hasRows) throws Exception {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        java.sql.Statement statement = mock(java.sql.Statement.class);
        java.sql.PreparedStatement preparedStatement = mock(java.sql.PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        java.sql.ResultSetMetaData metaData = mock(java.sql.ResultSetMetaData.class);

        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(statement.executeQuery(anyString())).thenReturn(resultSet);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(metaData);
        when(resultSet.next()).thenReturn(hasRows).thenReturn(false);
        when(resultSet.getInt(1)).thenReturn(1);
        when(resultSet.getObject(1, Integer.class)).thenReturn(1);
        when(metaData.getColumnCount()).thenReturn(1);
        when(metaData.getColumnLabel(1)).thenReturn("col");
        when(metaData.getColumnName(1)).thenReturn("col");
        when(metaData.getColumnType(1)).thenReturn(java.sql.Types.VARCHAR);
        return dataSource;
    }

    // MySQLQueryService Tests
    @Test
    public void testMySQLQueryService() throws Exception {
        DatabaseTypeResolver resolver = mock(DatabaseTypeResolver.class);
        when(resolver.isMySQL()).thenReturn(true);

        MySQLQueryService service = new MySQLQueryService(resolver);
        assertTrue(service.isSupported());

        DataSource dataSource = mockDataSource(true);
        assertTrue(service.isTablePresent(dataSource, "test_table"));

        SqlRowSet columns = service.getTableColumns(dataSource, "test_table");
        assertTrue(columns.next());

        // getTableIndexes throws IllegalArgumentException if no rows found
        DataSource emptyDataSource = mockDataSource(false);
        assertThrows(IllegalArgumentException.class, () -> service.getTableColumns(emptyDataSource, "test_table"));
        assertThrows(IllegalArgumentException.class, () -> service.getTableIndexes(emptyDataSource, "test_table"));
    }

    // PostgreSQLQueryService Tests
    @Test
    public void testPostgreSQLQueryService() throws Exception {
        DatabaseTypeResolver resolver = mock(DatabaseTypeResolver.class);
        when(resolver.isPostgreSQL()).thenReturn(true);

        PostgreSQLQueryService service = new PostgreSQLQueryService(resolver);
        assertTrue(service.isSupported());

        DataSource dataSource = mockDataSource(true);
        assertTrue(service.isTablePresent(dataSource, "test_table"));

        SqlRowSet columns = service.getTableColumns(dataSource, "test_table");
        assertTrue(columns.next());

        // Invalid table name throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> service.isTablePresent(dataSource, "invalid;table"));

        DataSource emptyDataSource = mockDataSource(false);
        assertThrows(IllegalArgumentException.class, () -> service.getTableColumns(emptyDataSource, "test_table"));
        assertThrows(IllegalArgumentException.class, () -> service.getTableIndexes(emptyDataSource, "test_table"));
    }
}

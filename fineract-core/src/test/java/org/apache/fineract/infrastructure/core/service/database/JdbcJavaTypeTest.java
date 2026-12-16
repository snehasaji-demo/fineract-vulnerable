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

import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.Test;

class JdbcJavaTypeTest {

    @Test
    void testToJdbcValueImplBit() {
        assertNull(JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, null));
        assertEquals(1, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, false));
    }

    @Test
    void testToJdbcValueImplBoolean() {
        assertEquals(1, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(true, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.POSTGRESQL, true));
        assertNull(JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, null));
    }

    @Test
    void testToJdbcValueImplTinyInt() {
        assertEquals(1, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(123, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, 123));
        assertEquals(true, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.POSTGRESQL, true));
    }

    @Test
    void testGetByTypeName() {
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, null, false));
        assertEquals(JdbcJavaType.VARCHAR, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "VARCHAR", false));
        assertEquals(JdbcJavaType.BOOLEAN, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "TINYINT", false));
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "UNKNOWN", false));
        assertThrows(PlatformServiceUnavailableException.class, () -> JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "UNKNOWN", true));
    }

    @Test
    void testCanBooleanType() {
        assertTrue(JdbcJavaType.BOOLEAN.canBooleanType(DatabaseType.MYSQL));
        assertTrue(JdbcJavaType.TINYINT.canBooleanType(DatabaseType.MYSQL));
        assertFalse(JdbcJavaType.TINYINT.canBooleanType(DatabaseType.POSTGRESQL));
    }

    @Test
    void testHasPrecision() {
        assertTrue(JdbcJavaType.VARCHAR.hasPrecision(DatabaseType.MYSQL));
        assertTrue(JdbcJavaType.INTEGER.hasPrecision(DatabaseType.MYSQL));
        assertFalse(JdbcJavaType.DATE.hasPrecision(DatabaseType.MYSQL));
    }
}

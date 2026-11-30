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

public class JdbcJavaTypeTest {

    @Test
    public void testToJdbcValueImpl() {
        // BIT
        assertEquals(1, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertNull(JdbcJavaType.BIT.toJdbcValueImpl(DatabaseType.MYSQL, null));

        // BOOLEAN
        assertEquals(1, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertEquals(true, JdbcJavaType.BOOLEAN.toJdbcValueImpl(DatabaseType.POSTGRESQL, true));

        // TINYINT
        assertEquals(1, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, true));
        assertEquals(0, JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, false));
        assertEquals("test", JdbcJavaType.TINYINT.toJdbcValueImpl(DatabaseType.MYSQL, "test"));
    }

    @Test
    public void testGetByTypeName() {
        assertEquals(JdbcJavaType.VARCHAR, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "VARCHAR", true));
        assertEquals(JdbcJavaType.BOOLEAN, JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "BIT", true));
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, null, true));
        
        assertThrows(PlatformServiceUnavailableException.class, () -> JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "UNKNOWN_TYPE", true));
        assertNull(JdbcJavaType.getByTypeName(DatabaseType.MYSQL, "UNKNOWN_TYPE", false));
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
}

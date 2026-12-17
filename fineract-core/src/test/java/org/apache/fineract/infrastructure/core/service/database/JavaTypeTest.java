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

import java.io.InputStream;
import java.io.Reader;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.Test;

class JavaTypeTest {

    @Test
    void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.STRING, JavaType.forType(String.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
    }

    @Test
    void testMatchType() {
        assertTrue(JavaType.STRING.matchType(String.class));
        assertFalse(JavaType.STRING.matchType(Integer.class));
        assertTrue(JavaType.OBJECT.matchType(null));
        assertFalse(JavaType.ARRAY.matchType(String.class));
    }

    @Test
    void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertFalse(JavaType.LONG.isDefault(1L));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertFalse(JavaType.DOUBLE.isDefault(1.0d));
        assertFalse(JavaType.STRING.isDefault(""));
    }

    @Test
    void testParse() {
        assertNull(JavaType.INT.parse(null, null, null));
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, null));
        assertEquals((byte) 1, JavaType.BYTE.parse("1", null, null));
        assertEquals((short) 1, JavaType.SHORT.parse("1", null, null));
        assertEquals(1, JavaType.INT.parse("1", null, null));
        assertEquals(1L, JavaType.LONG.parse("1", null, null));
        assertEquals('a', JavaType.CHAR.parse("a", null, null));
        assertNull(JavaType.CHAR.parse("", null, null));
        assertEquals(1.0f, JavaType.FLOAT.parse("1.0", null, null));
        assertEquals(1.0d, JavaType.DOUBLE.parse("1.0", null, null));
        assertEquals(new BigInteger("1"), JavaType.BIGINTEGER.parse("1", null, null));
        assertEquals("test", JavaType.STRING.parse("test", null, null));
        assertEquals(Timestamp.valueOf("2023-01-01 10:00:00"), JavaType.DATETIME.parse("2023-01-01 10:00:00", null, null));
        assertEquals(Time.valueOf("10:00:00"), JavaType.TIME.parse("10:00:00", null, null));

        assertThrows(PlatformServiceUnavailableException.class, () -> {
            JavaType.OBJECT.parse("test", null, null);
        });
    }
}

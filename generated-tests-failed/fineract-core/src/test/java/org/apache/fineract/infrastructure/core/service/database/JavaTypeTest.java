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
import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.Test;

public class JavaTypeTest {

    @Test
    public void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.INT, JavaType.forType(int.class));
        assertEquals(JavaType.INT_OBJ, JavaType.forType(Integer.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.COLLECTION, JavaType.forType(ArrayList.class));
        assertEquals(JavaType.MAP, JavaType.forType(HashMap.class));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(Serializable.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(Runnable.class));
    }

    @Test
    public void testMatchType() {
        // matchType(Class<?> type)
        assertTrue(JavaType.OBJECT.matchType(null));
        assertFalse(JavaType.ARRAY.matchType(null)); // this.type is null for ARRAY
        assertTrue(JavaType.INT.matchType(int.class));
        assertTrue(JavaType.COLLECTION.matchType(ArrayList.class));
        assertTrue(JavaType.INPUT_READER.matchType(Reader.class));
        assertTrue(JavaType.INPUT_STREAM.matchType(InputStream.class));

        // matchType(Class<?> type, boolean strict)
        assertTrue(JavaType.INT.matchType(Integer.class, false));
        assertTrue(JavaType.INT_OBJ.matchType(int.class, false));
        assertTrue(JavaType.LONG_OBJ.matchType(Integer.class, false)); // numeric types
        assertFalse(JavaType.INT_OBJ.matchType(Long.class, false)); // strict/embedded check
    }

    @Test
    public void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertTrue(JavaType.CHAR.isDefault('\u0000'));
        assertTrue(JavaType.FLOAT.isDefault(0.0F));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertFalse(JavaType.STRING.isDefault(""));
    }

    @Test
    public void testParse() {
        assertNull(JavaType.INT.parse(null, null, null));
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, null));
        assertEquals((byte) 5, JavaType.BYTE.parse("5", null, null));
        assertEquals((short) 10, JavaType.SHORT.parse("10", null, null));
        assertEquals(100, JavaType.INT.parse("100", null, null));
        assertEquals(1000L, JavaType.LONG.parse("1000", null, null));
        assertEquals('A', JavaType.CHAR.parse("A", null, null));
        assertNull(JavaType.CHAR.parse("", null, null));
        assertEquals(1.5F, JavaType.FLOAT.parse("1.5", null, null));
        assertEquals(2.5d, JavaType.DOUBLE.parse("2.5", null, null));
        assertEquals(new BigInteger("999"), JavaType.BIGINTEGER.parse("999", null, null));
        assertEquals("hello", JavaType.STRING.parse("hello", null, null));
        assertEquals(Timestamp.valueOf("2023-01-01 10:00:00"), JavaType.DATETIME.parse("2023-01-01 10:00:00", null, null));
        assertEquals(Time.valueOf("10:00:00"), JavaType.TIME.parse("10:00:00", null, null));

        assertThrows(PlatformServiceUnavailableException.class, () -> {
            JavaType.ARRAY.parse("test", null, null);
        });
    }
}

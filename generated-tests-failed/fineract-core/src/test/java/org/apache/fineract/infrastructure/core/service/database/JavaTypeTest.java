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
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Collection;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.Test;

public class JavaTypeTest {

    @Test
    public void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.STRING, JavaType.forType(String.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(String[].class));
        assertEquals(JavaType.COLLECTION, JavaType.forType(Collection.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
    }

    @Test
    public void testMatchType() {
        assertTrue(JavaType.OBJECT.matchType(null));
        assertFalse(JavaType.STRING.matchType(null));

        assertTrue(JavaType.STRING.matchType(String.class));
        assertTrue(JavaType.ARRAY.matchType(String[].class));
        assertTrue(JavaType.INPUT_STREAM.matchType(InputStream.class));
        assertTrue(JavaType.INPUT_READER.matchType(Reader.class));

        // strict vs non-strict
        assertTrue(JavaType.INT.matchType(Integer.class, false));
        assertTrue(JavaType.INT_OBJ.matchType(int.class, false));
        assertFalse(JavaType.INT.matchType(Integer.class, true));
    }

    @Test
    public void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertFalse(JavaType.LONG.isDefault(1L));
        assertTrue(JavaType.CHAR.isDefault('\u0000'));
        assertFalse(JavaType.CHAR.isDefault('a'));
        assertTrue(JavaType.FLOAT.isDefault(0.0F));
        assertFalse(JavaType.FLOAT.isDefault(1.0F));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertFalse(JavaType.DOUBLE.isDefault(1.0d));
        assertFalse(JavaType.STRING.isDefault(""));
    }

    @Test
    public void testParse() {
        assertNull(JavaType.INT.parse(null, null, null));
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, null));
        assertEquals((byte) 1, JavaType.BYTE.parse("1", null, null));
        assertEquals((short) 1, JavaType.SHORT.parse("1", null, null));
        assertEquals(123, JavaType.INT.parse("123", null, null));
        assertEquals(123L, JavaType.LONG.parse("123", null, null));
        assertEquals('a', JavaType.CHAR.parse("abc", null, null));
        assertNull(JavaType.CHAR.parse("", null, null));
        assertEquals(1.23F, JavaType.FLOAT.parse("1.23", null, null));
        assertEquals(1.23d, JavaType.DOUBLE.parse("1.23", null, null));
        assertEquals("abc", JavaType.STRING.parse("abc", null, null));
        assertEquals(Timestamp.valueOf("2023-01-01 12:00:00"), JavaType.DATETIME.parse("2023-01-01 12:00:00", null, null));
        assertEquals(Time.valueOf("12:00:00"), JavaType.TIME.parse("12:00:00", null, null));

        assertThrows(PlatformServiceUnavailableException.class, () -> {
            JavaType.ARRAY.parse("abc", null, null);
        });
    }
}

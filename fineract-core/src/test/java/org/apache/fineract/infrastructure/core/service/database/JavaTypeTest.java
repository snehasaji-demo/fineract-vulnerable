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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Locale;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.Test;

public class JavaTypeTest {

    @Test
    public void testForType() {
        assertEquals(JavaType.INT, JavaType.forType(int.class));
        assertEquals(JavaType.INT_OBJ, JavaType.forType(Integer.class));
        assertEquals(JavaType.STRING, JavaType.forType(String.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(Object.class));
    }

    @Test
    public void testMatchType() {
        assertTrue(JavaType.INT.matchType(int.class));
        assertTrue(JavaType.INT_OBJ.matchType(Integer.class));
        assertFalse(JavaType.INT.matchType(String.class));
        assertTrue(JavaType.OBJECT.matchType(null));
    }

    @Test
    public void testMatchTypeStrict() {
        assertTrue(JavaType.INT.matchType(int.class, true));
        assertFalse(JavaType.INT.matchType(Integer.class, true));
        assertTrue(JavaType.INT.matchType(Integer.class, false));
    }

    @Test
    public void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertFalse(JavaType.LONG.isDefault(1L));
        assertTrue(JavaType.FLOAT.isDefault(0.0F));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertTrue(JavaType.CHAR.isDefault('\u0000'));
        assertFalse(JavaType.STRING.isDefault(""));
    }

    @Test
    public void testParse() {
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, null));
        assertEquals((byte) 5, JavaType.BYTE.parse("5", null, null));
        assertEquals((short) 10, JavaType.SHORT.parse("10", null, null));
        assertEquals(100, JavaType.INT.parse("100", null, null));
        assertEquals(1000L, JavaType.LONG.parse("1000", null, null));
        assertEquals('A', JavaType.CHAR.parse("A", null, null));
        assertNull(JavaType.CHAR.parse("", null, null));
        assertEquals(5.5F, JavaType.FLOAT.parse("5.5", null, null));
        assertEquals(10.5d, JavaType.DOUBLE.parse("10.5", null, null));
        assertEquals(new BigInteger("123456"), JavaType.BIGINTEGER.parse("123456", null, null));
        assertEquals("hello", JavaType.STRING.parse("hello", null, null));
        assertNull(JavaType.STRING.parse(null, null, null));

        // Test unsupported parse
        assertThrows(PlatformServiceUnavailableException.class, () -> JavaType.ARRAY.parse("test", null, null));
    }
}

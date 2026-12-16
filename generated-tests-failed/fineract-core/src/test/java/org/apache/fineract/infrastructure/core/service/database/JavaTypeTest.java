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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Collection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class JavaTypeTest {

    @BeforeAll
    public static void initMoneyHelper() throws Exception {
        try {
            java.lang.reflect.Field roundingModeField = org.apache.fineract.organisation.monetary.domain.MoneyHelper.class.getDeclaredField("roundingMode");
            roundingModeField.setAccessible(true);
            roundingModeField.set(null, java.math.RoundingMode.HALF_EVEN);

            java.lang.reflect.Field mathContextField = org.apache.fineract.organisation.monetary.domain.MoneyHelper.class.getDeclaredField("mathContext");
            mathContextField.setAccessible(true);
            mathContextField.set(null, new java.math.MathContext(12, java.math.RoundingMode.HALF_EVEN));
        } catch (Exception e) {
            // Ignore if class or fields not found
        }
    }

    @Test
    public void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.INT, JavaType.forType(int.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.COLLECTION, JavaType.forType(Collection.class));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
    }

    @Test
    public void testMatchType() {
        assertTrue(JavaType.OBJECT.matchType(null));
        assertFalse(JavaType.ARRAY.matchType(null));
        assertTrue(JavaType.INT.matchType(int.class));
        assertTrue(JavaType.ARRAY.matchType(int[].class));
    }

    @Test
    public void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertTrue(JavaType.CHAR.isDefault('\u0000'));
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
        assertEquals(5.5f, JavaType.FLOAT.parse("5.5", null, null));
        assertEquals(10.5d, JavaType.DOUBLE.parse("10.5", null, null));
        assertEquals(new BigDecimal("123.45"), JavaType.BIGDECIMAL.parse("123.45", null, null));
        assertEquals(new BigInteger("999"), JavaType.BIGINTEGER.parse("999", null, null));
        assertEquals("hello", JavaType.STRING.parse("hello", null, null));
        assertEquals(Timestamp.valueOf("2023-10-15 10:20:30"), JavaType.DATETIME.parse("2023-10-15 10:20:30", null, null));
        assertEquals(Time.valueOf("10:20:30"), JavaType.TIME.parse("10:20:30", null, null));
    }
}

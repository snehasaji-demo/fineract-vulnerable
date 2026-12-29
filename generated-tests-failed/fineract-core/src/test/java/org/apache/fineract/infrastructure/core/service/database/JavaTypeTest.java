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
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class JavaTypeTest {

    @BeforeAll
    public static void setUpClass() throws Exception {
        try {
            java.lang.reflect.Field roundingModeField = org.apache.fineract.organisation.monetary.domain.MoneyHelper.class.getDeclaredField("roundingMode");
            roundingModeField.setAccessible(true);
            roundingModeField.set(null, RoundingMode.HALF_UP);

            java.lang.reflect.Field mathContextField = org.apache.fineract.organisation.monetary.domain.MoneyHelper.class.getDeclaredField("mathContext");
            mathContextField.setAccessible(true);
            mathContextField.set(null, new MathContext(12, RoundingMode.HALF_UP));
        } catch (Exception e) {
            // Ignore if fields don't exist or cannot be set
        }
    }

    @Test
    public void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.STRING, JavaType.forType(String.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.COLLECTION, JavaType.forType(List.class));
        assertEquals(JavaType.MAP, JavaType.forType(HashMap.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(Serializable.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(Runnable.class));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(Object.class));
    }

    @Test
    public void testMatchType() {
        assertTrue(JavaType.STRING.matchType(String.class));
        assertFalse(JavaType.STRING.matchType(Integer.class));
        assertTrue(JavaType.STRING.matchType(String.class, true));
        assertFalse(JavaType.STRING.matchType(Integer.class, true));
    }

    @Test
    public void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(5));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertFalse(JavaType.DOUBLE.isDefault(1.5d));
        assertFalse(JavaType.STRING.isDefault(""));
    }

    @Test
    public void testParse() {
        assertNull(JavaType.STRING.parse(null, null, Locale.US));
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, Locale.US));
        assertEquals((byte) 10, JavaType.BYTE.parse("10", null, Locale.US));
        assertEquals((short) 100, JavaType.SHORT.parse("100", null, Locale.US));
        assertEquals(1000, JavaType.INT.parse("1000", null, Locale.US));
        assertEquals(10000L, JavaType.LONG.parse("10000", null, Locale.US));
        assertEquals('A', JavaType.CHAR.parse("A", null, Locale.US));
        assertNull(JavaType.CHAR.parse("", null, Locale.US));
        assertEquals(1.5f, JavaType.FLOAT.parse("1.5", null, Locale.US));
        assertEquals(2.5d, JavaType.DOUBLE.parse("2.5", null, Locale.US));
        assertEquals(new BigDecimal("123.45"), JavaType.BIGDECIMAL.parse("123.45", null, Locale.US));
        assertEquals(new BigInteger("123456"), JavaType.BIGINTEGER.parse("123456", null, Locale.US));
        assertEquals("hello", JavaType.STRING.parse("hello", null, Locale.US));
        assertEquals(Timestamp.valueOf("2023-01-01 12:00:00"), JavaType.DATETIME.parse("2023-01-01 12:00:00", null, Locale.US));
        assertEquals(Time.valueOf("12:00:00"), JavaType.TIME.parse("12:00:00", null, Locale.US));
        assertEquals(new Date("2023/01/01"), JavaType.DATE.parse("2023/01/01", null, Locale.US));
        assertThrows(PlatformServiceUnavailableException.class, () -> JavaType.OBJECT.parse("obj", null, Locale.US));
    }
}

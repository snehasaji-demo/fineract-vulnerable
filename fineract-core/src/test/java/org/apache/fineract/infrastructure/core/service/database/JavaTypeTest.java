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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class JavaTypeTest {

    @BeforeAll
    static void initMoneyHelper() throws Exception {
        java.lang.reflect.Field field = org.apache.fineract.organisation.monetary.domain.MoneyHelper.class.getDeclaredField("mathContext");
        field.setAccessible(true);
        field.set(null, new java.math.MathContext(12, java.math.RoundingMode.HALF_UP));
    }

    @Test
    void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.STRING, JavaType.forType(String.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.COLLECTION, JavaType.forType(List.class));
        assertEquals(JavaType.MAP, JavaType.forType(Map.class));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(java.io.Reader.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(java.io.InputStream.class));
    }

    @Test
    void testMatchType() {
        assertTrue(JavaType.STRING.matchType(String.class));
        assertTrue(JavaType.OBJECT.matchType(null));
        assertFalse(JavaType.INT.matchType(String.class));
        
        // strict vs non-strict
        assertTrue(JavaType.INT.matchType(Integer.class, false));
        assertFalse(JavaType.INT.matchType(Integer.class, true));
    }

    @Test
    void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertFalse(JavaType.LONG.isDefault(10L));
        assertFalse(JavaType.STRING.isDefault(""));
    }

    @Test
    void testParse() {
        assertNull(JavaType.INT.parse(null, null, null));
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, null));
        assertEquals((byte) 5, JavaType.BYTE.parse("5", null, null));
        assertEquals((short) 10, JavaType.SHORT.parse("10", null, null));
        assertEquals(123, JavaType.INT.parse("123", null, null));
        assertEquals(456L, JavaType.LONG.parse("456", null, null));
        assertEquals('a', JavaType.CHAR.parse("abc", null, null));
        assertEquals(1.5f, JavaType.FLOAT.parse("1.5", null, null));
        assertEquals(2.5d, JavaType.DOUBLE.parse("2.5", null, null));
        assertEquals(new BigDecimal("123.45"), JavaType.BIGDECIMAL.parse("123.45", null, null));
        assertEquals(new BigInteger("999"), JavaType.BIGINTEGER.parse("999", null, null));
        assertEquals("hello", JavaType.STRING.parse("hello", null, null));
    }
}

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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.io.Reader;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Map;
import org.apache.fineract.infrastructure.configuration.domain.ConfigurationDomainService;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.apache.fineract.organisation.monetary.domain.MoneyHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JavaTypeTest {

    @BeforeAll
    static void beforeAll() {
        ConfigurationDomainService configService = mock(ConfigurationDomainService.class);
        when(configService.getRoundingMode()).thenReturn(java.math.RoundingMode.HALF_UP.ordinal());

        MoneyHelper moneyHelper = new MoneyHelper();
        ReflectionTestUtils.setField(moneyHelper, "configurationDomainService", configService);
        moneyHelper.initialize();
    }

    @Test
    void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.INT, JavaType.forType(int.class));
        assertEquals(JavaType.INT_OBJ, JavaType.forType(Integer.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.COLLECTION, JavaType.forType(Collection.class));
        assertEquals(JavaType.MAP, JavaType.forType(Map.class));

        // Interface tests
        interface CustomInterface {}
        interface CustomSerializable extends Serializable {}
        assertEquals(JavaType.PC_UNTYPED, JavaType.forType(CustomInterface.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(CustomSerializable.class));

        // Reader and InputStream
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
    }

    @Test
    void testMatchType() {
        assertTrue(JavaType.OBJECT.matchType(null));
        assertFalse(JavaType.ARRAY.matchType(null)); // type is null in ARRAY

        assertTrue(JavaType.INT.matchType(int.class));
        assertTrue(JavaType.INT_OBJ.matchType(Integer.class));
        assertTrue(JavaType.NUMBER.matchType(Integer.class)); // Number is assignable from Integer

        // Interface match
        interface CustomInterface {}
        interface CustomSerializable extends Serializable {}
        assertTrue(JavaType.PC_UNTYPED.matchType(CustomInterface.class));
        assertTrue(JavaType.OBJECT.matchType(CustomSerializable.class));

        // Reader and InputStream match
        assertTrue(JavaType.INPUT_READER.matchType(Reader.class));
        assertTrue(JavaType.INPUT_STREAM.matchType(InputStream.class));

        // Non-strict match
        assertTrue(JavaType.INT.matchType(Integer.class, false));
        assertTrue(JavaType.INT_OBJ.matchType(int.class, false));
        assertTrue(JavaType.LONG_OBJ.matchType(Integer.class, false)); // Numeric promotion
    }

    @Test
    void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertTrue(JavaType.FLOAT.isDefault(0.0F));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertTrue(JavaType.CHAR.isDefault('\u0000'));
        assertFalse(JavaType.STRING.isDefault(""));
    }

    @Test
    void testParse() {
        assertNull(JavaType.INT.parse(null, null, null));
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, null));
        assertEquals((byte) 1, JavaType.BYTE.parse("1", null, null));
        assertEquals((short) 2, JavaType.SHORT.parse("2", null, null));
        assertEquals(3, JavaType.INT.parse("3", null, null));
        assertEquals(4L, JavaType.LONG.parse("4", null, null));
        assertEquals('a', JavaType.CHAR.parse("abc", null, null));
        assertNull(JavaType.CHAR.parse("", null, null));
        assertEquals(5.5F, JavaType.FLOAT.parse("5.5", null, null));
        assertEquals(6.6d, JavaType.DOUBLE.parse("6.6", null, null));
        assertEquals(new BigDecimal("7.7"), JavaType.BIGDECIMAL.parse("7.7", null, null));
        assertEquals(new BigInteger("8"), JavaType.BIGINTEGER.parse("8", null, null));
        assertEquals("hello", JavaType.STRING.parse("hello", null, null));

        assertThrows(PlatformServiceUnavailableException.class, () -> JavaType.OBJECT.parse("obj", null, null));
    }
}

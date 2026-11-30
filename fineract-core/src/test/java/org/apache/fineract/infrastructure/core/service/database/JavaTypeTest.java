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
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Locale;
import org.apache.fineract.infrastructure.configuration.domain.ConfigurationDomainService;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.apache.fineract.organisation.monetary.domain.MoneyHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

public class JavaTypeTest {

    @BeforeEach
    public void setUp() {
        ConfigurationDomainService mockConfig = mock(ConfigurationDomainService.class);
        when(mockConfig.getRoundingMode()).thenReturn(java.math.RoundingMode.HALF_UP.ordinal());
        ReflectionTestUtils.setField(MoneyHelper.class, "staticConfigurationDomainService", mockConfig);
        ReflectionTestUtils.setField(MoneyHelper.class, "roundingMode", null);
        ReflectionTestUtils.setField(MoneyHelper.class, "mathContext", null);
    }

    @Test
    public void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.INT, JavaType.forType(int.class));
        assertEquals(JavaType.INT_OBJ, JavaType.forType(Integer.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.INPUT_STREAM, JavaType.forType(InputStream.class));
        assertEquals(JavaType.INPUT_READER, JavaType.forType(Reader.class));
    }

    @Test
    public void testMatchType() {
        assertTrue(JavaType.INT.matchType(int.class));
        assertFalse(JavaType.INT.matchType(null));
        assertTrue(JavaType.OBJECT.matchType(null));
        assertTrue(JavaType.INPUT_STREAM.matchType(InputStream.class));
        assertTrue(JavaType.INPUT_READER.matchType(Reader.class));
    }

    @Test
    public void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertFalse(JavaType.OBJECT.isDefault(new Object()));
    }

    @Test
    public void testParse() {
        assertNull(JavaType.INT.parse(null, null, Locale.US));
        assertEquals(true, JavaType.BOOLEAN.parse("true", null, Locale.US));
        assertEquals((byte) 5, JavaType.BYTE.parse("5", null, Locale.US));
        assertEquals((short) 10, JavaType.SHORT.parse("10", null, Locale.US));
        assertEquals(100, JavaType.INT.parse("100", null, Locale.US));
        assertEquals(1000L, JavaType.LONG.parse("1000", null, Locale.US));
        assertEquals('A', JavaType.CHAR.parse("A", null, Locale.US));
        assertNull(JavaType.CHAR.parse("", null, Locale.US));
        assertEquals(1.5f, JavaType.FLOAT.parse("1.5", null, Locale.US));
        assertEquals(2.5d, JavaType.DOUBLE.parse("2.5", null, Locale.US));
        assertEquals(new BigDecimal("123.45"), JavaType.BIGDECIMAL.parse("123.45", null, Locale.US));
        assertEquals(new BigInteger("999"), JavaType.BIGINTEGER.parse("999", null, Locale.US));
        assertEquals("hello", JavaType.STRING.parse("hello", null, Locale.US));
        assertEquals(Timestamp.valueOf("2023-10-15 10:20:30"), JavaType.DATETIME.parse("2023-10-15 10:20:30", null, Locale.US));
        assertEquals(Time.valueOf("10:20:30"), JavaType.TIME.parse("10:20:30", null, Locale.US));
        
        assertThrows(PlatformServiceUnavailableException.class, () -> JavaType.OBJECT.parse("test", null, Locale.US));
    }
}

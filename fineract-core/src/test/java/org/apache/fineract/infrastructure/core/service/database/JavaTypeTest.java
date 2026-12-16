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
import static org.mockito.Mockito.when;

import java.io.FileInputStream;
import java.io.FileReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import org.apache.fineract.infrastructure.configuration.domain.ConfigurationDomainService;
import org.apache.fineract.infrastructure.core.exception.PlatformServiceUnavailableException;
import org.apache.fineract.organisation.monetary.domain.MoneyHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JavaTypeTest {

    @Mock
    private ConfigurationDomainService configurationDomainService;

    @InjectMocks
    private MoneyHelper moneyHelper;

    @Test
    void testForType() {
        assertEquals(JavaType.OBJECT, JavaType.forType(null));
        assertEquals(JavaType.STRING, JavaType.forType(String.class));
        assertEquals(JavaType.ARRAY, JavaType.forType(int[].class));
        assertEquals(JavaType.INT_OBJ, JavaType.forType(Integer.class));
        assertEquals(JavaType.COLLECTION, JavaType.forType(ArrayList.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(Runnable.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(FileReader.class));
        assertEquals(JavaType.OBJECT, JavaType.forType(FileInputStream.class));
    }

    @Test
    void testMatchType() {
        assertTrue(JavaType.OBJECT.matchType(null));
        assertFalse(JavaType.STRING.matchType(null));

        assertTrue(JavaType.STRING.matchType(String.class));
        assertFalse(JavaType.STRING.matchType(Integer.class));

        assertTrue(JavaType.INT.matchType(Integer.class, false));
        assertTrue(JavaType.DOUBLE.matchType(Double.class, false));
        assertFalse(JavaType.INT.matchType(Long.class, false));

        assertTrue(JavaType.LONG.matchType(Integer.class, false));
        assertFalse(JavaType.INT.matchType(Long.class, false));
    }

    @Test
    void testIsDefault() {
        assertTrue(JavaType.BOOLEAN.isDefault(false));
        assertFalse(JavaType.BOOLEAN.isDefault(true));
        assertTrue(JavaType.INT.isDefault(0));
        assertFalse(JavaType.INT.isDefault(1));
        assertTrue(JavaType.LONG.isDefault(0L));
        assertTrue(JavaType.DOUBLE.isDefault(0.0d));
        assertFalse(JavaType.STRING.isDefault("abc"));
    }

    @Test
    @SuppressWarnings("deprecation")
    void testParse() {
        when(configurationDomainService.getRoundingMode()).thenReturn(6); // HALF_EVEN
        moneyHelper.initialize();

        assertEquals(true, JavaType.BOOLEAN.parse("true", null, null));
        assertEquals(123, JavaType.INT.parse("123", null, null));
        assertEquals(456L, JavaType.LONG.parse("456", null, null));
        assertEquals('a', JavaType.CHAR.parse("a", null, null));
        assertNull(JavaType.CHAR.parse("", null, null));
        assertEquals(new BigDecimal("12.34"), JavaType.BIGDECIMAL.parse("12.34", null, null));
        assertEquals(new BigInteger("123456789"), JavaType.BIGINTEGER.parse("123456789", null, null));
        assertEquals("hello", JavaType.STRING.parse("hello", null, null));
        assertEquals(Timestamp.valueOf("2023-01-01 12:00:00"), JavaType.DATETIME.parse("2023-01-01 12:00:00", null, null));
        assertEquals(Time.valueOf("12:00:00"), JavaType.TIME.parse("12:00:00", null, null));
        assertEquals(new Date("2023/01/01"), JavaType.DATE.parse("2023/01/01", null, null));
        assertNull(JavaType.STRING.parse(null, null, null));

        assertThrows(PlatformServiceUnavailableException.class, () -> JavaType.OBJECT.parse("abc", null, null));
    }
}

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
package org.apache.fineract.portfolio.loanproduct.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.apache.fineract.infrastructure.core.data.EnumOptionData;
import org.apache.fineract.portfolio.common.domain.PeriodFrequencyType;
import org.apache.fineract.portfolio.loanproduct.domain.RepaymentStartDateType;
import org.junit.jupiter.api.Test;

class LoanEnumerationsTest {

    @Test
    void testLoanEnumeration() {
        EnumOptionData data1 = LoanEnumerations.loanEnumeration("loanTermFrequencyType", 1);
        assertNotNull(data1);
        assertEquals(1L, data1.getId());

        EnumOptionData data2 = LoanEnumerations.loanEnumeration("termFrequencyType", 2);
        assertNotNull(data2);
        assertEquals(2L, data2.getId());

        EnumOptionData data3 = LoanEnumerations.loanEnumeration("repaymentStartDateType", 1);
        assertNotNull(data3);
        assertEquals(1L, data3.getId());

        EnumOptionData dataNull = LoanEnumerations.loanEnumeration("invalidType", 1);
        assertNull(dataNull);
    }

    @Test
    void testRepaymentStartDateType() {
        EnumOptionData data1 = LoanEnumerations.repaymentStartDateType(1);
        assertEquals(1L, data1.getId());
        assertEquals("repaymentStartDateType.disbursementDate", data1.getCode());

        EnumOptionData data2 = LoanEnumerations.repaymentStartDateType(2);
        assertEquals(2L, data2.getId());
        assertEquals("repaymentStartDateType.submittedOnDate", data2.getCode());

        EnumOptionData dataInvalid = LoanEnumerations.repaymentStartDateType(0);
        assertEquals(0L, dataInvalid.getId());
        assertEquals("repaymentStartDateType.invalid", dataInvalid.getCode());
    }

    @Test
    void testLoanTermFrequencyType() {
        EnumOptionData data = LoanEnumerations.loanTermFrequencyType(1);
        assertEquals(1L, data.getId());
        assertEquals("loanTermFrequency.periodFrequencyType.weeks", data.getCode());

        EnumOptionData dataInvalid = LoanEnumerations.loanTermFrequencyType(-1);
        assertEquals(5L, dataInvalid.getId());
        assertEquals("periodFrequencyType.invalid", dataInvalid.getCode());
    }

    @Test
    void testTermFrequencyType() {
        EnumOptionData data = LoanEnumerations.termFrequencyType(1);
        assertEquals(1L, data.getId());
        assertEquals("termFrequency.periodFrequencyType.weeks", data.getCode());

        EnumOptionData dataInvalid = LoanEnumerations.termFrequencyType(-1);
        assertEquals(5L, dataInvalid.getId());
        assertEquals("periodFrequencyType.invalid", dataInvalid.getCode());
    }
}

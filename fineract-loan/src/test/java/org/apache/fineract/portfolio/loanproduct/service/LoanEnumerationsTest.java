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
        EnumOptionData data1 = LoanEnumerations.loanEnumeration("loanTermFrequencyType", 0);
        assertNotNull(data1);
        assertEquals("loanTermFrequency.periodFrequencyType.days", data1.getCode());

        EnumOptionData data2 = LoanEnumerations.loanEnumeration("termFrequencyType", 1);
        assertNotNull(data2);
        assertEquals("termFrequency.periodFrequencyType.weeks", data2.getCode());

        EnumOptionData data3 = LoanEnumerations.loanEnumeration("repaymentStartDateType", 1);
        assertNotNull(data3);
        assertEquals("repaymentStartDateType.disbursementDate", data3.getCode());

        EnumOptionData dataNull = LoanEnumerations.loanEnumeration("nonExistentType", 1);
        assertNull(dataNull);
    }

    @Test
    void testRepaymentStartDateType() {
        EnumOptionData data1 = LoanEnumerations.repaymentStartDateType(1);
        assertEquals("repaymentStartDateType.disbursementDate", data1.getCode());
        assertEquals("Disbursement Date", data1.getValue());

        EnumOptionData data2 = LoanEnumerations.repaymentStartDateType(2);
        assertEquals("repaymentStartDateType.submittedOnDate", data2.getCode());
        assertEquals("Submitted On Date", data2.getValue());

        EnumOptionData dataInvalid = LoanEnumerations.repaymentStartDateType(0);
        assertEquals("repaymentStartDateType.invalid", dataInvalid.getCode());
        assertEquals("Invalid", dataInvalid.getValue());

        EnumOptionData dataEnum1 = LoanEnumerations.repaymentStartDateType(RepaymentStartDateType.DISBURSEMENT_DATE);
        assertEquals("repaymentStartDateType.disbursementDate", dataEnum1.getCode());

        EnumOptionData dataEnum2 = LoanEnumerations.repaymentStartDateType(RepaymentStartDateType.SUBMITTED_ON_DATE);
        assertEquals("repaymentStartDateType.submittedOnDate", dataEnum2.getCode());
    }

    @Test
    void testLoanTermFrequencyType() {
        EnumOptionData dataDays = LoanEnumerations.loanTermFrequencyType(0);
        assertEquals("loanTermFrequency.periodFrequencyType.days", dataDays.getCode());

        EnumOptionData dataWeeks = LoanEnumerations.loanTermFrequencyType(1);
        assertEquals("loanTermFrequency.periodFrequencyType.weeks", dataWeeks.getCode());

        EnumOptionData dataMonths = LoanEnumerations.loanTermFrequencyType(2);
        assertEquals("loanTermFrequency.periodFrequencyType.months", dataMonths.getCode());

        EnumOptionData dataYears = LoanEnumerations.loanTermFrequencyType(3);
        assertEquals("loanTermFrequency.periodFrequencyType.years", dataYears.getCode());

        EnumOptionData dataInvalid = LoanEnumerations.loanTermFrequencyType(4);
        assertEquals("periodFrequencyType.invalid", dataInvalid.getCode());

        EnumOptionData dataEnum = LoanEnumerations.loanTermFrequencyType(PeriodFrequencyType.DAYS);
        assertEquals("loanTermFrequency.periodFrequencyType.days", dataEnum.getCode());
    }

    @Test
    void testTermFrequencyType() {
        EnumOptionData dataDays = LoanEnumerations.termFrequencyType(0);
        assertEquals("termFrequency.periodFrequencyType.days", dataDays.getCode());

        EnumOptionData dataWeeks = LoanEnumerations.termFrequencyType(1);
        assertEquals("termFrequency.periodFrequencyType.weeks", dataWeeks.getCode());

        EnumOptionData dataMonths = LoanEnumerations.termFrequencyType(2);
        assertEquals("termFrequency.periodFrequencyType.months", dataMonths.getCode());

        EnumOptionData dataYears = LoanEnumerations.termFrequencyType(3);
        assertEquals("termFrequency.periodFrequencyType.years", dataYears.getCode());

        EnumOptionData dataInvalid = LoanEnumerations.termFrequencyType(4);
        assertEquals("periodFrequencyType.invalid", dataInvalid.getCode());

        EnumOptionData dataEnum = LoanEnumerations.termFrequencyType(PeriodFrequencyType.DAYS);
        assertEquals("termFrequency.periodFrequencyType.days", dataEnum.getCode());
    }
}

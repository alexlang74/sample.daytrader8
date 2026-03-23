/**
 * (C) Copyright IBM Corporation 2015.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.ibm.websphere.samples.daytrader.util;

import com.ibm.websphere.samples.daytrader.entities.HoldingDataBean;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FinancialUtilsTest {

    @Test
    void computeGainPositiveBalance() {
        BigDecimal current = new BigDecimal("1500.00");
        BigDecimal open = new BigDecimal("1000.00");
        BigDecimal gain = FinancialUtils.computeGain(current, open);
        assertEquals(new BigDecimal("500.00"), gain);
    }

    @Test
    void computeGainNegativeBalance() {
        BigDecimal current = new BigDecimal("800.00");
        BigDecimal open = new BigDecimal("1000.00");
        BigDecimal gain = FinancialUtils.computeGain(current, open);
        assertEquals(new BigDecimal("-200.00"), gain);
    }

    @Test
    void computeGainZeroWhenEqual() {
        BigDecimal value = new BigDecimal("1000.00");
        BigDecimal gain = FinancialUtils.computeGain(value, value);
        assertEquals(BigDecimal.ZERO.setScale(2), gain);
    }

    @Test
    void computeGainPercentPositiveGain() {
        BigDecimal current = new BigDecimal("110.00");
        BigDecimal open = new BigDecimal("100.00");
        BigDecimal gainPercent = FinancialUtils.computeGainPercent(current, open);
        // (110/100 - 1) * 100 = 10.0
        assertEquals(0, gainPercent.compareTo(new BigDecimal("10.0")));
    }

    @Test
    void computeGainPercentNegativeGain() {
        BigDecimal current = new BigDecimal("90.00");
        BigDecimal open = new BigDecimal("100.00");
        BigDecimal gainPercent = FinancialUtils.computeGainPercent(current, open);
        // (90/100 - 1) * 100 = -10.0
        assertTrue(gainPercent.compareTo(BigDecimal.ZERO) < 0);
    }

    @Test
    void computeGainPercentReturnsZeroWhenOpenBalanceIsZero() {
        BigDecimal current = new BigDecimal("100.00");
        BigDecimal open = new BigDecimal("0.00");
        BigDecimal gainPercent = FinancialUtils.computeGainPercent(current, open);
        assertEquals(FinancialUtils.ZERO, gainPercent);
    }

    @Test
    void computeHoldingsTotalWithHoldings() {
        List<HoldingDataBean> holdings = new ArrayList<>();

        HoldingDataBean h1 = new HoldingDataBean(1, 100.0, new BigDecimal("10.00"), new Date(), "s:1");
        HoldingDataBean h2 = new HoldingDataBean(2, 50.0, new BigDecimal("20.00"), new Date(), "s:2");
        holdings.add(h1);
        holdings.add(h2);

        BigDecimal total = FinancialUtils.computeHoldingsTotal(holdings);
        // 100 * 10 + 50 * 20 = 1000 + 1000 = 2000
        assertEquals(new BigDecimal("2000.00"), total);
    }

    @Test
    void computeHoldingsTotalWithNullCollection() {
        BigDecimal total = FinancialUtils.computeHoldingsTotal(null);
        assertEquals(BigDecimal.ZERO.setScale(2), total);
    }

    @Test
    void computeHoldingsTotalWithEmptyCollection() {
        BigDecimal total = FinancialUtils.computeHoldingsTotal(new ArrayList<>());
        assertEquals(BigDecimal.ZERO.setScale(2), total);
    }

    @Test
    void printGainHTMLPositiveGainUsesGreenAndArrowUp() {
        String html = FinancialUtils.printGainHTML(new BigDecimal("100.00"));
        assertTrue(html.contains("009900"), "Positive gain should be green");
        assertTrue(html.contains("arrowup.gif"), "Positive gain should show up arrow");
    }

    @Test
    void printGainHTMLNegativeGainUsesRedAndArrowDown() {
        String html = FinancialUtils.printGainHTML(new BigDecimal("-50.00"));
        assertTrue(html.contains("ff0000"), "Negative gain should be red");
        assertTrue(html.contains("arrowdown.gif"), "Negative gain should show down arrow");
    }

    @Test
    void printChangeHTMLPositiveChangeUsesGreenColor() {
        String html = FinancialUtils.printChangeHTML(5.0);
        assertTrue(html.contains("009900"));
        assertTrue(html.contains("arrowup.gif"));
    }

    @Test
    void printChangeHTMLNegativeChangeUsesRedColor() {
        String html = FinancialUtils.printChangeHTML(-3.0);
        assertTrue(html.contains("ff0000"));
        assertTrue(html.contains("arrowdown.gif"));
    }

    @Test
    void printGainPercentHTMLPositiveIncludesPercentSign() {
        String html = FinancialUtils.printGainPercentHTML(new BigDecimal("10.00"));
        assertTrue(html.contains("%"));
        assertTrue(html.contains("+"));
        assertTrue(html.contains("009900"));
    }

    @Test
    void printGainPercentHTMLNegativeIncludesPercentSign() {
        String html = FinancialUtils.printGainPercentHTML(new BigDecimal("-5.00"));
        assertTrue(html.contains("%"));
        assertTrue(html.contains("ff0000"));
    }

    @Test
    void printQuoteLinkContainsSymbolAndURL() {
        String link = FinancialUtils.printQuoteLink("s:1");
        assertTrue(link.contains("s:1"));
        assertTrue(link.contains("app?action=quotes"));
    }

    @Test
    void constantsHaveExpectedValues() {
        assertEquals(BigDecimal.ROUND_HALF_UP, FinancialUtils.ROUND);
        assertEquals(2, FinancialUtils.SCALE);
        assertEquals(0, FinancialUtils.ZERO.compareTo(BigDecimal.ZERO.setScale(2)));
        assertEquals(0, FinancialUtils.ONE.compareTo(BigDecimal.ONE.setScale(2)));
        assertEquals(0, FinancialUtils.HUNDRED.compareTo(new BigDecimal("100").setScale(2)));
    }
}

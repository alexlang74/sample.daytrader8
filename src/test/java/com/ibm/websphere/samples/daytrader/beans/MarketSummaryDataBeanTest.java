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
package com.ibm.websphere.samples.daytrader.beans;

import com.ibm.websphere.samples.daytrader.entities.QuoteDataBean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class MarketSummaryDataBeanTest {

    private MarketSummaryDataBean summary;
    private Collection<QuoteDataBean> gainers;
    private Collection<QuoteDataBean> losers;

    @BeforeEach
    void setUp() {
        gainers = new ArrayList<>();
        gainers.add(new QuoteDataBean("s:1", "Gainer Corp", 10000.0,
                new BigDecimal("120.00"), new BigDecimal("100.00"),
                new BigDecimal("98.00"), new BigDecimal("125.00"), 20.0));

        losers = new ArrayList<>();
        losers.add(new QuoteDataBean("s:2", "Loser Corp", 5000.0,
                new BigDecimal("80.00"), new BigDecimal("100.00"),
                new BigDecimal("78.00"), new BigDecimal("102.00"), -20.0));

        summary = new MarketSummaryDataBean(
                new BigDecimal("11000.00"),
                new BigDecimal("10000.00"),
                500000.0,
                gainers,
                losers
        );
    }

    @Test
    void constructorSetsAllFields() {
        assertEquals(new BigDecimal("11000.00"), summary.getTSIA());
        assertEquals(new BigDecimal("10000.00"), summary.getOpenTSIA());
        assertEquals(500000.0, summary.getVolume(), 0.001);
        assertSame(gainers, summary.getTopGainers());
        assertSame(losers, summary.getTopLosers());
        assertNotNull(summary.getSummaryDate());
    }

    @Test
    void defaultConstructorCreatesEmptyBean() {
        MarketSummaryDataBean bean = new MarketSummaryDataBean();
        assertNull(bean.getTSIA());
        assertNull(bean.getOpenTSIA());
        assertNull(bean.getTopGainers());
        assertNull(bean.getTopLosers());
    }

    @Test
    void getGainPercentComputedOnConstruction() {
        BigDecimal gainPct = summary.getGainPercent();
        assertNotNull(gainPct);
        // TSIA=11000, openTSIA=10000 => gain% = (11000/10000 - 1) * 100 = 10%
        assertTrue(gainPct.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void getGainPercentLazilyCachedWhenSetViaSetters() {
        MarketSummaryDataBean bean = new MarketSummaryDataBean();
        bean.setTSIA(new BigDecimal("9000.00"));
        bean.setOpenTSIA(new BigDecimal("10000.00"));
        BigDecimal pct = bean.getGainPercent();
        assertNotNull(pct);
        assertTrue(pct.compareTo(BigDecimal.ZERO) < 0, "Should be negative gain");
    }

    @Test
    void settersRoundTrip() {
        BigDecimal newTSIA = new BigDecimal("12000.00");
        summary.setTSIA(newTSIA);
        assertEquals(newTSIA, summary.getTSIA());

        BigDecimal newOpenTSIA = new BigDecimal("11500.00");
        summary.setOpenTSIA(newOpenTSIA);
        assertEquals(newOpenTSIA, summary.getOpenTSIA());

        summary.setVolume(750000.0);
        assertEquals(750000.0, summary.getVolume(), 0.001);

        Collection<QuoteDataBean> newGainers = new ArrayList<>();
        summary.setTopGainers(newGainers);
        assertSame(newGainers, summary.getTopGainers());

        Collection<QuoteDataBean> newLosers = new ArrayList<>();
        summary.setTopLosers(newLosers);
        assertSame(newLosers, summary.getTopLosers());

        Date newDate = new Date();
        summary.setSummaryDate(newDate);
        assertEquals(newDate, summary.getSummaryDate());
    }

    @Test
    void toStringContainsTSIA() {
        String str = summary.toString();
        assertTrue(str.contains("11000"));
    }

    @Test
    void toStringWithNullGainersOrLosers() {
        summary.setTopGainers(null);
        summary.setTopLosers(null);
        String str = summary.toString();
        assertNotNull(str);
        assertTrue(str.contains("11000"));
    }

    @Test
    void toHTMLContainsTSIA() {
        String html = summary.toHTML();
        assertTrue(html.contains("11000"));
    }

    @Test
    void toHTMLWithNullCollectionsDoesNotThrow() {
        summary.setTopGainers(null);
        summary.setTopLosers(null);
        assertDoesNotThrow(() -> summary.toHTML());
    }

    @Test
    void toJSONContainsTSIAAndVolume() {
        javax.json.JsonObject json = summary.toJSON();
        assertNotNull(json);
        assertTrue(json.containsKey("tsia"));
        assertTrue(json.containsKey("volume"));
        assertTrue(json.containsKey("date"));
    }

    @Test
    void toJSONContainsGainerAndLoserEntries() {
        javax.json.JsonObject json = summary.toJSON();
        assertTrue(json.containsKey("gainer1_stock"));
        assertTrue(json.containsKey("loser1_stock"));
    }

    @Test
    void getRandomInstanceReturnsValidBean() {
        MarketSummaryDataBean random = MarketSummaryDataBean.getRandomInstance();
        assertNotNull(random);
        assertNotNull(random.getTSIA());
        assertNotNull(random.getOpenTSIA());
        assertNotNull(random.getTopGainers());
        assertNotNull(random.getTopLosers());
        assertFalse(random.getTopGainers().isEmpty());
        assertFalse(random.getTopLosers().isEmpty());
    }
}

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
package com.ibm.websphere.samples.daytrader.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class QuoteDataBeanTest {

    private QuoteDataBean quote;

    @BeforeEach
    void setUp() {
        quote = new QuoteDataBean(
                "s:1",
                "Acme Incorporated",
                500000.0,
                new BigDecimal("100.00"),
                new BigDecimal("95.00"),
                new BigDecimal("90.00"),
                new BigDecimal("110.00"),
                2.5
        );
    }

    @Test
    void constructorSetsAllFields() {
        assertEquals("s:1", quote.getSymbol());
        assertEquals("Acme Incorporated", quote.getCompanyName());
        assertEquals(500000.0, quote.getVolume(), 0.001);
        assertEquals(new BigDecimal("100.00"), quote.getPrice());
        assertEquals(new BigDecimal("95.00"), quote.getOpen());
        assertEquals(new BigDecimal("90.00"), quote.getLow());
        assertEquals(new BigDecimal("110.00"), quote.getHigh());
        assertEquals(2.5, quote.getChange(), 0.001);
    }

    @Test
    void symbolOnlyConstructorSetsSymbol() {
        QuoteDataBean q = new QuoteDataBean("s:42");
        assertEquals("s:42", q.getSymbol());
        assertNull(q.getCompanyName());
        assertNull(q.getPrice());
    }

    @Test
    void defaultConstructorCreatesEmptyBean() {
        QuoteDataBean q = new QuoteDataBean();
        assertNull(q.getSymbol());
        assertNull(q.getPrice());
    }

    @Test
    void settersRoundTrip() {
        quote.setSymbol("s:999");
        assertEquals("s:999", quote.getSymbol());

        quote.setCompanyName("New Corp");
        assertEquals("New Corp", quote.getCompanyName());

        quote.setVolume(1000000.0);
        assertEquals(1000000.0, quote.getVolume(), 0.001);

        BigDecimal newPrice = new BigDecimal("200.00");
        quote.setPrice(newPrice);
        assertEquals(newPrice, quote.getPrice());

        quote.setChange(-1.5);
        assertEquals(-1.5, quote.getChange(), 0.001);

        BigDecimal newHigh = new BigDecimal("210.00");
        quote.setHigh(newHigh);
        assertEquals(newHigh, quote.getHigh());

        BigDecimal newLow = new BigDecimal("190.00");
        quote.setLow(newLow);
        assertEquals(newLow, quote.getLow());

        BigDecimal newOpen = new BigDecimal("195.00");
        quote.setOpen(newOpen);
        assertEquals(newOpen, quote.getOpen());
    }

    @Test
    void equalsReturnsTrueForSameSymbol() {
        QuoteDataBean other = new QuoteDataBean("s:1");
        assertEquals(quote, other);
    }

    @Test
    void equalsReturnsFalseForDifferentSymbol() {
        QuoteDataBean other = new QuoteDataBean("s:2");
        assertNotEquals(quote, other);
    }

    @Test
    void equalsReturnsFalseForNonQuoteDataBean() {
        assertNotEquals(quote, "not a quote");
    }

    @Test
    void hashCodeConsistentWithSymbol() {
        QuoteDataBean other = new QuoteDataBean("s:1");
        assertEquals(quote.hashCode(), other.hashCode());
    }

    @Test
    void equalsBothNullSymbolsAreEqual() {
        QuoteDataBean a = new QuoteDataBean();
        QuoteDataBean b = new QuoteDataBean();
        assertEquals(a, b);
    }

    @Test
    void toStringContainsSymbol() {
        assertTrue(quote.toString().contains("s:1"));
    }

    @Test
    void toHTMLContainsCompanyName() {
        assertTrue(quote.toHTML().contains("Acme Incorporated"));
    }

    @Test
    void getRandomInstanceReturnsValidBean() {
        QuoteDataBean random = QuoteDataBean.getRandomInstance();
        assertNotNull(random);
        assertNotNull(random.getSymbol());
        assertNotNull(random.getPrice());
    }
}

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
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class HoldingDataBeanTest {

    private HoldingDataBean holding;
    private Date purchaseDate;

    @BeforeEach
    void setUp() {
        purchaseDate = new Date();
        holding = new HoldingDataBean(
                10,
                150.0,
                new BigDecimal("45.50"),
                purchaseDate,
                "s:5"
        );
    }

    @Test
    void constructorWithIdSetsAllFields() {
        assertEquals(10, holding.getHoldingID());
        assertEquals(150.0, holding.getQuantity(), 0.001);
        assertEquals(new BigDecimal("45.50"), holding.getPurchasePrice());
        assertEquals(purchaseDate, holding.getPurchaseDate());
        assertEquals("s:5", holding.getQuoteID());
    }

    @Test
    void defaultConstructorCreatesEmptyBean() {
        HoldingDataBean bean = new HoldingDataBean();
        assertNull(bean.getHoldingID());
        assertNull(bean.getPurchasePrice());
    }

    @Test
    void settersRoundTrip() {
        holding.setHoldingID(99);
        assertEquals(99, holding.getHoldingID());

        holding.setQuantity(200.0);
        assertEquals(200.0, holding.getQuantity(), 0.001);

        BigDecimal newPrice = new BigDecimal("60.00");
        holding.setPurchasePrice(newPrice);
        assertEquals(newPrice, holding.getPurchasePrice());

        Date newDate = new Date(System.currentTimeMillis() - 3600000L);
        holding.setPurchaseDate(newDate);
        assertEquals(newDate, holding.getPurchaseDate());

        holding.setQuoteID("s:99");
        assertEquals("s:99", holding.getQuoteID());
    }

    @Test
    void getQuoteIDReturnsQuoteSymbolWhenQuoteIsSet() {
        QuoteDataBean quote = new QuoteDataBean("s:77");
        holding.setQuote(quote);
        assertEquals("s:77", holding.getQuoteID());
    }

    @Test
    void getQuoteIDReturnsTransientQuoteIDWhenNoQuote() {
        assertEquals("s:5", holding.getQuoteID());
    }

    @Test
    void equalsReturnsTrueForSameHoldingID() {
        HoldingDataBean other = new HoldingDataBean();
        other.setHoldingID(10);
        assertEquals(holding, other);
    }

    @Test
    void equalsReturnsFalseForDifferentHoldingID() {
        HoldingDataBean other = new HoldingDataBean();
        other.setHoldingID(99);
        assertNotEquals(holding, other);
    }

    @Test
    void equalsReturnsFalseForNonHoldingDataBean() {
        assertNotEquals(holding, "not a holding");
    }

    @Test
    void hashCodeConsistentWithHoldingID() {
        HoldingDataBean other = new HoldingDataBean();
        other.setHoldingID(10);
        assertEquals(holding.hashCode(), other.hashCode());
    }

    @Test
    void equalsBothNullHoldingIDsAreEqual() {
        HoldingDataBean a = new HoldingDataBean();
        HoldingDataBean b = new HoldingDataBean();
        assertEquals(a, b);
    }

    @Test
    void toStringContainsHoldingID() {
        assertTrue(holding.toString().contains("10"));
    }

    @Test
    void toHTMLContainsQuantity() {
        assertTrue(holding.toHTML().contains("150"));
    }

    @Test
    void getRandomInstanceReturnsValidBean() {
        HoldingDataBean random = HoldingDataBean.getRandomInstance();
        assertNotNull(random);
        assertNotNull(random.getHoldingID());
        assertNotNull(random.getPurchasePrice());
        assertTrue(random.getQuantity() > 0);
    }

    @Test
    void setAccountAndGetAccount() {
        AccountDataBean acct = new AccountDataBean();
        acct.setAccountID(55);
        holding.setAccount(acct);
        assertSame(acct, holding.getAccount());
    }
}

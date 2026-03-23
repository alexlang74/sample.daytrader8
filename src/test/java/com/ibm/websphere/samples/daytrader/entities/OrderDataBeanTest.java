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

class OrderDataBeanTest {

    private OrderDataBean buyOrder;
    private OrderDataBean sellOrder;

    @BeforeEach
    void setUp() {
        buyOrder = new OrderDataBean(
                1,
                "buy",
                "open",
                new Date(),
                null,
                100.0,
                new BigDecimal("50.00"),
                new BigDecimal("24.95"),
                "s:1"
        );
        sellOrder = new OrderDataBean(
                2,
                "sell",
                "completed",
                new Date(),
                new Date(),
                50.0,
                new BigDecimal("55.00"),
                new BigDecimal("24.95"),
                "s:1"
        );
    }

    @Test
    void constructorSetsAllFields() {
        assertEquals(1, buyOrder.getOrderID());
        assertEquals("buy", buyOrder.getOrderType());
        assertEquals("open", buyOrder.getOrderStatus());
        assertEquals(100.0, buyOrder.getQuantity(), 0.001);
        assertEquals(new BigDecimal("50.00"), buyOrder.getPrice());
        assertEquals(new BigDecimal("24.95"), buyOrder.getOrderFee());
        assertEquals("s:1", buyOrder.getSymbol());
    }

    @Test
    void defaultConstructorCreatesEmptyBean() {
        OrderDataBean bean = new OrderDataBean();
        assertNull(bean.getOrderID());
        assertNull(bean.getOrderType());
        assertNull(bean.getOrderStatus());
    }

    @Test
    void isBuyReturnsTrueForBuyOrder() {
        assertTrue(buyOrder.isBuy());
        assertFalse(buyOrder.isSell());
    }

    @Test
    void isSellReturnsTrueForSellOrder() {
        assertTrue(sellOrder.isSell());
        assertFalse(sellOrder.isBuy());
    }

    @Test
    void isBuyIsCaseInsensitive() {
        buyOrder.setOrderType("BUY");
        assertTrue(buyOrder.isBuy());
        buyOrder.setOrderType("Buy");
        assertTrue(buyOrder.isBuy());
    }

    @Test
    void isSellIsCaseInsensitive() {
        sellOrder.setOrderType("SELL");
        assertTrue(sellOrder.isSell());
        sellOrder.setOrderType("Sell");
        assertTrue(sellOrder.isSell());
    }

    @Test
    void isOpenReturnsTrueWhenStatusIsOpen() {
        buyOrder.setOrderStatus("open");
        assertTrue(buyOrder.isOpen());
    }

    @Test
    void isOpenReturnsTrueWhenStatusIsProcessing() {
        buyOrder.setOrderStatus("processing");
        assertTrue(buyOrder.isOpen());
    }

    @Test
    void isOpenReturnsFalseWhenStatusIsCompleted() {
        assertFalse(sellOrder.isOpen());
    }

    @Test
    void isCompletedReturnsTrueForCompletedStatus() {
        sellOrder.setOrderStatus("completed");
        assertTrue(sellOrder.isCompleted());
    }

    @Test
    void isCompletedReturnsTrueForAlertCompleted() {
        sellOrder.setOrderStatus("alertCompleted");
        assertTrue(sellOrder.isCompleted());
    }

    @Test
    void isCompletedReturnsTrueForCancelled() {
        sellOrder.setOrderStatus("cancelled");
        assertTrue(sellOrder.isCompleted());
    }

    @Test
    void isCompletedReturnsFalseForOpenStatus() {
        assertFalse(buyOrder.isCompleted());
    }

    @Test
    void isCancelledReturnsTrueWhenCancelled() {
        buyOrder.setOrderStatus("cancelled");
        assertTrue(buyOrder.isCancelled());
    }

    @Test
    void isCancelledReturnsFalseWhenOpen() {
        assertFalse(buyOrder.isCancelled());
    }

    @Test
    void cancelSetsCancelledStatus() {
        buyOrder.cancel();
        assertEquals("cancelled", buyOrder.getOrderStatus());
        assertTrue(buyOrder.isCancelled());
    }

    @Test
    void getSymbolReturnsTransientSymbolWhenNoQuote() {
        assertEquals("s:1", buyOrder.getSymbol());
    }

    @Test
    void getSymbolReturnsQuoteSymbolWhenQuoteIsSet() {
        QuoteDataBean quote = new QuoteDataBean("s:99");
        buyOrder.setQuote(quote);
        assertEquals("s:99", buyOrder.getSymbol());
    }

    @Test
    void equalsReturnsTrueForSameOrderID() {
        OrderDataBean other = new OrderDataBean();
        other.setOrderID(1);
        assertEquals(buyOrder, other);
    }

    @Test
    void equalsReturnsFalseForDifferentOrderID() {
        assertNotEquals(buyOrder, sellOrder);
    }

    @Test
    void equalsReturnsFalseForNonOrderDataBean() {
        assertNotEquals(buyOrder, "not an order");
    }

    @Test
    void hashCodeConsistentWithOrderID() {
        OrderDataBean other = new OrderDataBean();
        other.setOrderID(1);
        assertEquals(buyOrder.hashCode(), other.hashCode());
    }

    @Test
    void toStringContainsOrderID() {
        assertTrue(buyOrder.toString().contains("1"));
    }

    @Test
    void toHTMLContainsOrderType() {
        assertTrue(buyOrder.toHTML().contains("buy"));
    }

    @Test
    void getRandomInstanceReturnsValidBean() {
        OrderDataBean random = OrderDataBean.getRandomInstance();
        assertNotNull(random);
        assertNotNull(random.getOrderType());
        assertTrue(random.isBuy() || random.isSell());
    }

    @Test
    void settersRoundTrip() {
        buyOrder.setOrderID(999);
        assertEquals(999, buyOrder.getOrderID());

        buyOrder.setQuantity(200.0);
        assertEquals(200.0, buyOrder.getQuantity(), 0.001);

        BigDecimal newPrice = new BigDecimal("75.50");
        buyOrder.setPrice(newPrice);
        assertEquals(newPrice, buyOrder.getPrice());

        Date now = new Date();
        buyOrder.setCompletionDate(now);
        assertEquals(now, buyOrder.getCompletionDate());
    }
}

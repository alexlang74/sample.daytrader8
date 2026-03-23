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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TradeConfigTest {

    @BeforeEach
    void resetDefaults() {
        TradeConfig.setRunTimeMode(TradeConfig.EJB3);
        TradeConfig.setOrderProcessingMode(TradeConfig.SYNCH);
        TradeConfig.setMAX_USERS(15000);
        TradeConfig.setMAX_QUOTES(10000);
        TradeConfig.setMAX_HOLDINGS(10);
        TradeConfig.setUpdateQuotePrices(true);
        TradeConfig.setMarketSummaryInterval(20);
        TradeConfig.setDisplayOrderAlerts(true);
    }

    // --- Runtime mode ---

    @Test
    void defaultRunTimeModeIsEJB3() {
        assertEquals(TradeConfig.EJB3, TradeConfig.getRunTimeMode());
    }

    @Test
    void setRunTimeModeUpdatesValue() {
        TradeConfig.setRunTimeMode(TradeConfig.DIRECT);
        assertEquals(TradeConfig.DIRECT, TradeConfig.getRunTimeMode());

        TradeConfig.setRunTimeMode(TradeConfig.SESSION_TO_DIRECT);
        assertEquals(TradeConfig.SESSION_TO_DIRECT, TradeConfig.getRunTimeMode());
    }

    @Test
    void runTimeModeConstantsAreDistinct() {
        assertNotEquals(TradeConfig.EJB3, TradeConfig.DIRECT);
        assertNotEquals(TradeConfig.EJB3, TradeConfig.SESSION_TO_DIRECT);
        assertNotEquals(TradeConfig.DIRECT, TradeConfig.SESSION_TO_DIRECT);
    }

    // --- Order processing mode ---

    @Test
    void defaultOrderProcessingModeIsSynch() {
        assertEquals(TradeConfig.SYNCH, TradeConfig.getOrderProcessingMode());
    }

    @Test
    void setOrderProcessingModeUpdatesValue() {
        TradeConfig.setOrderProcessingMode(TradeConfig.ASYNCH);
        assertEquals(TradeConfig.ASYNCH, TradeConfig.getOrderProcessingMode());
    }

    // --- MAX_USERS / MAX_QUOTES / MAX_HOLDINGS ---

    @Test
    void defaultMaxUsersIs15000() {
        assertEquals(15000, TradeConfig.getMAX_USERS());
    }

    @Test
    void setMaxUsersUpdatesValue() {
        TradeConfig.setMAX_USERS(500);
        assertEquals(500, TradeConfig.getMAX_USERS());
    }

    @Test
    void defaultMaxQuotesIs10000() {
        assertEquals(10000, TradeConfig.getMAX_QUOTES());
    }

    @Test
    void setMaxQuotesUpdatesValue() {
        TradeConfig.setMAX_QUOTES(200);
        assertEquals(200, TradeConfig.getMAX_QUOTES());
    }

    @Test
    void defaultMaxHoldingsIs10() {
        assertEquals(10, TradeConfig.getMAX_HOLDINGS());
    }

    @Test
    void setMaxHoldingsUpdatesValue() {
        TradeConfig.setMAX_HOLDINGS(25);
        assertEquals(25, TradeConfig.getMAX_HOLDINGS());
    }

    // --- Order fee ---

    @Test
    void getOrderFeeBuyReturnsFee() {
        BigDecimal fee = TradeConfig.getOrderFee("BUY");
        assertTrue(fee.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void getOrderFeeSellReturnsFee() {
        BigDecimal fee = TradeConfig.getOrderFee("SELL");
        assertTrue(fee.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void getOrderFeeBuyAndSellReturnSameAmount() {
        assertEquals(TradeConfig.getOrderFee("BUY"), TradeConfig.getOrderFee("SELL"));
    }

    @Test
    void getOrderFeeCashReturnsZero() {
        BigDecimal fee = TradeConfig.getOrderFee("cash");
        assertEquals(0, fee.compareTo(BigDecimal.ZERO));
    }

    @Test
    void getOrderFeeIsCaseInsensitive() {
        BigDecimal feeUpper = TradeConfig.getOrderFee("BUY");
        BigDecimal feeLower = TradeConfig.getOrderFee("buy");
        BigDecimal feeMixed = TradeConfig.getOrderFee("Buy");
        assertEquals(feeUpper, feeLower);
        assertEquals(feeUpper, feeMixed);
    }

    // --- Update quote prices ---

    @Test
    void defaultUpdateQuotePricesIsTrue() {
        assertTrue(TradeConfig.getUpdateQuotePrices());
    }

    @Test
    void setUpdateQuotePricesUpdatesValue() {
        TradeConfig.setUpdateQuotePrices(false);
        assertFalse(TradeConfig.getUpdateQuotePrices());
    }

    // --- Market summary interval ---

    @Test
    void defaultMarketSummaryIntervalIs20() {
        assertEquals(20, TradeConfig.getMarketSummaryInterval());
    }

    @Test
    void setMarketSummaryIntervalUpdatesValue() {
        TradeConfig.setMarketSummaryInterval(60);
        assertEquals(60, TradeConfig.getMarketSummaryInterval());
    }

    // --- Random number generators ---

    @Test
    void rndIntReturnsBoundedValue() {
        for (int i = 0; i < 100; i++) {
            int val = TradeConfig.rndInt(50);
            assertTrue(val >= 0 && val < 50, "rndInt should be in [0, 50)");
        }
    }

    @Test
    void rndFloatReturnsBoundedValue() {
        for (int i = 0; i < 100; i++) {
            float val = TradeConfig.rndFloat(100);
            assertTrue(val >= 0f && val < 100f, "rndFloat should be in [0, 100)");
        }
    }

    @Test
    void rndBigDecimalReturnsPositiveScaledValue() {
        BigDecimal val = TradeConfig.rndBigDecimal(1000.0f);
        assertNotNull(val);
        assertTrue(val.compareTo(BigDecimal.ZERO) >= 0);
        assertEquals(2, val.scale());
    }

    @Test
    void rndSymbolHasExpectedPrefix() {
        String symbol = TradeConfig.rndSymbol();
        assertTrue(symbol.startsWith("s:"), "Symbol should start with 's:'");
    }

    @Test
    void rndUserIDHasExpectedPrefix() {
        String uid = TradeConfig.rndUserID();
        assertTrue(uid.startsWith("uid:"), "UserID should start with 'uid:'");
    }

    @Test
    void rndAddressHasExpectedSuffix() {
        String address = TradeConfig.rndAddress();
        assertTrue(address.endsWith("Oak St."));
    }

    @Test
    void rndEmailContainsAtSign() {
        String email = TradeConfig.rndEmail("uid1");
        assertTrue(email.contains("@"));
    }

    @Test
    void rndFullNameContainsFirstAndLast() {
        String name = TradeConfig.rndFullName();
        assertTrue(name.contains("first:"));
        assertTrue(name.contains("last:"));
    }

    @Test
    void rndCreditCardContainsDashes() {
        String cc = TradeConfig.rndCreditCard();
        assertTrue(cc.contains("-"));
    }

    @Test
    void randomReturnsValueInZeroToOne() {
        for (int i = 0; i < 50; i++) {
            double val = TradeConfig.random();
            assertTrue(val >= 0.0 && val < 1.0);
        }
    }

    @Test
    void nextUserIDReturnsSequentialIDs() {
        String first = TradeConfig.nextUserID();
        String second = TradeConfig.nextUserID();
        assertNotEquals(first, second);
        assertTrue(first.startsWith("uid:"));
        assertTrue(second.startsWith("uid:"));
    }

    @Test
    void rndNewUserIDHasPrefix() {
        String id = TradeConfig.rndNewUserID();
        assertTrue(id.startsWith(TradeConfig.newUserPrefix));
    }

    @Test
    void rndPriceIsPositive() {
        for (int i = 0; i < 20; i++) {
            float price = TradeConfig.rndPrice();
            assertTrue(price > 0f);
        }
    }

    @Test
    void rndQuantityIsPositive() {
        for (int i = 0; i < 20; i++) {
            float qty = TradeConfig.rndQuantity();
            assertTrue(qty > 0f);
        }
    }

    @Test
    void getPageReturnsNonNullPath() {
        String page = TradeConfig.getPage(TradeConfig.HOME_PAGE);
        assertNotNull(page);
        assertTrue(page.endsWith(".jsp"));
    }

    @Test
    void getRunTimeModeNamesReturnsArray() {
        String[] names = TradeConfig.getRunTimeModeNames();
        assertNotNull(names);
        assertTrue(names.length > 0);
    }

    @Test
    void getOrderProcessingModeNamesReturnsArray() {
        String[] names = TradeConfig.getOrderProcessingModeNames();
        assertNotNull(names);
        assertTrue(names.length > 0);
    }

    @Test
    void setConfigParamMaxUsersUpdatesMaxUsers() {
        TradeConfig.setConfigParam("maxUsers", "250");
        assertEquals(250, TradeConfig.getMAX_USERS());
    }

    @Test
    void setConfigParamMaxQuotesUpdatesMaxQuotes() {
        TradeConfig.setConfigParam("maxQuotes", "500");
        assertEquals(500, TradeConfig.getMAX_QUOTES());
    }

    @Test
    void setConfigParamNullParmIsIgnored() {
        int before = TradeConfig.getMAX_USERS();
        TradeConfig.setConfigParam(null, "100");
        assertEquals(before, TradeConfig.getMAX_USERS());
    }

    @Test
    void setConfigParamNullValueIsIgnored() {
        int before = TradeConfig.getMAX_USERS();
        TradeConfig.setConfigParam("maxUsers", null);
        assertEquals(before, TradeConfig.getMAX_USERS());
    }

    @Test
    void incrementScenarioCountIncrements() {
        int before = TradeConfig.getScenarioCount();
        TradeConfig.incrementScenarioCount();
        assertEquals(before + 1, TradeConfig.getScenarioCount());
    }

    @Test
    void getRandomPriceChangeFactorIsPositive() {
        for (int i = 0; i < 50; i++) {
            BigDecimal factor = TradeConfig.getRandomPriceChangeFactor();
            assertTrue(factor.compareTo(BigDecimal.ZERO) > 0);
        }
    }

    @Test
    void displayOrderAlertsDefaultIsTrue() {
        assertTrue(TradeConfig.getDisplayOrderAlerts());
    }

    @Test
    void setDisplayOrderAlertsUpdatesValue() {
        TradeConfig.setDisplayOrderAlerts(false);
        assertFalse(TradeConfig.getDisplayOrderAlerts());
    }

    @Test
    void pennyStockPriceConstantIsSet() {
        assertNotNull(TradeConfig.PENNY_STOCK_PRICE);
        assertEquals(0, TradeConfig.PENNY_STOCK_PRICE.compareTo(new BigDecimal("0.01")));
    }

    @Test
    void maximumStockPriceConstantIsSet() {
        assertNotNull(TradeConfig.MAXIMUM_STOCK_PRICE);
        assertTrue(TradeConfig.MAXIMUM_STOCK_PRICE.compareTo(BigDecimal.ZERO) > 0);
    }
}

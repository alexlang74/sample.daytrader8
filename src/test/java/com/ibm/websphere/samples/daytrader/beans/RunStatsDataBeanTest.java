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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RunStatsDataBeanTest {

    private RunStatsDataBean stats;

    @BeforeEach
    void setUp() {
        stats = new RunStatsDataBean();
    }

    @Test
    void defaultConstructorInitializesAllCountsToZero() {
        assertEquals(0, stats.getTradeUserCount());
        assertEquals(0, stats.getTradeStockCount());
        assertEquals(0, stats.getNewUserCount());
        assertEquals(0, stats.getSumLoginCount());
        assertEquals(0, stats.getSumLogoutCount());
        assertEquals(0, stats.getHoldingCount());
        assertEquals(0, stats.getOrderCount());
        assertEquals(0, stats.getBuyOrderCount());
        assertEquals(0, stats.getSellOrderCount());
        assertEquals(0, stats.getCancelledOrderCount());
        assertEquals(0, stats.getOpenOrderCount());
        assertEquals(0, stats.getDeletedOrderCount());
    }

    @Test
    void setTradeUserCountUpdatesValue() {
        stats.setTradeUserCount(500);
        assertEquals(500, stats.getTradeUserCount());
    }

    @Test
    void setTradeStockCountUpdatesValue() {
        stats.setTradeStockCount(200);
        assertEquals(200, stats.getTradeStockCount());
    }

    @Test
    void setNewUserCountUpdatesValue() {
        stats.setNewUserCount(10);
        assertEquals(10, stats.getNewUserCount());
    }

    @Test
    void setSumLoginCountUpdatesValue() {
        stats.setSumLoginCount(1000);
        assertEquals(1000, stats.getSumLoginCount());
    }

    @Test
    void setSumLogoutCountUpdatesValue() {
        stats.setSumLogoutCount(900);
        assertEquals(900, stats.getSumLogoutCount());
    }

    @Test
    void setHoldingCountUpdatesValue() {
        stats.setHoldingCount(350);
        assertEquals(350, stats.getHoldingCount());
    }

    @Test
    void setOrderCountUpdatesValue() {
        stats.setOrderCount(750);
        assertEquals(750, stats.getOrderCount());
    }

    @Test
    void setBuyOrderCountUpdatesValue() {
        stats.setBuyOrderCount(400);
        assertEquals(400, stats.getBuyOrderCount());
    }

    @Test
    void setSellOrderCountUpdatesValue() {
        stats.setSellOrderCount(300);
        assertEquals(300, stats.getSellOrderCount());
    }

    @Test
    void setCancelledOrderCountUpdatesValue() {
        stats.setCancelledOrderCount(50);
        assertEquals(50, stats.getCancelledOrderCount());
    }

    @Test
    void setOpenOrderCountUpdatesValue() {
        stats.setOpenOrderCount(25);
        assertEquals(25, stats.getOpenOrderCount());
    }

    @Test
    void setDeletedOrderCountUpdatesValue() {
        stats.setDeletedOrderCount(100);
        assertEquals(100, stats.getDeletedOrderCount());
    }

    @Test
    void toStringContainsTradeUserCount() {
        stats.setTradeUserCount(1234);
        assertTrue(stats.toString().contains("1234"));
    }

    @Test
    void toStringContainsOrderCount() {
        stats.setOrderCount(5678);
        assertTrue(stats.toString().contains("5678"));
    }

    @Test
    void toStringContainsAllFields() {
        stats.setTradeUserCount(100);
        stats.setNewUserCount(5);
        stats.setSumLoginCount(200);
        stats.setSumLogoutCount(195);
        stats.setHoldingCount(300);
        stats.setOrderCount(400);
        stats.setBuyOrderCount(250);
        stats.setSellOrderCount(150);
        stats.setCancelledOrderCount(10);
        stats.setOpenOrderCount(15);
        stats.setDeletedOrderCount(20);

        String str = stats.toString();
        assertTrue(str.contains("100"));
        assertTrue(str.contains("200"));
        assertTrue(str.contains("195"));
    }
}

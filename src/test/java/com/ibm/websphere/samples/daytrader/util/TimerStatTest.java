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

import static org.junit.jupiter.api.Assertions.*;

class TimerStatTest {

    private TimerStat timerStat;

    @BeforeEach
    void setUp() {
        timerStat = new TimerStat();
    }

    @Test
    void defaultMinIsVeryLarge() {
        assertEquals(1000000000.0, timerStat.getMin(), 0.001);
    }

    @Test
    void defaultMaxIsZero() {
        assertEquals(0.0, timerStat.getMax(), 0.001);
    }

    @Test
    void defaultCountIsZero() {
        assertEquals(0, timerStat.getCount());
    }

    @Test
    void defaultTotalTimeIsZero() {
        assertEquals(0.0, timerStat.getTotalTime(), 0.001);
    }

    @Test
    void setCountUpdatesCount() {
        timerStat.setCount(42);
        assertEquals(42, timerStat.getCount());
    }

    @Test
    void setMinUpdatesMin() {
        timerStat.setMin(500.0);
        assertEquals(500.0, timerStat.getMin(), 0.001);
    }

    @Test
    void setMaxUpdatesMax() {
        timerStat.setMax(2000.0);
        assertEquals(2000.0, timerStat.getMax(), 0.001);
    }

    @Test
    void setTotalTimeUpdatesTotalTime() {
        timerStat.setTotalTime(12345.6);
        assertEquals(12345.6, timerStat.getTotalTime(), 0.001);
    }

    @Test
    void getMinSecsConvertsMillisToSeconds() {
        timerStat.setMin(2000.0);
        assertEquals(2.0, timerStat.getMinSecs(), 0.001);
    }

    @Test
    void getMaxSecsConvertsMillisToSeconds() {
        timerStat.setMax(5000.0);
        assertEquals(5.0, timerStat.getMaxSecs(), 0.001);
    }

    @Test
    void getAvgSecsComputesAverageCorrectly() {
        timerStat.setCount(4);
        timerStat.setTotalTime(8000.0);
        // avg = 8000 / 4 = 2000 ms = 2.0 sec
        assertEquals(2.0, timerStat.getAvgSecs(), 0.001);
    }

    @Test
    void getAvgSecsWithSingleEntry() {
        timerStat.setCount(1);
        timerStat.setTotalTime(3000.0);
        assertEquals(3.0, timerStat.getAvgSecs(), 0.001);
    }

    @Test
    void settersAndGettersAreConsistent() {
        timerStat.setMin(100.0);
        timerStat.setMax(900.0);
        timerStat.setCount(10);
        timerStat.setTotalTime(5000.0);

        assertEquals(100.0, timerStat.getMin(), 0.001);
        assertEquals(900.0, timerStat.getMax(), 0.001);
        assertEquals(10, timerStat.getCount());
        assertEquals(5000.0, timerStat.getTotalTime(), 0.001);
        assertEquals(0.1, timerStat.getMinSecs(), 0.001);
        assertEquals(0.9, timerStat.getMaxSecs(), 0.001);
        assertEquals(0.5, timerStat.getAvgSecs(), 0.001);
    }
}

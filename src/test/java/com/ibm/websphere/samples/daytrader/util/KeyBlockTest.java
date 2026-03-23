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

import org.junit.jupiter.api.Test;

import java.util.ListIterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class KeyBlockTest {

    @Test
    void defaultConstructorHasSizeOne() {
        KeyBlock block = new KeyBlock();
        assertEquals(1, block.size());
    }

    @Test
    void sizeComputedFromMinAndMax() {
        KeyBlock block = new KeyBlock(10, 19);
        assertEquals(10, block.size());
    }

    @Test
    void sizeOfSingleElement() {
        KeyBlock block = new KeyBlock(5, 5);
        assertEquals(1, block.size());
    }

    @Test
    void iteratorHasNextReturnsTrueBeforeExhausted() {
        KeyBlock block = new KeyBlock(1, 3);
        ListIterator<Object> it = block.listIterator(0);
        assertTrue(it.hasNext());
    }

    @Test
    void iteratorNextReturnsSequentialIntegers() {
        KeyBlock block = new KeyBlock(5, 7);
        ListIterator<Object> it = block.listIterator(0);
        assertEquals(5, it.next());
        assertEquals(6, it.next());
        assertEquals(7, it.next());
    }

    @Test
    void iteratorHasNextReturnsFalseAfterExhausted() {
        KeyBlock block = new KeyBlock(1, 2);
        ListIterator<Object> it = block.listIterator(0);
        it.next();
        it.next();
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorNextThrowsWhenExhausted() {
        KeyBlock block = new KeyBlock(0, 0);
        ListIterator<Object> it = block.listIterator(0);
        it.next();
        assertThrows(RuntimeException.class, it::next);
    }

    @Test
    void iteratorHasPreviousReturnsFalseAtStart() {
        KeyBlock block = new KeyBlock(10, 20);
        ListIterator<Object> it = block.listIterator(0);
        assertFalse(it.hasPrevious());
    }

    @Test
    void iteratorHasPreviousReturnsTrueAfterNext() {
        KeyBlock block = new KeyBlock(10, 20);
        ListIterator<Object> it = block.listIterator(0);
        it.next();
        assertTrue(it.hasPrevious());
    }

    @Test
    void iteratorPreviousDecrements() {
        KeyBlock block = new KeyBlock(5, 10);
        ListIterator<Object> it = block.listIterator(0);
        it.next(); // returns 5, index is now 6
        it.next(); // returns 6, index is now 7
        assertEquals(6, it.previous()); // decrements to 6, returns 6
    }

    @Test
    void iteratorNextIndexReflectsPosition() {
        KeyBlock block = new KeyBlock(10, 15);
        ListIterator<Object> it = block.listIterator(0);
        assertEquals(0, it.nextIndex());
        it.next();
        assertEquals(1, it.nextIndex());
    }

    @Test
    void iteratorPreviousIndexThrowsUnsupportedOperationException() {
        KeyBlock block = new KeyBlock(0, 5);
        ListIterator<Object> it = block.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::previousIndex);
    }

    @Test
    void iteratorAddThrowsUnsupportedOperationException() {
        KeyBlock block = new KeyBlock(0, 5);
        ListIterator<Object> it = block.listIterator(0);
        assertThrows(UnsupportedOperationException.class, () -> it.add(new Object()));
    }

    @Test
    void iteratorRemoveThrowsUnsupportedOperationException() {
        KeyBlock block = new KeyBlock(0, 5);
        ListIterator<Object> it = block.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorSetDoesNotThrow() {
        KeyBlock block = new KeyBlock(0, 5);
        ListIterator<Object> it = block.listIterator(0);
        assertDoesNotThrow(() -> it.set(new Object()));
    }

    @Test
    void canIterateAllElementsInRange() {
        int min = 100;
        int max = 109;
        KeyBlock block = new KeyBlock(min, max);
        ListIterator<Object> it = block.listIterator(0);
        int expected = min;
        while (it.hasNext()) {
            assertEquals(expected++, it.next());
        }
        assertEquals(max + 1, expected);
    }
}

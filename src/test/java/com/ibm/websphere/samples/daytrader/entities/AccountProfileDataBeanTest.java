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

import static org.junit.jupiter.api.Assertions.*;

class AccountProfileDataBeanTest {

    private AccountProfileDataBean profile;

    @BeforeEach
    void setUp() {
        profile = new AccountProfileDataBean(
                "uid:1",
                "password123",
                "John Doe",
                "456 Elm St",
                "john@example.com",
                "4111-1111-1111-1111"
        );
    }

    @Test
    void constructorSetsAllFields() {
        assertEquals("uid:1", profile.getUserID());
        assertEquals("password123", profile.getPassword());
        assertEquals("John Doe", profile.getFullName());
        assertEquals("456 Elm St", profile.getAddress());
        assertEquals("john@example.com", profile.getEmail());
        assertEquals("4111-1111-1111-1111", profile.getCreditCard());
    }

    @Test
    void defaultConstructorCreatesEmptyBean() {
        AccountProfileDataBean bean = new AccountProfileDataBean();
        assertNull(bean.getUserID());
        assertNull(bean.getPassword());
    }

    @Test
    void settersRoundTrip() {
        profile.setUserID("uid:99");
        assertEquals("uid:99", profile.getUserID());

        profile.setPassword("newpass");
        assertEquals("newpass", profile.getPassword());

        profile.setFullName("Jane Smith");
        assertEquals("Jane Smith", profile.getFullName());

        profile.setAddress("789 Oak Ave");
        assertEquals("789 Oak Ave", profile.getAddress());

        profile.setEmail("jane@test.com");
        assertEquals("jane@test.com", profile.getEmail());

        profile.setCreditCard("9999-8888-7777-6666");
        assertEquals("9999-8888-7777-6666", profile.getCreditCard());
    }

    @Test
    void equalsReturnsTrueForSameUserID() {
        AccountProfileDataBean other = new AccountProfileDataBean();
        other.setUserID("uid:1");
        assertEquals(profile, other);
    }

    @Test
    void equalsReturnsFalseForDifferentUserID() {
        AccountProfileDataBean other = new AccountProfileDataBean();
        other.setUserID("uid:2");
        assertNotEquals(profile, other);
    }

    @Test
    void equalsReturnsFalseForNonAccountProfileDataBean() {
        assertNotEquals(profile, "not a profile");
    }

    @Test
    void hashCodeConsistentWithUserID() {
        AccountProfileDataBean other = new AccountProfileDataBean();
        other.setUserID("uid:1");
        assertEquals(profile.hashCode(), other.hashCode());
    }

    @Test
    void equalsBothNullUserIDsAreEqual() {
        AccountProfileDataBean a = new AccountProfileDataBean();
        AccountProfileDataBean b = new AccountProfileDataBean();
        assertEquals(a, b);
    }

    @Test
    void toStringContainsUserID() {
        assertTrue(profile.toString().contains("uid:1"));
    }

    @Test
    void toHTMLContainsFullName() {
        assertTrue(profile.toHTML().contains("John Doe"));
    }

    @Test
    void getRandomInstanceReturnsValidBean() {
        AccountProfileDataBean random = AccountProfileDataBean.getRandomInstance();
        assertNotNull(random);
        assertNotNull(random.getUserID());
        assertNotNull(random.getPassword());
        assertNotNull(random.getEmail());
    }

    @Test
    void setAccountAndGetAccount() {
        AccountDataBean acct = new AccountDataBean();
        acct.setAccountID(10);
        profile.setAccount(acct);
        assertSame(acct, profile.getAccount());
    }
}

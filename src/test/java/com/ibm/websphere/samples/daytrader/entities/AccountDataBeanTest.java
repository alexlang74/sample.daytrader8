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

class AccountDataBeanTest {

    private AccountDataBean account;
    private Date lastLogin;
    private Date creationDate;

    @BeforeEach
    void setUp() {
        lastLogin = new Date();
        creationDate = new Date(System.currentTimeMillis() - 86400000L);
        account = new AccountDataBean(
                42,
                5,
                2,
                lastLogin,
                creationDate,
                new BigDecimal("50000.00"),
                new BigDecimal("40000.00"),
                "uid:1"
        );
    }

    @Test
    void constructorWithIdSetsAllFields() {
        assertEquals(42, account.getAccountID());
        assertEquals(5, account.getLoginCount());
        assertEquals(2, account.getLogoutCount());
        assertEquals(lastLogin, account.getLastLogin());
        assertEquals(creationDate, account.getCreationDate());
        assertEquals(new BigDecimal("50000.00"), account.getBalance());
        assertEquals(new BigDecimal("40000.00"), account.getOpenBalance());
        assertEquals("uid:1", account.getProfileID());
    }

    @Test
    void constructorWithoutIdDoesNotSetAccountID() {
        AccountDataBean bean = new AccountDataBean(
                3, 1, new Date(), new Date(), new BigDecimal("1000.00"), new BigDecimal("900.00"), "uid:2");
        assertNull(bean.getAccountID());
    }

    @Test
    void defaultConstructorCreatesEmptyBean() {
        AccountDataBean bean = new AccountDataBean();
        assertNull(bean.getAccountID());
        assertEquals(0, bean.getLoginCount());
        assertEquals(0, bean.getLogoutCount());
    }

    @Test
    void settersAndGettersRoundTrip() {
        account.setAccountID(99);
        assertEquals(99, account.getAccountID());

        account.setLoginCount(10);
        assertEquals(10, account.getLoginCount());

        account.setLogoutCount(7);
        assertEquals(7, account.getLogoutCount());

        BigDecimal newBalance = new BigDecimal("75000.00");
        account.setBalance(newBalance);
        assertEquals(newBalance, account.getBalance());

        BigDecimal newOpenBalance = new BigDecimal("60000.00");
        account.setOpenBalance(newOpenBalance);
        assertEquals(newOpenBalance, account.getOpenBalance());

        account.setProfileID("uid:99");
        assertEquals("uid:99", account.getProfileID());
    }

    @Test
    void logoutIncrementsLogoutCount() {
        int before = account.getLogoutCount();
        account.logout();
        assertEquals(before + 1, account.getLogoutCount());
    }

    @Test
    void loginWithCorrectPasswordIncrementsLoginCountAndUpdatesLastLogin() {
        AccountProfileDataBean profile = new AccountProfileDataBean(
                "uid:1", "secret", "First Last", "123 Main St", "user@example.com", "1234-5678");
        account.setProfile(profile);

        int beforeCount = account.getLoginCount();
        account.login("secret");

        assertEquals(beforeCount + 1, account.getLoginCount());
        assertNotNull(account.getLastLogin());
    }

    @Test
    void loginWithWrongPasswordThrowsException() {
        AccountProfileDataBean profile = new AccountProfileDataBean(
                "uid:1", "secret", "First Last", "123 Main St", "user@example.com", "1234-5678");
        account.setProfile(profile);

        assertThrows(javax.ejb.EJBException.class, () -> account.login("wrongpassword"));
    }

    @Test
    void loginWithNullProfileThrowsException() {
        account.setProfile(null);
        assertThrows(javax.ejb.EJBException.class, () -> account.login("anypassword"));
    }

    @Test
    void equalsReturnsTrueForSameAccountID() {
        AccountDataBean other = new AccountDataBean();
        other.setAccountID(42);
        assertEquals(account, other);
    }

    @Test
    void equalsReturnsFalseForDifferentAccountID() {
        AccountDataBean other = new AccountDataBean();
        other.setAccountID(99);
        assertNotEquals(account, other);
    }

    @Test
    void equalsReturnsFalseForNonAccountDataBean() {
        assertNotEquals(account, "not an account");
    }

    @Test
    void equalsBothNullAccountIDsAreEqual() {
        AccountDataBean a = new AccountDataBean();
        AccountDataBean b = new AccountDataBean();
        assertEquals(a, b);
    }

    @Test
    void hashCodeConsistentWithAccountID() {
        AccountDataBean other = new AccountDataBean();
        other.setAccountID(42);
        assertEquals(account.hashCode(), other.hashCode());
    }

    @Test
    void toStringContainsAccountID() {
        String str = account.toString();
        assertTrue(str.contains("42"));
    }

    @Test
    void toHTMLContainsAccountID() {
        String html = account.toHTML();
        assertTrue(html.contains("42"));
    }

    @Test
    void getRandomInstanceReturnsNonNull() {
        AccountDataBean random = AccountDataBean.getRandomInstance();
        assertNotNull(random);
        assertNotNull(random.getAccountID());
        assertNotNull(random.getBalance());
        assertNotNull(random.getOpenBalance());
    }

    @Test
    void setProfileUpdatesProfile() {
        AccountProfileDataBean profile = new AccountProfileDataBean(
                "uid:1", "pw", "Name", "Addr", "email@test.com", "cc");
        account.setProfile(profile);
        assertSame(profile, account.getProfile());
    }
}

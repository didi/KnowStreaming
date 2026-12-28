package com.xiaojukeji.know.streaming.km.account.login.ldap.remote;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LdapFilterSecurityTest {
    @Test
    void onlySafeAttributeNamesAreAccepted() {
        assertTrue(LdapAuthentication.isSafeLdapAttribute("uid"));
        assertTrue(LdapAuthentication.isSafeLdapAttribute("sAMAccountName"));
        assertFalse(LdapAuthentication.isSafeLdapAttribute("uid=*"));
        assertFalse(LdapAuthentication.isSafeLdapAttribute("uid)"));
        assertFalse(LdapAuthentication.isSafeLdapAttribute(null));
    }

    @Test
    void usernameIsPassedAsAFilterArgument() {
        assertEquals("(&(objectClass=*)(uid={0}))", LdapAuthentication.buildLdapSearchFilter("uid"));
        assertThrows(IllegalArgumentException.class,
                () -> LdapAuthentication.buildLdapSearchFilter("uid=*))(|(uid=*"));
    }
}

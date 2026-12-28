package com.xiaojukeji.know.streaming.km.account.login.ldap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LdapLoginSecurityTest {
    @Test
    void matchesOnlyTheExactMappingOrItsPathChildren() {
        String loginMapping = "/logi-security/api/v1/account";
        assertTrue(LdapLoginServiceImpl.matchesMapping(loginMapping, loginMapping));
        assertTrue(LdapLoginServiceImpl.matchesMapping(loginMapping + "/login", loginMapping));
        assertFalse(LdapLoginServiceImpl.matchesMapping("/logi-security/api/v1/accounting", loginMapping));
        assertFalse(LdapLoginServiceImpl.matchesMapping(loginMapping + "/users", loginMapping + "/login"));
    }
}

package com.xiaojukeji.know.streaming.km.rest.api.v3.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilsControllerSecurityTest {
    @Test
    void zookeeperDataEndpointOnlyAllowsReadCommands() {
        assertTrue(UtilsController.isReadOnlyZookeeperCommand("ls"));
        assertTrue(UtilsController.isReadOnlyZookeeperCommand("get"));
        assertFalse(UtilsController.isReadOnlyZookeeperCommand("del"));
        assertFalse(UtilsController.isReadOnlyZookeeperCommand("delete"));
        assertFalse(UtilsController.isReadOnlyZookeeperCommand(null));
    }
}

package com.xiaojukeji.know.streaming.km.common.enums.cluster;

/**
 * Capabilities exposed by a cluster metadata mode. The list is deliberately
 * independent from Kafka version numbers so callers can gate operations using
 * the actual cluster mode.
 */
public enum ClusterCapabilityEnum {
    KRAFT_METADATA,
    ZOOKEEPER_METADATA,
    ADMIN_TOPIC,
    ADMIN_GROUP,
    ADMIN_CONFIG,
    ADMIN_ACL,
    ADMIN_SCRAM,
    ADMIN_REASSIGNMENT,
    ZOOKEEPER_TREE,
    ZOOKEEPER_METRICS
}

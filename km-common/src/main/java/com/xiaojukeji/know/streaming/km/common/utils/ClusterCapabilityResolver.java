package com.xiaojukeji.know.streaming.km.common.utils;

import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterCapabilityEnum;
import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterMetadataModeEnum;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Resolves the stable operation surface for a cluster metadata mode. */
public final class ClusterCapabilityResolver {
    private ClusterCapabilityResolver() {
    }

    public static Set<ClusterCapabilityEnum> resolve(String metadataMode, String zookeeper, Integer runState) {
        ClusterMetadataModeEnum mode = ClusterMetadataModeUtil.resolve(metadataMode, zookeeper, runState);
        EnumSet<ClusterCapabilityEnum> capabilities = EnumSet.of(
                ClusterCapabilityEnum.ADMIN_TOPIC,
                ClusterCapabilityEnum.ADMIN_GROUP,
                ClusterCapabilityEnum.ADMIN_CONFIG,
                ClusterCapabilityEnum.ADMIN_ACL,
                ClusterCapabilityEnum.ADMIN_SCRAM,
                ClusterCapabilityEnum.ADMIN_REASSIGNMENT);
        if (mode == ClusterMetadataModeEnum.KRAFT) {
            capabilities.add(ClusterCapabilityEnum.KRAFT_METADATA);
        } else {
            capabilities.add(ClusterCapabilityEnum.ZOOKEEPER_METADATA);
            capabilities.add(ClusterCapabilityEnum.ZOOKEEPER_TREE);
            capabilities.add(ClusterCapabilityEnum.ZOOKEEPER_METRICS);
        }
        return Collections.unmodifiableSet(capabilities);
    }
}

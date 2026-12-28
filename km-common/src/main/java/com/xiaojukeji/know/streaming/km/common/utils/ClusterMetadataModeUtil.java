package com.xiaojukeji.know.streaming.km.common.utils;

import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterMetadataModeEnum;
import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterRunStateEnum;

/**
 * Resolves the metadata mode while keeping records written before the explicit
 * metadata_mode column was introduced readable.
 */
public final class ClusterMetadataModeUtil {
    private ClusterMetadataModeUtil() {
    }

    public static ClusterMetadataModeEnum resolve(String metadataMode, String zookeeper, Integer runState) {
        ClusterMetadataModeEnum explicitMode = ClusterMetadataModeEnum.fromCode(metadataMode);
        if (explicitMode != null) {
            return explicitMode;
        }
        if (ClusterRunStateEnum.RUN_RAFT.getRunState() == (runState == null ? -1 : runState)) {
            return ClusterMetadataModeEnum.KRAFT;
        }
        if (runState != null && (ClusterRunStateEnum.RUN_ZK.getRunState() == runState
                || ClusterRunStateEnum.RUN_ZK_BUT_IGNORE_ZK.getRunState() == runState)) {
            return ClusterMetadataModeEnum.ZOOKEEPER;
        }
        if (runState != null && ClusterRunStateEnum.DEAD.getRunState() == runState) {
            return ClusterMetadataModeEnum.ZOOKEEPER;
        }
        return ValidateUtils.isBlank(zookeeper)
                ? ClusterMetadataModeEnum.KRAFT
                : ClusterMetadataModeEnum.ZOOKEEPER;
    }

    public static String normalize(String metadataMode, String zookeeper, Integer runState) {
        return resolve(metadataMode, zookeeper, runState).getCode();
    }

    public static boolean isKRaft(String metadataMode, String zookeeper, Integer runState) {
        return resolve(metadataMode, zookeeper, runState) == ClusterMetadataModeEnum.KRAFT;
    }

    public static boolean requiresZooKeeper(String metadataMode, String zookeeper, Integer runState) {
        return resolve(metadataMode, zookeeper, runState) == ClusterMetadataModeEnum.ZOOKEEPER;
    }
}

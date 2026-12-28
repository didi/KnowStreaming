package com.xiaojukeji.know.streaming.km.common.utils;

import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterMetadataModeEnum;
import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterRunStateEnum;

/**
 * Resolves the metadata mode while keeping records written before the explicit
 * metadata_mode column was introduced readable.
 */
public final class ClusterMetadataModeUtil {
    private static final long KRAFT_MIN_VERSION = VersionUtil.normailze("2.8.0");
    private static final long ZOOKEEPER_MAX_VERSION = VersionUtil.normailze("4.0.0");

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

    /**
     * Returns a validation message when a metadata mode cannot be used with a
     * known Kafka version. Unknown versions are left untouched for backward
     * compatibility with deployments that use vendor-specific version strings.
     */
    public static String validateVersionCompatibility(String metadataMode, String kafkaVersion) {
        ClusterMetadataModeEnum mode = ClusterMetadataModeEnum.fromCode(metadataMode);
        long normalizedVersion = VersionUtil.normailze(kafkaVersion);
        if (mode == null || normalizedVersion < 0) {
            return null;
        }
        if (mode == ClusterMetadataModeEnum.KRAFT && normalizedVersion < KRAFT_MIN_VERSION) {
            return "Kafka 2.8.0以下版本不支持KRaft模式";
        }
        if (mode == ClusterMetadataModeEnum.ZOOKEEPER && normalizedVersion >= ZOOKEEPER_MAX_VERSION) {
            return "Kafka 4.0.0及以上版本仅支持KRaft模式";
        }
        return null;
    }
}

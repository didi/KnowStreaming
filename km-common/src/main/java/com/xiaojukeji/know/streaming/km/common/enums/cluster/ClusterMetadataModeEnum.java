package com.xiaojukeji.know.streaming.km.common.enums.cluster;

import lombok.Getter;

/**
 * Kafka metadata storage mode.
 *
 * <p>The mode is stored separately from {@link ClusterRunStateEnum}. Run state
 * describes monitoring state and is retained for backward compatibility. This
 * enum describes whether the cluster metadata is managed by ZooKeeper or KRaft.</p>
 */
@Getter
public enum ClusterMetadataModeEnum {
    ZOOKEEPER("ZOOKEEPER", "ZooKeeper"),
    KRAFT("KRAFT", "KRaft");

    private final String code;
    private final String message;

    ClusterMetadataModeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ClusterMetadataModeEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ClusterMetadataModeEnum mode : values()) {
            if (mode.code.equalsIgnoreCase(code.trim())) {
                return mode;
            }
        }
        return null;
    }
}

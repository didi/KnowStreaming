package com.xiaojukeji.know.streaming.km.common.bean.entity.cluster;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Read-only metadata returned by the KRaft proof of concept probe.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KafkaKRaftReadOnlySnapshot {
    private String clusterId;
    private Integer controllerId;
    private int brokerCount;
    private int topicCount;
    private String metadataMode;
}

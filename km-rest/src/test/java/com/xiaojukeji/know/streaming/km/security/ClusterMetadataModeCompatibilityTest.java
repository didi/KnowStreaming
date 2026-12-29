package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.utils.ClusterMetadataModeUtil;
import com.xiaojukeji.know.streaming.km.common.bean.po.cluster.ClusterPhyPO;
import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterRunStateEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClusterMetadataModeCompatibilityTest {
    @Test
    void rejectsKRaftForPre28Kafka() {
        assertEquals("Kafka 2.8.0以下版本不支持KRaft模式",
                ClusterMetadataModeUtil.validateVersionCompatibility("KRAFT", "2.7.2"));
        assertEquals("Kafka 2.8.0以下版本不支持KRaft模式",
                ClusterMetadataModeUtil.validateVersionCompatibility("KRAFT", "0.10.2.2"));
    }

    @Test
    void rejectsZooKeeperForKafka4AndKeepsSupportedBoundary() {
        assertEquals("Kafka 4.0.0及以上版本仅支持KRaft模式",
                ClusterMetadataModeUtil.validateVersionCompatibility("ZOOKEEPER", "4.0.0"));
        assertEquals("Kafka 4.0.0及以上版本仅支持KRaft模式",
                ClusterMetadataModeUtil.validateVersionCompatibility("ZOOKEEPER", "4.4.0"));
        assertNull(ClusterMetadataModeUtil.validateVersionCompatibility("ZOOKEEPER", "3.9.0"));
        assertNull(ClusterMetadataModeUtil.validateVersionCompatibility("KRAFT", "2.8.0"));
    }

    @Test
    void appliesVersionModeRulesAtClusterPersistenceBoundary() {
        ClusterPhyPO oldKRaft = cluster("2.7.2", "KRAFT", null, ClusterRunStateEnum.RUN_RAFT.getRunState());
        ClusterPhyPO kafka4ZooKeeper = cluster("4.4.0", "ZOOKEEPER", "localhost:2181",
                ClusterRunStateEnum.RUN_ZK.getRunState());

        assertTrue(ClusterPhyPO.checkFieldAddToDBLegal(oldKRaft, "test").failed());
        assertTrue(ClusterPhyPO.checkFieldAddToDBLegal(kafka4ZooKeeper, "test").failed());
    }

    private ClusterPhyPO cluster(String version, String mode, String zookeeper, int runState) {
        ClusterPhyPO po = new ClusterPhyPO();
        po.setName("compatibility-test");
        po.setBootstrapServers("localhost:9092");
        po.setKafkaVersion(version);
        po.setMetadataMode(mode);
        po.setZookeeper(zookeeper);
        po.setClientProperties("{}");
        po.setJmxProperties("{}");
        po.setAuthType(0);
        po.setRunState(runState);
        po.setDescription("");
        return po;
    }
}

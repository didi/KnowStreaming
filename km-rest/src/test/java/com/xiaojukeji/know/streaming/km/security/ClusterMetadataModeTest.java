package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.bean.po.cluster.ClusterPhyPO;
import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterCapabilityEnum;
import com.xiaojukeji.know.streaming.km.common.enums.cluster.ClusterRunStateEnum;
import com.xiaojukeji.know.streaming.km.common.utils.ClusterCapabilityResolver;
import com.xiaojukeji.know.streaming.km.common.utils.ClusterMetadataModeUtil;
import com.xiaojukeji.know.streaming.km.common.enums.version.VersionEnum;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClusterMetadataModeTest {
    @Test
    void resolvesExplicitKRaftModeWithoutZooKeeper() {
        assertTrue(ClusterMetadataModeUtil.isKRaft("KRAFT", null, null));
        assertEquals("KRAFT", ClusterMetadataModeUtil.normalize("KRAFT", null, null));
    }

    @Test
    void keepsLegacyRowsReadable() {
        assertTrue(ClusterMetadataModeUtil.isKRaft(null, null, ClusterRunStateEnum.RUN_RAFT.getRunState()));
        assertFalse(ClusterMetadataModeUtil.isKRaft(null, "zk.example:2181", ClusterRunStateEnum.RUN_ZK.getRunState()));
    }

    @Test
    void exposesModeSpecificCapabilities() {
        Set<ClusterCapabilityEnum> kraft = ClusterCapabilityResolver.resolve("KRAFT", null, null);
        Set<ClusterCapabilityEnum> zooKeeper = ClusterCapabilityResolver.resolve("ZOOKEEPER", "zk.example:2181", null);

        assertTrue(kraft.contains(ClusterCapabilityEnum.KRAFT_METADATA));
        assertFalse(kraft.contains(ClusterCapabilityEnum.ZOOKEEPER_TREE));
        assertTrue(zooKeeper.contains(ClusterCapabilityEnum.ZOOKEEPER_TREE));
        assertFalse(zooKeeper.contains(ClusterCapabilityEnum.KRAFT_METADATA));
    }

    @Test
    void validatesKRaftRecordWithoutZooKeeper() {
        ClusterPhyPO po = new ClusterPhyPO();
        po.setName("kraft");
        po.setBootstrapServers("broker.example:9092");
        po.setKafkaVersion("4.4.0");
        po.setMetadataMode("KRAFT");
        po.setClientProperties("{}");
        po.setJmxProperties("{}");
        po.setAuthType(0);
        po.setRunState(ClusterRunStateEnum.RUN_RAFT.getRunState());
        po.setDescription("");

        assertTrue(ClusterPhyPO.checkFieldAddToDBLegal(po, "test").successful());
    }

    @Test
    void publishesKafka44VersionAnchor() {
        assertEquals("4.4.0", VersionEnum.V_4_4_0.getVersion());
        assertTrue(VersionEnum.allVersionsWithOutMax().containsKey("3.9.0"));
    }
}

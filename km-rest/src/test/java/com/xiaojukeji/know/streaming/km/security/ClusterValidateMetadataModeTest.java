package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.bean.entity.result.Result;
import com.xiaojukeji.know.streaming.km.common.bean.entity.util.KafkaValidate;
import com.xiaojukeji.know.streaming.km.core.service.cluster.impl.ClusterValidateServiceImpl;
import com.xiaojukeji.know.streaming.km.core.service.cluster.security.ClusterOutboundPolicy;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClusterValidateMetadataModeTest {
    @Test
    void rejectsZooKeeperAddressWhenKRaftIsExplicit() {
        ClusterValidateServiceImpl service = new ClusterValidateServiceImpl();

        Result<KafkaValidate> result = service.checkKafkaLegal(
                "localhost:9092", new Properties(), "localhost:2181", "KRAFT");

        assertTrue(result.failed());
        assertTrue(result.getMessage().contains("KRaft模式不允许配置zookeeper"));
    }

    @Test
    void kraftValidationDoesNotRequireZooKeeper() {
        ClusterValidateServiceImpl service = new ClusterValidateServiceImpl();
        ReflectionTestUtils.setField(service, "outboundPolicy",
                new ClusterOutboundPolicy(false, "", "", ""));

        Result<KafkaValidate> result = service.checkKafkaLegal(
                "localhost:1", new Properties(), null, "KRAFT");

        assertTrue(result.successful());
        assertEquals("KRAFT", result.getData().getMetadataMode());
        assertTrue(result.getData().getErrList().size() >= 1);
    }
}

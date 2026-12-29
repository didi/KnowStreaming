package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.enums.version.VersionEnum;
import com.xiaojukeji.know.streaming.km.common.utils.ClusterMetadataModeUtil;
import com.xiaojukeji.know.streaming.km.common.utils.VersionUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contract coverage for every Kafka version declared by KnowStreaming.
 * Live brokers are exercised by the CI matrix. This test protects the full
 * 0.10.x through 4.4.x routing dictionary on every build.
 */
class KafkaVersionCompatibilityContractTest {
    @Test
    void everyDeclaredKafkaVersionHasMonotonicNormalization() {
        long previous = -1L;
        int declaredVersionCount = 0;
        for (VersionEnum version : VersionEnum.values()) {
            if (version == VersionEnum.V_MAX) {
                continue;
            }
            long normalized = VersionUtil.normailze(version.getVersion());
            assertTrue(normalized > 0, "invalid normalized version: " + version.getVersion());
            assertTrue(normalized > previous, "version dictionary is not ordered: " + version.getVersion());
            assertEquals(normalized, VersionUtil.normailze(VersionUtil.dNormailze(normalized)),
                    "version does not round-trip: " + version.getVersion());
            previous = normalized;
            declaredVersionCount++;
        }
        assertEquals(83, declaredVersionCount, "Kafka version dictionary must contain all 81 Apache releases and 2 vendor releases");
        assertEquals("0.10.0.0", VersionEnum.values()[0].getVersion());
        assertEquals("4.4.0", VersionEnum.values()[VersionEnum.values().length - 2].getVersion());
    }

    @Test
    void metadataModeBoundariesCoverTheDeclaredRange() {
        assertEquals("Kafka 2.8.0以下版本不支持KRaft模式",
                ClusterMetadataModeUtil.validateVersionCompatibility("KRAFT", "0.10.0.0"));
        assertEquals("Kafka 2.8.0以下版本不支持KRaft模式",
                ClusterMetadataModeUtil.validateVersionCompatibility("KRAFT", "2.7.2"));
        assertEquals(null, ClusterMetadataModeUtil.validateVersionCompatibility("KRAFT", "2.8.0"));
        assertEquals(null, ClusterMetadataModeUtil.validateVersionCompatibility("ZOOKEEPER", "3.9.0"));
        assertEquals("Kafka 4.0.0及以上版本仅支持KRaft模式",
                ClusterMetadataModeUtil.validateVersionCompatibility("ZOOKEEPER", "4.4.0"));
    }
}

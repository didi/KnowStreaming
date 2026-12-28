package com.xiaojukeji.know.streaming.km.rest.api.v3.util;

import com.xiaojukeji.know.streaming.km.common.bean.dto.util.ValidateKafkaDTO;
import com.xiaojukeji.know.streaming.km.common.bean.entity.result.Result;
import com.xiaojukeji.know.streaming.km.common.bean.entity.result.ResultStatus;
import com.xiaojukeji.know.streaming.km.common.bean.entity.util.KafkaValidate;
import com.xiaojukeji.know.streaming.km.common.bean.vo.util.KafkaBSValidateVO;
import com.xiaojukeji.know.streaming.km.common.constant.ApiPrefix;
import com.xiaojukeji.know.streaming.km.common.constant.Constant;
import com.xiaojukeji.know.streaming.km.common.utils.ConvertUtil;
import com.xiaojukeji.know.streaming.km.core.service.cluster.ClusterValidateService;
import com.xiaojukeji.know.streaming.km.persistence.kafka.KafkaAdminZKClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import kafka.zk.KafkaZkClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * @author zengqiao
 * @date 22/02/22
 */
@Api(tags = Constant.SWAGGER_API_TAG_PREFIX + "Utils-相关接口(REST)")
@RestController
@RequestMapping(ApiPrefix.API_V3_PREFIX)
public class UtilsController {
    private static final Logger log = LoggerFactory.getLogger(UtilsController.class);

    /** Kafka's ZooKeeper namespace roots exposed by this read-only utility. */
    private static final Set<String> SAFE_ZOOKEEPER_ROOTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "admin", "brokers", "cluster", "config", "consumers", "controller",
            "controller_epoch", "delegation_token", "feature", "isr_change_notification",
            "kafka-acl", "leader_epoch", "latest_producer_id_block", "log_dir_event_notification",
            "security"
    )));
    private static final int MAX_ZOOKEEPER_PATH_LENGTH = 512;

    @Autowired
    private KafkaAdminZKClient kafkaAdminZKClient;

    @Autowired
    private ClusterValidateService clusterValidateService;

    @ApiOperation(value = "Kafka地址校验", notes = "")
    @PostMapping(value = "utils/kafka-validator")
    @ResponseBody
    public Result<KafkaBSValidateVO> validateKafka(@RequestBody ValidateKafkaDTO dto) {
        Result<KafkaValidate> rkv = this.clusterValidateService.checkKafkaLegal(
                dto.getBootstrapServers(),
                dto.getClientProperties() == null? new Properties(): dto.getClientProperties(),
                dto.getZookeeper(),
                dto.getMetadataMode());
        if (rkv.failed()) {
            return Result.buildFromIgnoreData(rkv);
        }

        return Result.buildSuc(ConvertUtil.obj2Obj(rkv.getData(), KafkaBSValidateVO.class));
    }

    @ApiOperation(value = "查看ZK信息")
    @GetMapping(value = "utils/zookeeper-data")
    @ResponseBody
    public Result<Object> getZKData(@RequestParam("clusterPhyId") Long clusterPhyId,
                                    @RequestParam String cmd,
                                    @RequestParam String path,
                                    @RequestParam Integer version) throws Exception {
        if (!isReadOnlyZookeeperCommand(cmd)) {
            return Result.buildFromRSAndMsg(ResultStatus.PARAM_ILLEGAL, "cmd only support ls and get");
        }
        if (!isSafeZookeeperPath(path)) {
            return Result.buildFromRSAndMsg(ResultStatus.PARAM_ILLEGAL, "invalid zookeeper path");
        }

        KafkaZkClient kafkaZkClient = kafkaAdminZKClient.getClient(clusterPhyId);
        if (kafkaZkClient == null) {
            return Result.buildFrom(ResultStatus.NOT_EXIST);
        }

        try {
            switch (cmd) {
                case "ls":
                    return Result.buildSuc(kafkaZkClient.currentZooKeeper().getChildren(path, false));
                case "get":
                    return Result.buildSuc(new String(kafkaZkClient.currentZooKeeper().getData(path, null, null)));
                default:
                    return Result.buildFromRSAndMsg(ResultStatus.PARAM_ILLEGAL, "cmd only support ls and get");
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();

            log.error("method=getZKData||clusterPhyId={}||cmd={}||path={}||errMsg=read failed.", clusterPhyId, cmd, path, ie);
            return Result.buildFromRSAndMsg(ResultStatus.ZK_OPERATE_FAILED, "zookeeper read failed");
        } catch (Exception e) {
            log.error("method=getZKData||clusterPhyId={}||cmd={}||path={}||errMsg=read failed.", clusterPhyId, cmd, path, e);
            return Result.buildFromRSAndMsg(ResultStatus.ZK_OPERATE_FAILED, "zookeeper read failed");
        }
    }

    static boolean isReadOnlyZookeeperCommand(String cmd) {
        return "ls".equals(cmd) || "get".equals(cmd);
    }

    static boolean isSafeZookeeperPath(String path) {
        if (path == null || path.length() == 0 || path.length() > MAX_ZOOKEEPER_PATH_LENGTH
                || !path.startsWith("/") || path.indexOf('\0') >= 0
                || path.indexOf('\r') >= 0 || path.indexOf('\n') >= 0
                || path.indexOf('\\') >= 0) {
            return false;
        }

        String[] segments = path.substring(1).split("/", -1);
        if (segments.length == 0 || segments[0].isEmpty() || !SAFE_ZOOKEEPER_ROOTS.contains(segments[0])) {
            return false;
        }
        for (String segment : segments) {
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) {
                return false;
            }
            for (int i = 0; i < segment.length(); i++) {
                if (Character.isISOControl(segment.charAt(i))) {
                    return false;
                }
            }
        }
        return true;
    }
}

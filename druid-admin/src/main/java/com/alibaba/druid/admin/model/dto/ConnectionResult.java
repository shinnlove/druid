package com.alibaba.druid.admin.model.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ConnectionResult 将 ResultCode、Content 保存在同一对象中，供相应的统计、配置或结果读取入口使用。
 *
 * @author linchtech
 * @date 2020-09-21 9:26
 **/

@NoArgsConstructor
@Data
public class ConnectionResult {
    @JSONField(name = "ResultCode")
    private int ResultCode;
    @JSONField(name = "Content")
    private List<ContentBean> Content;

    /** 管理端使用 ContentBean 承载实例或监控结果，字段包括 id、connectionId、useCount 计数等。 */
    @NoArgsConstructor
    @Data
    public static class ContentBean {
        @JSONField(name = "id")
        private int id;
        @JSONField(name = "connectionId")
        private int connectionId;
        @JSONField(name = "useCount")
        private int useCount;
        @JSONField(name = "lastActiveTime")
        private String lastActiveTime;
        @JSONField(name = "connectTime")
        private String connectTime;
        @JSONField(name = "holdability")
        private int holdability;
        @JSONField(name = "transactionIsolation")
        private int transactionIsolation;
        @JSONField(name = "autoCommit")
        private boolean autoCommit;
        @JSONField(name = "readoOnly")
        private boolean readoOnly;
        @JSONField(name = "keepAliveCheckCount")
        private int keepAliveCheckCount;
        @JSONField(name = "pscache")
        private List<?> pscache;
    }
}

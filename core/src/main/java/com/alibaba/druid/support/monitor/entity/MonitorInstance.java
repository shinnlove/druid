/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.support.monitor.entity;

import java.util.Date;

public class MonitorInstance {
    private long id;
    private String domain;
    private String app;
    private String cluster;
    private String host;
    private String ip;
    private Date lastActiveTime;
    private Long lastPID;

    public long getId() {
        return id;
    }

    /** 将 id 数值写入当前 MonitorInstance 实例。 */
    public void setId(long id) {
        this.id = id;
    }

    public String getDomain() {
        return domain;
    }

    /** 将 domain 文本写入当前 MonitorInstance 实例。 */
    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getApp() {
        return app;
    }

    /** 将 app 文本写入当前 MonitorInstance 实例。 */
    public void setApp(String app) {
        this.app = app;
    }

    public String getCluster() {
        return cluster;
    }

    /** 将 cluster 文本写入当前 MonitorInstance 实例。 */
    public void setCluster(String cluster) {
        this.cluster = cluster;
    }

    public String getHost() {
        return host;
    }

    /** 将 host 文本写入当前 MonitorInstance 实例。 */
    public void setHost(String host) {
        this.host = host;
    }

    public String getIp() {
        return ip;
    }

    /** 将 ip 文本写入当前 MonitorInstance 实例。 */
    public void setIp(String ip) {
        this.ip = ip;
    }

    /** 向调用方提供当前对象持有的 Date，底层引用保存在 lastActiveTime。 */
    public Date getLastActiveTime() {
        return lastActiveTime;
    }

    /** 用传入的 Date 替换当前 LastActiveTime 属性引用。 */
    public void setLastActiveTime(Date lastActiveTime) {
        this.lastActiveTime = lastActiveTime;
    }

    /** 读取 MonitorInstance 保存的 lastPID 数值。 */
    public Long getLastPID() {
        return lastPID;
    }

    /** 将 lastPID 数值写入当前 MonitorInstance 实例。 */
    public void setLastPID(Long lastPID) {
        this.lastPID = lastPID;
    }

}

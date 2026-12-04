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
package com.alibaba.druid.support.monitor;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MonitorContext {
    public static String DEFAULT_DOMAIN;

    private final Map<String, Object> attributes = new HashMap<String, Object>();

    private String domain = "default";
    private String app = "default";
    private String cluster = "default";
    private String host;
    private int pid;

    private Date collectTime;
    private Date startTime;

    public MonitorContext() {
    }

    /** 向调用方提供当前对象持有的 Date，底层引用保存在 collectTime。 */
    public Date getCollectTime() {
        return collectTime;
    }

    /** 用传入的 Date 替换当前 CollectTime 属性引用。 */
    public void setCollectTime(Date collectTime) {
        this.collectTime = collectTime;
    }

    /** 向调用方提供当前对象持有的 Date，底层引用保存在 startTime。 */
    public Date getStartTime() {
        return startTime;
    }

    /** 用传入的 Date 替换当前 StartTime 属性引用。 */
    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    /** 返回对象持有的 attributes 映射，调用方取得的是同一个容器引用。 */
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    /** 返回 pid 字段，同一属性也由 setPID 访问。 */
    public int getPID() {
        return pid;
    }

    /** 更新 pid，同一字段也在 setPid 中使用。 */
    public void setPID(int pid) {
        this.pid = pid;
    }

    public String getHost() {
        return host;
    }

    /** 将 host 文本写入当前 MonitorContext 实例。 */
    public void setHost(String host) {
        this.host = host;
    }

    /** 返回 pid 字段，同一属性也由 setPID 访问。 */
    public int getPid() {
        return pid;
    }

    /** 更新 pid，同一字段也在 setPID 中使用。 */
    public void setPid(int pid) {
        this.pid = pid;
    }

    public String getDomain() {
        return domain;
    }

    /** 将 domain 文本写入当前 MonitorContext 实例。 */
    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getApp() {
        return app;
    }

    /** 将 app 文本写入当前 MonitorContext 实例。 */
    public void setApp(String app) {
        this.app = app;
    }

    public String getCluster() {
        return cluster;
    }

    /** 将 cluster 文本写入当前 MonitorContext 实例。 */
    public void setCluster(String cluster) {
        this.cluster = cluster;
    }

}

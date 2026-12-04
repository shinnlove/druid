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

public class MonitorApp {
    private long id;
    private String domain;
    private String app;

    public long getId() {
        return id;
    }

    /** 将 id 数值写入当前 MonitorApp 实例。 */
    public void setId(long id) {
        this.id = id;
    }

    public String getDomain() {
        return domain;
    }

    /** 将 domain 文本写入当前 MonitorApp 实例。 */
    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getApp() {
        return app;
    }

    /** 将 app 文本写入当前 MonitorApp 实例。 */
    public void setApp(String app) {
        this.app = app;
    }
}

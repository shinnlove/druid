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
package com.alibaba.druid.support.profile;

import java.util.LinkedHashMap;
import java.util.Map;

/** ProfileEntryStatValue 将 parentName、名称节点、类型标记、executeCount 计数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class ProfileEntryStatValue {
    private String parentName;
    private String name;
    private String type;
    private long executeCount;
    private long executeTimeNanos;

    /** 读取 ProfileEntryStatValue 保存的 parentName 字符串。 */
    public String getParentName() {
        return parentName;
    }

    /** 将 parentName 文本写入当前 ProfileEntryStatValue 实例。 */
    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public String getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(String type) {
        this.type = type;
    }

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount() {
        return executeCount;
    }

    /** 更新 executeCount 计数，后续读取使用当前字段 executeCount。 */
    public void setExecuteCount(long executeCount) {
        this.executeCount = executeCount;
    }

    /** 读取 executeTimeNanos 纳秒值，结果来自当前对象的 executeTimeNanos 字段。 */
    public long getExecuteTimeNanos() {
        return executeTimeNanos;
    }

    /** 更新 executeTimeNanos 纳秒值，后续读取使用当前字段 executeTimeNanos。 */
    public void setExecuteTimeNanos(long executeTimeNanos) {
        this.executeTimeNanos = executeTimeNanos;
    }

    /** 生成可供读取的字段映射，包含 Name、Parent、Type、ExecuteCount 等。 */
    public Map<String, Object> getData() {
        Map<String, Object> entryData = new LinkedHashMap<String, Object>();

        entryData.put("Name", this.getName());
        entryData.put("Parent", this.getParentName());
        entryData.put("Type", this.getType());
        entryData.put("ExecuteCount", this.getExecuteCount());
        entryData.put("ExecuteTimeMillis", this.getExecuteTimeNanos() / 1000 / 1000);

        return entryData;
    }
}

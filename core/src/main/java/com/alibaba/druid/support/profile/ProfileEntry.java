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

public class ProfileEntry {
    private final ProfileEntry parent;
    private final ProfileEntryKey key;

    private int executeCount;
    private long executeTimeNanos;

    /** 初始化 ProfileEntry，保存父节点、键列或键值。 */
    public ProfileEntry(ProfileEntry parent, ProfileEntryKey key) {
        this.parent = parent;
        this.key = key;
    }

    /** 读取父节点，结果来自当前对象的 parent 字段。 */
    public ProfileEntry getParent() {
        return parent;
    }

    /** 读取键列或键值，结果来自当前对象的 key 字段。 */
    public ProfileEntryKey getKey() {
        return key;
    }

    /** 由 key.getParentName 完成返回值计算。 */
    public String getParentName() {
        return key.getParentName();
    }

    /** 由 key.getName 完成返回值计算。 */
    public String getName() {
        return key.getName();
    }

    /** 由 key.getType 完成返回值计算。 */
    public String getType() {
        return key.getType();
    }

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public int getExecuteCount() {
        return executeCount;
    }

    /** 累计 executeCount 计数，更新 ProfileEntry 上的本次统计。 */
    public void incrementExecuteCount() {
        this.executeCount++;
    }

    /** 读取 executeTimeNanos 纳秒值，结果来自当前对象的 executeTimeNanos 字段。 */
    public long getExecuteTimeNanos() {
        return executeTimeNanos;
    }

    /** 累计 executeTimeNanos 纳秒值，更新 ProfileEntry 上的本次统计。 */
    public void addExecuteTimeNanos(long nanos) {
        this.executeTimeNanos += nanos;
    }

}

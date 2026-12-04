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

/** ProfileEntryReqStat 将 executeCount 计数、executeTimeNanos 纳秒值保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class ProfileEntryReqStat {
    private long executeCount;
    private long executeTimeNanos;

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount() {
        return executeCount;
    }

    /** 累计 executeCount 计数，更新 ProfileEntryReqStat 上的本次统计。 */
    public void incrementExecuteCount() {
        this.executeCount++;
    }

    /** 读取 executeTimeNanos 纳秒值，结果来自当前对象的 executeTimeNanos 字段。 */
    public long getExecuteTimeNanos() {
        return executeTimeNanos;
    }

    /** 累计 executeTimeNanos 纳秒值，更新 ProfileEntryReqStat 上的本次统计。 */
    public void addExecuteTimeNanos(long nanos) {
        this.executeTimeNanos += nanos;
    }

}

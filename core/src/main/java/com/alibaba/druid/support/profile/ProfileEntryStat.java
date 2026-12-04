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

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

import static com.alibaba.druid.util.JdbcSqlStatUtils.get;

/** ProfileEntryStat 将 executeCount 计数、executeTimeNanos 纳秒值保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class ProfileEntryStat {
    private volatile long executeCount;
    private volatile long executeTimeNanos;
    private static final AtomicLongFieldUpdater<ProfileEntryStat> executeCountUpdater;
    private static final AtomicLongFieldUpdater<ProfileEntryStat> executeTimeNanosUpdater;

    static {
        executeCountUpdater = AtomicLongFieldUpdater.newUpdater(ProfileEntryStat.class, "executeCount");
        executeTimeNanosUpdater = AtomicLongFieldUpdater.newUpdater(ProfileEntryStat.class, "executeTimeNanos");
    }

    public ProfileEntryStatValue getValue(boolean reset) {
        ProfileEntryStatValue val = new ProfileEntryStatValue();

        val.setExecuteCount(get(this, executeCountUpdater, reset));
        val.setExecuteTimeNanos(get(this, executeTimeNanosUpdater, reset));

        return val;
    }

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount() {
        return executeCount;
    }

    /** 通过 executeCountUpdater 原子累加共享状态，供并发调用更新同一对象。 */
    public void addExecuteCount(long delta) {
        executeCountUpdater.addAndGet(this, delta);
    }

    /** 读取 executeTimeNanos 纳秒值，结果来自当前对象的 executeTimeNanos 字段。 */
    public long getExecuteTimeNanos() {
        return executeTimeNanos;
    }

    /** 通过 executeTimeNanosUpdater 原子累加共享状态，供并发调用更新同一对象。 */
    public void addExecuteTimeNanos(long delta) {
        executeTimeNanosUpdater.addAndGet(this, delta);
    }
}

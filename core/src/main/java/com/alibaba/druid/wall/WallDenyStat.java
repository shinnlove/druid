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
package com.alibaba.druid.wall;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;

/** WallDenyStat 将 denyCount 计数、lastDenyTimeMillis 时间（毫秒）、重置次数保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class WallDenyStat {
    private volatile long denyCount;

    private volatile long lastDenyTimeMillis;

    private volatile long resetCount;

    static final AtomicLongFieldUpdater<WallDenyStat> denyCountUpdater = AtomicLongFieldUpdater.newUpdater(WallDenyStat.class,
            "denyCount");

    static final AtomicLongFieldUpdater<WallDenyStat> resetCountUpdater = AtomicLongFieldUpdater.newUpdater(WallDenyStat.class,
            "resetCount");

    /** 通过 denyCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public long incrementAndGetDenyCount() {
        lastDenyTimeMillis = System.currentTimeMillis();
        return denyCountUpdater.incrementAndGet(this);
    }

    /** 读取 denyCount 计数，结果来自当前对象的 denyCount 字段。 */
    public long getDenyCount() {
        return denyCount;
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getLastDenyTime() {
        if (lastDenyTimeMillis <= 0) {
            return null;
        }
        return new Date(lastDenyTimeMillis);
    }

    /** 通过 resetCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void reset() {
        lastDenyTimeMillis = 0;
        denyCount = 0;
        resetCountUpdater.incrementAndGet(this);
    }

    /** 读取重置次数，结果来自当前对象的 resetCount 字段。 */
    public long getResetCount() {
        return this.resetCount;
    }

}

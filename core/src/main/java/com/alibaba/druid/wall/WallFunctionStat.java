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

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;

import static com.alibaba.druid.util.JdbcSqlStatUtils.get;

/** WallFunctionStat 将 invokeCount 计数保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class WallFunctionStat {
    private volatile long invokeCount;
    static final AtomicLongFieldUpdater<WallFunctionStat> invokeCountUpdater = AtomicLongFieldUpdater.newUpdater(WallFunctionStat.class,
            "invokeCount");

    /** 读取 invokeCount 计数，结果来自当前对象的 invokeCount 字段。 */
    public long getInvokeCount() {
        return invokeCount;
    }

    /** 通过 invokeCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementInvokeCount() {
        invokeCountUpdater.incrementAndGet(this);
    }

    /** 累计 invokeCount 计数，更新 WallFunctionStat 上的本次统计。 */
    public void addSqlFunctionStat(WallSqlFunctionStat sqlFunctionStat) {
        this.invokeCount += sqlFunctionStat.getInvokeCount();
    }

    public String toString() {
        return "{\"invokeCount\":" + invokeCount + "}";
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("invokeCount", invokeCount);
        return map;
    }

    public WallFunctionStatValue getStatValue(boolean reset) {
        WallFunctionStatValue statValue = new WallFunctionStatValue();
        statValue.setInvokeCount(get(this, invokeCountUpdater, reset));
        return statValue;
    }
}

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

/** WallSqlFunctionStat 将 invokeCount 计数保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class WallSqlFunctionStat {
    private int invokeCount;

    /** 读取 invokeCount 计数，结果来自当前对象的 invokeCount 字段。 */
    public int getInvokeCount() {
        return invokeCount;
    }

    /** 累计 invokeCount 计数，更新 WallSqlFunctionStat 上的本次统计。 */
    public void incrementInvokeCount() {
        this.invokeCount++;
    }

    /** 累计 invokeCount 计数，更新 WallSqlFunctionStat 上的本次统计。 */
    public void addInvokeCount(int value) {
        this.invokeCount += value;
    }
}

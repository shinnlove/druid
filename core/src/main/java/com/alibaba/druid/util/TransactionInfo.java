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
package com.alibaba.druid.util;

import java.util.ArrayList;
import java.util.List;

public class TransactionInfo {
    private final long id;
    private final List<String> sqlList = new ArrayList<String>(4);
    private final long startTimeMillis;
    private long endTimeMillis;

    /** 初始化 TransactionInfo，保存 id。 */
    public TransactionInfo(long id) {
        this.id = id;
        this.startTimeMillis = System.currentTimeMillis();
    }

    /** 返回 id 字段，同一属性也由 TransactionInfo 访问。 */
    public long getId() {
        return id;
    }

    /** 返回对象持有的 sqlList 集合，调用方取得的是同一个容器引用。 */
    public List<String> getSqlList() {
        return sqlList;
    }

    /** 读取 startTimeMillis 时间（毫秒），结果来自当前对象的 startTimeMillis 字段。 */
    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    /** 读取 endTimeMillis 时间（毫秒），结果来自当前对象的 endTimeMillis 字段。 */
    public long getEndTimeMillis() {
        return endTimeMillis;
    }

    public void setEndTimeMillis() {
        if (endTimeMillis == 0) {
            endTimeMillis = System.currentTimeMillis();
        }
    }

    /** 更新 endTimeMillis 时间（毫秒），后续读取使用当前字段 endTimeMillis。 */
    public void setEndTimeMillis(long endTimeMillis) {
        this.endTimeMillis = endTimeMillis;
    }

}

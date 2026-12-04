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
package com.alibaba.druid.pool.ha.selector;

import javax.sql.DataSource;

/**
 * 在多数据源选择流程中提供 StickyDataSourceHolder。它维护 retrievingTime、数据源。
 *
 * A class holding DataSource reference and retrieving time.
 *
 * @author DigitalSonic
 */
public class StickyDataSourceHolder {
    private long retrievingTime = System.currentTimeMillis();
    private DataSource dataSource;

    public StickyDataSourceHolder() {
    }

    /** 初始化 StickyDataSourceHolder，保存数据源。 */
    public StickyDataSourceHolder(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean isValid() {
        return retrievingTime > 0 && dataSource != null;
    }

    /** 读取 StickyDataSourceHolder 保存的 retrievingTime 数值。 */
    public long getRetrievingTime() {
        return retrievingTime;
    }

    /** 将 retrievingTime 数值写入当前 StickyDataSourceHolder 实例。 */
    public void setRetrievingTime(long retrievingTime) {
        this.retrievingTime = retrievingTime;
    }

    /** 读取数据源，结果来自当前对象的 dataSource 字段。 */
    public DataSource getDataSource() {
        return dataSource;
    }

    /** 更新数据源，后续读取使用当前字段 dataSource。 */
    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }
}

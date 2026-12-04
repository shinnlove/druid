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
package com.alibaba.druid.filter.stat;

/** JDBC 统计监听的适配器。子类可只处理关心的事件，例如将 SQL 结束时的耗时累计到当前 Web 请求。 */
public class StatFilterContextListenerAdapter implements StatFilterContextListener {
    /** 默认适配器为 addUpdateCount 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void addUpdateCount(int updateCount) {
    }

    /** 默认适配器为 addFetchRowCount 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void addFetchRowCount(int fetchRowCount) {
    }

    /** 默认适配器为 executeBefore 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void executeBefore(String sql, boolean inTransaction) {
    }

    /** 默认适配器为 executeAfter 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void executeAfter(String sql, long nanoSpan, Throwable error) {
    }

    /** 默认适配器为 commit 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void commit() {
    }

    /** 默认适配器为 rollback 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void rollback() {
    }

    /** 默认适配器为 pool_connect 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void pool_connect() {
    }

    /** 默认适配器为 pool_close 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void pool_close(long nanos) {
    }

    /** 默认适配器为 physical_connection_connect 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void physical_connection_connect() {
    }

    /** 默认适配器为 physical_connection_close 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void physical_connection_close(long nanos) {
    }

    /** 默认适配器为 resultSet_open 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void resultSet_open() {
    }

    /** 默认适配器为 resultSet_close 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void resultSet_close(long nanos) {
    }

    /** 默认适配器为 clob_open 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void clob_open() {
    }

    /** 默认适配器为 blob_open 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void blob_open() {
    }

}

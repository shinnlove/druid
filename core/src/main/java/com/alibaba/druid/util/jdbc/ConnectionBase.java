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
package com.alibaba.druid.util.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public abstract class ConnectionBase implements Connection {
    private boolean autoCommit = true;
    private String catalog;
    private int transactionIsolation;
    private int holdability;
    private Map<String, Class<?>> typeMap = new HashMap<String, Class<?>>();
    private SQLWarning warnings;
    private boolean readOnly;

    private String url;
    private Properties info;

    /** 初始化 ConnectionBase，保存连接地址、info。 */
    public ConnectionBase(String url, Properties info) {
        this.url = url;
        this.info = info;
    }

    /** 读取连接地址，结果来自当前对象的 url 字段。 */
    public String getUrl() {
        return url;
    }

    /** 向调用方提供当前对象持有的 Properties，底层引用保存在 info。 */
    public Properties getConnectProperties() {
        return info;
    }

    /** 更新自动提交标志，后续读取使用当前字段 autoCommit。 */
    @Override
    public void setAutoCommit(boolean autoCommit) throws SQLException {
        this.autoCommit = autoCommit;
    }

    /** 读取自动提交标志，结果来自当前对象的 autoCommit 字段。 */
    @Override
    public boolean getAutoCommit() throws SQLException {
        return autoCommit;
    }

    @Override
    public void setCatalog(String catalog) throws SQLException {
        checkState();
        this.catalog = catalog;
    }

    /** 读取目录名，结果来自当前对象的 catalog 字段。 */
    @Override
    public String getCatalog() throws SQLException {
        return catalog;
    }

    public void checkState() throws SQLException {
    }

    @Override
    public void setTransactionIsolation(int level) throws SQLException {
        checkState();
        this.transactionIsolation = level;
    }

    /** 读取事务隔离级别，结果来自当前对象的 transactionIsolation 字段。 */
    @Override
    public int getTransactionIsolation() throws SQLException {
        return transactionIsolation;
    }

    /** 向调用方提供当前对象持有的 SQLWarning，底层引用保存在 warnings。 */
    @Override
    public SQLWarning getWarnings() throws SQLException {
        return warnings;
    }

    @Override
    public void clearWarnings() throws SQLException {
        this.warnings = null;
    }

    /** 用传入的 SQLWarning 替换当前 Warnings 属性引用。 */
    public void setWarnings(SQLWarning warnings) {
        this.warnings = warnings;
    }

    /** 返回对象持有的 typeMap 映射，调用方取得的是同一个容器引用。 */
    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        return typeMap;
    }

    /** 将 typeMap 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    @Override
    public void setTypeMap(Map<String, Class<?>> map) throws SQLException {
        this.typeMap = map;
    }

    /** 将 holdability 数值写入当前 ConnectionBase 实例。 */
    @Override
    public void setHoldability(int holdability) throws SQLException {
        this.holdability = holdability;
    }

    @Override
    public int getHoldability() {
        return holdability;
    }

    /** 将 readOnly 标志写入当前 ConnectionBase 实例。 */
    @Override
    public void setReadOnly(boolean readOnly) throws SQLException {
        this.readOnly = readOnly;
    }

    /** 读取 ConnectionBase 上保存的 readOnly 标志。 */
    @Override
    public boolean isReadOnly() throws SQLException {
        return readOnly;
    }

}

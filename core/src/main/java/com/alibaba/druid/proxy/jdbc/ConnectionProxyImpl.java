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
package com.alibaba.druid.proxy.jdbc;

import com.alibaba.druid.filter.FilterChainImpl;
import com.alibaba.druid.filter.stat.StatFilter;

import java.sql.*;
import java.util.Date;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * JDBC 连接代理，保留数据源和底层连接。创建语句、提交或回滚等操作可以重新进入数据源的过滤器链。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public class ConnectionProxyImpl extends WrapperProxyImpl implements ConnectionProxy {
    private final Connection connection;

    private final DataSourceProxy dataSource;

    private final Properties properties;

    private final long connectedTime;

    private TransactionInfo transactionInfo;

    private int closeCount;

    private FilterChainImpl filterChain;

    private long lastValidateTimeMillis;

    /** 初始化 ConnectionProxyImpl，保存数据源、连接对象、properties。 */
    public ConnectionProxyImpl(DataSourceProxy dataSource, Connection connection, Properties properties, long id) {
        super(connection, id);
        this.dataSource = dataSource;
        this.connection = connection;
        this.properties = properties;
        this.connectedTime = System.currentTimeMillis();
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getConnectedTime() {
        return new Date(connectedTime);
    }

    /** 向调用方提供当前对象持有的 Properties，底层引用保存在 properties。 */
    public Properties getProperties() {
        return properties;
    }

    /** 读取连接对象，结果来自当前对象的 connection 字段。 */
    public Connection getConnectionRaw() {
        return connection;
    }

    /** 读取连接对象，结果来自当前对象的 connection 字段。 */
    public Connection getRawObject() {
        return connection;
    }

    /** 读取数据源，结果来自当前对象的 dataSource 字段。 */
    public DataSourceProxy getDirectDataSource() {
        return this.dataSource;
    }

    /** 构造 FilterChainImpl 时会创建 FilterChainImpl。 */
    public FilterChainImpl createChain() {
        FilterChainImpl chain = this.filterChain;
        if (chain == null) {
            chain = new FilterChainImpl(dataSource);
        } else {
            this.filterChain = null;
        }

        return chain;
    }

    /** 本类 clearWarnings、close 等会调用此方法，处理其中的 recycleFilterChain 步骤。 */
    public void recycleFilterChain(FilterChainImpl chain) {
        chain.reset();
        this.filterChain = chain;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_clearWarnings 执行，finally 中归还链对象。 */
    @Override
    public void clearWarnings() throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_clearWarnings(this);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_close 执行，finally 中归还链对象。 */
    @Override
    public void close() throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_close(this);
        closeCount++;
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_commit 执行，finally 中归还链对象。 */
    @Override
    public void commit() throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_commit(this);

        if (transactionInfo != null) {
            transactionInfo.setEndTimeMillis();
        }
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createArrayOf 执行，finally 中归还链对象。 */
    @Override
    public Array createArrayOf(String typeName, Object[] elements) throws SQLException {
        FilterChainImpl chain = createChain();
        Array value = chain.connection_createArrayOf(this, typeName, elements);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createBlob 执行，finally 中归还链对象。 */
    @Override
    public Blob createBlob() throws SQLException {
        FilterChainImpl chain = createChain();
        Blob value = chain.connection_createBlob(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createClob 执行，finally 中归还链对象。 */
    @Override
    public Clob createClob() throws SQLException {
        FilterChainImpl chain = createChain();
        Clob value = chain.connection_createClob(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createNClob 执行，finally 中归还链对象。 */
    @Override
    public NClob createNClob() throws SQLException {
        FilterChainImpl chain = createChain();
        NClob value = chain.connection_createNClob(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createSQLXML 执行，finally 中归还链对象。 */
    @Override
    public SQLXML createSQLXML() throws SQLException {
        FilterChainImpl chain = createChain();
        SQLXML value = chain.connection_createSQLXML(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createStatement 执行，finally 中归还链对象。 */
    @Override
    public Statement createStatement() throws SQLException {
        FilterChainImpl chain = createChain();
        Statement stmt = chain.connection_createStatement(this);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createStatement 执行，finally 中归还链对象。 */
    @Override
    public Statement createStatement(int resultSetType, //
                                     int resultSetConcurrency //
    ) throws SQLException {
        FilterChainImpl chain = createChain();
        Statement stmt = chain.connection_createStatement(this, resultSetType, resultSetConcurrency);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createStatement 执行，finally 中归还链对象。 */
    @Override
    public Statement createStatement(int resultSetType, //
                                     int resultSetConcurrency, //
                                     int resultSetHoldability //
    ) throws SQLException {
        FilterChainImpl chain = createChain();
        Statement stmt = chain.connection_createStatement(this, resultSetType, resultSetConcurrency,
                resultSetHoldability);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_createStruct 执行，finally 中归还链对象。 */
    @Override
    public Struct createStruct(String typeName, Object[] attributes) throws SQLException {
        FilterChainImpl chain = createChain();
        Struct value = chain.connection_createStruct(this, typeName, attributes);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getAutoCommit 执行，finally 中归还链对象。 */
    @Override
    public boolean getAutoCommit() throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.connection_getAutoCommit(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getCatalog 执行，finally 中归还链对象。 */
    @Override
    public String getCatalog() throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.connection_getCatalog(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getClientInfo 执行，finally 中归还链对象。 */
    @Override
    public Properties getClientInfo() throws SQLException {
        FilterChainImpl chain = createChain();
        Properties value = chain.connection_getClientInfo(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getClientInfo 执行，finally 中归还链对象。 */
    @Override
    public String getClientInfo(String name) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.connection_getClientInfo(this, name);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getHoldability 执行，finally 中归还链对象。 */
    @Override
    public int getHoldability() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.connection_getHoldability(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getMetaData 执行，finally 中归还链对象。 */
    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
        FilterChainImpl chain = createChain();
        DatabaseMetaData value = chain.connection_getMetaData(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getTransactionIsolation 执行，finally 中归还链对象。 */
    @Override
    public int getTransactionIsolation() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.connection_getTransactionIsolation(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getTypeMap 执行，finally 中归还链对象。 */
    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        FilterChainImpl chain = createChain();
        Map<String, Class<?>> value = chain.connection_getTypeMap(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getWarnings 执行，finally 中归还链对象。 */
    @Override
    public SQLWarning getWarnings() throws SQLException {
        FilterChainImpl chain = createChain();
        SQLWarning value = chain.connection_getWarnings(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_isClosed 执行，finally 中归还链对象。 */
    @Override
    public boolean isClosed() throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.connection_isClosed(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_isReadOnly 执行，finally 中归还链对象。 */
    @Override
    public boolean isReadOnly() throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.connection_isReadOnly(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_isValid 执行，finally 中归还链对象。 */
    @Override
    public boolean isValid(int timeout) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.connection_isValid(this, timeout);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_nativeSQL 执行，finally 中归还链对象。 */
    @Override
    public String nativeSQL(String sql) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.connection_nativeSQL(this, sql);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareCall 执行，finally 中归还链对象。 */
    @Override
    public CallableStatement prepareCall(String sql) throws SQLException {
        FilterChainImpl chain = createChain();
        CallableStatement stmt = chain.connection_prepareCall(this, sql);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareCall 执行，finally 中归还链对象。 */
    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        FilterChainImpl chain = createChain();
        CallableStatement stmt = chain.connection_prepareCall(this, sql, resultSetType, resultSetConcurrency);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareCall 执行，finally 中归还链对象。 */
    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency,
                                         int resultSetHoldability) throws SQLException {
        FilterChainImpl chain = createChain();
        CallableStatement stmt = chain.connection_prepareCall(this, sql, resultSetType, resultSetConcurrency,
                resultSetHoldability);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareStatement 执行，finally 中归还链对象。 */
    @Override
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        FilterChainImpl chain = createChain();
        PreparedStatement stmt = chain.connection_prepareStatement(this, sql);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareStatement 执行，finally 中归还链对象。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
        FilterChainImpl chain = createChain();
        PreparedStatement stmt = chain.connection_prepareStatement(this, sql, autoGeneratedKeys);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareStatement 执行，finally 中归还链对象。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
        FilterChainImpl chain = createChain();
        PreparedStatement stmt = chain.connection_prepareStatement(this, sql, columnIndexes);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareStatement 执行，finally 中归还链对象。 */
    @Override
    public PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
        FilterChainImpl chain = createChain();
        PreparedStatement stmt = chain.connection_prepareStatement(this, sql, columnNames);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareStatement 执行，finally 中归还链对象。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency)
            throws SQLException {
        FilterChainImpl chain = createChain();
        PreparedStatement stmt = chain.connection_prepareStatement(this, sql, resultSetType, resultSetConcurrency);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_prepareStatement 执行，finally 中归还链对象。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency,
                                              int resultSetHoldability) throws SQLException {
        FilterChainImpl chain = createChain();
        PreparedStatement stmt = chain.connection_prepareStatement(this, sql, resultSetType, resultSetConcurrency,
                resultSetHoldability);
        recycleFilterChain(chain);
        return stmt;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_releaseSavepoint 执行，finally 中归还链对象。 */
    @Override
    public void releaseSavepoint(Savepoint savepoint) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_releaseSavepoint(this, savepoint);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_rollback 执行，finally 中归还链对象。 */
    @Override
    public void rollback() throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_rollback(this);
        recycleFilterChain(chain);
        if (transactionInfo != null) {
            transactionInfo.setEndTimeMillis();
        }
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_rollback 执行，finally 中归还链对象。 */
    @Override
    public void rollback(Savepoint savepoint) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_rollback(this, savepoint);
        recycleFilterChain(chain);
        if (transactionInfo != null) {
            transactionInfo.setEndTimeMillis();
        }
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setAutoCommit 执行，finally 中归还链对象。 */
    @Override
    public void setAutoCommit(boolean autoCommit) throws SQLException {
        if (!autoCommit) {
            if (transactionInfo == null) {
                long transactionId = this.dataSource.createTransactionId();
                transactionInfo = new TransactionInfo(transactionId);
                this.putAttribute(StatFilter.ATTR_TRANSACTION, transactionInfo); // compatible for druid 0.1.18
            }
        } else {
            transactionInfo = null;
        }

        FilterChainImpl chain = createChain();
        chain.connection_setAutoCommit(this, autoCommit);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setCatalog 执行，finally 中归还链对象。 */
    @Override
    public void setCatalog(String catalog) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_setCatalog(this, catalog);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setClientInfo 执行，finally 中归还链对象。 */
    @Override
    public void setClientInfo(Properties properties) throws SQLClientInfoException {
        FilterChainImpl chain = createChain();
        chain.connection_setClientInfo(this, properties);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setClientInfo 执行，finally 中归还链对象。 */
    @Override
    public void setClientInfo(String name, String value) throws SQLClientInfoException {
        FilterChainImpl chain = createChain();
        chain.connection_setClientInfo(this, name, value);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setHoldability 执行，finally 中归还链对象。 */
    @Override
    public void setHoldability(int holdability) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_setHoldability(this, holdability);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setReadOnly 执行，finally 中归还链对象。 */
    @Override
    public void setReadOnly(boolean readOnly) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_setReadOnly(this, readOnly);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setSavepoint 执行，finally 中归还链对象。 */
    @Override
    public Savepoint setSavepoint() throws SQLException {
        FilterChainImpl chain = createChain();
        Savepoint savepoint = chain.connection_setSavepoint(this);
        recycleFilterChain(chain);
        return savepoint;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setSavepoint 执行，finally 中归还链对象。 */
    @Override
    public Savepoint setSavepoint(String name) throws SQLException {
        FilterChainImpl chain = createChain();
        Savepoint savepoint = chain.connection_setSavepoint(this, name);
        recycleFilterChain(chain);
        return savepoint;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setTransactionIsolation 执行，finally 中归还链对象。 */
    @Override
    public void setTransactionIsolation(int level) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_setTransactionIsolation(this, level);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setTypeMap 执行，finally 中归还链对象。 */
    @Override
    public void setTypeMap(Map<String, Class<?>> map) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_setTypeMap(this, map);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setSchema 执行，finally 中归还链对象。 */
    public void setSchema(String schema) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_setSchema(this, schema);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getSchema 执行，finally 中归还链对象。 */
    public String getSchema() throws SQLException {
        FilterChainImpl chain = createChain();
        String schema = chain.connection_getSchema(this);
        recycleFilterChain(chain);
        return schema;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_abort 执行，finally 中归还链对象。 */
    public void abort(Executor executor) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_abort(this, executor);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_setNetworkTimeout 执行，finally 中归还链对象。 */
    public void setNetworkTimeout(Executor executor, int milliseconds) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.connection_setNetworkTimeout(this, executor, milliseconds);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 connection_getNetworkTimeout 执行，finally 中归还链对象。 */
    public int getNetworkTimeout() throws SQLException {
        FilterChainImpl chain = createChain();
        int networkTimeout = chain.connection_getNetworkTimeout(this);
        recycleFilterChain(chain);
        return networkTimeout;
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface == this.getClass() || iface == ConnectionProxy.class) {
            return (T) this;
        }

        return super.unwrap(iface);
    }

    /** 向调用方提供当前对象持有的 TransactionInfo，底层引用保存在 transactionInfo。 */
    @Override
    public TransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    /** 读取 closeCount 计数，结果来自当前对象的 closeCount 字段。 */
    @Override
    public int getCloseCount() {
        return closeCount;
    }

    /** 读取 lastValidateTimeMillis 时间（毫秒），结果来自当前对象的 lastValidateTimeMillis 字段。 */
    @Override
    public long getLastValidateTimeMillis() {
        return lastValidateTimeMillis;
    }

    /** 更新 lastValidateTimeMillis 时间（毫秒），后续读取使用当前字段 lastValidateTimeMillis。 */
    public void setLastValidateTimeMillis(long lastValidateTimeMillis) {
        this.lastValidateTimeMillis = lastValidateTimeMillis;
    }

    @Override
    public String toString() {
        return "ConnectionProxyImpl{" +
            "connectedTime=" + new java.sql.Timestamp(connectedTime) +
            ", closeCount=" + closeCount +
            ", lastValidateTimeMillis=" + new java.sql.Timestamp(lastValidateTimeMillis) +
            '}';
    }
}

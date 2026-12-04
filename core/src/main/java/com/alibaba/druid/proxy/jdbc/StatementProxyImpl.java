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
import com.alibaba.druid.stat.JdbcSqlStat;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 让普通 Statement 的执行带上 SQL、执行类型与归属连接，并把 JDBC 操作传入过滤器链。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public class StatementProxyImpl extends WrapperProxyImpl implements StatementProxy {
    private final ConnectionProxy connection;
    protected Statement statement;
    protected String lastExecuteSql;
    protected long lastExecuteStartNano;
    protected long lastExecuteTimeNano;
    protected JdbcSqlStat sqlStat;
    protected boolean firstResultSet;
    protected ArrayList<String> batchSqlList;
    protected StatementExecuteType lastExecuteType;
    protected Integer updateCount;
    private FilterChainImpl filterChain;

    /** 初始化 StatementProxyImpl，保存连接对象、语句对象。 */
    public StatementProxyImpl(ConnectionProxy connection, Statement statement, long id) {
        super(statement, id);
        this.connection = connection;
        this.statement = statement;
    }

    /** 读取连接对象，结果来自当前对象的 connection 字段。 */
    public ConnectionProxy getConnectionProxy() {
        return connection;
    }

    /** 读取语句对象，结果来自当前对象的 statement 字段。 */
    public Statement getRawObject() {
        return this.statement;
    }

    /** 构造 FilterChainImpl 时会创建 FilterChainImpl。 */
    public final FilterChainImpl createChain() {
        FilterChainImpl chain = this.filterChain;
        if (chain == null) {
            chain = new FilterChainImpl(this.getConnectionProxy().getDirectDataSource());
        } else {
            this.filterChain = null;
        }

        return chain;
    }

    /** 本类 addBatch、cancel 等会调用此方法，处理其中的 recycleFilterChain 步骤。 */
    public final void recycleFilterChain(FilterChainImpl chain) {
        chain.reset();
        this.filterChain = chain;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_addBatch 执行，finally 中归还链对象。 */
    @Override
    public void addBatch(String sql) throws SQLException {
        if (batchSqlList == null) {
            batchSqlList = new ArrayList<String>();
        }

        FilterChainImpl chain = createChain();
        chain.statement_addBatch(this, sql);
        recycleFilterChain(chain);
        batchSqlList.add(sql);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_cancel 执行，finally 中归还链对象。 */
    @Override
    public void cancel() throws SQLException {
        if (this.statement == null) {
            return;
        }

        FilterChainImpl chain = createChain();
        chain.statement_cancel(this);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_clearBatch 执行，finally 中归还链对象。 */
    @Override
    public void clearBatch() throws SQLException {
        if (this.statement == null) {
            return;
        }

        if (batchSqlList == null) {
            batchSqlList = new ArrayList<String>();
        }

        FilterChainImpl chain = createChain();
        chain.statement_clearBatch(this);
        recycleFilterChain(chain);
        batchSqlList.clear();
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_clearWarnings 执行，finally 中归还链对象。 */
    @Override
    public void clearWarnings() throws SQLException {
        if (this.statement == null) {
            return;
        }

        FilterChainImpl chain = createChain();
        chain.statement_clearWarnings(this);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_close 执行，finally 中归还链对象。 */
    @Override
    public void close() throws SQLException {
        if (this.statement == null) {
            return;
        }

        FilterChainImpl chain = createChain();
        chain.statement_close(this);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_execute 执行，finally 中归还链对象。 */
    @Override
    public boolean execute(String sql) throws SQLException {
        updateCount = null;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.Execute;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        firstResultSet = chain.statement_execute(this, sql);
        recycleFilterChain(chain);
        return firstResultSet;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_execute 执行，finally 中归还链对象。 */
    @Override
    public boolean execute(String sql, int autoGeneratedKeys) throws SQLException {
        updateCount = null;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.Execute;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        firstResultSet = chain.statement_execute(this, sql, autoGeneratedKeys);
        recycleFilterChain(chain);
        return firstResultSet;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_execute 执行，finally 中归还链对象。 */
    @Override
    public boolean execute(String sql, int[] columnIndexes) throws SQLException {
        updateCount = null;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.Execute;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        firstResultSet = chain.statement_execute(this, sql, columnIndexes);
        recycleFilterChain(chain);
        return firstResultSet;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_execute 执行，finally 中归还链对象。 */
    @Override
    public boolean execute(String sql, String[] columnNames) throws SQLException {
        updateCount = null;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.Execute;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        firstResultSet = chain.statement_execute(this, sql, columnNames);
        recycleFilterChain(chain);
        return firstResultSet;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_executeBatch 执行，finally 中归还链对象。 */
    @Override
    public int[] executeBatch() throws SQLException {
        firstResultSet = false;
        lastExecuteType = StatementExecuteType.ExecuteBatch;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        int[] updateCounts = chain.statement_executeBatch(this);
        recycleFilterChain(chain);
        if (updateCounts != null && updateCounts.length == 1) {
            updateCount = updateCounts[0];
        }

        return updateCounts;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_executeQuery 执行，finally 中归还链对象。 */
    @Override
    public ResultSet executeQuery(String sql) throws SQLException {
        firstResultSet = true;
        updateCount = null;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.ExecuteQuery;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        ResultSet resultSet = chain.statement_executeQuery(this, sql);
        recycleFilterChain(chain);
        return resultSet;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_executeUpdate 执行，finally 中归还链对象。 */
    @Override
    public int executeUpdate(String sql) throws SQLException {
        firstResultSet = false;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.ExecuteUpdate;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        updateCount = chain.statement_executeUpdate(this, sql);
        recycleFilterChain(chain);
        return updateCount;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_executeUpdate 执行，finally 中归还链对象。 */
    @Override
    public int executeUpdate(String sql, int autoGeneratedKeys) throws SQLException {
        firstResultSet = false;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.ExecuteUpdate;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        updateCount = chain.statement_executeUpdate(this, sql, autoGeneratedKeys);
        recycleFilterChain(chain);
        return updateCount;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_executeUpdate 执行，finally 中归还链对象。 */
    @Override
    public int executeUpdate(String sql, int[] columnIndexes) throws SQLException {
        firstResultSet = false;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.ExecuteUpdate;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        updateCount = chain.statement_executeUpdate(this, sql, columnIndexes);
        recycleFilterChain(chain);
        return updateCount;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_executeUpdate 执行，finally 中归还链对象。 */
    @Override
    public int executeUpdate(String sql, String[] columnNames) throws SQLException {
        firstResultSet = false;
        lastExecuteSql = sql;
        lastExecuteType = StatementExecuteType.ExecuteUpdate;
        lastExecuteStartNano = -1L;
        lastExecuteTimeNano = -1L;

        FilterChainImpl chain = createChain();
        updateCount = chain.statement_executeUpdate(this, sql, columnNames);
        recycleFilterChain(chain);
        return updateCount;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getConnection 执行，finally 中归还链对象。 */
    @Override
    public Connection getConnection() throws SQLException {
        FilterChainImpl chain = createChain();
        Connection conn = chain.statement_getConnection(this);
        recycleFilterChain(chain);
        return conn;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getFetchDirection 执行，finally 中归还链对象。 */
    @Override
    public int getFetchDirection() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getFetchDirection(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getFetchSize 执行，finally 中归还链对象。 */
    @Override
    public int getFetchSize() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getFetchSize(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getGeneratedKeys 执行，finally 中归还链对象。 */
    @Override
    public ResultSet getGeneratedKeys() throws SQLException {
        FilterChainImpl chain = createChain();
        ResultSet value = chain.statement_getGeneratedKeys(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getMaxFieldSize 执行，finally 中归还链对象。 */
    @Override
    public int getMaxFieldSize() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getMaxFieldSize(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getMaxRows 执行，finally 中归还链对象。 */
    @Override
    public int getMaxRows() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getMaxRows(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getMoreResults 执行，finally 中归还链对象。 */
    @Override
    public boolean getMoreResults() throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.statement_getMoreResults(this);
        updateCount = null;
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getMoreResults 执行，finally 中归还链对象。 */
    @Override
    public boolean getMoreResults(int current) throws SQLException {
        updateCount = null;
        FilterChainImpl chain = createChain();
        boolean value = chain.statement_getMoreResults(this, current);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getQueryTimeout 执行，finally 中归还链对象。 */
    @Override
    public int getQueryTimeout() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getQueryTimeout(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getResultSet 执行，finally 中归还链对象。 */
    @Override
    public ResultSet getResultSet() throws SQLException {
        FilterChainImpl chain = createChain();
        ResultSet value = chain.statement_getResultSet(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getResultSetConcurrency 执行，finally 中归还链对象。 */
    @Override
    public int getResultSetConcurrency() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getResultSetConcurrency(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getResultSetHoldability 执行，finally 中归还链对象。 */
    @Override
    public int getResultSetHoldability() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getResultSetHoldability(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getResultSetType 执行，finally 中归还链对象。 */
    @Override
    public int getResultSetType() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.statement_getResultSetType(this);
        recycleFilterChain(chain);
        return value;
    }

    // bug fixed for oracle
    /** 创建本次 JDBC 调用的过滤器链，经 statement_getUpdateCount 执行，finally 中归还链对象。 */
    @Override
    public int getUpdateCount() throws SQLException {
        if (updateCount == null) {
            FilterChainImpl chain = createChain();
            updateCount = chain.statement_getUpdateCount(this);
            recycleFilterChain(chain);
        }
        return updateCount;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_getWarnings 执行，finally 中归还链对象。 */
    @Override
    public SQLWarning getWarnings() throws SQLException {
        FilterChainImpl chain = createChain();
        SQLWarning value = chain.statement_getWarnings(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_isClosed 执行，finally 中归还链对象。 */
    @Override
    public boolean isClosed() throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.statement_isClosed(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_isPoolable 执行，finally 中归还链对象。 */
    @Override
    public boolean isPoolable() throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.statement_isPoolable(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setCursorName 执行，finally 中归还链对象。 */
    @Override
    public void setCursorName(String name) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setCursorName(this, name);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setEscapeProcessing 执行，finally 中归还链对象。 */
    @Override
    public void setEscapeProcessing(boolean enable) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setEscapeProcessing(this, enable);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setFetchDirection 执行，finally 中归还链对象。 */
    @Override
    public void setFetchDirection(int direction) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setFetchDirection(this, direction);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setFetchSize 执行，finally 中归还链对象。 */
    @Override
    public void setFetchSize(int rows) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setFetchSize(this, rows);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setMaxFieldSize 执行，finally 中归还链对象。 */
    @Override
    public void setMaxFieldSize(int max) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setMaxFieldSize(this, max);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setMaxRows 执行，finally 中归还链对象。 */
    @Override
    public void setMaxRows(int max) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setMaxRows(this, max);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setPoolable 执行，finally 中归还链对象。 */
    @Override
    public void setPoolable(boolean poolable) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setPoolable(this, poolable);
        recycleFilterChain(chain);
    }

    /** 创建本次 JDBC 调用的过滤器链，经 statement_setQueryTimeout 执行，finally 中归还链对象。 */
    @Override
    public void setQueryTimeout(int seconds) throws SQLException {
        FilterChainImpl chain = createChain();
        chain.statement_setQueryTimeout(this, seconds);
        recycleFilterChain(chain);
    }

    /** 本方法向 getBatchSql 等本类调用点返回 List&lt;String&gt;。 */
    @Override
    public List<String> getBatchSqlList() {
        if (batchSqlList == null) {
            batchSqlList = new ArrayList<String>();
        }

        return batchSqlList;
    }

    @Override
    public String getBatchSql() {
        List<String> sqlList = getBatchSqlList();
        StringBuilder buf = new StringBuilder();
        for (String item : sqlList) {
            if (buf.length() > 0) {
                buf.append("\n;\n");
            }
            buf.append(item);
        }
        return buf.toString();
    }

    public String getLastExecuteSql() {
        return lastExecuteSql;
    }

    /** 通过内部 statement 转发 closeOnCompletion，保持底层 JDBC 对象的行为。 */
    public void closeOnCompletion() throws SQLException {
        statement.closeOnCompletion();
    }

    /** 通过内部 statement 转发 isCloseOnCompletion，保持底层 JDBC 对象的行为。 */
    public boolean isCloseOnCompletion() throws SQLException {
        return statement.isCloseOnCompletion();
    }

    /** 由 Collections.emptyMap 完成返回值计算。 */
    @Override
    public Map<Integer, JdbcParameter> getParameters() {
        return Collections.emptyMap();
    }

    /** 读取 SQL 统计对象，结果来自当前对象的 sqlStat 字段。 */
    public JdbcSqlStat getSqlStat() {
        return sqlStat;
    }

    /** 更新 SQL 统计对象，后续读取使用当前字段 sqlStat。 */
    public void setSqlStat(JdbcSqlStat sqlStat) {
        this.sqlStat = sqlStat;
    }

    /** 读取 lastExecuteTimeNano 纳秒值，结果来自当前对象的 lastExecuteTimeNano 字段。 */
    public long getLastExecuteTimeNano() {
        return lastExecuteTimeNano;
    }

    /** 更新 lastExecuteTimeNano 纳秒值，后续读取使用当前字段 lastExecuteTimeNano。 */
    public void setLastExecuteTimeNano(long lastExecuteTimeNano) {
        this.lastExecuteTimeNano = lastExecuteTimeNano;
    }

    public void setLastExecuteTimeNano() {
        if (this.lastExecuteTimeNano <= 0 && this.lastExecuteStartNano > 0) {
            this.lastExecuteTimeNano = System.nanoTime() - this.lastExecuteStartNano;
        }
    }

    /** 读取 lastExecuteStartNano 纳秒值，结果来自当前对象的 lastExecuteStartNano 字段。 */
    public long getLastExecuteStartNano() {
        return lastExecuteStartNano;
    }

    public void setLastExecuteStartNano(long lastExecuteStartNano) {
        this.lastExecuteStartNano = lastExecuteStartNano;
        this.lastExecuteTimeNano = -1L;
    }

    public void setLastExecuteStartNano() {
        if (lastExecuteStartNano <= 0) {
            setLastExecuteStartNano(System.nanoTime());
        }
    }

    /** 向调用方提供当前对象持有的 StatementExecuteType，底层引用保存在 lastExecuteType。 */
    public StatementExecuteType getLastExecuteType() {
        return lastExecuteType;
    }

    /** 读取 StatementProxyImpl 上保存的 firstResultSet 标志。 */
    public boolean isFirstResultSet() {
        return firstResultSet;
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface == StatementProxy.class) {
            return (T) this;
        }

        return super.unwrap(iface);
    }

    /** 检查当前对象或它包装的对象是否能以调用方要求的接口访问。 */
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        if (iface == StatementProxy.class) {
            return true;
        }

        return super.isWrapperFor(iface);
    }

    @Override
    public int getParametersSize() {
        return 0;
    }

    @Override
    public JdbcParameter getParameter(int i) {
        return null;
    }
}

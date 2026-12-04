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
package com.alibaba.druid.pool;

import com.alibaba.druid.VERSION;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.util.JdbcUtils;
import com.alibaba.druid.util.MySqlUtils;

import java.net.SocketTimeoutException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 连接借出期间的 Statement 门面。这里跟踪业务打开的结果集、转发 JDBC 调用，并将执行错误交给所属连接判断后续处置。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public class DruidPooledStatement extends PoolableWrapper implements Statement {
    private static final Log LOG = LogFactory.getLog(DruidPooledStatement.class);

    private final Statement stmt;
    protected DruidPooledConnection conn;
    protected List<ResultSet> resultSetTrace;
    protected boolean closed;
    protected int fetchRowPeak = -1;
    protected int exceptionCount;

    /** 初始化 DruidPooledStatement，保存 conn、stmt。 */
    public DruidPooledStatement(DruidPooledConnection conn, Statement stmt) {
        super(stmt);

        this.conn = conn;
        this.stmt = stmt;
    }

    /** 本类 executeQuery、getResultSet 等会调用此方法，处理其中的 addResultSetTrace 步骤。 */
    protected void addResultSetTrace(ResultSet resultSet) {
        if (resultSetTrace == null) {
            resultSetTrace = new ArrayList<ResultSet>(1);
        } else if (resultSetTrace.size() > 0) {
            int lastIndex = resultSetTrace.size() - 1;
            ResultSet lastResultSet = resultSetTrace.get(lastIndex);
            try {
                if (lastResultSet.isClosed()) {
                    resultSetTrace.set(lastIndex, resultSet);
                    return;
                }
            } catch (SQLException ex) {
                // skip
            }
        }

        resultSetTrace.add(resultSet);
    }

    protected void recordFetchRowCount(int fetchRowCount) {
        if (fetchRowPeak < fetchRowCount) {
            fetchRowPeak = fetchRowCount;
        }
    }

    public int getFetchRowPeak() {
        return fetchRowPeak;
    }

    /** 按 DruidPooledPreparedStatement 等对象类型分派，相关处理可继续读 handleSocketTimeout。 */
    protected SQLException checkException(Throwable error) throws SQLException {
        String sql = null;
        if (this instanceof DruidPooledPreparedStatement) {
            sql = ((DruidPooledPreparedStatement) this).getSql();
        }

        handleSocketTimeout(error);

        exceptionCount++;
        return conn.handleException(error, sql);
    }

    /** 本方法向 executeQuery、executeUpdate 等本类调用点返回 SQLException。 */
    protected SQLException checkException(Throwable error, String sql) throws SQLException {
        handleSocketTimeout(error);

        exceptionCount++;
        return conn.handleException(error, sql);
    }

    /** 根据运行时类型分别处理 DruidDataSource、SQLException、SocketTimeoutException，对应分支可在此方法中定位。 */
    protected void handleSocketTimeout(Throwable error) throws SQLException {
        if (this.conn == null
                || this.conn.transactionInfo != null
                || this.conn.holder == null) {
            return;
        }

        DruidDataSource dataSource = null;

        final DruidConnectionHolder holder = this.conn.holder;
        if (holder.dataSource instanceof DruidDataSource) {
            dataSource = (DruidDataSource) holder.dataSource;
        }
        if (dataSource == null) {
            return;
        }

        if (!dataSource.killWhenSocketReadTimeout) {
            return;
        }

        SQLException sqlException = null;
        if (error instanceof SQLException) {
            sqlException = (SQLException) error;
        }

        if (sqlException == null) {
            return;
        }

        Throwable cause = error.getCause();
        boolean socketReadTimeout = cause instanceof SocketTimeoutException
                && "Read timed out".equals(cause.getMessage());
        if (!socketReadTimeout) {
            return;
        }

        if (!JdbcUtils.isMysqlDbType(dataSource.dbTypeName)) {
            return;
        }

        String killQuery = MySqlUtils.buildKillQuerySql(this.conn.getConnection(), (SQLException) error);

        if (killQuery == null) {
            return;
        }

        DruidPooledConnection killQueryConn = null;
        Statement killQueryStmt = null;

        try {
            killQueryConn = dataSource.getConnection(1000);
            if (killQueryConn == null) {
                return;
            }

            killQueryStmt = killQueryConn.createStatement();
            killQueryStmt.execute(killQuery);

            if (LOG.isDebugEnabled()) {
                LOG.debug(killQuery + " success.");
            }
        } catch (Exception ex) {
            LOG.warn(killQuery + " error.", ex);
        } finally {
            JdbcUtils.close(killQueryStmt);
            JdbcUtils.close(killQueryConn);
        }
    }

    /** 向调用方提供当前对象持有的 DruidPooledConnection，底层引用保存在 conn。 */
    public DruidPooledConnection getPoolableConnection() {
        return conn;
    }

    /** 向调用方提供当前对象持有的 Statement，底层引用保存在 stmt。 */
    public Statement getStatement() {
        return stmt;
    }

    /** 执行依赖底层语句的操作之前检查池化句柄是否已关闭，避免继续使用已经释放的语句。 */
    protected void checkOpen() throws SQLException {
        if (closed) {
            Throwable disableError = null;
            if (this.conn != null) {
                disableError = this.conn.getDisableError();
            }

            if (disableError != null) {
                throw new SQLException("statement is closed", disableError);
            } else {
                throw new SQLException("statement is closed");
            }
        }
    }

    /** 本类 close 会调用此方法，处理其中的 clearResultSet 步骤。 */
    protected void clearResultSet() {
        if (resultSetTrace == null) {
            return;
        }

        for (ResultSet rs : resultSetTrace) {
            try {
                if (!rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException ex) {
                LOG.error("clearResultSet error", ex);
            }
        }
        resultSetTrace.clear();
    }

    /** 本类 execute 会调用此方法，处理其中的 incrementExecuteCount 步骤。 */
    public void incrementExecuteCount() {
        final DruidPooledConnection conn = this.getPoolableConnection();
        if (conn == null) {
            return;
        }

        final DruidConnectionHolder holder = conn.getConnectionHolder();
        if (holder == null) {
            return;
        }

        final DruidAbstractDataSource dataSource = holder.getDataSource();
        if (dataSource == null) {
            return;
        }

        dataSource.incrementExecuteCount();
    }

    /** 本类 executeBatch 会调用此方法，处理其中的 incrementExecuteBatchCount 步骤。 */
    public void incrementExecuteBatchCount() {
        final DruidPooledConnection conn = this.getPoolableConnection();
        if (conn == null) {
            return;
        }

        final DruidConnectionHolder holder = conn.getConnectionHolder();
        if (holder == null) {
            return;
        }

        if (holder.getDataSource() == null) {
            return;
        }

        final DruidAbstractDataSource dataSource = holder.getDataSource();
        if (dataSource == null) {
            return;
        }

        dataSource.incrementExecuteBatchCount();
    }

    /** 本类 executeUpdate 会调用此方法，处理其中的 incrementExecuteUpdateCount 步骤。 */
    public void incrementExecuteUpdateCount() {
        final DruidPooledConnection conn = this.getPoolableConnection();
        if (conn == null) {
            return;
        }

        final DruidConnectionHolder holder = conn.getConnectionHolder();
        if (holder == null) {
            return;
        }

        final DruidAbstractDataSource dataSource = holder.getDataSource();
        if (dataSource == null) {
            return;
        }

        dataSource.incrementExecuteUpdateCount();
    }

    /** 本类 executeQuery 会调用此方法，处理其中的 incrementExecuteQueryCount 步骤。 */
    public void incrementExecuteQueryCount() {
        final DruidPooledConnection conn = this.conn;
        if (conn == null) {
            return;
        }

        final DruidConnectionHolder holder = conn.holder;
        if (holder == null) {
            return;
        }

        final DruidAbstractDataSource dataSource = holder.dataSource;
        if (dataSource == null) {
            return;
        }

        dataSource.executeQueryCount++;
    }

    /** 通过内部 conn 转发 transactionRecord，保持底层 JDBC 对象的行为。 */
    protected void transactionRecord(String sql) throws SQLException {
        conn.transactionRecord(sql);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、executeQuery 等。 */
    @Override
    public final ResultSet executeQuery(String sql) throws SQLException {
        checkOpen();

        incrementExecuteQueryCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            ResultSet rs = stmt.executeQuery(sql);

            if (rs == null) {
                return rs;
            }

            DruidPooledResultSet poolableResultSet = new DruidPooledResultSet(this, rs);
            addResultSetTrace(poolableResultSet);

            return poolableResultSet;
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、executeUpdate 等。 */
    @Override
    public final int executeUpdate(String sql) throws SQLException {
        checkOpen();

        incrementExecuteUpdateCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            return stmt.executeUpdate(sql);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 本类 executeQuery、executeUpdate 等会调用此方法，处理其中的 errorCheck 步骤。 */
    protected final void errorCheck(Throwable t) {
        String errorClassName = t.getClass().getName();
        if (errorClassName.endsWith(".CommunicationsException")
                && conn.holder != null
                && conn.holder.dataSource.testWhileIdle) {
            DruidConnectionHolder holder = conn.holder;
            DruidAbstractDataSource dataSource = holder.dataSource;

            long currentTimeMillis = System.currentTimeMillis();
            long lastActiveTimeMillis = holder.lastActiveTimeMillis;

            if (lastActiveTimeMillis < holder.lastKeepTimeMillis) {
                lastActiveTimeMillis = holder.lastKeepTimeMillis;
            }

            long idleMillis = currentTimeMillis - lastActiveTimeMillis;
            long lastValidIdleMillis = currentTimeMillis - holder.lastActiveTimeMillis;

            String errorMsg = "CommunicationsException, druid version " + VERSION.getVersionNumber()
                    + ", jdbcUrl : " + dataSource.jdbcUrl
                    + ", testWhileIdle " + dataSource.testWhileIdle
                    + ", idle millis " + idleMillis
                    + ", minIdle " + dataSource.minIdle
                    + ", poolingCount " + dataSource.getPoolingCount()
                    + ", timeBetweenEvictionRunsMillis " + dataSource.timeBetweenEvictionRunsMillis
                    + ", lastValidIdleMillis " + lastValidIdleMillis
                    + ", driver " + dataSource.driver.getClass().getName();

            if (dataSource.exceptionSorter != null) {
                errorMsg += ", exceptionSorter " + dataSource.exceptionSorter.getClass().getName();
            }

            LOG.error(errorMsg);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、executeUpdate 等。 */
    @Override
    public final int executeUpdate(String sql, int autoGeneratedKeys) throws SQLException {
        checkOpen();

        incrementExecuteUpdateCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            return stmt.executeUpdate(sql, autoGeneratedKeys);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、executeUpdate 等。 */
    @Override
    public final int executeUpdate(String sql, int[] columnIndexes) throws SQLException {
        checkOpen();

        incrementExecuteUpdateCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            return stmt.executeUpdate(sql, columnIndexes);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、executeUpdate 等。 */
    @Override
    public final int executeUpdate(String sql, String[] columnNames) throws SQLException {
        checkOpen();

        incrementExecuteUpdateCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            return stmt.executeUpdate(sql, columnNames);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、execute 等。 */
    @Override
    public final boolean execute(String sql, int autoGeneratedKeys) throws SQLException {
        checkOpen();

        incrementExecuteCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            return stmt.execute(sql, autoGeneratedKeys);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、execute 等。 */
    @Override
    public final boolean execute(String sql, int[] columnIndexes) throws SQLException {
        checkOpen();

        incrementExecuteCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            return stmt.execute(sql, columnIndexes);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、execute 等。 */
    @Override
    public final boolean execute(String sql, String[] columnNames) throws SQLException {
        checkOpen();

        incrementExecuteCount();
        transactionRecord(sql);

        conn.beforeExecute();
        try {
            return stmt.execute(sql, columnNames);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        } finally {
            conn.afterExecute();
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getMaxFieldSize。 */
    @Override
    public int getMaxFieldSize() throws SQLException {
        checkOpen();

        try {
            return stmt.getMaxFieldSize();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 处理 close 时通过 close 与关联对象交互。 */
    @Override
    public void close() throws SQLException {
        if (this.closed) {
            return;
        }

        clearResultSet();
        if (stmt != null) {
            stmt.close();
        }
        this.closed = true;

        DruidConnectionHolder connHolder = conn.getConnectionHolder();
        if (connHolder != null) {
            connHolder.removeTrace(this);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setMaxFieldSize。 */
    @Override
    public void setMaxFieldSize(int max) throws SQLException {
        checkOpen();

        try {
            stmt.setMaxFieldSize(max);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getMaxRows。 */
    @Override
    public final int getMaxRows() throws SQLException {
        checkOpen();

        try {
            return stmt.getMaxRows();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setMaxRows。 */
    @Override
    public void setMaxRows(int max) throws SQLException {
        checkOpen();

        try {
            stmt.setMaxRows(max);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setEscapeProcessing。 */
    @Override
    public final void setEscapeProcessing(boolean enable) throws SQLException {
        checkOpen();

        try {
            stmt.setEscapeProcessing(enable);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getQueryTimeout。 */
    @Override
    public final int getQueryTimeout() throws SQLException {
        checkOpen();

        try {
            return stmt.getQueryTimeout();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setQueryTimeout。 */
    @Override
    public void setQueryTimeout(int seconds) throws SQLException {
        checkOpen();

        try {
            stmt.setQueryTimeout(seconds);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 cancel。 */
    @Override
    public final void cancel() throws SQLException {
        checkOpen();

        try {
            stmt.cancel();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getWarnings。 */
    @Override
    public final SQLWarning getWarnings() throws SQLException {
        checkOpen();

        try {
            return stmt.getWarnings();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 clearWarnings。 */
    @Override
    public final void clearWarnings() throws SQLException {
        checkOpen();

        try {
            stmt.clearWarnings();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setCursorName。 */
    @Override
    public final void setCursorName(String name) throws SQLException {
        checkOpen();

        try {
            stmt.setCursorName(name);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 execute。 */
    @Override
    public final boolean execute(String sql) throws SQLException {
        checkOpen();

        incrementExecuteCount();
        transactionRecord(sql);

        try {
            return stmt.execute(sql);
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t, sql);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getResultSet。 */
    @Override
    public final ResultSet getResultSet() throws SQLException {
        checkOpen();

        try {
            ResultSet rs = stmt.getResultSet();
            if (rs == null) {
                return null;
            }

            DruidPooledResultSet poolableResultSet = new DruidPooledResultSet(this, rs);
            addResultSetTrace(poolableResultSet);

            return poolableResultSet;
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getUpdateCount。 */
    @Override
    public final int getUpdateCount() throws SQLException {
        checkOpen();

        try {
            return stmt.getUpdateCount();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getMoreResults。 */
    @Override
    public final boolean getMoreResults() throws SQLException {
        checkOpen();

        try {
            boolean moreResults = stmt.getMoreResults();

            if (resultSetTrace != null && resultSetTrace.size() > 0) {
                ResultSet lastResultSet = resultSetTrace.get(resultSetTrace.size() - 1);
                if (lastResultSet instanceof DruidPooledResultSet) {
                    DruidPooledResultSet pooledResultSet = ((DruidPooledResultSet) lastResultSet);
                    pooledResultSet.closed = true;
                }
            }

            return moreResults;
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setFetchDirection。 */
    @Override
    public void setFetchDirection(int direction) throws SQLException {
        checkOpen();

        try {
            stmt.setFetchDirection(direction);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getFetchDirection。 */
    @Override
    public final int getFetchDirection() throws SQLException {
        checkOpen();

        try {
            return stmt.getFetchDirection();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setFetchSize。 */
    @Override
    public void setFetchSize(int rows) throws SQLException {
        checkOpen();

        try {
            stmt.setFetchSize(rows);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getFetchSize。 */
    @Override
    public final int getFetchSize() throws SQLException {
        checkOpen();

        try {
            return stmt.getFetchSize();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getResultSetConcurrency。 */
    @Override
    public final int getResultSetConcurrency() throws SQLException {
        checkOpen();

        try {
            return stmt.getResultSetConcurrency();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getResultSetType。 */
    @Override
    public final int getResultSetType() throws SQLException {
        checkOpen();

        try {
            return stmt.getResultSetType();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 addBatch。 */
    @Override
    public final void addBatch(String sql) throws SQLException {
        checkOpen();

        transactionRecord(sql);

        try {
            stmt.addBatch(sql);
        } catch (Throwable t) {
            throw checkException(t, sql);
        }
    }

    /** 调用底层语句的 clearBatch，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public final void clearBatch() throws SQLException {
        if (closed) {
            return;
        }

        try {
            stmt.clearBatch();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 beforeExecute、executeBatch 等。 */
    @Override
    public int[] executeBatch() throws SQLException {
        checkOpen();

        incrementExecuteBatchCount();

        conn.beforeExecute();
        try {
            return stmt.executeBatch();
        } catch (Throwable t) {
            errorCheck(t);

            throw checkException(t);
        } finally {
            conn.afterExecute();
        }
    }

    @Override
    public final Connection getConnection() throws SQLException {
        checkOpen();

        return conn;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getMoreResults。 */
    @Override
    public final boolean getMoreResults(int current) throws SQLException {
        checkOpen();

        try {
            boolean results = stmt.getMoreResults(current);

            if (resultSetTrace != null && resultSetTrace.size() > 0) {
                ResultSet lastResultSet = resultSetTrace.get(resultSetTrace.size() - 1);
                if (lastResultSet instanceof DruidPooledResultSet) {
                    DruidPooledResultSet pooledResultSet = ((DruidPooledResultSet) lastResultSet);
                    pooledResultSet.closed = true;
                }
            }

            return results;
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getGeneratedKeys。 */
    @Override
    public final ResultSet getGeneratedKeys() throws SQLException {
        checkOpen();

        try {
            ResultSet rs = stmt.getGeneratedKeys();

            DruidPooledResultSet poolableResultSet = new DruidPooledResultSet(this, rs);

            addResultSetTrace(poolableResultSet);

            return poolableResultSet;
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getResultSetHoldability。 */
    @Override
    public final int getResultSetHoldability() throws SQLException {
        checkOpen();

        try {
            return stmt.getResultSetHoldability();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 读取 DruidPooledStatement 上保存的 closed 标志。 */
    @Override
    public final boolean isClosed() throws SQLException {
        return closed;
    }

    @Override
    public final void setPoolable(boolean poolable) throws SQLException {
        if (poolable) {
            return;
        }

        throw new SQLException("not support");
    }

    /** 此实现对 isPoolable 固定返回 false，调用方据此选择相应的处理分支。 */
    @Override
    public final boolean isPoolable() throws SQLException {
        return false;
    }

    /** 通过内部 stmt 转发 toString，保持底层 JDBC 对象的行为。 */
    public String toString() {
        return stmt.toString();
    }

    /** 通过内部 stmt 转发 closeOnCompletion，保持底层 JDBC 对象的行为。 */
    public void closeOnCompletion() throws SQLException {
        stmt.closeOnCompletion();
    }

    /** 通过内部 stmt 转发 isCloseOnCompletion，保持底层 JDBC 对象的行为。 */
    public boolean isCloseOnCompletion() throws SQLException {
        return stmt.isCloseOnCompletion();
    }
}

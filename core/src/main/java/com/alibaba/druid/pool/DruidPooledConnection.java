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

import com.alibaba.druid.filter.Filter;
import com.alibaba.druid.filter.FilterChain;
import com.alibaba.druid.filter.FilterChainImpl;
import com.alibaba.druid.pool.DruidPooledPreparedStatement.PreparedStatementKey;
import com.alibaba.druid.pool.PreparedStatementPool.MethodType;
import com.alibaba.druid.proxy.jdbc.TransactionInfo;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.util.JdbcUtils;

import javax.sql.ConnectionEvent;
import javax.sql.ConnectionEventListener;
import javax.sql.StatementEventListener;

import java.sql.*;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 一次借用对业务代码可见的 JDBC 句柄。close 触发归还，recycle 最终解除当前句柄和 holder 的关联。下次借用可以取得同一个 holder，旧句柄的生命周期已经结束。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public class DruidPooledConnection extends PoolableWrapper implements javax.sql.PooledConnection, Connection {
    private static final Log LOG = LogFactory.getLog(DruidPooledConnection.class);
    public static final int MAX_RECORD_SQL_COUNT = 10;
    protected Connection conn;
    protected volatile DruidConnectionHolder holder;
    protected TransactionInfo transactionInfo;
    private final boolean dupCloseLogEnable;
    protected volatile boolean traceEnable;
    protected volatile boolean disable;
    protected volatile boolean closed;
    static AtomicIntegerFieldUpdater CLOSING_UPDATER = AtomicIntegerFieldUpdater.newUpdater(DruidPooledConnection.class, "closing");
    protected final Thread ownerThread;
    private long connectedTimeMillis;
    private long connectedTimeNano;
    private volatile boolean running;
    private volatile boolean abandoned;
    protected StackTraceElement[] connectStackTrace;
    protected Throwable disableError;
    final ReentrantLock lock;
    protected volatile int closing;
    protected FilterChain filterChain;

    /** 初始化 DruidPooledConnection，保存 holder。 */
    public DruidPooledConnection(DruidConnectionHolder holder) {
        super(holder.getConnection());

        this.conn = holder.getConnection();
        this.holder = holder;
        this.lock = holder.lock;
        dupCloseLogEnable = holder.getDataSource().isDupCloseLogEnable();
        ownerThread = Thread.currentThread();
        connectedTimeMillis = System.currentTimeMillis();
    }

    /** 读取 connectedTimeMillis 时间（毫秒），结果来自当前对象的 connectedTimeMillis 字段。 */
    public long getConnectedTimeMillis() {
        return connectedTimeMillis;
    }

    /** 向调用方提供当前对象持有的 Thread，底层引用保存在 ownerThread。 */
    public Thread getOwnerThread() {
        return ownerThread;
    }

    /** 返回内部 connectStackTrace 数组的引用，读取时沿用当前数组的元素顺序。 */
    public StackTraceElement[] getConnectStackTrace() {
        return connectStackTrace;
    }

    public void setConnectStackTrace(StackTraceElement[] connectStackTrace) {
        this.connectStackTrace = connectStackTrace;
    }

    /** 读取 connectedTimeNano 纳秒值，结果来自当前对象的 connectedTimeNano 字段。 */
    public long getConnectedTimeNano() {
        return connectedTimeNano;
    }

    public void setConnectedTimeNano() {
        if (connectedTimeNano <= 0) {
            this.setConnectedTimeNano(System.nanoTime());
        }
    }

    /** 更新 connectedTimeNano 纳秒值，后续读取使用当前字段 connectedTimeNano。 */
    public void setConnectedTimeNano(long connectedTimeNano) {
        this.connectedTimeNano = connectedTimeNano;
    }

    /** 读取 traceEnable 开关，结果来自当前对象的 traceEnable 字段。 */
    public boolean isTraceEnable() {
        return traceEnable;
    }

    /** 更新 traceEnable 开关，后续读取使用当前字段 traceEnable。 */
    public void setTraceEnable(boolean traceEnable) {
        this.traceEnable = traceEnable;
    }

    /** 复用同名重载，实际传入 t, null。 */
    public SQLException handleException(Throwable t) throws SQLException {
        return handleException(t, null);
    }

    /** 根据运行时类型分别处理 SQLException，对应分支可在此方法中定位。 */
    public SQLException handleException(Throwable t, String sql) throws SQLException {
        final DruidConnectionHolder holder = this.holder;

        //
        if (holder != null) {
            DruidAbstractDataSource dataSource = holder.getDataSource();
            dataSource.handleConnectionException(this, t, sql);
        }

        if (t instanceof SQLException) {
            throw (SQLException) t;
        }

        throw new SQLException("Error", t);
    }

    /** 由 holder.getDataSource 完成返回值计算。 */
    public boolean isOracle() {
        return holder.getDataSource().isOracle();
    }

    /** 处理 closePoolableStatement 时通过 getStatementPool、clearResultSet 等与关联对象交互。 */
    public void closePoolableStatement(DruidPooledPreparedStatement stmt) throws SQLException {
        PreparedStatement rawStatement = stmt.stmt;

        final DruidConnectionHolder holder = this.holder;
        if (holder == null) {
            return;
        }

        if (stmt.pooled) {
            try {
                rawStatement.clearParameters();
            } catch (SQLException ex) {
                this.handleException(ex, null);
                if (rawStatement.getConnection().isClosed()) {
                    return;
                }

                LOG.error("clear parameter error", ex);
            }

            try {
                rawStatement.clearBatch();
            } catch (SQLException ex) {
                this.handleException(ex, null);
                if (rawStatement.getConnection().isClosed()) {
                    return;
                }

                LOG.error("clear batch error", ex);
            }
        }

        PreparedStatementHolder stmtHolder = stmt.holder;
        stmtHolder.inUseCount--;
        if (stmt.pooled && holder.dataSource.poolPreparedStatements && stmt.exceptionCount == 0) {
            holder.getStatementPool().put(stmtHolder);

            stmt.clearResultSet();
            holder.removeTrace(stmt);

            stmtHolder.setFetchRowPeak(stmt.getFetchRowPeak());

            stmt.setClosed(true); // soft set close
        } else if (stmt.pooled && holder.dataSource.poolPreparedStatements) {
            // the PreparedStatement threw an exception
            stmt.clearResultSet();
            holder.removeTrace(stmt);

            holder.getStatementPool()
                    .remove(stmtHolder);
        } else {
            try {
                //Connection behind the statement may be in invalid state, which will throw a SQLException.
                //In this case, the exception is desired to be properly handled to remove the unusable connection from the pool.
                stmt.closeInternal();
            } catch (SQLException ex) {
                this.handleException(ex, null);
                throw ex;
            } finally {
                holder.dataSource.incrementClosedPreparedStatementCount();
            }
        }
    }

    /** 向调用方提供当前对象持有的 DruidConnectionHolder，底层引用保存在 holder。 */
    public DruidConnectionHolder getConnectionHolder() {
        return holder;
    }

    @Override
    public Connection getConnection() {
        if (!holder.underlyingAutoCommit) {
            createTransactionInfo();
        }

        return conn;
    }

    /** 复用同名重载，实际传入 null。 */
    public void disable() {
        disable(null);
    }

    /** 处理 disable 时通过 clearStatementCache 与关联对象交互。 */
    public void disable(Throwable error) {
        if (this.holder != null) {
            this.holder.clearStatementCache();
        }

        this.traceEnable = false;
        this.holder = null;
        this.transactionInfo = null;
        this.disable = true;
        this.disableError = error;
    }

    /** 读取 DruidPooledConnection 上保存的 disable 标志。 */
    public boolean isDisable() {
        return disable;
    }

    /** 应用归还逻辑句柄的入口。检查重复关闭及跨线程关闭等情况，通知监听器，再经归还过滤器或直接进入 recycle。 */
    @Override
    public void close() throws SQLException {
        if (this.disable) {
            return;
        }

        DruidConnectionHolder holder = this.holder;
        if (holder == null) {
            if (dupCloseLogEnable) {
                LOG.error("dup close");
            }
            return;
        }

        DruidAbstractDataSource dataSource = holder.getDataSource();
        boolean isSameThread = this.ownerThread == Thread.currentThread();

        if (!isSameThread) {
            dataSource.setAsyncCloseConnectionEnable(true);
        }

        if (dataSource.removeAbandoned || dataSource.asyncCloseConnectionEnable) {
            syncClose();
            return;
        }

        if (!CLOSING_UPDATER.compareAndSet(this, 0, 1)) {
            return;
        }

        try {
            for (int i = 0; i < holder.connectionEventListeners.size(); i++) {
                ConnectionEventListener listener = holder.connectionEventListeners.get(i);
                listener.connectionClosed(new ConnectionEvent(this));
            }

            List<Filter> filters = dataSource.filters;
            int filtersSize = filters.size();
            if (filtersSize > 0) {
                FilterChainImpl filterChain = holder.createChain();
                try {
                    filterChain.dataSource_recycle(this);
                } finally {
                    holder.recycleFilterChain(filterChain);
                }
            } else {
                recycle();
            }
        } finally {
            CLOSING_UPDATER.set(this, 0);
        }

        this.disable = true;
    }

    /** 通过 lock 保护 syncClose 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void syncClose() throws SQLException {
        lock.lock();
        try {
            if (this.disable || CLOSING_UPDATER.get(this) != 0) {
                return;
            }

            DruidConnectionHolder holder = this.holder;
            if (holder == null) {
                if (dupCloseLogEnable) {
                    LOG.error("dup close");
                }
                return;
            }

            if (!CLOSING_UPDATER.compareAndSet(this, 0, 1)) {
                return;
            }

            for (ConnectionEventListener listener : holder.connectionEventListeners) {
                listener.connectionClosed(new ConnectionEvent(this));
            }

            DruidAbstractDataSource dataSource = holder.getDataSource();
            List<Filter> filters = dataSource.getProxyFilters();
            if (filters.size() > 0) {
                FilterChainImpl filterChain = new FilterChainImpl(dataSource);
                filterChain.dataSource_recycle(this);
            } else {
                recycle();
            }

            this.disable = true;
        } finally {
            CLOSING_UPDATER.set(this, 0);
            lock.unlock();
        }
    }

    /** 核对逻辑句柄可用性，非遗弃借用交回 holder 所属数据源。随后解除 holder、连接与事务引用，防止旧句柄继续指向已回池资源。 */
    public void recycle() throws SQLException {
        if (this.disable) {
            return;
        }

        DruidConnectionHolder holder = this.holder;
        if (holder == null) {
            if (dupCloseLogEnable) {
                LOG.error("dup close");
            }
            return;
        }

        // 正常归还由所属池负责，已标为遗弃的借用走自己的生命周期。
        if (!this.abandoned) {
            holder.dataSource.recycle(this);
        }

        // 清理旧借用者的引用，物理连接仍可能通过 holder 服务下一个请求。
        this.holder = null;
        conn = null;
        transactionInfo = null;
        closed = true;
    }

    // ////////////////////

    /** 以 SQL、catalog 和 JDBC 方法类型构造缓存键。启用语句缓存时先在当前 holder 查找，再包装为本次借用专属的语句。 */
    @Override
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        checkState();

        PreparedStatementHolder stmtHolder = null;
        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.M1);

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareStatement(sql));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledPreparedStatement rtnVal = new DruidPooledPreparedStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    /** 本类 prepareStatement、prepareCall 会调用此方法，处理其中的 initStatement 步骤。 */
    private void initStatement(PreparedStatementHolder stmtHolder) throws SQLException {
        stmtHolder.incrementInUseCount();
        holder.getDataSource().initStatement(this, stmtHolder.statement);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareStatement。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency)
            throws SQLException {
        checkState();

        PreparedStatementHolder stmtHolder = null;
        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.M2, resultSetType,
                resultSetConcurrency);

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareStatement(sql, resultSetType,
                        resultSetConcurrency));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledPreparedStatement rtnVal = new DruidPooledPreparedStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareStatement。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency,
                                              int resultSetHoldability) throws SQLException {
        checkState();

        PreparedStatementHolder stmtHolder = null;
        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.M3, resultSetType,
                resultSetConcurrency, resultSetHoldability);

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareStatement(sql, resultSetType,
                        resultSetConcurrency,
                        resultSetHoldability));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledPreparedStatement rtnVal = new DruidPooledPreparedStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareStatement。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
        checkState();

        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.M4, columnIndexes);
        PreparedStatementHolder stmtHolder = null;

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareStatement(sql, columnIndexes));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledPreparedStatement rtnVal = new DruidPooledPreparedStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareStatement。 */
    @Override
    public PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
        checkState();

        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.M5, columnNames);
        PreparedStatementHolder stmtHolder = null;

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareStatement(sql, columnNames));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledPreparedStatement rtnVal = new DruidPooledPreparedStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareStatement。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
        checkState();

        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.M6, autoGeneratedKeys);
        PreparedStatementHolder stmtHolder = null;

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareStatement(sql, autoGeneratedKeys));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledPreparedStatement rtnVal = new DruidPooledPreparedStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    // ////////////////////

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareCall。 */
    @Override
    public CallableStatement prepareCall(String sql) throws SQLException {
        checkState();

        PreparedStatementHolder stmtHolder = null;
        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.Precall_1);

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareCall(sql));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledCallableStatement rtnVal = new DruidPooledCallableStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareCall。 */
    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency,
                                         int resultSetHoldability) throws SQLException {
        checkState();

        PreparedStatementHolder stmtHolder = null;
        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.Precall_2, resultSetType,
                resultSetConcurrency, resultSetHoldability);

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key, conn.prepareCall(sql, resultSetType,
                        resultSetConcurrency,
                        resultSetHoldability));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledCallableStatement rtnVal = new DruidPooledCallableStatement(this, stmtHolder);

        holder.addTrace(rtnVal);

        return rtnVal;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 prepareCall。 */
    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        checkState();

        PreparedStatementHolder stmtHolder = null;
        PreparedStatementKey key = new PreparedStatementKey(sql, getCatalog(), MethodType.Precall_3, resultSetType,
                resultSetConcurrency);

        boolean poolPreparedStatements = holder.isPoolPreparedStatements();

        if (poolPreparedStatements) {
            stmtHolder = holder.getStatementPool().get(key);
        }

        if (stmtHolder == null) {
            try {
                stmtHolder = new PreparedStatementHolder(key,
                        conn.prepareCall(sql, resultSetType, resultSetConcurrency));
                holder.getDataSource().incrementPreparedStatementCount();
            } catch (SQLException ex) {
                handleException(ex, sql);
            }
        }

        initStatement(stmtHolder);

        DruidPooledCallableStatement rtnVal = new DruidPooledCallableStatement(this, stmtHolder);
        holder.addTrace(rtnVal);

        return rtnVal;
    }

    // ////////////////////

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createStatement。 */
    @Override
    public Statement createStatement() throws SQLException {
        checkState();

        Statement stmt = null;
        try {
            stmt = conn.createStatement();
        } catch (SQLException ex) {
            handleException(ex, null);
        }

        holder.dataSource.initStatement(this, stmt);

        DruidPooledStatement poolableStatement = new DruidPooledStatement(this, stmt);
        holder.addTrace(poolableStatement);

        return poolableStatement;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createStatement。 */
    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency, int resultSetHoldability)
            throws SQLException {
        checkState();

        Statement stmt = null;
        try {
            stmt = conn.createStatement(resultSetType, resultSetConcurrency, resultSetHoldability);
        } catch (SQLException ex) {
            handleException(ex, null);
        }

        holder.dataSource.initStatement(this, stmt);

        DruidPooledStatement poolableStatement = new DruidPooledStatement(this, stmt);
        holder.addTrace(poolableStatement);

        return poolableStatement;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createStatement。 */
    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency) throws SQLException {
        checkState();

        Statement stmt = null;
        try {
            stmt = conn.createStatement(resultSetType, resultSetConcurrency);
        } catch (SQLException ex) {
            handleException(ex, null);
        }

        holder.dataSource.initStatement(this, stmt);

        DruidPooledStatement poolableStatement = new DruidPooledStatement(this, stmt);
        holder.addTrace(poolableStatement);

        return poolableStatement;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 nativeSQL。 */
    @Override
    public String nativeSQL(String sql) throws SQLException {
        checkState();

        return conn.nativeSQL(sql);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setAutoCommit。 */
    @Override
    public void setAutoCommit(boolean autoCommit) throws SQLException {
        checkState();

        boolean useLocalSessionState = holder.getDataSource().isUseLocalSessionState();

        if (useLocalSessionState) {
            if (autoCommit == holder.underlyingAutoCommit) {
                return;
            }
        }

        try {
            conn.setAutoCommit(autoCommit);
            holder.setUnderlyingAutoCommit(autoCommit);
            holder.setLastExecTimeMillis(System.currentTimeMillis());
        } catch (SQLException ex) {
            handleException(ex, null);
        }
    }

    /** 处理 transactionRecord 时通过 setLastExecTimeMillis、getDataSource 等与关联对象交互。 */
    protected void transactionRecord(String sql) throws SQLException {
        if (holder != null) {
            holder.setLastExecTimeMillis(System.currentTimeMillis());
        }

        if (transactionInfo == null && (!conn.getAutoCommit())) {
            DruidAbstractDataSource dataSource = holder.getDataSource();
            dataSource.incrementStartTransactionCount();
            transactionInfo = new TransactionInfo(dataSource.createTransactionId());
        }

        if (transactionInfo != null) {
            List<String> sqlList = transactionInfo.getSqlList();
            if (sqlList.size() < MAX_RECORD_SQL_COUNT) {
                sqlList.add(sql);
            }
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getAutoCommit。 */
    @Override
    public boolean getAutoCommit() throws SQLException {
        checkState();

        return conn.getAutoCommit();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 commit。 */
    @Override
    public void commit() throws SQLException {
        checkState();

        DruidAbstractDataSource dataSource = holder.getDataSource();
        dataSource.incrementCommitCount();

        try {
            conn.commit();
        } catch (SQLException ex) {
            handleException(ex, null);
        } finally {
            handleEndTransaction(dataSource, null);
        }
    }

    /** 向调用方提供当前对象持有的 TransactionInfo，底层引用保存在 transactionInfo。 */
    public TransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    /** 本类 getConnection、getMetaData 等会调用此方法，处理其中的 createTransactionInfo 步骤。 */
    protected void createTransactionInfo() {
        DruidAbstractDataSource dataSource = holder.getDataSource();
        dataSource.incrementStartTransactionCount();
        transactionInfo = new TransactionInfo(dataSource.createTransactionId());
    }

    /** 处理 rollback 时通过 getDataSource、incrementRollbackCount 与关联对象交互。 */
    @Override
    public void rollback() throws SQLException {
        if (transactionInfo == null) {
            return;
        }

        if (holder == null) {
            return;
        }

        DruidAbstractDataSource dataSource = holder.getDataSource();
        dataSource.incrementRollbackCount();

        try {
            conn.rollback();
        } catch (SQLException ex) {
            handleException(ex, null);
        } finally {
            handleEndTransaction(dataSource, null);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setSavepoint。 */
    @Override
    public Savepoint setSavepoint(String name) throws SQLException {
        checkState();

        try {
            return conn.setSavepoint(name);
        } catch (SQLException ex) {
            handleException(ex, null);
            return null; // never arrive
        }
    }

    /** 处理 rollback 时通过 getDataSource、incrementRollbackCount 与关联对象交互。 */
    @Override
    public void rollback(Savepoint savepoint) throws SQLException {
        if (holder == null) {
            return;
        }

        DruidAbstractDataSource dataSource = holder.getDataSource();
        dataSource.incrementRollbackCount();

        try {
            conn.rollback(savepoint);
        } catch (SQLException ex) {
            handleException(ex, null);
        } finally {
            handleEndTransaction(dataSource, savepoint);
        }
    }

    private void handleEndTransaction(DruidAbstractDataSource dataSource, Savepoint savepoint) {
        if (transactionInfo != null && savepoint == null) {
            transactionInfo.setEndTimeMillis();

            long transactionMillis = transactionInfo.getEndTimeMillis() - transactionInfo.getStartTimeMillis();
            dataSource.getTransactionHistogram().record(transactionMillis);

            dataSource.logTransaction(transactionInfo);

            transactionInfo = null;
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 releaseSavepoint。 */
    @Override
    public void releaseSavepoint(Savepoint savepoint) throws SQLException {
        checkState();
        try {
            conn.releaseSavepoint(savepoint);
        } catch (SQLException ex) {
            handleException(ex, null);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createClob。 */
    @Override
    public Clob createClob() throws SQLException {
        checkState();

        try {
            return conn.createClob();
        } catch (SQLException ex) {
            handleException(ex, null);
            return null; // never arrive
        }
    }

    @Override
    public boolean isClosed() throws SQLException {
        return holder == null || closed || disable;
    }

    /** 读取 DruidPooledConnection 上保存的 abandoned 标志。 */
    public boolean isAbandonded() {
        return this.abandoned;
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getMetaData。 */
    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
        checkState();

        if (!holder.underlyingAutoCommit) {
            createTransactionInfo();
        }

        return conn.getMetaData();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setReadOnly。 */
    @Override
    public void setReadOnly(boolean readOnly) throws SQLException {
        checkState();

        boolean useLocalSessionState = holder.getDataSource().isUseLocalSessionState();
        if (useLocalSessionState) {
            if (readOnly == holder.isUnderlyingReadOnly()) {
                return;
            }
        }

        try {
            conn.setReadOnly(readOnly);
        } catch (SQLException ex) {
            handleException(ex, null);
        }

        holder.setUnderlyingReadOnly(readOnly);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 isReadOnly。 */
    @Override
    public boolean isReadOnly() throws SQLException {
        checkState();

        return conn.isReadOnly();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setCatalog。 */
    @Override
    public void setCatalog(String catalog) throws SQLException {
        checkState();

        try {
            conn.setCatalog(catalog);
        } catch (SQLException ex) {
            handleException(ex, null);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getCatalog。 */
    @Override
    public String getCatalog() throws SQLException {
        checkState();

        return conn.getCatalog();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setTransactionIsolation。 */
    @Override
    public void setTransactionIsolation(int level) throws SQLException {
        checkState();

        boolean useLocalSessionState = holder.getDataSource().isUseLocalSessionState();
        if (useLocalSessionState) {
            if (level == holder.getUnderlyingTransactionIsolation()) {
                return;
            }
        }

        try {
            conn.setTransactionIsolation(level);
        } catch (SQLException ex) {
            handleException(ex, null);
        }
        holder.setUnderlyingTransactionIsolation(level);
    }

    /** 处理 getTransactionIsolation 时通过 getUnderlyingTransactionIsolation 与关联对象交互。 */
    @Override
    public int getTransactionIsolation() throws SQLException {
        checkState();

        return holder.getUnderlyingTransactionIsolation();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getWarnings。 */
    @Override
    public SQLWarning getWarnings() throws SQLException {
        checkState();

        return conn.getWarnings();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 clearWarnings。 */
    @Override
    public void clearWarnings() throws SQLException {
        checkState();
        try {
            conn.clearWarnings();
        } catch (SQLException ex) {
            handleException(ex, null);
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getTypeMap。 */
    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        checkState();

        return conn.getTypeMap();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setTypeMap。 */
    @Override
    public void setTypeMap(Map<String, Class<?>> map) throws SQLException {
        checkState();

        conn.setTypeMap(map);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setHoldability。 */
    @Override
    public void setHoldability(int holdability) throws SQLException {
        checkState();

        boolean useLocalSessionState = holder.getDataSource().isUseLocalSessionState();
        if (useLocalSessionState) {
            if (holdability == holder.getUnderlyingHoldability()) {
                return;
            }
        }

        conn.setHoldability(holdability);
        holder.setUnderlyingHoldability(holdability);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getHoldability。 */
    @Override
    public int getHoldability() throws SQLException {
        checkState();

        if (!holder.underlyingAutoCommit) {
            createTransactionInfo();
        }

        return conn.getHoldability();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 setSavepoint。 */
    @Override
    public Savepoint setSavepoint() throws SQLException {
        checkState();

        try {
            return conn.setSavepoint();
        } catch (SQLException ex) {
            handleException(ex, null);
            return null;
        }
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createBlob。 */
    @Override
    public Blob createBlob() throws SQLException {
        checkState();

        return conn.createBlob();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createNClob。 */
    @Override
    public NClob createNClob() throws SQLException {
        checkState();

        return conn.createNClob();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createSQLXML。 */
    @Override
    public SQLXML createSQLXML() throws SQLException {
        checkState();

        return conn.createSQLXML();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 isValid。 */
    @Override
    public boolean isValid(int timeout) throws SQLException {
        checkState();

        return conn.isValid(timeout);
    }

    @Override
    public void setClientInfo(String name, String value) throws SQLClientInfoException {
        if (holder == null) {
            throw new SQLClientInfoException();
        }

        conn.setClientInfo(name, value);
    }

    @Override
    public void setClientInfo(Properties properties) throws SQLClientInfoException {
        if (holder == null) {
            throw new SQLClientInfoException();
        }

        conn.setClientInfo(properties);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getClientInfo。 */
    @Override
    public String getClientInfo(String name) throws SQLException {
        checkState();

        return conn.getClientInfo(name);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 getClientInfo。 */
    @Override
    public Properties getClientInfo() throws SQLException {
        checkState();

        return conn.getClientInfo();
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createArrayOf。 */
    @Override
    public Array createArrayOf(String typeName, Object[] elements) throws SQLException {
        checkState();

        return conn.createArrayOf(typeName, elements);
    }

    /** 先检查当前池化句柄的状态，再调用底层 JDBC 对象的 createStruct。 */
    @Override
    public Struct createStruct(String typeName, Object[] attributes) throws SQLException {
        checkState();

        return conn.createStruct(typeName, attributes);
    }

    /** 处理 addConnectionEventListener 时通过 getConnectionEventListeners 与关联对象交互。 */
    @Override
    public void addConnectionEventListener(ConnectionEventListener listener) {
        if (holder == null) {
            throw new IllegalStateException();
        }

        holder.getConnectionEventListeners().add(listener);
    }

    /** 处理 removeConnectionEventListener 时通过 getConnectionEventListeners 与关联对象交互。 */
    @Override
    public void removeConnectionEventListener(ConnectionEventListener listener) {
        if (holder == null) {
            throw new IllegalStateException();
        }

        holder.getConnectionEventListeners().remove(listener);
    }

    /** 处理 addStatementEventListener 时通过 getStatementEventListeners 与关联对象交互。 */
    @Override
    public void addStatementEventListener(StatementEventListener listener) {
        if (holder == null) {
            throw new IllegalStateException();
        }

        holder.getStatementEventListeners().add(listener);
    }

    /** 处理 removeStatementEventListener 时通过 getStatementEventListeners 与关联对象交互。 */
    @Override
    public void removeStatementEventListener(StatementEventListener listener) {
        if (holder == null) {
            throw new IllegalStateException();
        }

        holder.getStatementEventListeners().remove(listener);
    }

    /** 向调用方提供当前对象持有的 Throwable，底层引用保存在 disableError。 */
    public Throwable getDisableError() {
        return disableError;
    }

    /** 通过 lock 保护 checkState 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void checkState() throws SQLException {
        final boolean asyncCloseEnabled;
        if (holder != null) {
            asyncCloseEnabled = holder.dataSource.isAsyncCloseConnectionEnable();
        } else {
            asyncCloseEnabled = false;
        }

        if (asyncCloseEnabled) {
            lock.lock();
            try {
                checkStateInternal();
            } finally {
                lock.unlock();
            }
        } else {
            checkStateInternal();
        }
    }

    /** 本类 checkState 会调用此方法，处理其中的 checkStateInternal 步骤。 */
    private void checkStateInternal() throws SQLException {
        if (closed) {
            if (disableError != null) {
                throw new SQLException("connection closed", disableError);
            } else {
                throw new SQLException("connection closed");
            }
        }

        if (disable) {
            if (disableError != null) {
                throw new SQLException("connection disabled", disableError);
            } else {
                throw new SQLException("connection disabled");
            }
        }

        if (holder == null) {
            if (disableError != null) {
                throw new SQLException("connection holder is null", disableError);
            } else {
                throw new SQLException("connection holder is null");
            }
        }
    }

    public String toString() {
        if (conn != null) {
            return conn.toString();
        } else {
            return "closed-conn-" + System.identityHashCode(this);
        }
    }

    /** 处理 setSchema 时通过 getDbType、clearStatementCache 与关联对象交互。 */
    public void setSchema(String schema) throws SQLException {
        if (JdbcUtils.isMysqlDbType(holder.dataSource.getDbType())) {
            if (holder.initSchema == null) {
                holder.initSchema = conn.getSchema();
            }
            conn.setSchema(schema);
            if (holder.statementPool != null) {
                holder.clearStatementCache();
            }
            return;
        }
        conn.setSchema(schema);
    }

    /** 通过内部 conn 转发 getSchema，保持底层 JDBC 对象的行为。 */
    public String getSchema() throws SQLException {
        return conn.getSchema();
    }

    /** 通过内部 conn 转发 abort，保持底层 JDBC 对象的行为。 */
    public void abort(Executor executor) throws SQLException {
        conn.abort(executor);
    }

    /** 通过内部 conn 转发 setNetworkTimeout，保持底层 JDBC 对象的行为。 */
    public void setNetworkTimeout(Executor executor, int milliseconds) throws SQLException {
        conn.setNetworkTimeout(executor, milliseconds);
    }

    /** 通过内部 conn 转发 getNetworkTimeout，保持底层 JDBC 对象的行为。 */
    public int getNetworkTimeout() throws SQLException {
        return conn.getNetworkTimeout();
    }

    final void beforeExecute() {
        final DruidConnectionHolder holder = this.holder;
        if (holder != null && holder.dataSource.removeAbandoned) {
            running = true;
        }
    }

    final void afterExecute() {
        final DruidConnectionHolder holder = this.holder;
        if (holder != null) {
            DruidAbstractDataSource dataSource = holder.dataSource;
            if (dataSource.removeAbandoned) {
                running = false;
                holder.lastActiveTimeMillis = System.currentTimeMillis();
            }
            dataSource.onFatalError = false;
        }
    }

    /** 读取 DruidPooledConnection 上保存的 running 标志。 */
    boolean isRunning() {
        return running;
    }

    public void abandond() {
        this.abandoned = true;
    }

    /**
     * 由 this.holder.getCreateNanoSpan 完成返回值计算。
     *
     * @since 1.0.17
     */
    public long getPhysicalConnectNanoSpan() {
        return this.holder.getCreateNanoSpan();
    }

    /**
     * 由 this.holder.getUseCount 完成返回值计算。
     *
     * @since 1.0.17
     */
    public long getPhysicalConnectionUsedCount() {
        return this.holder.getUseCount();
    }

    /**
     * 由 this.holder.getLastNotEmptyWaitNanos 完成返回值计算。
     *
     * @since 1.0.17
     */
    public long getConnectNotEmptyWaitNanos() {
        return this.holder.getLastNotEmptyWaitNanos();
    }

    /**
     * 读取保存在 this.holder.variables 的 Map&lt;String, Object&gt; 值。
     *
     * @since 1.0.28
     */
    public Map<String, Object> getVariables() {
        return this.holder.variables;
    }

    /**
     * 读取保存在 this.holder.globalVariables 的 Map&lt;String, Object&gt; 值。
     *
     * @since 1.0.28
     */
    public Map<String, Object> getGloablVariables() {
        return this.holder.globalVariables;
    }
}

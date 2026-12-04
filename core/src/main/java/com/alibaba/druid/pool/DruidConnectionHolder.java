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

import com.alibaba.druid.DbType;
import com.alibaba.druid.filter.FilterChainImpl;
import com.alibaba.druid.pool.DruidAbstractDataSource.PhysicalConnectionInfo;
import com.alibaba.druid.proxy.jdbc.WrapperProxy;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.util.JdbcUtils;
import com.alibaba.druid.util.Utils;

import javax.sql.ConnectionEventListener;
import javax.sql.StatementEventListener;

import java.lang.reflect.Field;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 跟随一条物理连接跨越多次借还，保存默认会话状态、最近使用时间和可选的语句缓存。借用者使用独立的 DruidPooledConnection，归还时由本对象恢复底层连接。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public final class DruidConnectionHolder {
    private static final Log LOG = LogFactory.getLog(DruidConnectionHolder.class);

    static volatile boolean ORACLE_SOCKET_FIELD_ERROR;
    static volatile Field ORACLE_FIELD_NET;
    static volatile Field ORACLE_FIELD_S_ATTS;
    static volatile Field ORACLE_FIELD_NT;
    static volatile Field ORACLE_FIELD_SOCKET;

    public static boolean holdabilityUnsupported;

    protected final DruidAbstractDataSource dataSource;
    protected final long connectionId;
    /** 与此 holder 一同跨越多轮借还的 JDBC 连接。 */
    protected final Connection conn;
    protected final List<ConnectionEventListener> connectionEventListeners = new CopyOnWriteArrayList<ConnectionEventListener>();
    protected final List<StatementEventListener> statementEventListeners = new CopyOnWriteArrayList<StatementEventListener>();
    protected final long connectTimeMillis;
    /** 记录最近归还等活动的墙钟时间，用于判断空闲时长。 */
    protected volatile long lastActiveTimeMillis;
    protected volatile long lastExecTimeMillis;
    protected volatile long lastKeepTimeMillis;
    protected volatile long lastValidTimeMillis;
    /** 同一物理连接的借用次数，可用于寿命控制。 */
    protected long useCount;
    private long keepAliveCheckCount;
    private long lastNotEmptyWaitNanos;
    private final long createNanoSpan;
    protected PreparedStatementPool statementPool;
    protected final List<Statement> statementTrace = new ArrayList<Statement>(2);
    protected final boolean defaultReadOnly;
    protected final int defaultHoldability;
    protected final int defaultTransactionIsolation;
    protected final boolean defaultAutoCommit;
    protected boolean underlyingReadOnly;
    protected int underlyingHoldability;
    protected int underlyingTransactionIsolation;
    protected boolean underlyingAutoCommit;
    protected volatile boolean discard;
    /** 标记此 holder 是否仍占用活跃连接计数，回收时据此扣减。 */
    protected volatile boolean active;
    protected final Map<String, Object> variables;
    protected final Map<String, Object> globalVariables;
    final ReentrantLock lock = new ReentrantLock();
    protected String initSchema;
    protected Socket socket;
    protected final long userPasswordVersion;

    volatile FilterChainImpl filterChain;

    public DruidConnectionHolder(DruidAbstractDataSource dataSource, PhysicalConnectionInfo pyConnectInfo)
            throws SQLException {
        this(
                dataSource,
                pyConnectInfo.getPhysicalConnection(),
                pyConnectInfo.getConnectNanoSpan(),
                pyConnectInfo.getVairiables(),
                pyConnectInfo.getGlobalVairiables()
        );
    }

    /** 以 dataSource, conn, connectNanoSpan, null, null 委托给同类构造入口，复用其初始化逻辑。 */
    public DruidConnectionHolder(DruidAbstractDataSource dataSource, Connection conn, long connectNanoSpan)
            throws SQLException {
        this(dataSource, conn, connectNanoSpan, null, null);
    }

    /** 初始化 DruidConnectionHolder，保存数据源、conn、createNanoSpan 等。 */
    public DruidConnectionHolder(
            DruidAbstractDataSource dataSource,
            Connection conn,
            long connectNanoSpan,
            Map<String, Object> variables,
            Map<String, Object> globalVariables
    ) throws SQLException {
        this.dataSource = dataSource;
        this.conn = conn;
        this.createNanoSpan = connectNanoSpan;
        this.variables = variables;
        this.globalVariables = globalVariables;
        this.userPasswordVersion = dataSource.getUserPasswordVersion();

        this.connectTimeMillis = System.currentTimeMillis();
        this.lastActiveTimeMillis = connectTimeMillis;
        this.lastExecTimeMillis = connectTimeMillis;

        this.underlyingAutoCommit = conn.getAutoCommit();

        if (conn instanceof WrapperProxy) {
            this.connectionId = ((WrapperProxy) conn).getId();
        } else {
            this.connectionId = dataSource.createConnectionId();
        }

        Class<? extends Connection> conClass = conn.getClass();
        String connClassName = conClass.getName();
        if ((!ORACLE_SOCKET_FIELD_ERROR) && connClassName.equals("oracle.jdbc.driver.T4CConnection")) {
            try {
                if (ORACLE_FIELD_NET == null) {
                    Field field = conClass.getDeclaredField("net");
                    field.setAccessible(true);
                    ORACLE_FIELD_NET = field;
                }
                Object net = ORACLE_FIELD_NET.get(conn);

                if (ORACLE_FIELD_S_ATTS == null) {
                    // NSProtocol
                    Field field = net.getClass().getSuperclass().getDeclaredField("sAtts");
                    field.setAccessible(true);
                    ORACLE_FIELD_S_ATTS = field;
                }

                Object sAtts = ORACLE_FIELD_S_ATTS.get(net);

                if (ORACLE_FIELD_NT == null) {
                    Field field = sAtts.getClass().getDeclaredField("nt");
                    field.setAccessible(true);
                    ORACLE_FIELD_NT = field;
                }

                Object nt = ORACLE_FIELD_NT.get(sAtts);

                if (ORACLE_FIELD_SOCKET == null) {
                    Field field = nt.getClass().getDeclaredField("socket");
                    field.setAccessible(true);
                    ORACLE_FIELD_SOCKET = field;
                }

                socket = (Socket) ORACLE_FIELD_SOCKET.get(nt);
            } catch (Throwable ignored) {
                ORACLE_SOCKET_FIELD_ERROR = true;
                // ignored
            }
        }

        {
            boolean initUnderlyHoldability = !holdabilityUnsupported;
            DbType dbType = DbType.of(dataSource.dbTypeName);
            if (dbType == DbType.sybase //
                    || dbType == DbType.db2 //
                    || dbType == DbType.hive //
                    || dbType == DbType.odps //
                    || dbType == DbType.duckdb //
            ) {
                initUnderlyHoldability = false;
            }
            if (initUnderlyHoldability) {
                try {
                    this.underlyingHoldability = conn.getHoldability();
                } catch (UnsupportedOperationException e) {
                    holdabilityUnsupported = true;
                    LOG.warn("getHoldability unsupported", e);
                } catch (SQLFeatureNotSupportedException e) {
                    holdabilityUnsupported = true;
                    LOG.warn("getHoldability unsupported", e);
                } catch (SQLException e) {
                    // bug fixed for hive jdbc-driver
                    if ("Method not supported".equals(e.getMessage())) {
                        holdabilityUnsupported = true;
                    }
                    LOG.warn("getHoldability error", e);
                }
            }
        }

        this.underlyingReadOnly = conn.isReadOnly();
        try {
            this.underlyingTransactionIsolation = conn.getTransactionIsolation();
        } catch (SQLException e) {
            // compartible for alibaba corba
            if ("HY000".equals(e.getSQLState())
                    || "com.mysql.jdbc.exceptions.jdbc4.MySQLSyntaxErrorException".equals(e.getClass().getName())) {
                // skip
            } else {
                throw e;
            }
        }

        this.defaultHoldability = underlyingHoldability;
        this.defaultTransactionIsolation = underlyingTransactionIsolation;
        this.defaultAutoCommit = underlyingAutoCommit;
        this.defaultReadOnly = underlyingReadOnly;
    }

    /** 构造 FilterChainImpl 时会创建 FilterChainImpl。 */
    protected FilterChainImpl createChain() {
        FilterChainImpl chain = this.filterChain;
        if (chain == null) {
            chain = new FilterChainImpl(dataSource);
        } else {
            this.filterChain = null;
        }

        return chain;
    }

    /** 处理 recycleFilterChain 时通过 reset 与关联对象交互。 */
    protected void recycleFilterChain(FilterChainImpl chain) {
        chain.reset();
        this.filterChain = chain;
    }

    /** 读取 connectTimeMillis 时间（毫秒），结果来自当前对象的 connectTimeMillis 字段。 */
    public long getConnectTimeMillis() {
        return connectTimeMillis;
    }

    /** 读取 DruidConnectionHolder 上保存的 underlyingReadOnly 标志。 */
    public boolean isUnderlyingReadOnly() {
        return underlyingReadOnly;
    }

    /** 更新 underlyingReadOnly，同一字段也在 DruidConnectionHolder 中使用。 */
    public void setUnderlyingReadOnly(boolean underlyingReadOnly) {
        this.underlyingReadOnly = underlyingReadOnly;
    }

    /** 返回 underlyingHoldability 字段，同一属性也由 DruidConnectionHolder 访问。 */
    public int getUnderlyingHoldability() {
        return underlyingHoldability;
    }

    /** 更新 underlyingHoldability，同一字段也在 DruidConnectionHolder 中使用。 */
    public void setUnderlyingHoldability(int underlyingHoldability) {
        this.underlyingHoldability = underlyingHoldability;
    }

    /** 返回 underlyingTransactionIsolation 字段，同一属性也由 DruidConnectionHolder 访问。 */
    public int getUnderlyingTransactionIsolation() {
        return underlyingTransactionIsolation;
    }

    /** 更新 underlyingTransactionIsolation，同一字段也在 DruidConnectionHolder 中使用。 */
    public void setUnderlyingTransactionIsolation(int underlyingTransactionIsolation) {
        this.underlyingTransactionIsolation = underlyingTransactionIsolation;
    }

    /** 读取 DruidConnectionHolder 上保存的 underlyingAutoCommit 标志。 */
    public boolean isUnderlyingAutoCommit() {
        return underlyingAutoCommit;
    }

    /** 更新 underlyingAutoCommit，同一字段也在 DruidConnectionHolder 中使用。 */
    public void setUnderlyingAutoCommit(boolean underlyingAutoCommit) {
        this.underlyingAutoCommit = underlyingAutoCommit;
    }

    /** 读取 lastActiveTimeMillis 时间（毫秒），结果来自当前对象的 lastActiveTimeMillis 字段。 */
    public long getLastActiveTimeMillis() {
        return lastActiveTimeMillis;
    }

    /** 更新 lastActiveTimeMillis 时间（毫秒），后续读取使用当前字段 lastActiveTimeMillis。 */
    public void setLastActiveTimeMillis(long lastActiveMillis) {
        this.lastActiveTimeMillis = lastActiveMillis;
    }

    /** 读取 lastExecTimeMillis 时间（毫秒），结果来自当前对象的 lastExecTimeMillis 字段。 */
    public long getLastExecTimeMillis() {
        return lastExecTimeMillis;
    }

    /** 更新 lastExecTimeMillis 时间（毫秒），后续读取使用当前字段 lastExecTimeMillis。 */
    public void setLastExecTimeMillis(long lastExecTimeMillis) {
        this.lastExecTimeMillis = lastExecTimeMillis;
    }

    /** 通过 lock 保护 addTrace 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void addTrace(DruidPooledStatement stmt) {
        lock.lock();
        try {
            statementTrace.add(stmt);
        } finally {
            lock.unlock();
        }
    }

    /** 通过 lock 保护 removeTrace 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void removeTrace(DruidPooledStatement stmt) {
        lock.lock();
        try {
            statementTrace.remove(stmt);
        } finally {
            lock.unlock();
        }
    }

    /** 返回对象持有的 connectionEventListeners 集合，调用方取得的是同一个容器引用。 */
    public List<ConnectionEventListener> getConnectionEventListeners() {
        return connectionEventListeners;
    }

    /** 返回对象持有的 statementEventListeners 集合，调用方取得的是同一个容器引用。 */
    public List<StatementEventListener> getStatementEventListeners() {
        return statementEventListeners;
    }

    public PreparedStatementPool getStatementPool() {
        if (statementPool == null) {
            statementPool = new PreparedStatementPool(this);
        }
        return statementPool;
    }

    /** 向调用方提供当前对象持有的 PreparedStatementPool，底层引用保存在 statementPool。 */
    public PreparedStatementPool getStatementPoolDirect() {
        return statementPool;
    }

    public void clearStatementCache() {
        if (this.statementPool == null) {
            return;
        }
        this.statementPool.clear();
    }

    /** 读取数据源，结果来自当前对象的 dataSource 字段。 */
    public DruidAbstractDataSource getDataSource() {
        return dataSource;
    }

    /** 由 dataSource.isPoolPreparedStatements 完成返回值计算。 */
    public boolean isPoolPreparedStatements() {
        return dataSource.isPoolPreparedStatements();
    }

    /** 向调用方提供当前对象持有的 Connection，底层引用保存在 conn。 */
    public Connection getConnection() {
        return conn;
    }

    /** 读取 connectTimeMillis 时间（毫秒），结果来自当前对象的 connectTimeMillis 字段。 */
    public long getTimeMillis() {
        return connectTimeMillis;
    }

    /** 读取 useCount 计数，结果来自当前对象的 useCount 字段。 */
    public long getUseCount() {
        return useCount;
    }

    /** 返回 connectionId 字段，同一属性也由 DruidConnectionHolder 访问。 */
    public long getConnectionId() {
        return connectionId;
    }

    /** 累计 useCount 计数，更新 DruidConnectionHolder 上的本次统计。 */
    public void incrementUseCount() {
        useCount++;
    }

    /** 读取 keepAliveCheckCount 计数，结果来自当前对象的 keepAliveCheckCount 字段。 */
    public long getKeepAliveCheckCount() {
        return keepAliveCheckCount;
    }

    /** 累计 keepAliveCheckCount 计数，更新 DruidConnectionHolder 上的本次统计。 */
    public void incrementKeepAliveCheckCount() {
        keepAliveCheckCount++;
    }

    /** 把前一位借用者留下的只读、游标保持性、事务隔离和自动提交状态按配置恢复。随后处理监听器、尚未关闭的语句与 JDBC 警告。 */
    public void reset() throws SQLException {
        // reset default settings
        if (underlyingReadOnly != defaultReadOnly) {
            conn.setReadOnly(defaultReadOnly);
            underlyingReadOnly = defaultReadOnly;
        }

        if (underlyingHoldability != defaultHoldability) {
            conn.setHoldability(defaultHoldability);
            underlyingHoldability = defaultHoldability;
        }

        if (!dataSource.isKeepConnectionUnderlyingTransactionIsolation()
                && underlyingTransactionIsolation != defaultTransactionIsolation) {
            conn.setTransactionIsolation(defaultTransactionIsolation);
            underlyingTransactionIsolation = defaultTransactionIsolation;
        }

        if (underlyingAutoCommit != defaultAutoCommit) {
            conn.setAutoCommit(defaultAutoCommit);
            underlyingAutoCommit = defaultAutoCommit;
        }

        if (!connectionEventListeners.isEmpty()) {
            connectionEventListeners.clear();
        }
        if (!statementEventListeners.isEmpty()) {
            statementEventListeners.clear();
        }

        lock.lock();
        try {
            if (!statementTrace.isEmpty()) {
                Object[] items = statementTrace.toArray();
                for (int i = 0; i < items.length; i++) {
                    Object item = items[i];
                    Statement stmt = (Statement) item;
                    JdbcUtils.close(stmt);
                }

                statementTrace.clear();
            }
        } finally {
            lock.unlock();
        }

        conn.clearWarnings();
    }

    /** 读取 DruidConnectionHolder 上保存的 discard 标志。 */
    public boolean isDiscard() {
        return discard;
    }

    /** 将 discard 标志写入当前 DruidConnectionHolder 实例。 */
    public void setDiscard(boolean discard) {
        this.discard = discard;
    }

    /** 返回 createNanoSpan 字段，同一属性也由 DruidConnectionHolder 访问。 */
    public long getCreateNanoSpan() {
        return createNanoSpan;
    }

    /** 读取 lastNotEmptyWaitNanos 纳秒值，结果来自当前对象的 lastNotEmptyWaitNanos 字段。 */
    public long getLastNotEmptyWaitNanos() {
        return lastNotEmptyWaitNanos;
    }

    /** 更新 lastNotEmptyWaitNanos 纳秒值，后续读取使用当前字段 lastNotEmptyWaitNanos。 */
    protected void setLastNotEmptyWaitNanos(long lastNotEmptyWaitNanos) {
        this.lastNotEmptyWaitNanos = lastNotEmptyWaitNanos;
    }

    /** 把物理连接和 holder 的使用情况整理成诊断文本，可与连接池异常或日志中的 holder 信息对照。 */
    public String toString() {
        StringBuilder buf = new StringBuilder();

        buf.append("{ID:");
        buf.append(System.identityHashCode(conn));
        buf.append(", ConnectTime:\"");
        buf.append(Utils.toString(new Date(this.connectTimeMillis)));

        buf.append("\", UseCount:");
        buf.append(useCount);

        if (lastActiveTimeMillis > 0) {
            buf.append(", LastActiveTime:\"");
            buf.append(Utils.toString(new Date(lastActiveTimeMillis)));
            buf.append("\"");
        }

        if (lastKeepTimeMillis > 0) {
            buf.append(", LastKeepTimeMillis:\"");
            buf.append(Utils.toString(new Date(lastKeepTimeMillis)));
            buf.append("\"");
        }

        if (statementPool != null && statementPool.getMap().size() > 0) {
            buf.append("\", CachedStatementCount:");
            buf.append(statementPool.getMap().size());
        }

        buf.append("}");

        return buf.toString();
    }

    /** 返回 userPasswordVersion 字段，同一属性也由 DruidConnectionHolder 访问。 */
    public long getUserPasswordVersion() {
        return userPasswordVersion;
    }
}

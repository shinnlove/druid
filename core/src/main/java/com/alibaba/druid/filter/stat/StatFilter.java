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

import com.alibaba.druid.DbType;
import com.alibaba.druid.VERSION;
import com.alibaba.druid.filter.Filter;
import com.alibaba.druid.filter.FilterChain;
import com.alibaba.druid.filter.FilterEventAdapter;
import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidPooledConnection;
import com.alibaba.druid.proxy.jdbc.*;
import com.alibaba.druid.sql.visitor.ParameterizedOutputVisitorUtils;
import com.alibaba.druid.stat.*;
import com.alibaba.druid.support.json.JSONWriter;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.support.profile.Profiler;

import java.io.InputStream;
import java.io.Reader;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.Properties;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * JDBC 指标的写入口。连接和语句代理保存本次调用的时间与关联对象，数据源级 JdbcDataSourceStat 与按 SQL 聚合的 JdbcSqlStat 保存累积值。
 * <p>查询方法返回、结果集关闭和连接归还各有一次独立的计时或记账，排查慢请求时要区分这三个边界。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public class StatFilter extends FilterEventAdapter implements StatFilterMBean {
    private static final Log LOG = LogFactory.getLog(StatFilter.class);

    private static final String SYS_PROP_LOG_SLOW_SQL = "druid.stat.logSlowSql";
    private static final String SYS_PROP_SLOW_SQL_MILLIS = "druid.stat.slowSqlMillis";
    private static final String SYS_PROP_SLOW_SQL_LOG_LEVEL = "druid.stat.slowSqlLogLevel";
    private static final String SYS_PROP_MERGE_SQL = "druid.stat.mergeSql";

    public static final String ATTR_NAME_CONNECTION_STAT = "stat.conn";
    public static final String ATTR_TRANSACTION = "stat.tx";

    private final Lock lock = new ReentrantLock();

    // protected JdbcDataSourceStat dataSourceStat;

    @Deprecated
    protected final JdbcStatementStat statementStat = JdbcStatManager.getInstance().getStatementStat();

    @Deprecated
    protected final JdbcResultSetStat resultSetStat = JdbcStatManager.getInstance().getResultSetStat();

    private boolean connectionStackTraceEnable;

    // 3 seconds is slow sql
    protected long slowSqlMillis = 3 * 1000;

    protected boolean logSlowSql;

    protected String slowSqlLogLevel = "ERROR";

    private DbType dbType;

    private boolean mergeSql;

    public StatFilter() {
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 将传入配置转换为 DbType.of(dbType) 后写入 dbType。 */
    public void setDbType(String dbType) {
        this.dbType = DbType.of(dbType);
    }

    /** 读取 slowSqlMillis 毫秒值，结果来自当前对象的 slowSqlMillis 字段。 */
    @Override
    public long getSlowSqlMillis() {
        return slowSqlMillis;
    }

    /** 更新 slowSqlMillis 毫秒值，后续读取使用当前字段 slowSqlMillis。 */
    @Override
    public void setSlowSqlMillis(long slowSqlMillis) {
        this.slowSqlMillis = slowSqlMillis;
    }

    /** 读取 StatFilter 上保存的 logSlowSql 标志。 */
    @Override
    public boolean isLogSlowSql() {
        return logSlowSql;
    }

    /** 更新 logSlowSql，同一字段也在 configFromProperties 中使用。 */
    @Override
    public void setLogSlowSql(boolean logSlowSql) {
        this.logSlowSql = logSlowSql;
    }

    /** 读取 connectionStackTraceEnable 开关，结果来自当前对象的 connectionStackTraceEnable 字段。 */
    public boolean isConnectionStackTraceEnable() {
        return connectionStackTraceEnable;
    }

    /** 更新 connectionStackTraceEnable 开关，后续读取使用当前字段 connectionStackTraceEnable。 */
    public void setConnectionStackTraceEnable(boolean connectionStackTraceEnable) {
        this.connectionStackTraceEnable = connectionStackTraceEnable;
    }

    /** 读取 StatFilter 上保存的 mergeSql 标志。 */
    @Override
    public boolean isMergeSql() {
        return mergeSql;
    }

    /** 更新 mergeSql，同一字段也在 configFromProperties 中使用。 */
    @Override
    public void setMergeSql(boolean mergeSql) {
        this.mergeSql = mergeSql;
    }

    /** 返回 slowSqlLogLevel 字段，同一属性也由 configFromProperties 访问。 */
    public String getSlowSqlLogLevel() {
        return slowSqlLogLevel;
    }

    /** 更新 slowSqlLogLevel，同一字段也在 configFromProperties 中使用。 */
    public void setSlowSqlLogLevel(String slowSqlLogLevel) {
        this.slowSqlLogLevel = slowSqlLogLevel;
    }

    /** 复用同名重载，实际传入 sql, dbType。 */
    @Deprecated
    public String mergeSql(String sql) {
        return this.mergeSql(sql, dbType);
    }

    /** 合并策略用于生成统计维度。启用时按数据库方言把 SQL 参数化，解析发生异常会保留可用的原 SQL。这个步骤发生在建立统计项时。 */
    @Override
    public String mergeSql(String sql, String dbType) {
        return mergeSql(sql, DbType.of(dbType));
    }

    /** 合并策略用于生成统计维度。启用时按数据库方言把 SQL 参数化，解析发生异常会保留可用的原 SQL。这个步骤发生在建立统计项时。 */
    public String mergeSql(String sql, DbType dbType) {
        if (!mergeSql) {
            return sql;
        }

        try {
            sql = ParameterizedOutputVisitorUtils.parameterize(sql, dbType, null, null, null);
        } catch (Exception e) {
            LOG.error("merge sql error, dbType " + dbType + ", druid-" + VERSION.getVersionNumber() + ", sql : " + sql, e);
        }

        return sql;
    }

    /** 通过 lock 保护 init 中共享状态的访问，锁的释放与临界区成对出现。 */
    @Override
    public void init(DataSourceProxy dataSource) {
        lock.lock();
        try {
            if (this.dbType == null) {
                this.dbType = DbType.of(dataSource.getDbType());
            }

            configFromProperties(dataSource.getConnectProperties());
            configFromProperties(System.getProperties());
        } finally {
            lock.unlock();
        }
    }

    /** 从提供的配置读取 SYS_PROP_MERGE_SQL、SYS_PROP_SLOW_SQL_MILLIS、SYS_PROP_LOG_SLOW_SQL 等，据此选择当前实例的设置。 */
    @Override
    public void configFromProperties(Properties properties) {
        if (properties == null) {
            return;
        }

        {
            String property = properties.getProperty(SYS_PROP_MERGE_SQL);
            if ("true".equals(property)) {
                this.mergeSql = true;
            } else if ("false".equals(property)) {
                this.mergeSql = false;
            }
        }

        {
            String property = properties.getProperty(SYS_PROP_SLOW_SQL_MILLIS);
            if (property != null && property.trim().length() > 0) {
                property = property.trim();
                try {
                    this.slowSqlMillis = Long.parseLong(property);
                } catch (Exception e) {
                    LOG.error("property 'druid.stat.slowSqlMillis' format error");
                }
            }
        }

        {
            String property = properties.getProperty(SYS_PROP_LOG_SLOW_SQL);
            if ("true".equals(property)) {
                this.logSlowSql = true;
            } else if ("false".equals(property)) {
                this.logSlowSql = false;
            }
        }

        {
            String property = properties.getProperty(SYS_PROP_SLOW_SQL_LOG_LEVEL);
            if ("error".equalsIgnoreCase(property)) {
                this.slowSqlLogLevel = "ERROR";
            } else if ("warn".equalsIgnoreCase(property)) {
                this.slowSqlLogLevel = "WARN";
            } else if ("info".equalsIgnoreCase(property)) {
                this.slowSqlLogLevel = "INFO";
            } else if ("debug".equalsIgnoreCase(property)) {
                this.slowSqlLogLevel = "DEBUG";
            }
        }
    }

    /** 围绕物理连接建立过程计时，分别登记成功和失败，在连接存在时为其建立统计 Entry。 */
    @Override
    public ConnectionProxy connection_connect(FilterChain chain, Properties info) throws SQLException {
        ConnectionProxy connection = null;

        long startNano = System.nanoTime();
        long startTime = System.currentTimeMillis();

        long nanoSpan;

        JdbcDataSourceStat dataSourceStat = chain.getDataSource().getDataSourceStat();
        dataSourceStat.getConnectionStat().beforeConnect();
        try {
            connection = chain.connection_connect(info);
            nanoSpan = System.nanoTime() - startNano;
        } catch (SQLException ex) {
            dataSourceStat.getConnectionStat().connectError(ex);
            throw ex;
        }
        dataSourceStat.getConnectionStat().afterConnected(nanoSpan);

        if (connection != null) {
            JdbcConnectionStat.Entry statEntry = getConnectionInfo(connection);

            dataSourceStat.getConnections().put(connection.getId(), statEntry);

            long nowNano = System.nanoTime();
            long nowTime = System.currentTimeMillis();

            statEntry.setConnectTime(new Date(startTime));
            statEntry.setConnectTimespanNano(nanoSpan);
            statEntry.setEstablishNano(nowNano);
            statEntry.setEstablishTime(nowTime);
            statEntry.setConnectStackTrace(new Exception());

            dataSourceStat.getConnectionStat().setActiveCount(dataSourceStat.getConnections().size());
        }

        return connection;
    }

    /** 处理 connection_close 时通过 getCloseCount、getDataSource 等与关联对象交互。 */
    @Override
    public void connection_close(FilterChain chain, ConnectionProxy connection) throws SQLException {
        if (connection.getCloseCount() == 0) {
            long nowNano = System.nanoTime();

            JdbcDataSourceStat dataSourceStat = chain.getDataSource().getDataSourceStat();
            dataSourceStat.getConnectionStat().incrementConnectionCloseCount();

            JdbcConnectionStat.Entry connectionInfo = getConnectionInfo(connection);

            long aliveNanoSpan = nowNano - connectionInfo.getEstablishNano();

            JdbcConnectionStat.Entry existsConnection = dataSourceStat.getConnections().remove(connection.getId());
            if (existsConnection != null) {
                dataSourceStat.getConnectionStat().afterClose(aliveNanoSpan);
            }
        }

        chain.connection_close(connection);
        // duplicate close, C3P0等连接池，在某些情况下会关闭连接多次。
    }

    /** 处理 connection_commit 时通过 connection_commit、getDataSource 与关联对象交互。 */
    @Override
    public void connection_commit(FilterChain chain, ConnectionProxy connection) throws SQLException {
        chain.connection_commit(connection);

        JdbcDataSourceStat dataSourceStat = chain.getDataSource().getDataSourceStat();
        dataSourceStat.getConnectionStat().incrementConnectionCommitCount();
        StatFilterContext.getInstance().commit();
    }

    /** 处理 connection_rollback 时通过 connection_rollback、getDataSource 与关联对象交互。 */
    @Override
    public void connection_rollback(FilterChain chain, ConnectionProxy connection) throws SQLException {
        chain.connection_rollback(connection);

        JdbcDataSourceStat dataSourceStat = chain.getDataSource().getDataSourceStat();
        dataSourceStat.getConnectionStat().incrementConnectionRollbackCount();
        StatFilterContext.getInstance().rollback();
    }

    /** 处理 connection_rollback 时通过 connection_rollback、getDirectDataSource 与关联对象交互。 */
    @Override
    public void connection_rollback(FilterChain chain, ConnectionProxy connection, Savepoint savepoint)
            throws SQLException {
        chain.connection_rollback(connection, savepoint);

        JdbcDataSourceStat dataSourceStat = connection.getDirectDataSource().getDataSourceStat();
        dataSourceStat.getConnectionStat().incrementConnectionRollbackCount();
    }

    @Override
    public void statementCreateAfter(StatementProxy statement) {
        JdbcDataSourceStat dataSourceStat = statement.getConnectionProxy().getDirectDataSource().getDataSourceStat();
        dataSourceStat.getStatementStat().incrementCreateCounter();

        super.statementCreateAfter(statement);
    }

    @Override
    public void statementPrepareCallAfter(CallableStatementProxy statement) {
        JdbcDataSourceStat dataSourceStat = statement.getConnectionProxy().getDirectDataSource().getDataSourceStat();
        dataSourceStat.getStatementStat().incrementPrepareCallCount();

        JdbcSqlStat sqlStat = createSqlStat(statement, statement.getSql());
        statement.setSqlStat(sqlStat);
    }

    /** 记录预编译动作，并将 SQL 对应的统计项关联到语句。真正的执行计数在 execute 回调中更新。 */
    @Override
    public void statementPrepareAfter(PreparedStatementProxy statement) {
        JdbcDataSourceStat dataSourceStat = statement.getConnectionProxy().getDirectDataSource().getDataSourceStat();
        dataSourceStat.getStatementStat().incrementPrepareCounter();
        JdbcSqlStat sqlStat = createSqlStat(statement, statement.getSql());
        statement.setSqlStat(sqlStat);
    }

    /** 处理 statement_close 时通过 statement_close、getDataSource 与关联对象交互。 */
    @Override
    public void statement_close(FilterChain chain, StatementProxy statement) throws SQLException {
        chain.statement_close(statement);

        JdbcDataSourceStat dataSourceStat = chain.getDataSource().getDataSourceStat();
        dataSourceStat.getStatementStat().incrementStatementCloseCounter();
        JdbcStatContext context = JdbcStatManager.getInstance().getStatContext();
        if (context != null) {
            context.setName(null);
            context.setFile(null);
            context.setSql(null);
        }
    }

    @Override
    protected void statementExecuteUpdateBefore(StatementProxy statement, String sql) {
        internalBeforeStatementExecute(statement, sql);
    }

    @Override
    protected void statementExecuteUpdateAfter(StatementProxy statement, String sql, int updateCount) {
        internalAfterStatementExecute(statement, false, updateCount);
    }

    @Override
    protected void statementExecuteQueryBefore(StatementProxy statement, String sql) {
        internalBeforeStatementExecute(statement, sql);
    }

    @Override
    protected void statementExecuteQueryAfter(StatementProxy statement, String sql, ResultSetProxy resultSet) {
        internalAfterStatementExecute(statement, true);
    }

    @Override
    protected void statementExecuteBefore(StatementProxy statement, String sql) {
        internalBeforeStatementExecute(statement, sql);
    }

    @Override
    protected void statementExecuteAfter(StatementProxy statement, String sql, boolean firstResult) {
        internalAfterStatementExecute(statement, firstResult);
    }

    @Override
    protected void statementExecuteBatchBefore(StatementProxy statement) {
        final String sql = statement.getBatchSql();

        final int batchSize = statement.getBatchSqlList().size();
        JdbcSqlStat sqlStat = statement.getSqlStat();
        if (sqlStat == null || sqlStat.isRemoved()) {
            sqlStat = createSqlStat(statement, sql);
            statement.setSqlStat(sqlStat);
        }

        if (sqlStat != null) {
            sqlStat.addExecuteBatchCount(batchSize);
        }

        internalBeforeStatementExecute(statement, sql);

    }

    @Override
    protected void statementExecuteBatchAfter(StatementProxy statement, int[] result) {
        internalAfterStatementExecute(statement, false, result);

    }

    /** 记录开始时刻，将 SQL 关联到连接与统计对象，增加在途数并按 autoCommit 标记事务内执行。随后向请求监听器和线程内 Profiler 发布开始事件。 */
    private final void internalBeforeStatementExecute(StatementProxy statement, String sql) {
        JdbcDataSourceStat dataSourceStat = statement.getConnectionProxy().getDirectDataSource().getDataSourceStat();
        dataSourceStat.getStatementStat().beforeExecute();

        final ConnectionProxy connection = statement.getConnectionProxy();
        final JdbcConnectionStat.Entry connectionCounter = getConnectionInfo(connection);

        // 起点保存在本次语句代理上，结束及异常回调都从相同位置取值。
        statement.setLastExecuteStartNano();

        connectionCounter.setLastSql(sql);

        if (connectionStackTraceEnable) {
            connectionCounter.setLastStatementStatckTrace(new Exception());
        }

        // //////////SQL

        // 复用语句上已有的统计项，失效或 SQL 已变化时回到数据源查找。
        JdbcSqlStat sqlStat = statement.getSqlStat();
        if (sqlStat == null || sqlStat.isRemoved() || !sqlStat.getSql().equals(sql)) {
            sqlStat = createSqlStat(statement, sql);
            statement.setSqlStat(sqlStat);
        }

        JdbcStatContext statContext = JdbcStatManager.getInstance().getStatContext();
        if (statContext != null) {
            sqlStat.setName(statContext.getName());
            sqlStat.setFile(statContext.getFile());
        }

        boolean inTransaction = false;
        try {
            inTransaction = !statement.getConnectionProxy().getAutoCommit();
        } catch (SQLException e) {
            LOG.error("getAutoCommit error", e);
        }

        if (sqlStat != null) {
            sqlStat.setExecuteLastStartTime(System.currentTimeMillis());
            // 先登记在途执行，结束回调将它抵消，同时更新成功数或错误数。
            sqlStat.incrementRunningCount();

            if (inTransaction) {
                sqlStat.incrementInTransactionCount();
            }
        }

        StatFilterContext.getInstance().executeBefore(sql, inTransaction);

        String mergedSql;
        if (sqlStat != null) {
            mergedSql = sqlStat.getSql();
        } else {
            mergedSql = sql;
        }
        Profiler.enter(mergedSql, Profiler.PROFILE_TYPE_SQL);
    }

    /** 用单调时钟计算本次调用耗时，记成功、结束在途状态并更新耗时分布。超过慢 SQL 阈值时保存参数，是否打印日志由另一个开关决定。 */
    private final void internalAfterStatementExecute(StatementProxy statement, boolean firstResult,
                                                     int... updateCountArray) {
        final long nowNano = System.nanoTime();
        // 这里是 execute 的计时边界，后续遍历结果行可能继续占用连接。
        final long nanos = nowNano - statement.getLastExecuteStartNano();

        JdbcDataSourceStat dataSourceStat = statement.getConnectionProxy().getDirectDataSource().getDataSourceStat();
        dataSourceStat.getStatementStat().afterExecute(nanos);

        final JdbcSqlStat sqlStat = statement.getSqlStat();

        if (sqlStat != null) {
            sqlStat.incrementExecuteSuccessCount();

            sqlStat.decrementRunningCount();
            sqlStat.addExecuteTime(statement.getLastExecuteType(), firstResult, nanos);
            statement.setLastExecuteTimeNano(nanos);
            if ((!firstResult) && statement.getLastExecuteType() == StatementExecuteType.Execute) {
                try {
                    int updateCount = statement.getUpdateCount();
                    sqlStat.addUpdateCount(updateCount);
                } catch (SQLException e) {
                    LOG.error("getUpdateCount error", e);
                }
            } else {
                for (int updateCount : updateCountArray) {
                    sqlStat.addUpdateCount(updateCount);
                    sqlStat.addFetchRowCount(0);
                    StatFilterContext.getInstance().addUpdateCount(updateCount);
                }
            }

            long millis = nanos / (1000 * 1000);
            // 保存慢执行的绑定参数与是否向日志输出分别判断。
            if (millis >= slowSqlMillis) {
                String slowParameters = buildSlowParameters(statement);
                sqlStat.setLastSlowParameters(slowParameters);

                String lastExecSql = statement.getLastExecuteSql();
                if (logSlowSql) {
                    String msg = "slow sql " + millis + " millis. " + lastExecSql + " " + slowParameters;
                    switch (slowSqlLogLevel) {
                        case "WARN":
                            LOG.warn(msg);
                            break;
                        case "INFO":
                            LOG.info(msg);
                            break;
                        case "DEBUG":
                            LOG.debug(msg);
                            break;
                        default:
                            LOG.error(msg);
                    }
                }

                handleSlowSql(statement);
            }
        }

        String sql = statement.getLastExecuteSql();
        StatFilterContext.getInstance().executeAfter(sql, nanos, null);

        Profiler.release(nanos);
    }

    protected void handleSlowSql(StatementProxy statementProxy) {
    }

    /** 异常执行也有耗时。分别更新数据源、连接和 SQL 的错误状态，扣减在途数，向监听器报告错误并退出性能记录栈。 */
    @Override
    protected void statement_executeErrorAfter(StatementProxy statement, String sql, Throwable error) {
        ConnectionProxy connection = statement.getConnectionProxy();
        JdbcConnectionStat.Entry connectionCounter = getConnectionInfo(connection);

        long nanos = System.nanoTime() - statement.getLastExecuteStartNano();

        JdbcDataSourceStat dataSourceStat = statement.getConnectionProxy().getDirectDataSource().getDataSourceStat();
        dataSourceStat.getStatementStat().error(error);
        dataSourceStat.getStatementStat().afterExecute(nanos);

        connectionCounter.error(error);

        // SQL
        JdbcSqlStat sqlStat = statement.getSqlStat();

        if (sqlStat != null) {
            sqlStat.decrementRunningCount();
            sqlStat.error(error);
            sqlStat.addExecuteTime(statement.getLastExecuteType(), statement.isFirstResultSet(), nanos);
            statement.setLastExecuteTimeNano(nanos);
        }

        StatFilterContext.getInstance().executeAfter(sql, nanos, error);
        Profiler.release(nanos);
    }

    /** 构造 String 时会创建 JSONWriter。 */
    protected String buildSlowParameters(StatementProxy statement) {
        JSONWriter out = new JSONWriter();

        out.writeArrayStart();
        for (int i = 0, parametersSize = statement.getParametersSize(); i < parametersSize; ++i) {
            JdbcParameter parameter = statement.getParameter(i);
            if (i != 0) {
                out.writeComma();
            }
            if (parameter == null) {
                continue;
            }

            Object value = parameter.getValue();
            if (value == null) {
                out.writeNull();
            } else if (value instanceof String) {
                String text = (String) value;
                if (text.length() > 100) {
                    out.writeString(text.substring(0, 97) + "...");
                } else {
                    out.writeString(text);
                }
            } else if (value instanceof Number) {
                out.writeObject(value);
            } else if (value instanceof java.util.Date) {
                out.writeObject(value);
            } else if (value instanceof Boolean) {
                out.writeObject(value);
            } else if (value instanceof LocalDate) {
                out.writeObject(value);
            } else if (value instanceof LocalTime) {
                out.writeObject(value);
            } else if (value instanceof LocalDateTime) {
                out.writeObject(value);
            } else if (value instanceof InputStream) {
                out.writeString("<InputStream>");
            } else if (value instanceof NClob) {
                out.writeString("<NClob>");
            } else if (value instanceof Clob) {
                out.writeString("<Clob>");
            } else if (value instanceof Blob) {
                out.writeString("<Blob>");
            } else {
                out.writeString('<' + value.getClass().getName() + '>');
            }
        }
        out.writeArrayEnd();

        return out.toString();
    }

    /** 登记查询返回的结果集，通知数据源级计数器及上下文监听器发生一次打开事件。 */
    @Override
    protected void resultSetOpenAfter(ResultSetProxy resultSet) {
        JdbcDataSourceStat dataSourceStat = resultSet.getStatementProxy().getConnectionProxy().getDirectDataSource().getDataSourceStat();
        dataSourceStat.getResultSetStat().beforeOpen();

        resultSet.setConstructNano();

        StatFilterContext.getInstance().resultSet_open();
    }

    /** 获得结果集从创建到关闭的时长和实际读取行数。SQL 级数据会检查关闭次数，执行耗时与结果集持有耗时在此合并进相应指标。 */
    @Override
    public void resultSet_close(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        long nanos = System.nanoTime() - resultSet.getConstructNano();

        // 读取行数要等业务消费结果集后才完整，在查询返回时只能知道结果集已打开。
        int fetchRowCount = resultSet.getFetchRowCount();

        JdbcDataSourceStat dataSourceStat = chain.getDataSource().getDataSourceStat();
        dataSourceStat.getResultSetStat().afterClose(nanos);
        dataSourceStat.getResultSetStat().addFetchRowCount(fetchRowCount);
        dataSourceStat.getResultSetStat().incrementCloseCounter();

        StatFilterContext.getInstance().addFetchRowCount(fetchRowCount);

        String sql = resultSet.getSql();
        if (sql != null) {
            JdbcSqlStat sqlStat = resultSet.getSqlStat();
            // 同一代理重复关闭时，限制单条 SQL 的读行数及持有时间只汇总一次。
            if (sqlStat != null && resultSet.getCloseCount() == 0) {
                sqlStat.addFetchRowCount(fetchRowCount);
                long stmtExecuteNano = resultSet.getStatementProxy().getLastExecuteTimeNano();
                sqlStat.addResultSetHoldTimeNano(stmtExecuteNano, nanos);
                if (resultSet.getReadStringLength() > 0) {
                    sqlStat.addStringReadLength(resultSet.getReadStringLength());
                }
                if (resultSet.getReadBytesLength() > 0) {
                    sqlStat.addReadBytesLength(resultSet.getReadBytesLength());
                }
                if (resultSet.getOpenInputStreamCount() > 0) {
                    sqlStat.addInputStreamOpenCount(resultSet.getOpenInputStreamCount());
                }
                if (resultSet.getOpenReaderCount() > 0) {
                    sqlStat.addReaderOpenCount(resultSet.getOpenReaderCount());
                }
            }
        }

        chain.resultSet_close(resultSet);

        StatFilterContext.getInstance().resultSet_close(nanos);
    }

    /** 本方法向 connection_connect、connection_close 等本类调用点返回 JdbcConnectionStat.Entry。 */
    public JdbcConnectionStat.Entry getConnectionInfo(ConnectionProxy connection) {
        JdbcConnectionStat.Entry counter = (JdbcConnectionStat.Entry) connection.getAttribute(ATTR_NAME_CONNECTION_STAT);

        if (counter == null) {
            String dataSourceName = connection.getDirectDataSource().getName();
            counter = new JdbcConnectionStat.Entry(dataSourceName, connection.getId());
            connection.putAttribute(ATTR_NAME_CONNECTION_STAT, counter);
        }

        return counter;
    }

    /** 优先采用 JdbcStatContext 显式指定的统计 SQL，否则按当前数据库方言与 mergeSql 配置形成统计键，再在数据源的 SQL 表上获取或创建条目。 */
    public JdbcSqlStat createSqlStat(StatementProxy statement, String sql) {
        DataSourceProxy dataSource = statement.getConnectionProxy().getDirectDataSource();
        JdbcDataSourceStat dataSourceStat = dataSource.getDataSourceStat();

        JdbcStatContext context = JdbcStatManager.getInstance().getStatContext();
        String contextSql = context != null ? context.getSql() : null;
        if (contextSql != null && contextSql.length() > 0) {
            return dataSourceStat.createSqlStat(contextSql);
        } else {
            DbType dbType = this.dbType;

            if (dbType == null) {
                dbType = DbType.of(dataSource.getDbType());
            }

            sql = mergeSql(sql, dbType);
            return dataSourceStat.createSqlStat(sql);
        }
    }

    /** 根据运行时类型分别处理 StatFilter，对应分支可在此方法中定位。 */
    public static StatFilter getStatFilter(DataSourceProxy dataSource) {
        for (Filter filter : dataSource.getProxyFilters()) {
            if (filter instanceof StatFilter) {
                return (StatFilter) filter;
            }
        }

        return null;
    }

    /** 先交给链归还连接，再计算自借到还的耗时，写入连接持有时间直方图并通知监听器。 */
    @Override
    public void dataSource_releaseConnection(FilterChain chain, DruidPooledConnection conn) throws SQLException {
        chain.dataSource_recycle(conn);

        long nanos = System.nanoTime() - conn.getConnectedTimeNano();

        long millis = nanos / (1000L * 1000L);

        JdbcDataSourceStat dataSourceStat = chain.getDataSource().getDataSourceStat();
        dataSourceStat.getConnectionHoldHistogram().record(millis);

        StatFilterContext.getInstance().pool_connection_close(nanos);
    }

    /** 逻辑借用成功返回后记录持有起点，并通知上下文监听器可以为当前请求增加一次借连接计数。 */
    @Override
    public DruidPooledConnection dataSource_getConnection(FilterChain chain, DruidDataSource dataSource,
                                                          long maxWaitMillis) throws SQLException {
        DruidPooledConnection conn = chain.dataSource_connect(dataSource, maxWaitMillis);

        if (conn != null) {
            conn.setConnectedTimeNano();

            StatFilterContext.getInstance().pool_connection_open();
        }

        return conn;
    }

    /** 处理 resultSet_getClob 时通过 resultSet_getClob、getDataSource 与关联对象交互。 */
    @Override
    public Clob resultSet_getClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException {
        Clob clob = chain.resultSet_getClob(resultSet, columnIndex);

        if (clob != null) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), resultSet, (ClobProxy) clob);
        }

        return clob;
    }

    /** 处理 resultSet_getClob 时通过 resultSet_getClob、getDataSource 与关联对象交互。 */
    @Override
    public Clob resultSet_getClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException {
        Clob clob = chain.resultSet_getClob(resultSet, columnLabel);

        if (clob != null) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), resultSet, (ClobProxy) clob);
        }

        return clob;
    }

    /** 处理 callableStatement_getBlob 时通过 callableStatement_getBlob、getDataSource 与关联对象交互。 */
    @Override
    public Blob callableStatement_getBlob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        Blob blob = chain.callableStatement_getBlob(statement, parameterIndex);

        if (blob != null) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, blob);
        }

        return blob;
    }

    /** 处理 callableStatement_getBlob 时通过 callableStatement_getBlob、getDataSource 与关联对象交互。 */
    @Override
    public Blob callableStatement_getBlob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        Blob blob = chain.callableStatement_getBlob(statement, parameterName);

        if (blob != null) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, blob);
        }

        return blob;
    }

    /** 处理 resultSet_getBlob 时通过 resultSet_getBlob、getDataSource 与关联对象交互。 */
    @Override
    public Blob resultSet_getBlob(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        Blob blob = chain.resultSet_getBlob(result, columnIndex);

        if (blob != null) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, blob);
        }

        return blob;
    }

    /** 处理 resultSet_getBlob 时通过 resultSet_getBlob、getDataSource 与关联对象交互。 */
    @Override
    public Blob resultSet_getBlob(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        Blob blob = chain.resultSet_getBlob(result, columnLabel);

        if (blob != null) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, blob);
        }

        return blob;
    }

    /** 处理 callableStatement_getClob 时通过 callableStatement_getClob、getDataSource 与关联对象交互。 */
    @Override
    public Clob callableStatement_getClob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        Clob clob = chain.callableStatement_getClob(statement, parameterIndex);

        if (clob != null) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (ClobProxy) clob);
        }

        return clob;
    }

    /** 处理 callableStatement_getClob 时通过 callableStatement_getClob、getDataSource 与关联对象交互。 */
    @Override
    public Clob callableStatement_getClob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        Clob clob = chain.callableStatement_getClob(statement, parameterName);

        if (clob != null) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (ClobProxy) clob);
        }

        return clob;
    }

    /** 处理 resultSet_getObject 时通过 resultSet_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object resultSet_getObject(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        Object obj = chain.resultSet_getObject(result, columnIndex);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (Blob) obj);
        } else if (obj instanceof String) {
            result.addReadStringLength(((String) obj).length());
        }

        return obj;
    }

    /** 处理 resultSet_getObject 时通过 resultSet_getObject、getDataSource 与关联对象交互。 */
    @Override
    public <T> T resultSet_getObject(FilterChain chain,
                                     ResultSetProxy result,
                                     int columnIndex,
                                     Class<T> type) throws SQLException {
        T obj = chain.resultSet_getObject(result, columnIndex, type);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (Blob) obj);
        } else if (obj instanceof String) {
            result.addReadStringLength(((String) obj).length());
        }

        return obj;
    }

    /** 处理 resultSet_getObject 时通过 resultSet_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object resultSet_getObject(FilterChain chain, ResultSetProxy result, int columnIndex,
                                      java.util.Map<String, Class<?>> map) throws SQLException {
        Object obj = chain.resultSet_getObject(result, columnIndex, map);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (Blob) obj);
        } else if (obj instanceof String) {
            result.addReadStringLength(((String) obj).length());
        }

        return obj;
    }

    /** 处理 resultSet_getObject 时通过 resultSet_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object resultSet_getObject(FilterChain chain,
                                      ResultSetProxy result,
                                      String columnLabel) throws SQLException {
        Object obj = chain.resultSet_getObject(result, columnLabel);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (Blob) obj);
        } else if (obj instanceof String) {
            result.addReadStringLength(((String) obj).length());
        }

        return obj;
    }

    /** 处理 resultSet_getObject 时通过 resultSet_getObject、getDataSource 与关联对象交互。 */
    @Override
    public <T> T resultSet_getObject(FilterChain chain,
                                     ResultSetProxy result,
                                     String columnLabel,
                                     Class<T> type) throws SQLException {
        T obj = chain.resultSet_getObject(result, columnLabel, type);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (Blob) obj);
        } else if (obj instanceof String) {
            result.addReadStringLength(((String) obj).length());
        }

        return obj;
    }

    /** 处理 resultSet_getObject 时通过 resultSet_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object resultSet_getObject(FilterChain chain, ResultSetProxy result, String columnLabel,
                                      java.util.Map<String, Class<?>> map) throws SQLException {
        Object obj = chain.resultSet_getObject(result, columnLabel, map);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), result, (Blob) obj);
        } else if (obj instanceof String) {
            result.addReadStringLength(((String) obj).length());
        }

        return obj;
    }

    /** 处理 callableStatement_getObject 时通过 callableStatement_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        Object obj = chain.callableStatement_getObject(statement, parameterIndex);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (Blob) obj);
        }

        return obj;
    }

    /** 处理 callableStatement_getObject 时通过 callableStatement_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, int parameterIndex,
                                              java.util.Map<String, Class<?>> map) throws SQLException {
        Object obj = chain.callableStatement_getObject(statement, parameterIndex, map);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (Blob) obj);
        }

        return obj;
    }

    /** 处理 callableStatement_getObject 时通过 callableStatement_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        Object obj = chain.callableStatement_getObject(statement, parameterName);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (Blob) obj);
        }

        return obj;
    }

    /** 处理 callableStatement_getObject 时通过 callableStatement_getObject、getDataSource 与关联对象交互。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement,
                                              String parameterName, java.util.Map<String, Class<?>> map)
            throws SQLException {
        Object obj = chain.callableStatement_getObject(statement, parameterName, map);

        if (obj instanceof Clob) {
            clobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (ClobProxy) obj);
        } else if (obj instanceof Blob) {
            blobOpenAfter(chain.getDataSource().getDataSourceStat(), statement, (Blob) obj);
        }

        return obj;
    }

    /** 复用同名重载，实际传入 dataSourceStat, rs.getStatementProxy(), blob。 */
    private void blobOpenAfter(JdbcDataSourceStat dataSourceStat, ResultSetProxy rs, Blob blob) {
        blobOpenAfter(dataSourceStat, rs.getStatementProxy(), blob);
    }

    /** 复用同名重载，实际传入 dataSourceStat, rs.getStatementProxy(), clob。 */
    private void clobOpenAfter(JdbcDataSourceStat dataSourceStat, ResultSetProxy rs, ClobProxy clob) {
        clobOpenAfter(dataSourceStat, rs.getStatementProxy(), clob);
    }

    /** 本类 callableStatement_getBlob、resultSet_getBlob 等会调用此方法，处理其中的 blobOpenAfter 步骤。 */
    private void blobOpenAfter(JdbcDataSourceStat dataSourceStat, StatementProxy stmt, Blob blob) {
        dataSourceStat.incrementBlobOpenCount();

        if (stmt != null) {
            JdbcSqlStat sqlStat = stmt.getSqlStat();
            if (sqlStat != null) {
                sqlStat.incrementBlobOpenCount();
            }
        }

        StatFilterContext.getInstance().blob_open();
    }

    /** 本类 resultSet_getClob、callableStatement_getClob 等会调用此方法，处理其中的 clobOpenAfter 步骤。 */
    private void clobOpenAfter(JdbcDataSourceStat dataSourceStat, StatementProxy stmt, ClobProxy clob) {
        dataSourceStat.incrementClobOpenCount();

        if (stmt != null) {
            JdbcSqlStat sqlStat = stmt.getSqlStat();
            if (sqlStat != null) {
                sqlStat.incrementClobOpenCount();
            }
        }

        StatFilterContext.getInstance().clob_open();
    }

    /** 处理 resultSet_getString 时通过 resultSet_getString 与关联对象交互。 */
    @Override
    public String resultSet_getString(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        String value = chain.resultSet_getString(result, columnIndex);

        if (value != null) {
            result.addReadStringLength(value.length());
        }

        return value;
    }

    /** 处理 resultSet_getString 时通过 resultSet_getString 与关联对象交互。 */
    @Override
    public String resultSet_getString(FilterChain chain,
                                      ResultSetProxy result,
                                      String columnLabel) throws SQLException {
        String value = chain.resultSet_getString(result, columnLabel);

        if (value != null) {
            result.addReadStringLength(value.length());
        }

        return value;
    }

    /** 处理 resultSet_getBytes 时通过 resultSet_getBytes 与关联对象交互。 */
    @Override
    public byte[] resultSet_getBytes(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        byte[] value = chain.resultSet_getBytes(result, columnIndex);

        if (value != null) {
            result.addReadBytesLength(value.length);
        }

        return value;
    }

    /** 处理 resultSet_getBytes 时通过 resultSet_getBytes 与关联对象交互。 */
    @Override
    public byte[] resultSet_getBytes(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        byte[] value = chain.resultSet_getBytes(result, columnLabel);

        if (value != null) {
            result.addReadBytesLength(value.length);
        }

        return value;
    }

    /** 处理 resultSet_getBinaryStream 时通过 resultSet_getBinaryStream 与关联对象交互。 */
    @Override
    public InputStream resultSet_getBinaryStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        InputStream input = chain.resultSet_getBinaryStream(result, columnIndex);

        if (input != null) {
            result.incrementOpenInputStreamCount();
        }

        return input;
    }

    /** 处理 resultSet_getBinaryStream 时通过 resultSet_getBinaryStream 与关联对象交互。 */
    @Override
    public InputStream resultSet_getBinaryStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        InputStream input = chain.resultSet_getBinaryStream(result, columnLabel);

        if (input != null) {
            result.incrementOpenInputStreamCount();
        }

        return input;
    }

    /** 处理 resultSet_getAsciiStream 时通过 resultSet_getAsciiStream 与关联对象交互。 */
    @Override
    public InputStream resultSet_getAsciiStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        InputStream input = chain.resultSet_getAsciiStream(result, columnIndex);

        if (input != null) {
            result.incrementOpenInputStreamCount();
        }

        return input;
    }

    /** 处理 resultSet_getAsciiStream 时通过 resultSet_getAsciiStream 与关联对象交互。 */
    @Override
    public InputStream resultSet_getAsciiStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        InputStream input = chain.resultSet_getAsciiStream(result, columnLabel);

        if (input != null) {
            result.incrementOpenInputStreamCount();
        }

        return input;
    }

    /** 处理 resultSet_getCharacterStream 时通过 resultSet_getCharacterStream 与关联对象交互。 */
    @Override
    public Reader resultSet_getCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        Reader reader = chain.resultSet_getCharacterStream(result, columnIndex);

        if (reader != null) {
            result.incrementOpenReaderCount();
        }

        return reader;
    }

    /** 处理 resultSet_getCharacterStream 时通过 resultSet_getCharacterStream 与关联对象交互。 */
    @Override
    public Reader resultSet_getCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        Reader reader = chain.resultSet_getCharacterStream(result, columnLabel);

        if (reader != null) {
            result.incrementOpenReaderCount();
        }

        return reader;
    }
}

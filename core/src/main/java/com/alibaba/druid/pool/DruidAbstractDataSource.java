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
import com.alibaba.druid.DruidRuntimeException;
import com.alibaba.druid.filter.Filter;
import com.alibaba.druid.filter.FilterChainImpl;
import com.alibaba.druid.filter.FilterManager;
import com.alibaba.druid.pool.vendor.NullExceptionSorter;
import com.alibaba.druid.proxy.jdbc.ConnectionProxyImpl;
import com.alibaba.druid.proxy.jdbc.DataSourceProxy;
import com.alibaba.druid.proxy.jdbc.TransactionInfo;
import com.alibaba.druid.stat.DataSourceMonitorable;
import com.alibaba.druid.stat.JdbcDataSourceStat;
import com.alibaba.druid.stat.JdbcSqlStat;
import com.alibaba.druid.stat.JdbcStatManager;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.util.*;

import javax.management.JMException;
import javax.management.ObjectName;
import javax.management.openmbean.CompositeDataSupport;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.sql.DataSource;

import java.io.PrintWriter;
import java.io.Serializable;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

import static com.alibaba.druid.util.JdbcConstants.POSTGRESQL_DRIVER;

/**
 * 连接池共用的配置与物理建连逻辑。这里将池的用户名、超时和驱动属性转成一次 JDBC connect 调用，并在新连接交给具体池之前设置会话初值、执行初始化 SQL 或校验连接。
 *
 * @author wenshao [szujobs@hotmail.com]
 * @author ljw [ljw2083@alibaba-inc.com]
 */
public abstract class DruidAbstractDataSource extends WrapperAdapter implements DruidAbstractDataSourceMBean, DataSource,
    DataSourceProxy, Serializable, DataSourceMonitorable {
    private static final long serialVersionUID = 1L;
    private static final Log LOG = LogFactory.getLog(DruidAbstractDataSource.class);

    public static final int DEFAULT_INITIAL_SIZE = 0;
    public static final int DEFAULT_MAX_ACTIVE_SIZE = 8;
    public static final int DEFAULT_MAX_IDLE = 8;
    public static final int DEFAULT_MIN_IDLE = 0;
    public static final int DEFAULT_MAX_WAIT = -1;
    public static final String DEFAULT_VALIDATION_QUERY = null;                                                //
    public static final boolean DEFAULT_TEST_ON_BORROW = false;
    public static final boolean DEFAULT_TEST_ON_RETURN = false;
    public static final boolean DEFAULT_WHILE_IDLE = true;
    public static final long DEFAULT_TIME_BETWEEN_EVICTION_RUNS_MILLIS = 60 * 1000L;
    public static final long DEFAULT_TIME_BETWEEN_CONNECT_ERROR_MILLIS = 500;
    public static final int DEFAULT_NUM_TESTS_PER_EVICTION_RUN = 3;
    public static final int DEFAULT_TIME_CONNECT_TIMEOUT_MILLIS = 10_000;
    public static final int DEFAULT_TIME_SOCKET_TIMEOUT_MILLIS = 10_000;

    public static final long DEFAULT_MIN_EVICTABLE_IDLE_TIME_MILLIS = 1000L * 60L * 30L;
    public static final long DEFAULT_MAX_EVICTABLE_IDLE_TIME_MILLIS = 1000L * 60L * 60L * 7;
    public static final long DEFAULT_PHY_TIMEOUT_MILLIS = -1;

    protected volatile boolean defaultAutoCommit = true;
    protected volatile Boolean defaultReadOnly;
    protected volatile Integer defaultTransactionIsolation;
    protected volatile String defaultCatalog;

    protected String name;

    protected volatile String username;
    protected volatile String password;
    protected volatile String jdbcUrl;
    protected volatile String driverClass;
    protected volatile ClassLoader driverClassLoader;
    protected volatile Properties connectProperties = new Properties();

    protected volatile PasswordCallback passwordCallback;
    protected volatile NameCallback userCallback;

    /** 初始化阶段尝试建立的物理连接数。 */
    protected volatile int initialSize = DEFAULT_INITIAL_SIZE;
    /** 控制池容量的上限，空闲和活跃连接共同占用容量。 */
    protected volatile int maxActive = DEFAULT_MAX_ACTIVE_SIZE;
    /** 空闲维护使用的目标底数，补足时机取决于初始化、保活等配置。 */
    protected volatile int minIdle = DEFAULT_MIN_IDLE;
    protected volatile int maxIdle = DEFAULT_MAX_IDLE;
    /** 单次取连接的等待预算，单位毫秒。 */
    protected volatile long maxWait = DEFAULT_MAX_WAIT;
    protected int notFullTimeoutRetryCount;

    protected volatile String validationQuery = DEFAULT_VALIDATION_QUERY;
    protected volatile int validationQueryTimeout = -1;
    protected volatile boolean testOnBorrow = DEFAULT_TEST_ON_BORROW;
    protected volatile boolean testOnReturn = DEFAULT_TEST_ON_RETURN;
    protected volatile boolean testWhileIdle = DEFAULT_WHILE_IDLE;
    protected volatile boolean poolPreparedStatements;
    protected volatile boolean sharePreparedStatements;
    protected volatile int maxPoolPreparedStatementPerConnectionSize = 10;

    protected volatile boolean inited;
    protected volatile boolean initExceptionThrow = true;

    protected PrintWriter logWriter = new PrintWriter(System.out);

    protected List<Filter> filters = new CopyOnWriteArrayList<Filter>();
    private boolean clearFiltersEnable = true;
    protected volatile ExceptionSorter exceptionSorter;

    protected Driver driver;

    protected volatile int connectTimeout; // milliSeconds
    protected volatile int socketTimeout; // milliSeconds
    private volatile String connectTimeoutStr;
    private volatile String socketTimeoutStr;

    protected volatile int queryTimeout; // seconds
    protected volatile int transactionQueryTimeout; // seconds

    protected long createTimespan;

    protected volatile int maxWaitThreadCount = -1;
    protected volatile boolean accessToUnderlyingConnectionAllowed = true;

    protected volatile long timeBetweenEvictionRunsMillis = DEFAULT_TIME_BETWEEN_EVICTION_RUNS_MILLIS;
    protected volatile int numTestsPerEvictionRun = DEFAULT_NUM_TESTS_PER_EVICTION_RUN;
    protected volatile long minEvictableIdleTimeMillis = DEFAULT_MIN_EVICTABLE_IDLE_TIME_MILLIS;
    protected volatile long maxEvictableIdleTimeMillis = DEFAULT_MAX_EVICTABLE_IDLE_TIME_MILLIS;
    protected volatile long keepAliveBetweenTimeMillis = DEFAULT_TIME_BETWEEN_EVICTION_RUNS_MILLIS * 2;
    protected volatile long phyTimeoutMillis = DEFAULT_PHY_TIMEOUT_MILLIS;
    protected volatile long phyMaxUseCount = -1;

    protected volatile boolean removeAbandoned;
    protected volatile long removeAbandonedTimeoutMillis = 300 * 1000;
    protected volatile boolean logAbandoned;

    protected volatile int maxOpenPreparedStatements = -1;

    protected volatile List<String> connectionInitSqls;

    protected volatile String dbTypeName;

    protected volatile long timeBetweenConnectErrorMillis = DEFAULT_TIME_BETWEEN_CONNECT_ERROR_MILLIS;

    protected volatile ValidConnectionChecker validConnectionChecker;

    protected volatile boolean usePingMethod;

    protected final Map<DruidPooledConnection, Object> activeConnections = new IdentityHashMap<DruidPooledConnection, Object>();
    protected static final Object PRESENT = new Object();

    protected long id;

    protected int connectionErrorRetryAttempts = 1;
    protected boolean breakAfterAcquireFailure;
    protected long transactionThresholdMillis;

    protected final java.util.Date createdTime = new java.util.Date();
    protected java.util.Date initedTime;
    protected volatile long errorCount;
    protected volatile long dupCloseCount;
    protected volatile long startTransactionCount;
    protected volatile long commitCount;
    protected volatile long rollbackCount;
    protected volatile long cachedPreparedStatementHitCount;
    protected volatile long preparedStatementCount;
    protected volatile long closedPreparedStatementCount;
    protected volatile long cachedPreparedStatementCount;
    protected volatile long cachedPreparedStatementDeleteCount;
    protected volatile long cachedPreparedStatementMissCount;
    protected volatile long userPasswordVersion;

    private volatile FilterChainImpl filterChain;

    static final AtomicLongFieldUpdater<DruidAbstractDataSource>
            errorCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "errorCount"),
            dupCloseCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "dupCloseCount"),
            startTransactionCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "startTransactionCount"),
            commitCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "commitCount"),
            rollbackCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "rollbackCount"),
            cachedPreparedStatementHitCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "cachedPreparedStatementHitCount"),
            preparedStatementCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "preparedStatementCount"),
            closedPreparedStatementCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "closedPreparedStatementCount"),
            cachedPreparedStatementCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "cachedPreparedStatementCount"),
            cachedPreparedStatementDeleteCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "cachedPreparedStatementDeleteCount"),
            cachedPreparedStatementMissCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "cachedPreparedStatementMissCount"),
            userPasswordVersionUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "userPasswordVersion");
    protected static final AtomicReferenceFieldUpdater<DruidAbstractDataSource, FilterChainImpl> filterChainUpdater
            = AtomicReferenceFieldUpdater.newUpdater(DruidAbstractDataSource.class, FilterChainImpl.class, "filterChain");

    protected final Histogram transactionHistogram = new Histogram(1,
            10,
            100,
            1000,
            10 * 1000,
            100 * 1000);

    private boolean dupCloseLogEnable;

    private ObjectName objectName;

    protected volatile long executeCount;
    protected volatile long executeQueryCount;
    protected volatile long executeUpdateCount;
    protected volatile long executeBatchCount;

    static final AtomicLongFieldUpdater<DruidAbstractDataSource> executeQueryCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "executeQueryCount");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> executeUpdateCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "executeUpdateCount");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> executeBatchCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "executeBatchCount");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> executeCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "executeCount");

    protected volatile Throwable createError;
    protected volatile Throwable lastError;
    protected volatile long lastErrorTimeMillis;
    protected volatile Throwable lastCreateError;
    protected volatile long lastCreateErrorTimeMillis;
    protected volatile long lastCreateStartTimeMillis;

    protected boolean isOracle;
    protected boolean isMySql;
    protected boolean useOracleImplicitCache = true;

    protected ReentrantLock lock;
    /** 借用者等待空闲连接的条件，新建或归还连接入池时通知它。 */
    protected Condition notEmpty;
    /** 创建方等待补给需求的条件，借用者发现空池会通知它。 */
    protected Condition empty;

    protected ReentrantLock activeConnectionLock = new ReentrantLock();

    protected volatile int createErrorCount;
    protected volatile int creatingCount;
    protected volatile int directCreateCount;
    protected volatile long createCount;
    protected volatile long destroyCount;
    protected volatile long createStartNanos;

    static final AtomicIntegerFieldUpdater<DruidAbstractDataSource> createErrorCountUpdater = AtomicIntegerFieldUpdater.newUpdater(DruidAbstractDataSource.class, "createErrorCount");
    static final AtomicIntegerFieldUpdater<DruidAbstractDataSource> creatingCountUpdater = AtomicIntegerFieldUpdater.newUpdater(DruidAbstractDataSource.class, "creatingCount");
    static final AtomicIntegerFieldUpdater<DruidAbstractDataSource> directCreateCountUpdater = AtomicIntegerFieldUpdater.newUpdater(DruidAbstractDataSource.class, "directCreateCount");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> createCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "createCount");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> destroyCountUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "destroyCount");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> createStartNanosUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "createStartNanos");

    private boolean useLocalSessionState = true;
    private boolean keepConnectionUnderlyingTransactionIsolation;

    protected long timeBetweenLogStatsMillis;
    protected DruidDataSourceStatLogger statLogger = new DruidDataSourceStatLoggerImpl();

    protected boolean asyncCloseConnectionEnable;
    protected int maxCreateTaskCount = 3;
    protected boolean failFast;
    protected volatile int failContinuous;
    protected volatile long failContinuousTimeMillis;
    protected ScheduledExecutorService destroyScheduler;
    protected ScheduledExecutorService createScheduler;
    protected Executor netTimeoutExecutor;
    protected volatile boolean netTimeoutError;

    static final AtomicLongFieldUpdater<DruidAbstractDataSource> failContinuousTimeMillisUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "failContinuousTimeMillis");
    static final AtomicIntegerFieldUpdater<DruidAbstractDataSource> failContinuousUpdater = AtomicIntegerFieldUpdater.newUpdater(DruidAbstractDataSource.class, "failContinuous");

    protected boolean initVariants;
    protected boolean initGlobalVariants;
    protected volatile boolean onFatalError;
    protected volatile int onFatalErrorMaxActive;
    protected volatile int fatalErrorCount;
    protected volatile int fatalErrorCountLastShrink;
    protected volatile long lastFatalErrorTimeMillis;
    protected volatile String lastFatalErrorSql;
    protected volatile Throwable lastFatalError;
    protected volatile Throwable keepAliveError;

    /**
     * Constructs a new DruidAbstractDataSource with a specified lock fairness setting.
     *
     * @param lockFair a boolean value indicating whether the lock should be fair or not
     */
    public DruidAbstractDataSource(boolean lockFair) {
        lock = new ReentrantLock(lockFair);
        notEmpty = lock.newCondition();
        empty = lock.newCondition();
    }

    /** 构造 FilterChainImpl 时会创建 FilterChainImpl。 */
    protected FilterChainImpl createChain() {
        FilterChainImpl chain = filterChainUpdater.getAndSet(this, null);
        if (chain == null) {
            chain = new FilterChainImpl(this);
        }
        return chain;
    }

    /** 本类 createPhysicalConnection 会调用此方法，处理其中的 recycleFilterChain 步骤。 */
    protected void recycleFilterChain(FilterChainImpl chain) {
        chain.reset();
        filterChainUpdater.lazySet(this, chain);
    }

    /** 读取 DruidAbstractDataSource 上保存的 useLocalSessionState 标志。 */
    public boolean isUseLocalSessionState() {
        return useLocalSessionState;
    }

    /** 将 useLocalSessionState 标志写入当前 DruidAbstractDataSource 实例。 */
    public void setUseLocalSessionState(boolean useLocalSessionState) {
        this.useLocalSessionState = useLocalSessionState;
    }

    /** 读取 DruidAbstractDataSource 上保存的 keepConnectionUnderlyingTransactionIsolation 标志。 */
    public boolean isKeepConnectionUnderlyingTransactionIsolation() {
        return keepConnectionUnderlyingTransactionIsolation;
    }

    /** 将 keepConnectionUnderlyingTransactionIsolation 标志写入当前 DruidAbstractDataSource 实例。 */
    public void setKeepConnectionUnderlyingTransactionIsolation(boolean keepConnectionUnderlyingTransactionIsolation) {
        this.keepConnectionUnderlyingTransactionIsolation = keepConnectionUnderlyingTransactionIsolation;
    }

    /** 向调用方提供当前对象持有的 DruidDataSourceStatLogger，底层引用保存在 statLogger。 */
    public DruidDataSourceStatLogger getStatLogger() {
        return statLogger;
    }

    public void setStatLoggerClassName(String className) {
        Class<?> clazz;
        try {
            clazz = Class.forName(className);
            DruidDataSourceStatLogger statLogger = (DruidDataSourceStatLogger) clazz.newInstance();
            this.setStatLogger(statLogger);
        } catch (Exception e) {
            throw new IllegalArgumentException(className, e);
        }
    }

    /** 用传入的 DruidDataSourceStatLogger 替换当前 StatLogger 属性引用。 */
    public void setStatLogger(DruidDataSourceStatLogger statLogger) {
        this.statLogger = statLogger;
    }

    /** 读取 timeBetweenLogStatsMillis 毫秒值，结果来自当前对象的 timeBetweenLogStatsMillis 字段。 */
    public long getTimeBetweenLogStatsMillis() {
        return timeBetweenLogStatsMillis;
    }

    /** 更新 timeBetweenLogStatsMillis 毫秒值，后续读取使用当前字段 timeBetweenLogStatsMillis。 */
    public void setTimeBetweenLogStatsMillis(long timeBetweenLogStatsMillis) {
        this.timeBetweenLogStatsMillis = timeBetweenLogStatsMillis;
    }

    /** 读取 DruidAbstractDataSource 上保存的 isOracle 标志。 */
    public boolean isOracle() {
        return isOracle;
    }

    public void setOracle(boolean isOracle) {
        if (inited) {
            throw new IllegalStateException();
        }
        this.isOracle = isOracle;
    }

    public boolean isUseUnfairLock() {
        return !lock.isFair();
    }

    /** 通过 lock 保护 setUseUnfairLock 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void setUseUnfairLock(boolean useUnfairLock) {
        if (lock.isFair() == !useUnfairLock) {
            return;
        }

        if (!this.inited) {
            final ReentrantLock lock = this.lock;
            lock.lock();
            try {
                if (!this.inited) {
                    this.lock = new ReentrantLock(!useUnfairLock);
                    this.notEmpty = this.lock.newCondition();
                    this.empty = this.lock.newCondition();
                }
            } finally {
                lock.unlock();
            }
        }
    }

    /** 读取 DruidAbstractDataSource 上保存的 useOracleImplicitCache 标志。 */
    public boolean isUseOracleImplicitCache() {
        return useOracleImplicitCache;
    }

    public void setUseOracleImplicitCache(boolean useOracleImplicitCache) {
        if (this.useOracleImplicitCache != useOracleImplicitCache) {
            this.useOracleImplicitCache = useOracleImplicitCache;
            boolean isOracleDriver10 = isOracle() && this.driver != null && this.driver.getMajorVersion() == 10;

            if (isOracleDriver10 && useOracleImplicitCache) {
                this.getConnectProperties().setProperty("oracle.jdbc.FreeMemoryOnEnterImplicitCache", "true");
            } else {
                this.getConnectProperties().remove("oracle.jdbc.FreeMemoryOnEnterImplicitCache");
            }
        }
    }

    /** 向调用方提供当前对象持有的 Throwable，底层引用保存在 lastCreateError。 */
    public Throwable getLastCreateError() {
        return lastCreateError;
    }

    /** 读取保存在 this.lastError 的 Throwable 值。 */
    public Throwable getLastError() {
        return this.lastError;
    }

    /** 读取 lastErrorTimeMillis 时间（毫秒），结果来自当前对象的 lastErrorTimeMillis 字段。 */
    public long getLastErrorTimeMillis() {
        return lastErrorTimeMillis;
    }

    public java.util.Date getLastErrorTime() {
        return lastErrorTimeMillis <= 0 ? null : new java.util.Date(lastErrorTimeMillis);
    }

    /** 读取 lastCreateErrorTimeMillis 时间（毫秒），结果来自当前对象的 lastCreateErrorTimeMillis 字段。 */
    public long getLastCreateErrorTimeMillis() {
        return lastCreateErrorTimeMillis;
    }

    /** 本方法向 getCompositeData 等本类调用点返回 java.util.Date。 */
    public java.util.Date getLastCreateErrorTime() {
        return lastCreateErrorTimeMillis <= 0 ? null : new java.util.Date(lastCreateErrorTimeMillis);
    }

    /** 本方法向 initStatement 等本类调用点返回 int。 */
    public int getTransactionQueryTimeout() {
        return transactionQueryTimeout <= 0 ? queryTimeout : transactionQueryTimeout;
    }

    /** 更新 transactionQueryTimeout 超时设置，后续读取使用当前字段 transactionQueryTimeout。 */
    public void setTransactionQueryTimeout(int transactionQueryTimeout) {
        this.transactionQueryTimeout = transactionQueryTimeout;
    }

    public long getExecuteCount() {
        return executeCount + executeQueryCount + executeUpdateCount + executeBatchCount;
    }

    /** 读取 executeUpdateCount 计数，结果来自当前对象的 executeUpdateCount 字段。 */
    public long getExecuteUpdateCount() {
        return executeUpdateCount;
    }

    /** 读取 executeQueryCount 计数，结果来自当前对象的 executeQueryCount 字段。 */
    public long getExecuteQueryCount() {
        return executeQueryCount;
    }

    /** 读取 executeBatchCount 计数，结果来自当前对象的 executeBatchCount 字段。 */
    public long getExecuteBatchCount() {
        return executeBatchCount;
    }

    public long getAndResetExecuteCount() {
        return executeCountUpdater.getAndSet(this, 0)
                + executeQueryCountUpdater.getAndSet(this, 0)
                + executeUpdateCountUpdater.getAndSet(this, 0)
                + executeBatchCountUpdater.getAndSet(this, 0);
    }

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount2() {
        return executeCount;
    }

    /** 通过 executeCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementExecuteCount() {
        this.executeCountUpdater.incrementAndGet(this);
    }

    /** 累计 executeUpdateCount 计数，更新 DruidAbstractDataSource 上的本次统计。 */
    public void incrementExecuteUpdateCount() {
        this.executeUpdateCount++;
    }

    /** 累计 executeQueryCount 计数，更新 DruidAbstractDataSource 上的本次统计。 */
    public void incrementExecuteQueryCount() {
        this.executeQueryCount++;
    }

    /** 累计 executeBatchCount 计数，更新 DruidAbstractDataSource 上的本次统计。 */
    public void incrementExecuteBatchCount() {
        this.executeBatchCount++;
    }

    /** 读取 dupCloseLogEnable 开关，结果来自当前对象的 dupCloseLogEnable 字段。 */
    public boolean isDupCloseLogEnable() {
        return dupCloseLogEnable;
    }

    /** 更新 dupCloseLogEnable 开关，后续读取使用当前字段 dupCloseLogEnable。 */
    public void setDupCloseLogEnable(boolean dupCloseLogEnable) {
        this.dupCloseLogEnable = dupCloseLogEnable;
    }

    /** 读取对象名，结果来自当前对象的 objectName 字段。 */
    public ObjectName getObjectName() {
        return objectName;
    }

    /** 更新对象名，后续读取使用当前字段 objectName。 */
    public void setObjectName(ObjectName objectName) {
        this.objectName = objectName;
    }

    /** 读取 transactionHistogram 分布直方图，结果来自当前对象的 transactionHistogram 字段。 */
    public Histogram getTransactionHistogram() {
        return transactionHistogram;
    }

    /** 通过 cachedPreparedStatementCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementCachedPreparedStatementCount() {
        cachedPreparedStatementCountUpdater.incrementAndGet(this);
    }

    /** 通过 cachedPreparedStatementCountUpdater 原子递减共享状态，供并发调用更新同一对象。 */
    public void decrementCachedPreparedStatementCount() {
        cachedPreparedStatementCountUpdater.decrementAndGet(this);
    }

    /** 通过 cachedPreparedStatementDeleteCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementCachedPreparedStatementDeleteCount() {
        cachedPreparedStatementDeleteCountUpdater.incrementAndGet(this);
    }

    /** 通过 cachedPreparedStatementMissCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementCachedPreparedStatementMissCount() {
        cachedPreparedStatementMissCountUpdater.incrementAndGet(this);
    }

    /** 通过 userPasswordVersionUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    protected void incrementUserPasswordVersion() {
        userPasswordVersionUpdater.incrementAndGet(this);
    }

    /** 由 userPasswordVersionUpdater.get 完成返回值计算。 */
    protected long getUserPasswordVersion() {
        return userPasswordVersionUpdater.get(this);
    }

    /** 读取 cachedPreparedStatementMissCount 计数，结果来自当前对象的 cachedPreparedStatementMissCount 字段。 */
    public long getCachedPreparedStatementMissCount() {
        return cachedPreparedStatementMissCount;
    }

    public long getCachedPreparedStatementAccessCount() {
        return cachedPreparedStatementMissCount + cachedPreparedStatementHitCount;
    }

    /** 读取 cachedPreparedStatementDeleteCount 计数，结果来自当前对象的 cachedPreparedStatementDeleteCount 字段。 */
    public long getCachedPreparedStatementDeleteCount() {
        return cachedPreparedStatementDeleteCount;
    }

    /** 读取 cachedPreparedStatementCount 计数，结果来自当前对象的 cachedPreparedStatementCount 字段。 */
    public long getCachedPreparedStatementCount() {
        return cachedPreparedStatementCount;
    }

    /** 通过 closedPreparedStatementCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementClosedPreparedStatementCount() {
        closedPreparedStatementCountUpdater.incrementAndGet(this);
    }

    /** 读取 closedPreparedStatementCount 计数，结果来自当前对象的 closedPreparedStatementCount 字段。 */
    public long getClosedPreparedStatementCount() {
        return closedPreparedStatementCount;
    }

    /** 通过 preparedStatementCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementPreparedStatementCount() {
        preparedStatementCountUpdater.incrementAndGet(this);
    }

    /** 读取 preparedStatementCount 计数，结果来自当前对象的 preparedStatementCount 字段。 */
    public long getPreparedStatementCount() {
        return preparedStatementCount;
    }

    /** 通过 cachedPreparedStatementHitCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementCachedPreparedStatementHitCount() {
        cachedPreparedStatementHitCountUpdater.incrementAndGet(this);
    }

    /** 读取 cachedPreparedStatementHitCount 计数，结果来自当前对象的 cachedPreparedStatementHitCount 字段。 */
    public long getCachedPreparedStatementHitCount() {
        return cachedPreparedStatementHitCount;
    }

    /** 读取 transactionThresholdMillis 毫秒值，结果来自当前对象的 transactionThresholdMillis 字段。 */
    public long getTransactionThresholdMillis() {
        return transactionThresholdMillis;
    }

    /** 更新 transactionThresholdMillis 毫秒值，后续读取使用当前字段 transactionThresholdMillis。 */
    public void setTransactionThresholdMillis(long transactionThresholdMillis) {
        this.transactionThresholdMillis = transactionThresholdMillis;
    }

    public abstract void logTransaction(TransactionInfo info);

    /** 由 transactionHistogram.toArray 完成返回值计算。 */
    public long[] getTransactionHistogramValues() {
        return transactionHistogram.toArray();
    }

    /** 由 transactionHistogram.getRanges 完成返回值计算。 */
    public long[] getTransactionHistogramRanges() {
        return transactionHistogram.getRanges();
    }

    /** 读取 commitCount 计数，结果来自当前对象的 commitCount 字段。 */
    public long getCommitCount() {
        return commitCount;
    }

    /** 通过 commitCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementCommitCount() {
        commitCountUpdater.incrementAndGet(this);
    }

    /** 读取 rollbackCount 计数，结果来自当前对象的 rollbackCount 字段。 */
    public long getRollbackCount() {
        return rollbackCount;
    }

    /** 通过 rollbackCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementRollbackCount() {
        rollbackCountUpdater.incrementAndGet(this);
    }

    /** 读取 startTransactionCount 计数，结果来自当前对象的 startTransactionCount 字段。 */
    public long getStartTransactionCount() {
        return startTransactionCount;
    }

    /** 通过 startTransactionCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementStartTransactionCount() {
        startTransactionCountUpdater.incrementAndGet(this);
    }

    /** 读取 DruidAbstractDataSource 上保存的 breakAfterAcquireFailure 标志。 */
    public boolean isBreakAfterAcquireFailure() {
        return breakAfterAcquireFailure;
    }

    /** 更新 breakAfterAcquireFailure，同一字段也在 cloneTo 中使用。 */
    public void setBreakAfterAcquireFailure(boolean breakAfterAcquireFailure) {
        this.breakAfterAcquireFailure = breakAfterAcquireFailure;
    }

    /** 返回 connectionErrorRetryAttempts 字段，同一属性也由 cloneTo 访问。 */
    public int getConnectionErrorRetryAttempts() {
        return connectionErrorRetryAttempts;
    }

    /** 更新 connectionErrorRetryAttempts，同一字段也在 cloneTo 中使用。 */
    public void setConnectionErrorRetryAttempts(int connectionErrorRetryAttempts) {
        this.connectionErrorRetryAttempts = connectionErrorRetryAttempts;
    }

    /** 读取 dupCloseCount 计数，结果来自当前对象的 dupCloseCount 字段。 */
    public long getDupCloseCount() {
        return dupCloseCount;
    }

    /** 返回 maxPoolPreparedStatementPerConnectionSize 字段，同一属性也由 cloneTo 访问。 */
    public int getMaxPoolPreparedStatementPerConnectionSize() {
        return maxPoolPreparedStatementPerConnectionSize;
    }

    /** 本类 setMaxOpenPreparedStatements 会调用此方法，处理其中的 setMaxPoolPreparedStatementPerConnectionSize 步骤。 */
    public void setMaxPoolPreparedStatementPerConnectionSize(int maxPoolPreparedStatementPerConnectionSize) {
        this.poolPreparedStatements = maxPoolPreparedStatementPerConnectionSize > 0;
        this.maxPoolPreparedStatementPerConnectionSize = maxPoolPreparedStatementPerConnectionSize;
    }

    /** 读取 DruidAbstractDataSource 上保存的 sharePreparedStatements 标志。 */
    public boolean isSharePreparedStatements() {
        return sharePreparedStatements;
    }

    /** 更新 sharePreparedStatements，同一字段也在 cloneTo 中使用。 */
    public void setSharePreparedStatements(boolean sharePreparedStatements) {
        this.sharePreparedStatements = sharePreparedStatements;
    }

    /** 通过 dupCloseCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementDupCloseCount() {
        dupCloseCountUpdater.incrementAndGet(this);
    }

    /** 向调用方提供当前对象持有的 ValidConnectionChecker，底层引用保存在 validConnectionChecker。 */
    public ValidConnectionChecker getValidConnectionChecker() {
        return validConnectionChecker;
    }

    /** 用传入的 ValidConnectionChecker 替换当前 ValidConnectionChecker 属性引用。 */
    public void setValidConnectionChecker(ValidConnectionChecker validConnectionChecker) {
        this.validConnectionChecker = validConnectionChecker;
    }

    /** 读取 DruidAbstractDataSource 上保存的 usePingMethod 标志。 */
    public boolean isUsePingMethod() {
        return usePingMethod;
    }

    /** 将 usePingMethod 标志写入当前 DruidAbstractDataSource 实例。 */
    public void setUsePingMethod(boolean usePingMethod) {
        this.usePingMethod = usePingMethod;
    }

    public String getValidConnectionCheckerClassName() {
        return validConnectionChecker == null ? null : validConnectionChecker.getClass().getName();
    }

    public void setValidConnectionCheckerClassName(String validConnectionCheckerClass) throws Exception {
        Class<?> clazz = Utils.loadClass(validConnectionCheckerClass);
        ValidConnectionChecker validConnectionChecker;
        if (clazz != null) {
            validConnectionChecker = (ValidConnectionChecker) clazz.newInstance();
            this.validConnectionChecker = validConnectionChecker;
        } else {
            if (LOG.isErrorEnabled()) {
                LOG.error("load validConnectionCheckerClass["
                        + validConnectionCheckerClass + "] error, and use JDBC4ValidConnectionChecker.");
            }
            this.validConnectionChecker = new JDBC4ValidConnectionChecker();
        }
    }

    /** 读取数据库类型名，结果来自当前对象的 dbTypeName 字段。 */
    public String getDbType() {
        return dbTypeName;
    }

    /** 将传入配置转换为 dbType == null ? null : dbType.name() 后写入 dbTypeName。 */
    public void setDbType(DbType dbType) {
        this.dbTypeName = dbType == null ? null : dbType.name();
    }

    /** 更新数据库类型名，后续读取使用当前字段 dbTypeName。 */
    public void setDbType(String dbType) {
        this.dbTypeName = dbType;
    }

    public void addConnectionProperty(String name, String value) {
        if (StringUtils.equals(connectProperties.getProperty(name), value)) {
            return;
        }

        if (inited) {
            throw new UnsupportedOperationException();
        }

        connectProperties.put(name, value);
    }

    /** 本方法向 initSqls 等本类调用点返回 Collection&lt;String&gt;。 */
    public Collection<String> getConnectionInitSqls() {
        return connectionInitSqls == null ? Collections.emptyList() : connectionInitSqls;
    }

    /** 从配置的 SQL 集合中筛选要在新建连接上执行的初始化语句，供物理建连流程读取。 */
    public void setConnectionInitSqls(Collection<? extends Object> connectionInitSqls) {
        if ((connectionInitSqls != null) && (connectionInitSqls.size() > 0)) {
            ArrayList<String> newVal = null;
            for (Object o : connectionInitSqls) {
                if (o == null) {
                    continue;
                }

                String s = o.toString();
                s = s.trim();
                if (s.length() == 0) {
                    continue;
                }

                if (newVal == null) {
                    newVal = new ArrayList<String>();
                }
                newVal.add(s);
            }
            this.connectionInitSqls = newVal;
        } else {
            this.connectionInitSqls = null;
        }
    }

    /** 读取 timeBetweenConnectErrorMillis 毫秒值，结果来自当前对象的 timeBetweenConnectErrorMillis 字段。 */
    public long getTimeBetweenConnectErrorMillis() {
        return timeBetweenConnectErrorMillis;
    }

    /** 更新 timeBetweenConnectErrorMillis 毫秒值，后续读取使用当前字段 timeBetweenConnectErrorMillis。 */
    public void setTimeBetweenConnectErrorMillis(long timeBetweenConnectErrorMillis) {
        this.timeBetweenConnectErrorMillis = timeBetweenConnectErrorMillis;
    }

    /** 返回 maxPoolPreparedStatementPerConnectionSize 字段，同一属性也由 cloneTo 访问。 */
    public int getMaxOpenPreparedStatements() {
        return maxPoolPreparedStatementPerConnectionSize;
    }

    /** 由 this.setMaxPoolPreparedStatementPerConnectionSize 完成当前操作。 */
    public void setMaxOpenPreparedStatements(int maxOpenPreparedStatements) {
        this.setMaxPoolPreparedStatementPerConnectionSize(maxOpenPreparedStatements);
    }

    /** 读取 DruidAbstractDataSource 上保存的 logAbandoned 标志。 */
    public boolean isLogAbandoned() {
        return logAbandoned;
    }

    /** 更新 logAbandoned，同一字段也在 cloneTo 中使用。 */
    public void setLogAbandoned(boolean logAbandoned) {
        this.logAbandoned = logAbandoned;
    }

    /** 从内部计时值换算 getRemoveAbandonedTimeout 所用单位，计算为 (int) (removeAbandonedTimeoutMillis / 1000)。 */
    public int getRemoveAbandonedTimeout() {
        return (int) (removeAbandonedTimeoutMillis / 1000);
    }

    /** 将传入配置转换为 (long) removeAbandonedTimeout * 1000 后写入 removeAbandonedTimeoutMillis。 */
    public void setRemoveAbandonedTimeout(int removeAbandonedTimeout) {
        this.removeAbandonedTimeoutMillis = (long) removeAbandonedTimeout * 1000;
    }

    /** 更新 removeAbandonedTimeoutMillis 毫秒值，后续读取使用当前字段 removeAbandonedTimeoutMillis。 */
    public void setRemoveAbandonedTimeoutMillis(long removeAbandonedTimeoutMillis) {
        this.removeAbandonedTimeoutMillis = removeAbandonedTimeoutMillis;
    }

    /** 读取 removeAbandonedTimeoutMillis 毫秒值，结果来自当前对象的 removeAbandonedTimeoutMillis 字段。 */
    public long getRemoveAbandonedTimeoutMillis() {
        return removeAbandonedTimeoutMillis;
    }

    /** 读取 DruidAbstractDataSource 上保存的 removeAbandoned 标志。 */
    public boolean isRemoveAbandoned() {
        return removeAbandoned;
    }

    /** 更新 removeAbandoned，同一字段也在 cloneTo 中使用。 */
    public void setRemoveAbandoned(boolean removeAbandoned) {
        this.removeAbandoned = removeAbandoned;
    }

    /** 读取 minEvictableIdleTimeMillis 时间（毫秒），结果来自当前对象的 minEvictableIdleTimeMillis 字段。 */
    public long getMinEvictableIdleTimeMillis() {
        return minEvictableIdleTimeMillis;
    }

    public void setMinEvictableIdleTimeMillis(long minEvictableIdleTimeMillis) {
        if (minEvictableIdleTimeMillis < 1000 * 30) {
            LOG.error("minEvictableIdleTimeMillis should be greater than 30000");
        }
        this.minEvictableIdleTimeMillis = minEvictableIdleTimeMillis;
    }

    /** 读取 keepAliveBetweenTimeMillis 时间（毫秒），结果来自当前对象的 keepAliveBetweenTimeMillis 字段。 */
    public long getKeepAliveBetweenTimeMillis() {
        return keepAliveBetweenTimeMillis;
    }

    public void setKeepAliveBetweenTimeMillis(long keepAliveBetweenTimeMillis) {
        if (keepAliveBetweenTimeMillis < 1000 * 30) {
            LOG.error("keepAliveBetweenTimeMillis should be greater than 30000");
        }
        this.keepAliveBetweenTimeMillis = keepAliveBetweenTimeMillis;
    }

    /** 读取 maxEvictableIdleTimeMillis 时间（毫秒），结果来自当前对象的 maxEvictableIdleTimeMillis 字段。 */
    public long getMaxEvictableIdleTimeMillis() {
        return maxEvictableIdleTimeMillis;
    }

    public void setMaxEvictableIdleTimeMillis(long maxEvictableIdleTimeMillis) {
        if (maxEvictableIdleTimeMillis < 1000 * 30) {
            LOG.error("maxEvictableIdleTimeMillis should be greater than 30000");
        }

        if (inited && maxEvictableIdleTimeMillis < minEvictableIdleTimeMillis) {
            throw new IllegalArgumentException("maxEvictableIdleTimeMillis must be grater than minEvictableIdleTimeMillis");
        }

        this.maxEvictableIdleTimeMillis = maxEvictableIdleTimeMillis;
    }

    /** 读取 phyTimeoutMillis 毫秒值，结果来自当前对象的 phyTimeoutMillis 字段。 */
    public long getPhyTimeoutMillis() {
        return phyTimeoutMillis;
    }

    /** 更新 phyTimeoutMillis 毫秒值，后续读取使用当前字段 phyTimeoutMillis。 */
    public void setPhyTimeoutMillis(long phyTimeoutMillis) {
        this.phyTimeoutMillis = phyTimeoutMillis;
    }

    /** 读取 phyMaxUseCount 计数，结果来自当前对象的 phyMaxUseCount 字段。 */
    public long getPhyMaxUseCount() {
        return phyMaxUseCount;
    }

    /** 更新 phyMaxUseCount 计数，后续读取使用当前字段 phyMaxUseCount。 */
    public void setPhyMaxUseCount(long phyMaxUseCount) {
        this.phyMaxUseCount = phyMaxUseCount;
    }

    /** 返回 numTestsPerEvictionRun 字段，同一属性也由 cloneTo 访问。 */
    public int getNumTestsPerEvictionRun() {
        return numTestsPerEvictionRun;
    }

    /**
     * 更新 numTestsPerEvictionRun，同一字段也在 cloneTo 中使用。
     *
     * @param numTestsPerEvictionRun number of tests per eviction run
     */
    @Deprecated
    public void setNumTestsPerEvictionRun(int numTestsPerEvictionRun) {
        this.numTestsPerEvictionRun = numTestsPerEvictionRun;
    }

    /** 读取 timeBetweenEvictionRunsMillis 毫秒值，结果来自当前对象的 timeBetweenEvictionRunsMillis 字段。 */
    public long getTimeBetweenEvictionRunsMillis() {
        return timeBetweenEvictionRunsMillis;
    }

    public void setTimeBetweenEvictionRunsMillis(long timeBetweenEvictionRunsMillis) {
        if (timeBetweenEvictionRunsMillis <= 0) {
            throw new IllegalArgumentException("timeBetweenEvictionRunsMillis must > 0");
        }

        this.timeBetweenEvictionRunsMillis = timeBetweenEvictionRunsMillis;
    }

    /** 读取 maxWaitThreadCount 计数，结果来自当前对象的 maxWaitThreadCount 字段。 */
    public int getMaxWaitThreadCount() {
        return maxWaitThreadCount;
    }

    /** 更新 maxWaitThreadCount 计数，后续读取使用当前字段 maxWaitThreadCount。 */
    public void setMaxWaitThreadCount(int maxWaithThreadCount) {
        this.maxWaitThreadCount = maxWaithThreadCount;
    }

    /** 返回 validationQuery 字段，同一属性也由 cloneTo 访问。 */
    public String getValidationQuery() {
        return validationQuery;
    }

    /** 更新 validationQuery，同一字段也在 cloneTo 中使用。 */
    public void setValidationQuery(String validationQuery) {
        this.validationQuery = validationQuery;
    }

    /** 读取 validationQueryTimeout 超时设置，结果来自当前对象的 validationQueryTimeout 字段。 */
    public int getValidationQueryTimeout() {
        return validationQueryTimeout;
    }

    public void setValidationQueryTimeout(int validationQueryTimeout) {
        if (validationQueryTimeout < 0 && DbType.of(dbTypeName) == DbType.sqlserver) {
            LOG.error("validationQueryTimeout should be >= 0");
        }
        this.validationQueryTimeout = validationQueryTimeout;
    }

    /** 读取 DruidAbstractDataSource 上保存的 accessToUnderlyingConnectionAllowed 标志。 */
    public boolean isAccessToUnderlyingConnectionAllowed() {
        return accessToUnderlyingConnectionAllowed;
    }

    /** 更新 accessToUnderlyingConnectionAllowed，同一字段也在 cloneTo 中使用。 */
    public void setAccessToUnderlyingConnectionAllowed(boolean accessToUnderlyingConnectionAllowed) {
        this.accessToUnderlyingConnectionAllowed = accessToUnderlyingConnectionAllowed;
    }

    /** 读取 DruidAbstractDataSource 上保存的 testOnBorrow 标志。 */
    public boolean isTestOnBorrow() {
        return testOnBorrow;
    }

    /** 更新 testOnBorrow，同一字段也在 cloneTo 中使用。 */
    public void setTestOnBorrow(boolean testOnBorrow) {
        this.testOnBorrow = testOnBorrow;
    }

    /** 读取 DruidAbstractDataSource 上保存的 testOnReturn 标志。 */
    public boolean isTestOnReturn() {
        return testOnReturn;
    }

    /** 更新 testOnReturn，同一字段也在 cloneTo 中使用。 */
    public void setTestOnReturn(boolean testOnReturn) {
        this.testOnReturn = testOnReturn;
    }

    /** 读取 DruidAbstractDataSource 上保存的 testWhileIdle 标志。 */
    public boolean isTestWhileIdle() {
        return testWhileIdle;
    }

    /** 更新 testWhileIdle，同一字段也在 cloneTo 中使用。 */
    public void setTestWhileIdle(boolean testWhileIdle) {
        this.testWhileIdle = testWhileIdle;
    }

    /** 读取 DruidAbstractDataSource 上保存的 defaultAutoCommit 标志。 */
    public boolean isDefaultAutoCommit() {
        return defaultAutoCommit;
    }

    /** 更新 defaultAutoCommit，同一字段也在 cloneTo 中使用。 */
    public void setDefaultAutoCommit(boolean defaultAutoCommit) {
        this.defaultAutoCommit = defaultAutoCommit;
    }

    /** 读取 DruidAbstractDataSource 上保存的 defaultReadOnly 标志。 */
    public Boolean getDefaultReadOnly() {
        return defaultReadOnly;
    }

    /** 更新 defaultReadOnly，同一字段也在 cloneTo 中使用。 */
    public void setDefaultReadOnly(Boolean defaultReadOnly) {
        this.defaultReadOnly = defaultReadOnly;
    }

    /** 返回 defaultTransactionIsolation 字段，同一属性也由 cloneTo 访问。 */
    public Integer getDefaultTransactionIsolation() {
        return defaultTransactionIsolation;
    }

    /** 更新 defaultTransactionIsolation，同一字段也在 cloneTo 中使用。 */
    public void setDefaultTransactionIsolation(Integer defaultTransactionIsolation) {
        this.defaultTransactionIsolation = defaultTransactionIsolation;
    }

    /** 返回 defaultCatalog 字段，同一属性也由 cloneTo 访问。 */
    public String getDefaultCatalog() {
        return defaultCatalog;
    }

    /** 更新 defaultCatalog，同一字段也在 cloneTo 中使用。 */
    public void setDefaultCatalog(String defaultCatalog) {
        this.defaultCatalog = defaultCatalog;
    }

    /** 向调用方提供当前对象持有的 PasswordCallback，底层引用保存在 passwordCallback。 */
    public PasswordCallback getPasswordCallback() {
        return passwordCallback;
    }

    /** 用传入的 PasswordCallback 替换当前 PasswordCallback 属性引用。 */
    public void setPasswordCallback(PasswordCallback passwordCallback) {
        this.passwordCallback = passwordCallback;
    }

    public void setPasswordCallbackClassName(String passwordCallbackClassName) throws Exception {
        Class<?> clazz = Utils.loadClass(passwordCallbackClassName);
        if (clazz != null) {
            this.passwordCallback = (PasswordCallback) clazz.newInstance();
        } else {
            LOG.error("load passwordCallback error : " + passwordCallbackClassName);
            this.passwordCallback = null;
        }
    }

    /** 向调用方提供当前对象持有的 NameCallback，底层引用保存在 userCallback。 */
    public NameCallback getUserCallback() {
        return userCallback;
    }

    /** 用传入的 NameCallback 替换当前 UserCallback 属性引用。 */
    public void setUserCallback(NameCallback userCallback) {
        this.userCallback = userCallback;
    }

    /** 读取 DruidAbstractDataSource 上保存的 initVariants 标志。 */
    public boolean isInitVariants() {
        return initVariants;
    }

    /** 将 initVariants 标志写入当前 DruidAbstractDataSource 实例。 */
    public void setInitVariants(boolean initVariants) {
        this.initVariants = initVariants;
    }

    /** 读取 DruidAbstractDataSource 上保存的 initGlobalVariants 标志。 */
    public boolean isInitGlobalVariants() {
        return initGlobalVariants;
    }

    /** 将 initGlobalVariants 标志写入当前 DruidAbstractDataSource 实例。 */
    public void setInitGlobalVariants(boolean initGlobalVariants) {
        this.initGlobalVariants = initGlobalVariants;
    }

    /**
     * 读取 queryTimeout 超时设置，结果来自当前对象的 queryTimeout 字段。
     *
     * Retrieves the number of seconds the driver will wait for a <code>Statement</code> object to execute. If the limit
     * is exceeded, a <code>SQLException</code> is thrown.
     *
     * @return the current query timeout limit in seconds; zero means there is no limit
     * <code>Statement</code>
     * @see #setQueryTimeout
     */
    public int getQueryTimeout() {
        return queryTimeout;
    }

    /**
     * 更新 queryTimeout 超时设置，后续读取使用当前字段 queryTimeout。
     *
     * Sets the number of seconds the driver will wait for a <code>Statement</code> object to execute to the given
     * number of seconds. If the limit is exceeded, an <code>SQLException</code> is thrown. A JDBC driver must apply
     * this limit to the <code>execute</code>, <code>executeQuery</code> and <code>executeUpdate</code> methods. JDBC
     * driver implementations may also apply this limit to <code>ResultSet</code> methods (consult your driver vendor
     * documentation for details).
     *
     * @param seconds the new query timeout limit in seconds; zero means there is no limit
     * @see #getQueryTimeout
     */
    public void setQueryTimeout(int seconds) {
        this.queryTimeout = seconds;
    }

    /**
     * 读取 connectTimeout 超时设置，结果来自当前对象的 connectTimeout 字段。
     *
     * @since 1.2.12
     */
    public int getConnectTimeout() {
        return connectTimeout;
    }

    /**
     * @since 1.2.12
     */
    public void setConnectTimeout(int milliSeconds) {
        this.connectTimeout = milliSeconds;
        this.connectTimeoutStr = null;
    }

    protected void setConnectTimeout(String milliSeconds) {
        try {
            this.connectTimeout = Integer.parseInt(milliSeconds);
        } catch (Exception ignored) {
            // ignored
        }
        this.connectTimeoutStr = null;
    }

    /**
     * 读取 socketTimeout 超时设置，结果来自当前对象的 socketTimeout 字段。
     *
     * @since 1.2.12
     */
    public int getSocketTimeout() {
        return socketTimeout;
    }

    /**
     * @since 1.2.12
     */
    public void setSocketTimeout(int milliSeconds) {
        this.socketTimeout = milliSeconds;
        this.socketTimeoutStr = null;
    }

    protected void setSocketTimeout(String milliSeconds) {
        try {
            this.socketTimeout = Integer.parseInt(milliSeconds);
        } catch (Exception ignored) {
            // ignored
        }
        this.socketTimeoutStr = null;
    }

    /** 本方法向 getCompositeData 等本类调用点返回 String。 */
    public String getName() {
        if (name != null) {
            return name;
        }
        return "DataSource-" + System.identityHashCode(this);
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 读取 DruidAbstractDataSource 上保存的 poolPreparedStatements 标志。 */
    public boolean isPoolPreparedStatements() {
        return poolPreparedStatements;
    }

    public abstract void setPoolPreparedStatements(boolean value);

    /** 读取借连接等待预算（毫秒），结果来自当前对象的 maxWait 字段。 */
    public long getMaxWait() {
        return maxWait;
    }

    public void setMaxWait(long maxWaitMillis) {
        if (maxWaitMillis == this.maxWait) {
            return;
        }

        if (inited) {
            LOG.error("maxWait changed : " + this.maxWait + " -> " + maxWaitMillis);
        }

        this.maxWait = maxWaitMillis;
    }

    /** 读取 notFullTimeoutRetryCount 计数，结果来自当前对象的 notFullTimeoutRetryCount 字段。 */
    public int getNotFullTimeoutRetryCount() {
        return notFullTimeoutRetryCount;
    }

    /** 更新 notFullTimeoutRetryCount 计数，后续读取使用当前字段 notFullTimeoutRetryCount。 */
    public void setNotFullTimeoutRetryCount(int notFullTimeoutRetryCount) {
        this.notFullTimeoutRetryCount = notFullTimeoutRetryCount;
    }

    /** 读取最小空闲目标，结果来自当前对象的 minIdle 字段。 */
    public int getMinIdle() {
        return minIdle;
    }

    public void setMinIdle(int value) {
        if (value == this.minIdle) {
            return;
        }

        if (inited && value > this.maxActive) {
            throw new IllegalArgumentException("minIdle greater than maxActive, " + maxActive + " must >= " + this.minIdle);
        }

        if (minIdle < 0) {
            throw new IllegalArgumentException("minIdle must >= 0");
        }

        this.minIdle = value;
    }

    /** 返回 maxIdle 字段，同一属性也由 cloneTo 访问。 */
    public int getMaxIdle() {
        return maxIdle;
    }

    @Deprecated
    public void setMaxIdle(int maxIdle) {
        LOG.error("maxIdle is deprecated");
        this.maxIdle = maxIdle;
    }

    /** 读取初始连接数，结果来自当前对象的 initialSize 字段。 */
    public int getInitialSize() {
        return initialSize;
    }

    public void setInitialSize(int initialSize) {
        if (this.initialSize == initialSize) {
            return;
        }

        if (inited) {
            throw new UnsupportedOperationException();
        }

        this.initialSize = initialSize;
    }

    /** 读取 createErrorCount 计数，结果来自当前对象的 createErrorCount 字段。 */
    public long getCreateErrorCount() {
        return createErrorCount;
    }

    /** 读取池容量上限，结果来自当前对象的 maxActive 字段。 */
    public int getMaxActive() {
        return maxActive;
    }

    public abstract void setMaxActive(int maxActive);

    /** 读取用户名，结果来自当前对象的 username 字段。 */
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (StringUtils.equals(this.username, username)) {
            return;
        }

        if (inited) {
            throw new UnsupportedOperationException();
        }

        this.username = username;
    }

    /** 读取口令，结果来自当前对象的 password 字段。 */
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (StringUtils.equals(this.password, password)) {
            return;
        }

        if (inited) {
            LOG.info("password changed");
        }

        this.password = password;
    }

    /** 向调用方提供当前对象持有的 Properties，底层引用保存在 connectProperties。 */
    public Properties getConnectProperties() {
        return connectProperties;
    }

    public abstract void setConnectProperties(Properties properties);

    /** 把字符串属性拆分成键值对，作为底层 JDBC 驱动建连时所用的连接参数。 */
    public void setConnectionProperties(String connectionProperties) {
        if (connectionProperties == null || connectionProperties.trim().length() == 0) {
            setConnectProperties(null);
            return;
        }

        String[] entries = connectionProperties.split(";");
        Properties properties = new Properties();
        for (int i = 0; i < entries.length; i++) {
            String entry = entries[i];
            if (entry.length() > 0) {
                int index = entry.indexOf('=');
                if (index > 0) {
                    String name = entry.substring(0, index);
                    String value = entry.substring(index + 1);
                    properties.setProperty(name, value);
                } else {
                    // no value is empty string which is how java.util.Properties works
                    properties.setProperty(entry, "");
                }
            }
        }

        setConnectProperties(properties);
    }

    /** 读取 JDBC 连接地址，结果来自当前对象的 jdbcUrl 字段。 */
    public String getUrl() {
        return jdbcUrl;
    }

    /** 读取 JDBC 连接地址，结果来自当前对象的 jdbcUrl 字段。 */
    public String getRawJdbcUrl() {
        return jdbcUrl;
    }

    public void setUrl(String jdbcUrl) {
        if (StringUtils.equals(this.jdbcUrl, jdbcUrl)) {
            return;
        }

        if (inited) {
            throw new UnsupportedOperationException();
        }

        if (jdbcUrl != null) {
            jdbcUrl = jdbcUrl.trim();
        }

        this.jdbcUrl = jdbcUrl;

        // if (jdbcUrl.startsWith(ConfigFilter.URL_PREFIX)) {
        // this.filters.add(new ConfigFilter());
        // }
    }

    /** 返回 driverClass 字段，同一属性也由 setDriverClassName、createPhysicalConnection 等访问。 */
    public String getDriverClassName() {
        return driverClass;
    }

    public void setDriverClassName(String driverClass) {
        if (driverClass != null && driverClass.length() > 256) {
            throw new IllegalArgumentException("driverClassName length > 256.");
        }

        if (JdbcConstants.ORACLE_DRIVER2.equalsIgnoreCase(driverClass)) {
            driverClass = "oracle.jdbc.OracleDriver";
            LOG.warn("oracle.jdbc.driver.OracleDriver is deprecated.Having use oracle.jdbc.OracleDriver.");
        }

        if (inited) {
            if (StringUtils.equals(this.driverClass, driverClass)) {
                return;
            }

            throw new UnsupportedOperationException();
        }

        this.driverClass = driverClass;
    }

    /** 向调用方提供当前对象持有的 ClassLoader，底层引用保存在 driverClassLoader。 */
    public ClassLoader getDriverClassLoader() {
        return driverClassLoader;
    }

    /** 用传入的 ClassLoader 替换当前 DriverClassLoader 属性引用。 */
    public void setDriverClassLoader(ClassLoader driverClassLoader) {
        this.driverClassLoader = driverClassLoader;
    }

    /** 向调用方提供当前对象持有的 PrintWriter，底层引用保存在 logWriter。 */
    @Override
    public PrintWriter getLogWriter() {
        return logWriter;
    }

    /** 用传入的 PrintWriter 替换当前 LogWriter 属性引用。 */
    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        this.logWriter = out;
    }

    /** 由 DriverManager.setLoginTimeout 完成当前操作。 */
    @Override
    public void setLoginTimeout(int seconds) {
        DriverManager.setLoginTimeout(seconds);
    }

    /** 由 DriverManager.getLoginTimeout 完成返回值计算。 */
    @Override
    public int getLoginTimeout() {
        return DriverManager.getLoginTimeout();
    }

    /** 向调用方提供当前对象持有的 Driver，底层引用保存在 driver。 */
    public Driver getDriver() {
        return driver;
    }

    /** 用传入的 Driver 替换当前 Driver 属性引用。 */
    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public int getDriverMajorVersion() {
        if (this.driver == null) {
            return -1;
        }

        return this.driver.getMajorVersion();
    }

    public int getDriverMinorVersion() {
        if (this.driver == null) {
            return -1;
        }

        return this.driver.getMinorVersion();
    }

    /** 向调用方提供当前对象持有的 ExceptionSorter，底层引用保存在 exceptionSorter。 */
    public ExceptionSorter getExceptionSorter() {
        return exceptionSorter;
    }

    public String getExceptionSorterClassName() {
        if (exceptionSorter == null) {
            return null;
        }

        return exceptionSorter.getClass().getName();
    }

    /** 用传入的 ExceptionSorter 替换当前 ExceptionSorter 属性引用。 */
    public void setExceptionSorter(ExceptionSorter exceptionSoter) {
        this.exceptionSorter = exceptionSoter;
    }

    // 兼容JBOSS
    /** 由 this.setExceptionSorter 完成当前操作。 */
    public void setExceptionSorterClassName(String exceptionSorter) throws Exception {
        this.setExceptionSorter(exceptionSorter);
    }

    /** 本类 setExceptionSorterClassName 会调用此方法，处理其中的 setExceptionSorter 步骤。 */
    public void setExceptionSorter(String exceptionSorter) throws SQLException {
        if (exceptionSorter == null) {
            this.exceptionSorter = NullExceptionSorter.getInstance();
            return;
        }

        exceptionSorter = exceptionSorter.trim();
        if (exceptionSorter.length() == 0) {
            this.exceptionSorter = NullExceptionSorter.getInstance();
            return;
        }

        Class<?> clazz = Utils.loadClass(exceptionSorter);
        if (clazz == null) {
            LOG.error("load exceptionSorter error : " + exceptionSorter);
        } else {
            try {
                this.exceptionSorter = (ExceptionSorter) clazz.newInstance();
            } catch (Exception ex) {
                throw new SQLException("create exceptionSorter error", ex);
            }
        }
    }

    /** 返回对象持有的 filters 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List<Filter> getProxyFilters() {
        return filters;
    }

    public void setProxyFilters(List<Filter> filters) {
        if (filters != null) {
            this.filters.addAll(filters);
        }
    }

    /** 本方法向 getCompositeData 等本类调用点返回 String[]。 */
    public String[] getFilterClasses() {
        List<Filter> filterConfigList = getProxyFilters();

        List<String> classes = new ArrayList<String>();
        for (Filter filter : filterConfigList) {
            classes.add(filter.getClass().getName());
        }

        return classes.toArray(new String[classes.size()]);
    }

    public void setFilters(String filters) throws SQLException {
        if (filters != null && filters.startsWith("!")) {
            filters = filters.substring(1);
            this.clearFilters();
        }
        this.addFilters(filters);
    }

    /** 本类 setFilters 会调用此方法，处理其中的 addFilters 步骤。 */
    public void addFilters(String filters) throws SQLException {
        if (filters == null || filters.length() == 0) {
            return;
        }

        String[] filterArray = filters.split("\\,");

        for (String item : filterArray) {
            FilterManager.loadFilter(this.filters, item.trim());
        }
    }

    /** 本类 setFilters 会调用此方法，处理其中的 clearFilters 步骤。 */
    public void clearFilters() {
        if (!isClearFiltersEnable()) {
            return;
        }
        this.filters.clear();
    }

    /** 通过 lock 保护 validateConnection 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void validateConnection(Connection conn) throws SQLException {
        String query = getValidationQuery();
        if (conn.isClosed()) {
            throw new SQLException("validateConnection: connection closed");
        }

        if (validConnectionChecker != null) {
            boolean result;
            Exception error = null;
            try {
                result = validConnectionChecker.isValidConnection(conn, validationQuery, validationQueryTimeout);

                if (conn instanceof ConnectionProxyImpl) {
                    ((ConnectionProxyImpl) conn).setLastValidateTimeMillis(System.currentTimeMillis());
                }
                if (result && onFatalError) {
                    lock.lock();
                    try {
                        if (onFatalError) {
                            onFatalError = false;
                        }
                    } finally {
                        lock.unlock();
                    }
                }
            } catch (SQLException ex) {
                throw ex;
            } catch (Exception ex) {
                result = false;
                error = ex;
            }

            if (!result) {
                SQLException sqlError = error != null ? //
                        new SQLException("validateConnection false", error) //
                        : new SQLException("validateConnection false");
                throw sqlError;
            }
            return;
        }

        if (null != query) {
            boolean valid;
            try {
                valid = ValidConnectionCheckerAdapter.execValidQuery(conn, query, validationQueryTimeout);
            } catch (SQLException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new SQLException("validationQuery failed", ex);
            } finally {
                if (conn instanceof ConnectionProxyImpl) {
                    ((ConnectionProxyImpl) conn).setLastValidateTimeMillis(System.currentTimeMillis());
                }
            }

            if (!valid) {
                throw new SQLException("validationQuery didn't return a row");
            }

            if (onFatalError) {
                lock.lock();
                try {
                    if (onFatalError) {
                        onFatalError = false;
                    }
                } finally {
                    lock.unlock();
                }
            }
        }
    }

    /**
     * 复用同名重载，实际传入 null, conn。
     *
     * @deprecated
     */
    protected boolean testConnectionInternal(Connection conn) {
        return testConnectionInternal(null, conn);
    }

    /** 通过 lock 保护 testConnectionInternal 中共享状态的访问，锁的释放与临界区成对出现。 */
    protected boolean testConnectionInternal(DruidConnectionHolder holder, Connection conn) {
        String sqlFile = JdbcSqlStat.getContextSqlFile();
        String sqlName = JdbcSqlStat.getContextSqlName();

        if (sqlFile != null) {
            JdbcSqlStat.setContextSqlFile(null);
        }
        if (sqlName != null) {
            JdbcSqlStat.setContextSqlName(null);
        }
        try {
            if (validConnectionChecker != null) {
                // mysql-connector-java will throw Exception if the connection is broken.
                boolean valid = validConnectionChecker.isValidConnection(conn, validationQuery, validationQueryTimeout);
                long currentTimeMillis = System.currentTimeMillis();
                if (holder != null) {
                    holder.lastValidTimeMillis = currentTimeMillis;
                    holder.lastExecTimeMillis = currentTimeMillis;
                }
                if (conn instanceof ConnectionProxyImpl) {
                    ((ConnectionProxyImpl) conn).setLastValidateTimeMillis(currentTimeMillis);
                }

                if (valid && onFatalError) {
                    lock.lock();
                    try {
                        if (onFatalError) {
                            onFatalError = false;
                        }
                    } finally {
                        lock.unlock();
                    }
                }

                return valid;
            }

            if (conn.isClosed()) {
                return false;
            }

            if (null == validationQuery) {
                return true;
            }

            boolean valid;
            try {
                valid = ValidConnectionCheckerAdapter.execValidQuery(conn, validationQuery, validationQueryTimeout);
            } finally {
                if (conn instanceof ConnectionProxyImpl) {
                    ((ConnectionProxyImpl) conn).setLastValidateTimeMillis(System.currentTimeMillis());
                }
            }

            if (valid && onFatalError) {
                lock.lock();
                try {
                    if (onFatalError) {
                        onFatalError = false;
                    }
                } finally {
                    lock.unlock();
                }
            }

            return valid;
        } catch (Throwable ex) {
            // skip
            return false;
        } finally {
            if (sqlFile != null) {
                JdbcSqlStat.setContextSqlFile(sqlFile);
            }
            if (sqlName != null) {
                JdbcSqlStat.setContextSqlName(sqlName);
            }
        }
    }

    /** 在锁保护下读取 getActiveConnections 所需的状态，退出时释放锁。 */
    public Set<DruidPooledConnection> getActiveConnections() {
        activeConnectionLock.lock();
        try {
            return new HashSet<DruidPooledConnection>(this.activeConnections.keySet());
        } finally {
            activeConnectionLock.unlock();
        }
    }

    public List<String> getActiveConnectionStackTrace() {
        List<String> list = new ArrayList<String>();

        for (DruidPooledConnection conn : this.getActiveConnections()) {
            list.add(Utils.toString(conn.getConnectStackTrace()));
        }

        return list;
    }

    /** 读取 DruidAbstractDataSource 保存的 createTimespan 数值。 */
    public long getCreateTimespanNano() {
        return createTimespan;
    }

    /** 从内部计时值换算 getCreateTimespanMillis 所用单位，计算为 createTimespan / (1000 * 1000)。 */
    public long getCreateTimespanMillis() {
        return createTimespan / (1000 * 1000);
    }

    /** 向调用方提供当前对象持有的 Driver，底层引用保存在 driver。 */
    @Override
    public Driver getRawDriver() {
        return driver;
    }

    /** 读取 clearFiltersEnable 开关，结果来自当前对象的 clearFiltersEnable 字段。 */
    public boolean isClearFiltersEnable() {
        return clearFiltersEnable;
    }

    /** 更新 clearFiltersEnable 开关，后续读取使用当前字段 clearFiltersEnable。 */
    public void setClearFiltersEnable(boolean clearFiltersEnable) {
        this.clearFiltersEnable = clearFiltersEnable;
    }

    protected volatile long connectionIdSeed = 10000L;
    protected volatile long statementIdSeed = 20000L;
    protected volatile long resultSetIdSeed = 50000L;
    protected volatile long transactionIdSeed = 60000L;
    protected volatile long metaDataIdSeed = 80000L;

    static final AtomicLongFieldUpdater<DruidAbstractDataSource> connectionIdSeedUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "connectionIdSeed");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> statementIdSeedUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "statementIdSeed");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> resultSetIdSeedUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "resultSetIdSeed");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> transactionIdSeedUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "transactionIdSeed");
    static final AtomicLongFieldUpdater<DruidAbstractDataSource> metaDataIdSeedUpdater = AtomicLongFieldUpdater.newUpdater(DruidAbstractDataSource.class, "metaDataIdSeed");

    /** 通过 connectionIdSeedUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public long createConnectionId() {
        return connectionIdSeedUpdater.incrementAndGet(this);
    }

    /** 通过 statementIdSeedUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public long createStatementId() {
        return statementIdSeedUpdater.getAndIncrement(this);
    }

    /** 通过 metaDataIdSeedUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public long createMetaDataId() {
        return metaDataIdSeedUpdater.getAndIncrement(this);
    }

    /** 通过 resultSetIdSeedUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public long createResultSetId() {
        return resultSetIdSeedUpdater.getAndIncrement(this);
    }

    /** 通过 transactionIdSeedUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    @Override
    public long createTransactionId() {
        return transactionIdSeedUpdater.getAndIncrement(this);
    }

    void initStatement(DruidPooledConnection conn, Statement stmt) throws SQLException {
        boolean transaction = !conn.getConnectionHolder().underlyingAutoCommit;

        int queryTimeout = transaction ? getTransactionQueryTimeout() : getQueryTimeout();

        if (queryTimeout > 0) {
            stmt.setQueryTimeout(queryTimeout);
        }
    }

    /** 复用同名重载，实际传入 conn, t, null。 */
    public void handleConnectionException(DruidPooledConnection conn, Throwable t) throws SQLException {
        handleConnectionException(conn, t, null);
    }

    public abstract void handleConnectionException(
            DruidPooledConnection conn,
            Throwable t,
            String sql
    ) throws SQLException;

    protected abstract void recycle(DruidPooledConnection pooledConnection) throws SQLException;

    /** 把一组已解析的属性交给 JDBC 层。存在过滤器时通过 connection_connect 建立可观察的物理连接，无过滤器时直接使用原始驱动。 */
    public Connection createPhysicalConnection(String url, Properties info) throws SQLException {
        Connection conn;
        if (getProxyFilters().isEmpty()) {
            Connection rawConn = getDriver().connect(url, info);
            Statement stmt = rawConn.createStatement();
            conn = new DruidStatementConnection(rawConn, stmt);
        } else {
            FilterChainImpl filterChain = createChain();
            conn = filterChain.connection_connect(info);
            recycleFilterChain(filterChain);
        }

        createCountUpdater.incrementAndGet(this);

        return conn;
    }

    /** 把 URL、登录属性与超时合成驱动需要的参数，依次记录建连、会话初始化和校验的时点。失败时关闭已取得的半成品连接，完成后返回携带阶段时间的 PhysicalConnectionInfo。 */
    public PhysicalConnectionInfo createPhysicalConnection() throws SQLException {
        String url = this.getUrl();
        Properties connectProperties = getConnectProperties();

        String user;
        if (getUserCallback() != null) {
            user = getUserCallback().getName();
        } else {
            user = getUsername();
        }

        String password = getPassword();
        PasswordCallback passwordCallback = getPasswordCallback();

        if (passwordCallback != null) {
            if (passwordCallback instanceof DruidPasswordCallback) {
                DruidPasswordCallback druidPasswordCallback = (DruidPasswordCallback) passwordCallback;

                druidPasswordCallback.setUrl(url);
                druidPasswordCallback.setProperties(connectProperties);
            }

            char[] chars = passwordCallback.getPassword();
            if (chars != null) {
                password = new String(chars);
            }
        }

        Properties physicalConnectProperties = new Properties();
        if (connectProperties != null) {
            physicalConnectProperties.putAll(connectProperties);
        }

        if (user != null && user.length() != 0) {
            physicalConnectProperties.put("user", user);
        }

        if (password != null && password.length() != 0) {
            physicalConnectProperties.put("password", password);
        }

        if (connectTimeout > 0) {
            if (isMySql) {
                if (connectTimeoutStr == null) {
                    connectTimeoutStr = Integer.toString(connectTimeout);
                }
                physicalConnectProperties.put("connectTimeout", connectTimeoutStr);
            } else if (isOracle) {
                if (connectTimeoutStr == null) {
                    connectTimeoutStr = Integer.toString(connectTimeout);
                }
                physicalConnectProperties.put("oracle.net.CONNECT_TIMEOUT", connectTimeoutStr);
            } else if (driver != null && POSTGRESQL_DRIVER.equals(driver.getClass().getName())) {
                // see https://github.com/pgjdbc/pgjdbc/blob/2b90ad04696324d107b65b085df4b1db8f6c162d/README.md
                if (connectTimeoutStr == null) {
                    connectTimeoutStr = Long.toString(TimeUnit.MILLISECONDS.toSeconds(connectTimeout));
                }
                physicalConnectProperties.put("loginTimeout", connectTimeoutStr);
                physicalConnectProperties.put("connectTimeout", connectTimeoutStr);
            } else if (dbTypeName != null && DbType.sqlserver.name().equals(dbTypeName)) {
                // see https://learn.microsoft.com/en-us/sql/connect/jdbc/setting-the-connection-properties?view=sql-server-ver16
                if (connectTimeoutStr == null) {
                    connectTimeoutStr = Long.toString(TimeUnit.MILLISECONDS.toSeconds(connectTimeout));
                }
                physicalConnectProperties.put("loginTimeout", connectTimeoutStr);
            }
        }

        if (socketTimeout > 0) {
            if (isOracle) {
                // https://docs.oracle.com/cd/E21454_01/html/821-2594/cnfg_oracle-env_r.html
                if (socketTimeoutStr == null) {
                    socketTimeoutStr = Integer.toString(socketTimeout);
                }
                // oracle.jdbc.ReadTimeout for jdbc versions >=10.1.0.5
                physicalConnectProperties.put("oracle.jdbc.ReadTimeout", socketTimeoutStr);
                // oracle.net.READ_TIMEOUT for jdbc versions < 10.1.0.5
                physicalConnectProperties.put("oracle.net.READ_TIMEOUT", socketTimeoutStr);
            } else if (driver != null && POSTGRESQL_DRIVER.equals(driver.getClass().getName())) {
                if (socketTimeoutStr == null) {
                    socketTimeoutStr = Long.toString(TimeUnit.MILLISECONDS.toSeconds(socketTimeout));
                }
                physicalConnectProperties.put("socketTimeout", socketTimeoutStr);
            } else if (dbTypeName != null && DbType.sqlserver.name().equals(dbTypeName)) {
                // As SQLServer-jdbc-driver 6.1.2 can use this, see https://github.com/microsoft/mssql-jdbc/wiki/SocketTimeout
                if (socketTimeoutStr == null) {
                    socketTimeoutStr = Integer.toString(socketTimeout);
                }
                physicalConnectProperties.put("socketTimeout", socketTimeoutStr);
            }
        }

        Connection conn = null;

        long connectStartNanos = System.nanoTime();
        long connectedNanos, initedNanos, validatedNanos;

        Map<String, Object> variables = initVariants
                ? new HashMap<String, Object>()
                : null;
        Map<String, Object> globalVariables = initGlobalVariants
                ? new HashMap<String, Object>()
                : null;

        createStartNanosUpdater.set(this, connectStartNanos);
        creatingCountUpdater.incrementAndGet(this);
        try {
            // 从这里跨入驱动或 JDBC 过滤器链，connectedNanos 截止于驱动返回。
            conn = createPhysicalConnection(url, physicalConnectProperties);
            connectedNanos = System.nanoTime();

            if (conn == null) {
                throw new SQLException("connect error, url " + url + ", driverClass " + this.driverClass);
            }

            // 底层连接已经取得，接下来设置会话默认值，再执行初始化 SQL 或校验。
            initPhysicalConnection(conn, variables, globalVariables);
            initedNanos = System.nanoTime();

            boolean skipSocketTimeout = "odps".equals(dbTypeName);
            if (socketTimeout > 0 && !netTimeoutError && !skipSocketTimeout) {
                try {
                    // As SQLServer-jdbc-driver 6.1.7 can use this, see https://github.com/microsoft/mssql-jdbc/wiki/SocketTimeout
                    conn.setNetworkTimeout(netTimeoutExecutor, socketTimeout); // here is milliseconds defined by JDBC
                } catch (SQLFeatureNotSupportedException | AbstractMethodError e) {
                    netTimeoutError = true;
                } catch (Exception ignored) {
                    // ignored
                }
            }

            // call initSqls after completing socketTimeout setting.
            if (!initSqls(conn, variables, globalVariables)) {
                // if no SQL has been executed yet.
                validateConnection(conn);
            }
            validatedNanos = System.nanoTime();

            // 整条建连、初始化、校验路径成功后，清除连续失败状态。
            setFailContinuous(false);
            setCreateError(null);
        } catch (SQLException ex) {
            setCreateError(ex);
            JdbcUtils.close(conn);
            throw ex;
        } catch (RuntimeException ex) {
            setCreateError(ex);
            JdbcUtils.close(conn);
            throw ex;
        } catch (Error ex) {
            createErrorCountUpdater.incrementAndGet(this);
            setCreateError(ex);
            JdbcUtils.close(conn);
            throw ex;
        } finally {
            long nano = System.nanoTime() - connectStartNanos;
            createTimespan += nano;
            creatingCountUpdater.decrementAndGet(this);
        }

        return new PhysicalConnectionInfo(conn, connectStartNanos, connectedNanos, initedNanos, validatedNanos, variables, globalVariables);
    }

    /** 通过 createErrorCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    protected void setCreateError(Throwable ex) {
        if (ex == null) {
            lock.lock();
            try {
                if (createError != null) {
                    createError = null;
                }
            } finally {
                lock.unlock();
            }
            return;
        }

        createErrorCountUpdater.incrementAndGet(this);
        long now = System.currentTimeMillis();
        lock.lock();
        try {
            createError = ex;
            lastCreateError = ex;
            lastCreateErrorTimeMillis = now;
        } finally {
            lock.unlock();
        }
    }

    public boolean isFailContinuous() {
        return failContinuousUpdater.get(this) == 1;
    }

    /** 本类 createPhysicalConnection 会调用此方法，处理其中的 setFailContinuous 步骤。 */
    protected void setFailContinuous(boolean fail) {
        if (fail) {
            failContinuousTimeMillisUpdater.set(this, System.currentTimeMillis());
        } else {
            failContinuousTimeMillisUpdater.set(this, 0L);
        }

        boolean currentState = failContinuousUpdater.get(this) == 1;
        if (currentState == fail) {
            return;
        }

        if (fail) {
            failContinuousUpdater.set(this, 1);
            if (LOG.isInfoEnabled()) {
                LOG.info("{dataSource-" + this.getID() + "} failContinuous is true");
            }
        } else {
            failContinuousUpdater.set(this, 0);
            if (LOG.isInfoEnabled()) {
                LOG.info("{dataSource-" + this.getID() + "} failContinuous is false");
            }
        }
    }

    /** 复用同名重载，实际传入 conn, null, null。 */
    public void initPhysicalConnection(Connection conn) throws SQLException {
        initPhysicalConnection(conn, null, null);
    }

    public void initPhysicalConnection(Connection conn,
                                       Map<String, Object> variables,
                                       Map<String, Object> globalVariables) throws SQLException {
        boolean skipAutoCommit = "odps".equals(dbTypeName);

        if ((!skipAutoCommit) && conn.getAutoCommit() != defaultAutoCommit) {
            conn.setAutoCommit(defaultAutoCommit);
        }

        if (defaultReadOnly != null) {
            if (conn.isReadOnly() != defaultReadOnly) {
                conn.setReadOnly(defaultReadOnly);
            }
        }

        if (getDefaultTransactionIsolation() != null) {
            if (conn.getTransactionIsolation() != getDefaultTransactionIsolation().intValue()) {
                conn.setTransactionIsolation(getDefaultTransactionIsolation());
            }
        }

        if (getDefaultCatalog() != null && getDefaultCatalog().length() != 0) {
            conn.setCatalog(getDefaultCatalog());
        }
    }

    /** 按 ConnectionProxyImpl 等对象类型分派，相关处理可继续读 getConnectionInitSqls。 */
    private boolean initSqls(Connection conn,
            Map<String, Object> variables,
            Map<String, Object> globalVariables) throws SQLException {
        boolean checked = false;
        Collection<String> initSqls = getConnectionInitSqls();
        if (initSqls.isEmpty()
                && variables == null
                && globalVariables == null) {
            return checked;
        }

        // using raw connection to skip all filters.
        Connection rawConn;
        if (conn instanceof ConnectionProxyImpl) {
            rawConn = ((ConnectionProxyImpl) conn).getConnectionRaw();
        } else {
            rawConn = conn;
        }
        Statement stmt = ((DruidStatementConnection) rawConn).getStatement();
        for (String sql : initSqls) {
            if (StringUtils.isEmpty(sql)) {
                continue;
            }

            stmt.execute(sql);
            checked = true;
        }

        DbType dbType = DbType.of(this.dbTypeName);
        if (JdbcUtils.isMysqlDbType(dbType)) {
            if (variables != null) {
                ResultSet rs = null;
                try {
                    rs = stmt.executeQuery("show variables");
                    while (rs.next()) {
                        String name = rs.getString(1);
                        Object value = rs.getObject(2);
                        variables.put(name, value);
                    }
                } finally {
                    JdbcUtils.close(rs);
                }
                checked = true;
            }

            if (globalVariables != null) {
                ResultSet rs = null;
                try {
                    rs = stmt.executeQuery("show global variables");
                    while (rs.next()) {
                        String name = rs.getString(1);
                        Object value = rs.getObject(2);
                        globalVariables.put(name, value);
                    }
                } finally {
                    JdbcUtils.close(rs);
                }
                checked = true;
            }
        }

        return checked;
    }

    public abstract int getActivePeak();

    /** 返回 CompositeDataSupport 实例，供调用方继续使用。 */
    @Override
    public CompositeDataSupport getCompositeData() throws JMException {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("ID", getID());
        map.put("URL", this.getUrl());
        map.put("Name", this.getName());
        map.put("FilterClasses", getFilterClasses());
        map.put("CreatedTime", getCreatedTime());

        map.put("RawDriverClassName", getDriverClassName());
        map.put("RawUrl", getUrl());
        map.put("RawDriverMajorVersion", getRawDriverMajorVersion());
        map.put("RawDriverMinorVersion", getRawDriverMinorVersion());
        map.put("Properties", getProperties());

        // 0 - 4
        map.put("ConnectionActiveCount", (long) getActiveCount());
        map.put("ConnectionActiveCountMax", getActivePeak());
        map.put("ConnectionCloseCount", getCloseCount());
        map.put("ConnectionCommitCount", getCommitCount());
        map.put("ConnectionRollbackCount", getRollbackCount());

        // 5 - 9
        map.put("ConnectionConnectErrorCount", this.getCreateCount());
        if (createError != null) {
            map.put("ConnectionConnectErrorLastTime", getLastCreateErrorTime());
            map.put("ConnectionConnectErrorLastMessage", createError.getMessage());
            map.put("ConnectionConnectErrorLastStackTrace", Utils.getStackTrace(createError));
        } else {
            map.put("ConnectionConnectErrorLastTime", null);
            map.put("ConnectionConnectErrorLastMessage", null);
            map.put("ConnectionConnectErrorLastStackTrace", null);
        }

        // 35 - 39
        map.put("ConnectionConnectCount", this.getConnectCount());
        if (createError != null) {
            map.put("ConnectionErrorLastMessage", createError.getMessage());
            map.put("ConnectionErrorLastStackTrace", Utils.getStackTrace(createError));
        } else {
            map.put("ConnectionErrorLastMessage", null);
            map.put("ConnectionErrorLastStackTrace", null);
        }

        fillStatDataToMap(getDataSourceStat(), map);
        return new CompositeDataSupport(JdbcStatManager.getDataSourceCompositeType(), map);
    }

    /** 本类 getCompositeData 会调用此方法，处理其中的 fillStatDataToMap 步骤。 */
    public static void fillStatDataToMap(final JdbcDataSourceStat stat, final Map<String, Object> map) {
        map.put("ConnectionConnectLastTime", stat.getConnectionStat().getConnectLastTime());
        // 10 - 14
        map.put("StatementCreateCount", stat.getStatementStat().getCreateCount());
        map.put("StatementPrepareCount", stat.getStatementStat().getPrepareCount());
        map.put("StatementPreCallCount", stat.getStatementStat().getPrepareCallCount());
        map.put("StatementExecuteCount", stat.getStatementStat().getExecuteCount());
        map.put("StatementRunningCount", stat.getStatementStat().getRunningCount());

        // 15 - 19
        map.put("StatementConcurrentMax", stat.getStatementStat().getConcurrentMax());
        map.put("StatementCloseCount", stat.getStatementStat().getCloseCount());
        map.put("StatementErrorCount", stat.getStatementStat().getErrorCount());
        map.put("StatementLastErrorTime", null);
        map.put("StatementLastErrorMessage", null);

        // 20 - 24
        map.put("StatementLastErrorStackTrace", null);
        map.put("StatementExecuteMillisTotal", stat.getStatementStat().getMillisTotal());
        map.put("StatementExecuteLastTime", stat.getStatementStat().getExecuteLastTime());
        map.put("ConnectionConnectingCount", stat.getConnectionStat().getConnectingCount());
        map.put("ResultSetCloseCount", stat.getResultSetStat().getCloseCount());

        // 25 - 29
        map.put("ResultSetOpenCount", stat.getResultSetStat().getOpenCount());
        map.put("ResultSetOpenningCount", stat.getResultSetStat().getOpeningCount());
        map.put("ResultSetOpenningMax", stat.getResultSetStat().getOpeningMax());
        map.put("ResultSetFetchRowCount", stat.getResultSetStat().getFetchRowCount());
        map.put("ResultSetLastOpenTime", stat.getResultSetStat().getLastOpenTime());

        // 30 - 34
        map.put("ResultSetErrorCount", stat.getResultSetStat().getErrorCount());
        map.put("ResultSetOpenningMillisTotal", stat.getResultSetStat().getAliveMillisTotal());
        map.put("ResultSetLastErrorTime", stat.getResultSetStat().getLastErrorTime());
        map.put("ResultSetLastErrorMessage", null);
        map.put("ResultSetLastErrorStackTrace", null);

        map.put("ConnectionConnectMillisTotal", stat.getConnectionStat().getConnectMillis());
        map.put("ConnectionConnectingCountMax", stat.getConnectionStat().getConnectingMax());

        // 40 - 44
        map.put("ConnectionConnectMillisMax", stat.getConnectionStat().getConnectMillisMax());
        map.put("ConnectionErrorLastTime", stat.getConnectionStat().getErrorLastTime());
        map.put("ConnectionAliveMillisMax", stat.getConnectionConnectAliveMillisMax());
        map.put("ConnectionAliveMillisMin", stat.getConnectionConnectAliveMillisMin());

        map.put("ConnectionHistogram", stat.getConnectionHistogramValues());
        map.put("StatementHistogram", stat.getStatementStat().getHistogramValues());
    }

    /** 读取保存在 this.id 的 long 值。 */
    public long getID() {
        return this.id;
    }

    @Override
    public long getDataSourceId() {
        return getID();
    }
    /** 向调用方提供当前对象持有的 java.util.Date，底层引用保存在 createdTime。 */
    public java.util.Date getCreatedTime() {
        return createdTime;
    }

    public abstract int getRawDriverMajorVersion();

    public abstract int getRawDriverMinorVersion();

    public abstract String getProperties();

    /** 此实现没有提供该操作，调用 getParentLogger 会抛出 SQLFeatureNotSupportedException。 */
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }

    /** 通过 closedPreparedStatementCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public void closePreapredStatement(PreparedStatementHolder stmtHolder) {
        if (stmtHolder == null) {
            return;
        }
        closedPreparedStatementCountUpdater.incrementAndGet(this);
        decrementCachedPreparedStatementCount();
        incrementCachedPreparedStatementDeleteCount();

        JdbcUtils.close(stmtHolder.statement);
    }

    /** 把当前数据源的配置复制给另一个数据源实例。阅读时可以对照哪些字段是连接配置、哪些是运行期池状态。 */
    protected void cloneTo(DruidAbstractDataSource to) {
        to.defaultAutoCommit = this.defaultAutoCommit;
        to.defaultReadOnly = this.defaultReadOnly;
        to.defaultTransactionIsolation = this.defaultTransactionIsolation;
        to.defaultCatalog = this.defaultCatalog;
        to.name = this.name;
        to.username = this.username;
        to.password = this.password;
        to.jdbcUrl = this.jdbcUrl;
        to.driverClass = this.driverClass;
        to.connectProperties = new Properties();
        to.connectProperties.putAll(this.connectProperties);
        to.passwordCallback = this.passwordCallback;
        to.userCallback = this.userCallback;
        to.initialSize = this.initialSize;
        to.maxActive = this.maxActive;
        to.minIdle = this.minIdle;
        to.maxIdle = this.maxIdle;
        to.maxWait = this.maxWait;
        to.validationQuery = this.validationQuery;
        to.validationQueryTimeout = this.validationQueryTimeout;
        to.testOnBorrow = this.testOnBorrow;
        to.testOnReturn = this.testOnReturn;
        to.testWhileIdle = this.testWhileIdle;
        to.poolPreparedStatements = this.poolPreparedStatements;
        to.sharePreparedStatements = this.sharePreparedStatements;
        to.maxPoolPreparedStatementPerConnectionSize = this.maxPoolPreparedStatementPerConnectionSize;
        to.logWriter = this.logWriter;
        if (this.filters != null) {
            to.filters = new ArrayList<>(this.filters);
        }
        to.exceptionSorter = this.exceptionSorter;
        to.driver = this.driver;
        to.queryTimeout = this.queryTimeout;
        to.transactionQueryTimeout = this.transactionQueryTimeout;
        to.accessToUnderlyingConnectionAllowed = this.accessToUnderlyingConnectionAllowed;
        to.timeBetweenEvictionRunsMillis = this.timeBetweenEvictionRunsMillis;
        to.numTestsPerEvictionRun = this.numTestsPerEvictionRun;
        to.minEvictableIdleTimeMillis = this.minEvictableIdleTimeMillis;
        to.removeAbandoned = this.removeAbandoned;
        to.removeAbandonedTimeoutMillis = this.removeAbandonedTimeoutMillis;
        to.logAbandoned = this.logAbandoned;
        to.maxOpenPreparedStatements = this.maxOpenPreparedStatements;
        if (connectionInitSqls != null) {
            to.connectionInitSqls = new ArrayList<String>(this.connectionInitSqls);
        }
        to.dbTypeName = this.dbTypeName;
        to.timeBetweenConnectErrorMillis = this.timeBetweenConnectErrorMillis;
        to.validConnectionChecker = this.validConnectionChecker;
        to.connectionErrorRetryAttempts = this.connectionErrorRetryAttempts;
        to.breakAfterAcquireFailure = this.breakAfterAcquireFailure;
        to.transactionThresholdMillis = this.transactionThresholdMillis;
        to.dupCloseLogEnable = this.dupCloseLogEnable;
        to.isOracle = this.isOracle;
        to.useOracleImplicitCache = this.useOracleImplicitCache;
        to.asyncCloseConnectionEnable = this.asyncCloseConnectionEnable;
        to.createScheduler = this.createScheduler;
        to.destroyScheduler = this.destroyScheduler;
        to.socketTimeout = this.socketTimeout;
        to.connectTimeout = this.connectTimeout;
        to.socketTimeoutStr = this.socketTimeoutStr;
        to.connectTimeoutStr = this.connectTimeoutStr;
    }

    /**
     * @param realConnection
     * @return true if new connection has been requested during the execution.
     */
    public abstract boolean discardConnection(Connection realConnection);

    /** 复用同名重载，实际传入 holder.getConnection()。 */
    public boolean discardConnection(DruidConnectionHolder holder) {
        return discardConnection(holder.getConnection());
    }

    public boolean isAsyncCloseConnectionEnable() {
        if (isRemoveAbandoned()) {
            return true;
        }
        return asyncCloseConnectionEnable;
    }

    /** 更新 asyncCloseConnectionEnable 开关，后续读取使用当前字段 asyncCloseConnectionEnable。 */
    public void setAsyncCloseConnectionEnable(boolean asyncCloseConnectionEnable) {
        this.asyncCloseConnectionEnable = asyncCloseConnectionEnable;
    }

    /** 向调用方提供当前对象持有的 ScheduledExecutorService，底层引用保存在 createScheduler。 */
    public ScheduledExecutorService getCreateScheduler() {
        return createScheduler;
    }

    public void setCreateScheduler(ScheduledExecutorService createScheduler) {
        if (isInited()) {
            throw new DruidRuntimeException("dataSource inited.");
        }
        this.createScheduler = createScheduler;
    }

    /** 向调用方提供当前对象持有的 ScheduledExecutorService，底层引用保存在 destroyScheduler。 */
    public ScheduledExecutorService getDestroyScheduler() {
        return destroyScheduler;
    }

    public void setDestroyScheduler(ScheduledExecutorService destroyScheduler) {
        if (isInited()) {
            throw new DruidRuntimeException("dataSource inited.");
        }
        this.destroyScheduler = destroyScheduler;
    }

    /** 读取 DruidAbstractDataSource 上保存的 inited 标志。 */
    public boolean isInited() {
        return this.inited;
    }

    /** 读取 maxCreateTaskCount 计数，结果来自当前对象的 maxCreateTaskCount 字段。 */
    public int getMaxCreateTaskCount() {
        return maxCreateTaskCount;
    }

    public void setMaxCreateTaskCount(int maxCreateTaskCount) {
        if (maxCreateTaskCount < 1) {
            throw new IllegalArgumentException();
        }

        this.maxCreateTaskCount = maxCreateTaskCount;
    }

    /** 读取 DruidAbstractDataSource 上保存的 failFast 标志。 */
    public boolean isFailFast() {
        return failFast;
    }

    /** 将 failFast 标志写入当前 DruidAbstractDataSource 实例。 */
    public void setFailFast(boolean failFast) {
        this.failFast = failFast;
    }

    public int getOnFatalErrorMaxActive() {
        return onFatalErrorMaxActive;
    }

    /** 将 onFatalErrorMaxActive 数值写入当前 DruidAbstractDataSource 实例。 */
    public void setOnFatalErrorMaxActive(int onFatalErrorMaxActive) {
        this.onFatalErrorMaxActive = onFatalErrorMaxActive;
    }

    /** 读取 DruidAbstractDataSource 上保存的 onFatalError 标志。 */
    public boolean isOnFatalError() {
        return onFatalError;
    }

    /**
     * 读取 DruidAbstractDataSource 上保存的 initExceptionThrow 标志。
     *
     * @since 1.1.11
     */
    public boolean isInitExceptionThrow() {
        return initExceptionThrow;
    }

    /**
     * 将 initExceptionThrow 标志写入当前 DruidAbstractDataSource 实例。
     *
     * @since 1.1.11
     */
    public void setInitExceptionThrow(boolean initExceptionThrow) {
        this.initExceptionThrow = initExceptionThrow;
    }

    public static class PhysicalConnectionInfo {
        private Connection connection;
        private long connectStartNanos;
        private long connectedNanos;
        private long initedNanos;
        private long validatedNanos;
        private Map<String, Object> vairiables;
        private Map<String, Object> globalVairiables;

        long createTaskId;

        /** 把当前参数转换为同类完整构造入口需要的形式。 */
        public PhysicalConnectionInfo(
                Connection connection,
                long connectStartNanos,
                long connectedNanos,
                long initedNanos,
                long validatedNanos
        ) {
            this(connection, connectStartNanos, connectedNanos, initedNanos, validatedNanos, null, null);
        }

        /** 初始化 PhysicalConnectionInfo，保存连接对象、connectStartNanos 纳秒值、connectedNanos 纳秒值等。 */
        public PhysicalConnectionInfo(
                Connection connection,
                long connectStartNanos,
                long connectedNanos,
                long initedNanos,
                long validatedNanos,
                Map<String, Object> vairiables,
                Map<String, Object> globalVairiables
        ) {
            this.connection = connection;

            this.connectStartNanos = connectStartNanos;
            this.connectedNanos = connectedNanos;
            this.initedNanos = initedNanos;
            this.validatedNanos = validatedNanos;
            this.vairiables = vairiables;
            this.globalVairiables = globalVairiables;
        }

        /** 读取连接对象，结果来自当前对象的 connection 字段。 */
        public Connection getPhysicalConnection() {
            return connection;
        }

        /** 读取 connectStartNanos 纳秒值，结果来自当前对象的 connectStartNanos 字段。 */
        public long getConnectStartNanos() {
            return connectStartNanos;
        }

        /** 读取 connectedNanos 纳秒值，结果来自当前对象的 connectedNanos 字段。 */
        public long getConnectedNanos() {
            return connectedNanos;
        }

        /** 读取 initedNanos 纳秒值，结果来自当前对象的 initedNanos 字段。 */
        public long getInitedNanos() {
            return initedNanos;
        }

        /** 读取 validatedNanos 纳秒值，结果来自当前对象的 validatedNanos 字段。 */
        public long getValidatedNanos() {
            return validatedNanos;
        }

        public long getConnectNanoSpan() {
            return connectedNanos - connectStartNanos;
        }

        /** 返回对象持有的 vairiables 映射，调用方取得的是同一个容器引用。 */
        public Map<String, Object> getVairiables() {
            return vairiables;
        }

        /** 返回对象持有的 globalVairiables 映射，调用方取得的是同一个容器引用。 */
        public Map<String, Object> getGlobalVairiables() {
            return globalVairiables;
        }
    }

    class SynchronousExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            try {
                command.run();
            } catch (AbstractMethodError error) {
                netTimeoutError = true;
            } catch (Exception ignored) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("failed to execute command " + command);
                }
            }
        }
    }
}

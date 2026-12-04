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
package com.alibaba.druid.pool.ha;

import com.alibaba.druid.filter.Filter;
import com.alibaba.druid.pool.DruidAbstractDataSource;
import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.WrapperAdapter;
import com.alibaba.druid.pool.ha.node.FileNodeListener;
import com.alibaba.druid.pool.ha.node.NodeListener;
import com.alibaba.druid.pool.ha.node.PoolUpdater;
import com.alibaba.druid.pool.ha.selector.DataSourceSelector;
import com.alibaba.druid.pool.ha.selector.DataSourceSelectorEnum;
import com.alibaba.druid.pool.ha.selector.DataSourceSelectorFactory;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;

import javax.sql.DataSource;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Logger;

/**
 * 在多数据源选择流程中提供 HighAvailableDataSource。它维护 driverClassName、connectProperties、connectionProperties 等。
 *
 * DataSource class which contains multiple DataSource objects.
 *
 * @author DigitalSonic
 */
public class HighAvailableDataSource extends WrapperAdapter implements DataSource {
    private static final Log LOG = LogFactory.getLog(HighAvailableDataSource.class);
    private static final String DEFAULT_DATA_SOURCE_FILE = "ha-datasource.properties";

    // Properties copied from DruidAbstractDataSource BEGIN
    private String driverClassName;
    private Properties connectProperties = new Properties();
    private String connectionProperties;

    private int initialSize = DruidAbstractDataSource.DEFAULT_INITIAL_SIZE;
    private int maxActive = DruidAbstractDataSource.DEFAULT_MAX_ACTIVE_SIZE;
    private int minIdle = DruidAbstractDataSource.DEFAULT_MIN_IDLE;
    private long maxWait = DruidAbstractDataSource.DEFAULT_MAX_WAIT;

    private String validationQuery = DruidAbstractDataSource.DEFAULT_VALIDATION_QUERY;
    private int validationQueryTimeout = -1;
    private boolean testOnBorrow = DruidAbstractDataSource.DEFAULT_TEST_ON_BORROW;
    private boolean testOnReturn = DruidAbstractDataSource.DEFAULT_TEST_ON_RETURN;
    private boolean testWhileIdle = DruidAbstractDataSource.DEFAULT_WHILE_IDLE;

    private boolean poolPreparedStatements;
    private boolean sharePreparedStatements;
    private int maxPoolPreparedStatementPerConnectionSize = 10;

    private int queryTimeout;
    private int transactionQueryTimeout;

    private long timeBetweenEvictionRunsMillis = DruidAbstractDataSource.DEFAULT_TIME_BETWEEN_EVICTION_RUNS_MILLIS;
    private long minEvictableIdleTimeMillis = DruidAbstractDataSource.DEFAULT_MIN_EVICTABLE_IDLE_TIME_MILLIS;
    private long maxEvictableIdleTimeMillis = DruidAbstractDataSource.DEFAULT_MAX_EVICTABLE_IDLE_TIME_MILLIS;
    private long phyTimeoutMillis = DruidAbstractDataSource.DEFAULT_PHY_TIMEOUT_MILLIS;
    private long timeBetweenConnectErrorMillis = DruidAbstractDataSource.DEFAULT_TIME_BETWEEN_CONNECT_ERROR_MILLIS;

    private boolean removeAbandoned;
    private long removeAbandonedTimeoutMillis = 300 * 1000;
    private boolean logAbandoned;

    private String filters;
    private List<Filter> proxyFilters = new CopyOnWriteArrayList<Filter>();
    private PrintWriter logWriter = new PrintWriter(System.out);
    // Properties copied from DruidAbstractDataSource END

    private Map<String, DataSource> dataSourceMap = new ConcurrentHashMap<String, DataSource>();
    private Set<String> blacklist = new CopyOnWriteArraySet<String>();
    private DataSourceSelector selector;
    private String dataSourceFile = DEFAULT_DATA_SOURCE_FILE;
    private String propertyPrefix = "";
    private int poolPurgeIntervalSeconds = PoolUpdater.DEFAULT_INTERVAL;
    private boolean allowEmptyPoolWhenUpdate;

    private volatile boolean inited;

    private PoolUpdater poolUpdater = new PoolUpdater(this);
    private NodeListener nodeListener;

    public void init() {
        if (inited) {
            return;
        }
        synchronized (this) {
            if (inited) {
                return;
            }
            if (dataSourceMap == null || dataSourceMap.isEmpty()) {
                poolUpdater.setIntervalSeconds(poolPurgeIntervalSeconds);
                poolUpdater.setAllowEmptyPool(allowEmptyPoolWhenUpdate);
                poolUpdater.init();
                createNodeMap();
            }
            if (selector == null) {
                setSelector(DataSourceSelectorEnum.RANDOM.getName());
            }
            if (dataSourceMap == null || dataSourceMap.isEmpty()) {
                LOG.warn("There is NO DataSource available!!! Please check your configuration.");
            }
            inited = true;
        }
    }

    public void close() {
        destroy();
    }

    /** 本类 close 会调用此方法，处理其中的 destroy 步骤。 */
    public void destroy() {
        if (nodeListener != null) {
            nodeListener.destroy();
        }
        if (poolUpdater != null) {
            poolUpdater.destroy();
        }
        if (selector != null) {
            selector.destroy();
        }
        if (dataSourceMap == null || dataSourceMap.isEmpty()) {
            return;
        }
        for (DataSource dataSource : dataSourceMap.values()) {
            if (dataSource instanceof DruidDataSource) {
                ((DruidDataSource) dataSource).close();
            }
        }
    }

    /** 由 selector.setTarget 完成当前操作。 */
    public void setTargetDataSource(String targetName) {
        selector.setTarget(targetName);
    }

    /** 处理 getConnection 时通过 getConnection 与关联对象交互。 */
    @Override
    public Connection getConnection() throws SQLException {
        init();
        DataSource dataSource = selector.get();
        if (dataSource == null) {
            LOG.warn("Can NOT obtain DataSource, return null.");
            return null;
        }
        return dataSource.getConnection();
    }

    public String getDataSourceFile() {
        return dataSourceFile;
    }

    /** 将 dataSourceFile 文本写入当前 HighAvailableDataSource 实例。 */
    public void setDataSourceFile(String dataSourceFile) {
        this.dataSourceFile = dataSourceFile;
    }

    public String getPropertyPrefix() {
        return propertyPrefix;
    }

    /** 将 propertyPrefix 文本写入当前 HighAvailableDataSource 实例。 */
    public void setPropertyPrefix(String propertyPrefix) {
        this.propertyPrefix = propertyPrefix;
    }

    public void setDataSourceMap(Map<String, DataSource> dataSourceMap) {
        if (dataSourceMap != null) {
            this.dataSourceMap = dataSourceMap;
        }
    }

    /** 返回对象持有的 dataSourceMap 映射，调用方取得的是同一个容器引用。 */
    public Map<String, DataSource> getDataSourceMap() {
        return dataSourceMap;
    }

    public Map<String, DataSource> getAvailableDataSourceMap() {
        Map<String, DataSource> map = new ConcurrentHashMap<String, DataSource>(this.dataSourceMap);
        for (String n : blacklist) {
            map.remove(n);
        }
        return map;
    }

    public void addBlackList(String name) {
        if (dataSourceMap.containsKey(name)) {
            blacklist.add(name);
        } else {
            LOG.info("Key " + name + " is NOT existed, ignore it.");
        }
    }

    /** 通过 blacklist.remove 更新内部集合，本次使用 name。 */
    public void removeBlackList(String name) {
        blacklist.remove(name);
    }

    /** 由 blacklist.contains 完成返回值计算。 */
    public boolean isInBlackList(String name) {
        return blacklist.contains(name);
    }

    /** 本类 init 会调用此方法，处理其中的 setSelector 步骤。 */
    public void setSelector(String name) {
        DataSourceSelector selector = DataSourceSelectorFactory.getSelector(name, this);
        if (selector != null) {
            selector.init();
            setDataSourceSelector(selector);
        }
    }

    public String getSelector() {
        return selector == null ? null : selector.getName();
    }

    /** 此实现没有提供该操作，调用 getConnection 会抛出 UnsupportedOperationException。 */
    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        throw new UnsupportedOperationException("Not supported by HighAvailableDataSource.");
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

    /** 此实现没有提供该操作，调用 getParentLogger 会抛出 SQLFeatureNotSupportedException。 */
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }

    public void setConnectionProperties(String connectionProperties) {
        this.connectionProperties = connectionProperties;

        // COPIED FROM DruidAbstractDataSource.setConnectionProperties()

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

    /** 本类 setConnectionProperties 会调用此方法，处理其中的 setConnectProperties 步骤。 */
    public void setConnectProperties(Properties connectProperties) {
        if (connectProperties == null) {
            connectProperties = new Properties();
        }

        if (this.connectProperties != null) {
            this.connectProperties.putAll(connectProperties);
        } else {
            this.connectProperties = connectProperties;
        }
    }

    /** 本类 init 会调用此方法，处理其中的 createNodeMap 步骤。 */
    private void createNodeMap() {
        if (nodeListener == null) {
            // Compatible with the old version.
            // Create a FileNodeListener to watch the dataSourceFile.
            FileNodeListener listener = new FileNodeListener();
            listener.setFile(dataSourceFile);
            listener.setPrefix(propertyPrefix);
            nodeListener = listener;
        }
        nodeListener.setObserver(poolUpdater);
        nodeListener.init();
        nodeListener.update(); // Do update in the current Thread at the startup
    }

    /** 读取 HighAvailableDataSource 上保存的 allowEmptyPoolWhenUpdate 标志。 */
    public boolean isAllowEmptyPoolWhenUpdate() {
        return allowEmptyPoolWhenUpdate;
    }

    /** 将 allowEmptyPoolWhenUpdate 标志写入当前 HighAvailableDataSource 实例。 */
    public void setAllowEmptyPoolWhenUpdate(boolean allowEmptyPoolWhenUpdate) {
        this.allowEmptyPoolWhenUpdate = allowEmptyPoolWhenUpdate;
    }

    // Getters & Setters

    public int getPoolPurgeIntervalSeconds() {
        return poolPurgeIntervalSeconds;
    }

    /** 将 poolPurgeIntervalSeconds 数值写入当前 HighAvailableDataSource 实例。 */
    public void setPoolPurgeIntervalSeconds(int poolPurgeIntervalSeconds) {
        this.poolPurgeIntervalSeconds = poolPurgeIntervalSeconds;
    }

    /** 向调用方提供当前对象持有的 NodeListener，底层引用保存在 nodeListener。 */
    public NodeListener getNodeListener() {
        return nodeListener;
    }

    /** 用传入的 NodeListener 替换当前 NodeListener 属性引用。 */
    public void setNodeListener(NodeListener nodeListener) {
        this.nodeListener = nodeListener;
    }

    /** 读取保存在 this.selector 的 DataSourceSelector 值。 */
    public DataSourceSelector getDataSourceSelector() {
        return this.selector;
    }

    /** 用传入的 DataSourceSelector 替换当前 DataSourceSelector 属性引用。 */
    public void setDataSourceSelector(DataSourceSelector dataSourceSelector) {
        this.selector = dataSourceSelector;
    }

    /** 向调用方提供当前对象持有的 PrintWriter，底层引用保存在 logWriter。 */
    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return logWriter;
    }

    /** 用传入的 PrintWriter 替换当前 LogWriter 属性引用。 */
    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        this.logWriter = out;
    }

    /** 读取 HighAvailableDataSource 保存的 driverClassName 字符串。 */
    public String getDriverClassName() {
        return driverClassName;
    }

    /** 将 driverClassName 文本写入当前 HighAvailableDataSource 实例。 */
    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }

    /** 向调用方提供当前对象持有的 Properties，底层引用保存在 connectProperties。 */
    public Properties getConnectProperties() {
        return connectProperties;
    }

    /** 读取初始连接数，结果来自当前对象的 initialSize 字段。 */
    public int getInitialSize() {
        return initialSize;
    }

    /** 更新初始连接数，后续读取使用当前字段 initialSize。 */
    public void setInitialSize(int initialSize) {
        this.initialSize = initialSize;
    }

    /** 读取池容量上限，结果来自当前对象的 maxActive 字段。 */
    public int getMaxActive() {
        return maxActive;
    }

    /** 更新池容量上限，后续读取使用当前字段 maxActive。 */
    public void setMaxActive(int maxActive) {
        this.maxActive = maxActive;
    }

    /** 读取最小空闲目标，结果来自当前对象的 minIdle 字段。 */
    public int getMinIdle() {
        return minIdle;
    }

    /** 更新最小空闲目标，后续读取使用当前字段 minIdle。 */
    public void setMinIdle(int minIdle) {
        this.minIdle = minIdle;
    }

    /** 读取借连接等待预算（毫秒），结果来自当前对象的 maxWait 字段。 */
    public long getMaxWait() {
        return maxWait;
    }

    /** 更新借连接等待预算（毫秒），后续读取使用当前字段 maxWait。 */
    public void setMaxWait(long maxWait) {
        this.maxWait = maxWait;
    }

    public String getValidationQuery() {
        return validationQuery;
    }

    /** 将 validationQuery 文本写入当前 HighAvailableDataSource 实例。 */
    public void setValidationQuery(String validationQuery) {
        this.validationQuery = validationQuery;
    }

    /** 读取 validationQueryTimeout 超时设置，结果来自当前对象的 validationQueryTimeout 字段。 */
    public int getValidationQueryTimeout() {
        return validationQueryTimeout;
    }

    /** 更新 validationQueryTimeout 超时设置，后续读取使用当前字段 validationQueryTimeout。 */
    public void setValidationQueryTimeout(int validationQueryTimeout) {
        this.validationQueryTimeout = validationQueryTimeout;
    }

    /** 读取 HighAvailableDataSource 上保存的 testOnBorrow 标志。 */
    public boolean isTestOnBorrow() {
        return testOnBorrow;
    }

    /** 将 testOnBorrow 标志写入当前 HighAvailableDataSource 实例。 */
    public void setTestOnBorrow(boolean testOnBorrow) {
        this.testOnBorrow = testOnBorrow;
    }

    /** 读取 HighAvailableDataSource 上保存的 testOnReturn 标志。 */
    public boolean isTestOnReturn() {
        return testOnReturn;
    }

    /** 将 testOnReturn 标志写入当前 HighAvailableDataSource 实例。 */
    public void setTestOnReturn(boolean testOnReturn) {
        this.testOnReturn = testOnReturn;
    }

    /** 读取 HighAvailableDataSource 上保存的 testWhileIdle 标志。 */
    public boolean isTestWhileIdle() {
        return testWhileIdle;
    }

    /** 将 testWhileIdle 标志写入当前 HighAvailableDataSource 实例。 */
    public void setTestWhileIdle(boolean testWhileIdle) {
        this.testWhileIdle = testWhileIdle;
    }

    /** 读取 HighAvailableDataSource 上保存的 poolPreparedStatements 标志。 */
    public boolean isPoolPreparedStatements() {
        return poolPreparedStatements;
    }

    /** 将 poolPreparedStatements 标志写入当前 HighAvailableDataSource 实例。 */
    public void setPoolPreparedStatements(boolean poolPreparedStatements) {
        this.poolPreparedStatements = poolPreparedStatements;
    }

    /** 读取 HighAvailableDataSource 上保存的 sharePreparedStatements 标志。 */
    public boolean isSharePreparedStatements() {
        return sharePreparedStatements;
    }

    /** 将 sharePreparedStatements 标志写入当前 HighAvailableDataSource 实例。 */
    public void setSharePreparedStatements(boolean sharePreparedStatements) {
        this.sharePreparedStatements = sharePreparedStatements;
    }

    /** 读取 HighAvailableDataSource 保存的 maxPoolPreparedStatementPerConnectionSize 数值。 */
    public int getMaxPoolPreparedStatementPerConnectionSize() {
        return maxPoolPreparedStatementPerConnectionSize;
    }

    /** 将 maxPoolPreparedStatementPerConnectionSize 数值写入当前 HighAvailableDataSource 实例。 */
    public void setMaxPoolPreparedStatementPerConnectionSize(int maxPoolPreparedStatementPerConnectionSize) {
        this.maxPoolPreparedStatementPerConnectionSize = maxPoolPreparedStatementPerConnectionSize;
    }

    /** 读取 queryTimeout 超时设置，结果来自当前对象的 queryTimeout 字段。 */
    public int getQueryTimeout() {
        return queryTimeout;
    }

    /** 更新 queryTimeout 超时设置，后续读取使用当前字段 queryTimeout。 */
    public void setQueryTimeout(int queryTimeout) {
        this.queryTimeout = queryTimeout;
    }

    /** 读取 transactionQueryTimeout 超时设置，结果来自当前对象的 transactionQueryTimeout 字段。 */
    public int getTransactionQueryTimeout() {
        return transactionQueryTimeout;
    }

    /** 更新 transactionQueryTimeout 超时设置，后续读取使用当前字段 transactionQueryTimeout。 */
    public void setTransactionQueryTimeout(int transactionQueryTimeout) {
        this.transactionQueryTimeout = transactionQueryTimeout;
    }

    /** 读取 timeBetweenEvictionRunsMillis 毫秒值，结果来自当前对象的 timeBetweenEvictionRunsMillis 字段。 */
    public long getTimeBetweenEvictionRunsMillis() {
        return timeBetweenEvictionRunsMillis;
    }

    /** 更新 timeBetweenEvictionRunsMillis 毫秒值，后续读取使用当前字段 timeBetweenEvictionRunsMillis。 */
    public void setTimeBetweenEvictionRunsMillis(long timeBetweenEvictionRunsMillis) {
        this.timeBetweenEvictionRunsMillis = timeBetweenEvictionRunsMillis;
    }

    /** 读取 minEvictableIdleTimeMillis 时间（毫秒），结果来自当前对象的 minEvictableIdleTimeMillis 字段。 */
    public long getMinEvictableIdleTimeMillis() {
        return minEvictableIdleTimeMillis;
    }

    /** 更新 minEvictableIdleTimeMillis 时间（毫秒），后续读取使用当前字段 minEvictableIdleTimeMillis。 */
    public void setMinEvictableIdleTimeMillis(long minEvictableIdleTimeMillis) {
        this.minEvictableIdleTimeMillis = minEvictableIdleTimeMillis;
    }

    /** 读取 maxEvictableIdleTimeMillis 时间（毫秒），结果来自当前对象的 maxEvictableIdleTimeMillis 字段。 */
    public long getMaxEvictableIdleTimeMillis() {
        return maxEvictableIdleTimeMillis;
    }

    /** 更新 maxEvictableIdleTimeMillis 时间（毫秒），后续读取使用当前字段 maxEvictableIdleTimeMillis。 */
    public void setMaxEvictableIdleTimeMillis(long maxEvictableIdleTimeMillis) {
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

    /** 读取 timeBetweenConnectErrorMillis 毫秒值，结果来自当前对象的 timeBetweenConnectErrorMillis 字段。 */
    public long getTimeBetweenConnectErrorMillis() {
        return timeBetweenConnectErrorMillis;
    }

    /** 更新 timeBetweenConnectErrorMillis 毫秒值，后续读取使用当前字段 timeBetweenConnectErrorMillis。 */
    public void setTimeBetweenConnectErrorMillis(long timeBetweenConnectErrorMillis) {
        this.timeBetweenConnectErrorMillis = timeBetweenConnectErrorMillis;
    }

    /** 读取 HighAvailableDataSource 上保存的 removeAbandoned 标志。 */
    public boolean isRemoveAbandoned() {
        return removeAbandoned;
    }

    /** 将 removeAbandoned 标志写入当前 HighAvailableDataSource 实例。 */
    public void setRemoveAbandoned(boolean removeAbandoned) {
        this.removeAbandoned = removeAbandoned;
    }

    /** 读取 removeAbandonedTimeoutMillis 毫秒值，结果来自当前对象的 removeAbandonedTimeoutMillis 字段。 */
    public long getRemoveAbandonedTimeoutMillis() {
        return removeAbandonedTimeoutMillis;
    }

    /** 更新 removeAbandonedTimeoutMillis 毫秒值，后续读取使用当前字段 removeAbandonedTimeoutMillis。 */
    public void setRemoveAbandonedTimeoutMillis(long removeAbandonedTimeoutMillis) {
        this.removeAbandonedTimeoutMillis = removeAbandonedTimeoutMillis;
    }

    /** 读取 HighAvailableDataSource 上保存的 logAbandoned 标志。 */
    public boolean isLogAbandoned() {
        return logAbandoned;
    }

    /** 将 logAbandoned 标志写入当前 HighAvailableDataSource 实例。 */
    public void setLogAbandoned(boolean logAbandoned) {
        this.logAbandoned = logAbandoned;
    }

    public String getConnectionProperties() {
        return connectionProperties;
    }

    /** 读取过滤器列表，结果来自当前对象的 filters 字段。 */
    public String getFilters() {
        return filters;
    }

    /** 更新过滤器列表，后续读取使用当前字段 filters。 */
    public void setFilters(String filters) {
        this.filters = filters;
    }

    /** 返回对象持有的 proxyFilters 集合，调用方取得的是同一个容器引用。 */
    public List<Filter> getProxyFilters() {
        return proxyFilters;
    }

    /** 将 proxyFilters 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setProxyFilters(List<Filter> proxyFilters) {
        this.proxyFilters = proxyFilters;
    }
}

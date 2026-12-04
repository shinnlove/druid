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

import javax.sql.DataSource;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

public class DruidDataSourceC3P0Adapter implements DataSource, DruidDataSourceC3P0AdapterMBean {
    private DruidDataSource dataSource;

    /** 处理 DruidDataSourceC3P0Adapter 时通过 setInitialSize、setTimeBetweenConnectErrorMillis 等与关联对象交互。 */
    public DruidDataSourceC3P0Adapter() {
        dataSource = new DruidDataSource();

        // setDefault
        dataSource.setInitialSize(3);
        acquireIncrement = 3;
        dataSource.setTimeBetweenConnectErrorMillis(1000);
        dataSource.setDefaultAutoCommit(true);
        dataSource.setLogAbandoned(false);
        dataSource.setMaxActive(15);
        dataSource.setMinIdle(3);
        dataSource.setTestOnReturn(false);
        dataSource.setTestOnBorrow(false);
    }

    /** 由 dataSource.getLogWriter 完成返回值计算。 */
    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return dataSource.getLogWriter();
    }

    /** 由 dataSource.setLogWriter 完成当前操作。 */
    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        dataSource.setLogWriter(out);
    }

    /** 由 dataSource.setLoginTimeout 完成当前操作。 */
    @Override
    public void setLoginTimeout(int seconds) throws SQLException {
        dataSource.setLoginTimeout(seconds);
    }

    /** 由 dataSource.getLoginTimeout 完成返回值计算。 */
    @Override
    public int getLoginTimeout() throws SQLException {
        return dataSource.getLoginTimeout();
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface == DruidDataSourceC3P0Adapter.class) {
            return (T) this;
        }

        return dataSource.unwrap(iface);
    }

    /** 检查当前对象或它包装的对象是否能以调用方要求的接口访问。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        if (iface == DruidDataSourceC3P0Adapter.class) {
            return true;
        }

        return dataSource.isWrapperFor(iface);
    }

    /** 由 dataSource.getConnection 完成返回值计算。 */
    @Override
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /** 由 dataSource.getConnection 完成返回值计算。 */
    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return dataSource.getConnection(username, password);
    }

    /** 由 dataSource.getDriverClassName 完成返回值计算。 */
    public String getDriverClass() {
        return dataSource.getDriverClassName();
    }

    /** 由 dataSource.setDriverClassName 完成当前操作。 */
    public void setDriverClass(String driverClass) {
        dataSource.setDriverClassName(driverClass);
    }

    /** 由 dataSource.getUrl 完成返回值计算。 */
    public String getJdbcUrl() {
        return dataSource.getUrl();
    }

    /** 由 dataSource.getDriver 完成返回值计算。 */
    public Driver getDriver() {
        return dataSource.getDriver();
    }

    /** 由 dataSource.setDriver 完成当前操作。 */
    public void setDriver(Driver driver) {
        dataSource.setDriver(driver);
    }

    /** 由 dataSource.setUrl 完成当前操作。 */
    public void setJdbcUrl(String jdbcUrl) {
        dataSource.setUrl(jdbcUrl);
    }

    /** 由 dataSource.getConnectProperties 完成返回值计算。 */
    public Properties getProperties() {
        return dataSource.getConnectProperties();
    }

    /** 由 dataSource.setConnectProperties 完成当前操作。 */
    public void setProperties(Properties properties) {
        dataSource.setConnectProperties(properties);
    }

    /** 由 dataSource.getUsername 完成返回值计算。 */
    public String getUser() {
        return dataSource.getUsername();
    }

    /** 由 dataSource.setUsername 完成当前操作。 */
    public void setUser(String user) {
        dataSource.setUsername(user);
    }

    /** 由 dataSource.getPassword 完成返回值计算。 */
    public String getPassword() {
        return dataSource.getPassword();
    }

    /** 由 dataSource.setPassword 完成当前操作。 */
    public void setPassword(String password) {
        dataSource.setPassword(password);
    }

    public int getCheckoutTimeout() {
        return (int) dataSource.getMaxWait();
    }

    /** 由 dataSource.setMaxWait 完成当前操作。 */
    public void setCheckoutTimeout(int checkoutTimeout) {
        dataSource.setMaxWait(checkoutTimeout);
    }

    /** 由 dataSource.isDefaultAutoCommit 完成返回值计算。 */
    public boolean isAutoCommitOnClose() {
        return dataSource.isDefaultAutoCommit();
    }

    /** 由 this.dataSource.setDefaultAutoCommit 完成当前操作。 */
    public void setAutoCommitOnClose(boolean autoCommitOnClose) {
        this.dataSource.setDefaultAutoCommit(autoCommitOnClose);
    }

    /** 从内部计时值换算 getIdleConnectionTestPeriod 所用单位，计算为 (int) (dataSource.getTimeBetweenEvictionRunsMillis() / 1000)。 */
    public int getIdleConnectionTestPeriod() {
        return (int) (dataSource.getTimeBetweenEvictionRunsMillis() / 1000);
    }

    /** 处理 setIdleConnectionTestPeriod 时通过 setTimeBetweenEvictionRunsMillis、setKeepAliveBetweenTimeMillis 与关联对象交互。 */
    public void setIdleConnectionTestPeriod(int idleConnectionTestPeriod) {
        long timeBetweenEvictionRunsMillis = ((long) idleConnectionTestPeriod) * 1000L;
        dataSource.setTimeBetweenEvictionRunsMillis(timeBetweenEvictionRunsMillis);
        dataSource.setKeepAliveBetweenTimeMillis(timeBetweenEvictionRunsMillis * 2);
    }

    /** 由 dataSource.getInitialSize 完成返回值计算。 */
    public int getInitialPoolSize() {
        return dataSource.getInitialSize();
    }

    /** 由 dataSource.setInitialSize 完成当前操作。 */
    public void setInitialPoolSize(int initialPoolSize) {
        dataSource.setInitialSize(initialPoolSize);
    }

    /** 从内部计时值换算 getMaxIdleTime 所用单位，计算为 (int) dataSource.getMinEvictableIdleTimeMillis() / 1000。 */
    public int getMaxIdleTime() {
        return (int) dataSource.getMinEvictableIdleTimeMillis() / 1000;
    }

    /** 由 dataSource.setMinEvictableIdleTimeMillis 完成当前操作。 */
    public void setMaxIdleTime(int maxIdleTime) {
        dataSource.setMinEvictableIdleTimeMillis(((long) maxIdleTime) * 1000L);
    }

    /** 由 dataSource.getMaxActive 完成返回值计算。 */
    public int getMaxPoolSize() {
        return dataSource.getMaxActive();
    }

    /** 由 dataSource.setMaxActive 完成当前操作。 */
    public void setMaxPoolSize(int maxPoolSize) {
        dataSource.setMaxActive(maxPoolSize);
    }

    /** 由 dataSource.getMinIdle 完成返回值计算。 */
    public int getMinPoolSize() {
        return dataSource.getMinIdle();
    }

    /** 由 dataSource.setMinIdle 完成当前操作。 */
    public void setMinPoolSize(int minPoolSize) {
        dataSource.setMinIdle(minPoolSize);
    }

    /** 由 dataSource.isTestOnBorrow 完成返回值计算。 */
    public boolean isTestConnectionOnCheckout() {
        return dataSource.isTestOnBorrow();
    }

    /** 由 dataSource.setTestOnBorrow 完成当前操作。 */
    public void setTestConnectionOnCheckout(boolean testConnectionOnCheckout) {
        dataSource.setTestOnBorrow(testConnectionOnCheckout);
    }

    /** 由 dataSource.isTestOnReturn 完成返回值计算。 */
    public boolean isTestConnectionOnCheckin() {
        return dataSource.isTestOnReturn();
    }

    /** 由 dataSource.setTestOnReturn 完成当前操作。 */
    public void setTestConnectionOnCheckin(boolean testConnectionOnCheckin) {
        dataSource.setTestOnReturn(testConnectionOnCheckin);
    }

    /** 由 dataSource.getValidationQuery 完成返回值计算。 */
    public String getPreferredTestQuery() {
        return dataSource.getValidationQuery();
    }

    /** 由 dataSource.setValidationQuery 完成当前操作。 */
    public void setPreferredTestQuery(String preferredTestQuery) {
        dataSource.setValidationQuery(preferredTestQuery);
    }

    /** 由 dataSource.setFilters 完成当前操作。 */
    public void setFilters(String filters) throws SQLException {
        dataSource.setFilters(filters);
    }

    /** 由 dataSource.getProxyFilters 完成返回值计算。 */
    public List<Filter> getProxyFilters() {
        return dataSource.getProxyFilters();
    }

    /** 由 dataSource.setProxyFilters 完成当前操作。 */
    public void setProxyFilters(List<Filter> filters) {
        dataSource.setProxyFilters(filters);
    }

    /** 由 dataSource.getName 完成返回值计算。 */
    public String getDataSourceName() {
        return dataSource.getName();
    }

    /** 由 dataSource.getActiveCount 完成返回值计算。 */
    public int getNumConnections() {
        return dataSource.getActiveCount() + dataSource.getPoolingCount();
    }

    /** 由 dataSource.getPoolingCount 完成返回值计算。 */
    public int getNumIdleConnections() {
        return dataSource.getPoolingCount();
    }

    /** 由 dataSource.getActiveCount 完成返回值计算。 */
    public int getNumBusyConnections() {
        return dataSource.getActiveCount();
    }

    public int getNumUnclosedOrphanedConnections() {
        return 0;
    }

    public int getNumConnectionsDefaultUser() {
        return getNumConnections();
    }

    public int getNumIdleConnectionsDefaultUser() {
        return getNumIdleConnections();
    }

    public int getNumBusyConnectionsDefaultUser() {
        return getNumBusyConnections();
    }

    /** 由 dataSource.getMaxPoolPreparedStatementPerConnectionSize 完成返回值计算。 */
    public int getMaxStatementsPerConnection() {
        return dataSource.getMaxPoolPreparedStatementPerConnectionSize();
    }

    /** 由 dataSource.setMaxPoolPreparedStatementPerConnectionSize 完成当前操作。 */
    public void setMaxStatementsPerConnection(int maxStatementsPerConnection) {
        dataSource.setMaxPoolPreparedStatementPerConnectionSize(maxStatementsPerConnection);
    }

    /** 由 dataSource.getMaxOpenPreparedStatements 完成返回值计算。 */
    public int getMaxStatements() {
        return dataSource.getMaxOpenPreparedStatements();
    }

    /** 由 dataSource.setMaxOpenPreparedStatements 完成当前操作。 */
    public void setMaxStatements(int maxStatements) {
        dataSource.setMaxOpenPreparedStatements(maxStatements);
    }

    /** 由 dataSource.getRemoveAbandonedTimeout 完成返回值计算。 */
    public int getUnreturnedConnectionTimeout() {
        return dataSource.getRemoveAbandonedTimeout();
    }

    /** 由 dataSource.setRemoveAbandonedTimeout 完成当前操作。 */
    public void setUnreturnedConnectionTimeout(int unreturnedConnectionTimeout) {
        dataSource.setRemoveAbandonedTimeout(unreturnedConnectionTimeout);
    }

    /** 由 dataSource.isLogAbandoned 完成返回值计算。 */
    public boolean isDebugUnreturnedConnectionStackTraces() {
        return dataSource.isLogAbandoned();
    }

    /** 由 dataSource.setLogAbandoned 完成当前操作。 */
    public void setDebugUnreturnedConnectionStackTraces(boolean debugUnreturnedConnectionStackTraces) {
        dataSource.setLogAbandoned(debugUnreturnedConnectionStackTraces);
    }

    /** 由 dataSource.getConnectionErrorRetryAttempts 完成返回值计算。 */
    public int getAcquireRetryAttempts() {
        return dataSource.getConnectionErrorRetryAttempts();
    }

    /** 由 dataSource.setConnectionErrorRetryAttempts 完成当前操作。 */
    public void setAcquireRetryAttempts(int acquireRetryAttempts) {
        dataSource.setConnectionErrorRetryAttempts(acquireRetryAttempts);
    }

    public int getAcquireRetryDelay() {
        return (int) dataSource.getTimeBetweenConnectErrorMillis();
    }

    /** 由 dataSource.setTimeBetweenConnectErrorMillis 完成当前操作。 */
    public void setAcquireRetryDelay(int acquireRetryDelay) {
        dataSource.setTimeBetweenConnectErrorMillis(acquireRetryDelay);
    }

    /** 由 dataSource.isBreakAfterAcquireFailure 完成返回值计算。 */
    public boolean isBreakAfterAcquireFailure() {
        return dataSource.isBreakAfterAcquireFailure();
    }

    /** 由 dataSource.setBreakAfterAcquireFailure 完成当前操作。 */
    public void setBreakAfterAcquireFailure(boolean breakAfterAcquireFailure) {
        dataSource.setBreakAfterAcquireFailure(breakAfterAcquireFailure);
    }

    // /////////////////

    /** 由 dataSource.isEnable 完成返回值计算。 */
    @Override
    public boolean isEnable() {
        return dataSource.isEnable();
    }

    /** 由 dataSource.shrink 完成当前操作。 */
    @Override
    public void shrink() {
        dataSource.shrink();
    }

    /** 由 dataSource.getWaitThreadCount 完成返回值计算。 */
    @Override
    public int getWaitThreadCount() {
        return dataSource.getWaitThreadCount();
    }

    /** 由 dataSource.getLockQueueLength 完成返回值计算。 */
    @Override
    public int getLockQueueLength() {
        return dataSource.getLockQueueLength();
    }

    /** 由 dataSource.close 完成当前操作。 */
    @Override
    public void close() {
        dataSource.close();
    }

    // ///////////////

    private String overrideDefaultUser;
    private String overrideDefaultPassword;
    private int propertyCycle;
    private boolean usesTraditionalReflectiveProxies;
    private String userOverridesAsString;
    private int maxAdministrativeTaskTime;
    private int maxIdleTimeExcessConnections;
    private int maxConnectionAge;
    private String connectionCustomizerClassName;
    private String factoryClassLocation;
    private int acquireIncrement = 1;

    private String connectionTesterClassName;
    private String automaticTestTable;

    /** 读取 DruidDataSourceC3P0Adapter 保存的 connectionTesterClassName 字符串。 */
    public String getConnectionTesterClassName() {
        return connectionTesterClassName;
    }

    /** 将 connectionTesterClassName 文本写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setConnectionTesterClassName(String connectionTesterClassName) {
        this.connectionTesterClassName = connectionTesterClassName;
    }

    public String getAutomaticTestTable() {
        return automaticTestTable;
    }

    /** 将 automaticTestTable 文本写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setAutomaticTestTable(String automaticTestTable) {
        this.automaticTestTable = automaticTestTable;
    }

    private boolean forceIgnoreUnresolvedTransactions;

    /** 读取 DruidDataSourceC3P0Adapter 上保存的 forceIgnoreUnresolvedTransactions 标志。 */
    public boolean isForceIgnoreUnresolvedTransactions() {
        return forceIgnoreUnresolvedTransactions;
    }

    /** 将 forceIgnoreUnresolvedTransactions 标志写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setForceIgnoreUnresolvedTransactions(boolean forceIgnoreUnresolvedTransactions) {
        this.forceIgnoreUnresolvedTransactions = forceIgnoreUnresolvedTransactions;
    }

    /** 读取 DruidDataSourceC3P0Adapter 上保存的 usesTraditionalReflectiveProxies 标志。 */
    public boolean isUsesTraditionalReflectiveProxies() {
        return usesTraditionalReflectiveProxies;
    }

    /** 将 usesTraditionalReflectiveProxies 标志写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setUsesTraditionalReflectiveProxies(boolean usesTraditionalReflectiveProxies) {
        this.usesTraditionalReflectiveProxies = usesTraditionalReflectiveProxies;
    }

    /** 读取 DruidDataSourceC3P0Adapter 保存的 userOverridesAsString 字符串。 */
    public String getUserOverridesAsString() {
        return userOverridesAsString;
    }

    /** 将 userOverridesAsString 文本写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setUserOverridesAsString(String userOverridesAsString) {
        this.userOverridesAsString = userOverridesAsString;
    }

    /** 读取 DruidDataSourceC3P0Adapter 保存的 maxAdministrativeTaskTime 数值。 */
    public int getMaxAdministrativeTaskTime() {
        return maxAdministrativeTaskTime;
    }

    /** 将 maxAdministrativeTaskTime 数值写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setMaxAdministrativeTaskTime(int maxAdministrativeTaskTime) {
        this.maxAdministrativeTaskTime = maxAdministrativeTaskTime;
    }

    /** 读取 DruidDataSourceC3P0Adapter 保存的 maxIdleTimeExcessConnections 数值。 */
    public int getMaxIdleTimeExcessConnections() {
        return maxIdleTimeExcessConnections;
    }

    /** 将 maxIdleTimeExcessConnections 数值写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setMaxIdleTimeExcessConnections(int maxIdleTimeExcessConnections) {
        this.maxIdleTimeExcessConnections = maxIdleTimeExcessConnections;
    }

    public int getMaxConnectionAge() {
        return maxConnectionAge;
    }

    /** 将 maxConnectionAge 数值写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setMaxConnectionAge(int maxConnectionAge) {
        this.maxConnectionAge = maxConnectionAge;
    }

    /** 读取 DruidDataSourceC3P0Adapter 保存的 connectionCustomizerClassName 字符串。 */
    public String getConnectionCustomizerClassName() {
        return connectionCustomizerClassName;
    }

    /** 将 connectionCustomizerClassName 文本写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setConnectionCustomizerClassName(String connectionCustomizerClassName) {
        this.connectionCustomizerClassName = connectionCustomizerClassName;
    }

    /** 读取 DruidDataSourceC3P0Adapter 保存的 factoryClassLocation 字符串。 */
    public String getFactoryClassLocation() {
        return factoryClassLocation;
    }

    /** 将 factoryClassLocation 文本写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setFactoryClassLocation(String factoryClassLocation) {
        this.factoryClassLocation = factoryClassLocation;
    }

    public int getAcquireIncrement() {
        return acquireIncrement;
    }

    /** 将 acquireIncrement 数值写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setAcquireIncrement(int acquireIncrement) {
        this.acquireIncrement = acquireIncrement;
    }

    public String getOverrideDefaultUser() {
        return overrideDefaultUser;
    }

    /** 将 overrideDefaultUser 文本写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setOverrideDefaultUser(String overrideDefaultUser) {
        this.overrideDefaultUser = overrideDefaultUser;
    }

    public String getOverrideDefaultPassword() {
        return overrideDefaultPassword;
    }

    /** 将 overrideDefaultPassword 文本写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setOverrideDefaultPassword(String overrideDefaultPassword) {
        this.overrideDefaultPassword = overrideDefaultPassword;
    }

    public int getPropertyCycle() {
        return propertyCycle;
    }

    /** 将 propertyCycle 数值写入当前 DruidDataSourceC3P0Adapter 实例。 */
    public void setPropertyCycle(int propertyCycle) {
        this.propertyCycle = propertyCycle;
    }

    /** 由 dataSource.getParentLogger 完成返回值计算。 */
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return dataSource.getParentLogger();
    }
}

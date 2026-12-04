package org.logicalcobwebs.proxool;

import com.alibaba.druid.pool.DruidDataSource;

import javax.naming.*;
import javax.naming.spi.ObjectFactory;
import javax.sql.DataSource;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.logging.Logger;

/** 向原连接池 API 的调用方提供 ProxoolDataSource 兼容入口。配置或状态保存在 druid、delegateProperties。 */
public class ProxoolDataSource implements DataSource, ObjectFactory {
    private DruidDataSource druid = new DruidDataSource();

    private Properties delegateProperties = new Properties();

    public ProxoolDataSource() {
    }

    public ProxoolDataSource(String alias) {
        druid.setName(alias);
    }

    /** 由 druid.getLogWriter 完成返回值计算。 */
    public PrintWriter getLogWriter() throws SQLException {
        return druid.getLogWriter();
    }

    /** 由 druid.setLogWriter 完成当前操作。 */
    public void setLogWriter(PrintWriter out) throws SQLException {
        druid.setLogWriter(out);
    }

    /** 由 druid.getLoginTimeout 完成返回值计算。 */
    public int getLoginTimeout() throws SQLException {
        return druid.getLoginTimeout();
    }

    /** 由 druid.setLoginTimeout 完成当前操作。 */
    public void setLoginTimeout(int seconds) throws SQLException {
        druid.setLoginTimeout(seconds);
    }

    /** 由 druid.getParentLogger 完成返回值计算。 */
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return druid.getParentLogger();
    }

    /** 由 druid.unwrap 完成返回值计算。 */
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return druid.unwrap(iface);
    }

    /** 由 druid.isWrapperFor 完成返回值计算。 */
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return druid.isWrapperFor(iface);
    }

    /** 按 Reference 等对象类型分派，相关处理可继续读 populatePropertiesFromReference。 */
    @SuppressWarnings("rawtypes")
    public Object getObjectInstance(Object refObject,
                                    Name name,
                                    Context context,
                                    Hashtable hashtable) throws Exception {
        if (!(refObject instanceof Reference)) {
            return null;
        }
        Reference reference = (Reference) refObject;
        populatePropertiesFromReference(reference);
        return this;
    }

    /** 由 druid.getConnection 完成返回值计算。 */
    public Connection getConnection() throws SQLException {
        return druid.getConnection();
    }

    /** 由 druid.getConnection 完成返回值计算。 */
    public Connection getConnection(String username, String password) throws SQLException {
        return druid.getConnection(username, password);
    }

    /** 由 druid.getName 完成返回值计算。 */
    public String getAlias() {
        return druid.getName();
    }

    /** 由 druid.setName 完成当前操作。 */
    public void setAlias(String alias) {
        druid.setName(alias);
    }

    /** 由 druid.getUrl 完成返回值计算。 */
    public String getDriverUrl() {
        return druid.getUrl();
    }

    /** 由 druid.setUrl 完成当前操作。 */
    public void setDriverUrl(String url) {
        druid.setUrl(url);
    }

    /** 由 druid.getDriverClassName 完成返回值计算。 */
    public String getDriver() {
        return druid.getDriverClassName();
    }

    /** 由 druid.setDriverClassName 完成当前操作。 */
    public void setDriver(String driver) {
        druid.setDriverClassName(driver);
    }

    /** 返回 Long.MAX_VALUE 这一固定标识。 */
    public long getMaximumConnectionLifetime() {
        return Long.MAX_VALUE;
    }

    @Deprecated
    public void setMaximumConnectionLifetime(int maximumConnectionLifetime) {
    }

    @Deprecated
    public int getPrototypeCount() {
        return 0;
    }

    @Deprecated
    public void setPrototypeCount(int prototypeCount) {
    }

    /** 由 druid.getMinIdle 完成返回值计算。 */
    public int getMinimumConnectionCount() {
        return druid.getMinIdle();
    }

    /** 由 druid.setMinIdle 完成当前操作。 */
    public void setMinimumConnectionCount(int minimumConnectionCount) {
        druid.setMinIdle(minimumConnectionCount);
    }

    /** 由 druid.getMaxActive 完成返回值计算。 */
    public int getMaximumConnectionCount() {
        return druid.getMaxActive();
    }

    /** 由 druid.setMaxActive 完成当前操作。 */
    public void setMaximumConnectionCount(int maximumConnectionCount) {
        druid.setMaxActive(maximumConnectionCount);
    }

    /** 由 druid.getTimeBetweenEvictionRunsMillis 完成返回值计算。 */
    public long getHouseKeepingSleepTime() {
        return druid.getTimeBetweenEvictionRunsMillis();
    }

    /** 由 druid.setTimeBetweenEvictionRunsMillis 完成当前操作。 */
    public void setHouseKeepingSleepTime(int houseKeepingSleepTime) {
        druid.setTimeBetweenEvictionRunsMillis(houseKeepingSleepTime);
    }

    public int getSimultaneousBuildThrottle() {
        return 0;
    }

    public void setSimultaneousBuildThrottle(int simultaneousBuildThrottle) {
    }

    public long getRecentlyStartedThreshold() {
        return 0;
    }

    public void setRecentlyStartedThreshold(int recentlyStartedThreshold) {
    }

    public long getOverloadWithoutRefusalLifetime() {
        return 0;
    }

    public void setOverloadWithoutRefusalLifetime(int overloadWithoutRefusalLifetime) {
    }

    /** 由 druid.getRemoveAbandonedTimeoutMillis 完成返回值计算。 */
    public long getMaximumActiveTime() {
        return druid.getRemoveAbandonedTimeoutMillis();
    }

    /** 由 druid.setRemoveAbandonedTimeoutMillis 完成当前操作。 */
    public void setMaximumActiveTime(long maximumActiveTime) {
        druid.setRemoveAbandonedTimeoutMillis(maximumActiveTime);
    }

    public boolean isVerbose() {
        return false;
    }

    @Deprecated
    public void setVerbose(boolean verbose) {
    }

    public boolean isTrace() {
        return false;
    }

    @Deprecated
    public void setTrace(boolean trace) {
    }

    public String getStatistics() {
        return "";
    }

    public void setStatistics(String statistics) {
    }

    public String getStatisticsLogLevel() {
        return "";
    }

    public void setStatisticsLogLevel(String statisticsLogLevel) {
    }

    public String getFatalSqlExceptionsAsString() {
        return null;
    }

    @Deprecated
    public void setFatalSqlExceptionsAsString(String fatalSqlExceptionsAsString) {
    }

    public String getFatalSqlExceptionWrapperClass() {
        return null;
    }

    public void setFatalSqlExceptionWrapperClass(String fatalSqlExceptionWrapperClass) {
    }

    /** 由 druid.getValidationQuery 完成返回值计算。 */
    public String getHouseKeepingTestSql() {
        return druid.getValidationQuery();
    }

    /** 由 druid.setValidationQuery 完成当前操作。 */
    public void setHouseKeepingTestSql(String houseKeepingTestSql) {
        druid.setValidationQuery(houseKeepingTestSql);
    }

    /** 由 druid.getUsername 完成返回值计算。 */
    public String getUser() {
        return druid.getUsername();
    }

    /** 由 druid.setUsername 完成当前操作。 */
    public void setUser(String user) {
        druid.setUsername(user);
    }

    /** 由 druid.getPassword 完成返回值计算。 */
    public String getPassword() {
        return druid.getPassword();
    }

    /** 由 druid.setPassword 完成当前操作。 */
    public void setPassword(String password) {
        druid.setPassword(password);
    }

    public boolean isJmx() {
        return true;
    }

    public void setJmx(boolean jmx) {
    }

    @Deprecated
    public String getJmxAgentId() {
        return "";
    }

    @Deprecated
    public void setJmxAgentId(String jmxAgentId) {
    }

    /** 由 druid.isTestOnBorrow 完成返回值计算。 */
    public boolean isTestBeforeUse() {
        return druid.isTestOnBorrow();
    }

    /** 由 druid.setTestOnBorrow 完成当前操作。 */
    public void setTestBeforeUse(boolean testBeforeUse) {
        druid.setTestOnBorrow(testBeforeUse);
    }

    /** 由 druid.isTestOnReturn 完成返回值计算。 */
    public boolean isTestAfterUse() {
        return druid.isTestOnReturn();
    }

    /** 由 druid.setTestOnReturn 完成当前操作。 */
    public void setTestAfterUse(boolean testAfterUse) {
        druid.setTestOnReturn(testAfterUse);
    }

    /** 本类 getObjectInstance 会调用此方法，处理其中的 populatePropertiesFromReference 步骤。 */
    private void populatePropertiesFromReference(Reference reference) {
        RefAddr property = reference.get(ProxoolConstants.ALIAS_PROPERTY);
        if (property != null) {
            setAlias(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.DRIVER_CLASS_PROPERTY);
        if (property != null) {
            setDriver(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.FATAL_SQL_EXCEPTION_WRAPPER_CLASS_PROPERTY);
        if (property != null) {
            setFatalSqlExceptionWrapperClass(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.HOUSE_KEEPING_SLEEP_TIME_PROPERTY);
        if (property != null) {
            setHouseKeepingSleepTime(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.HOUSE_KEEPING_TEST_SQL_PROPERTY);
        if (property != null) {
            setHouseKeepingTestSql(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.MAXIMUM_CONNECTION_COUNT_PROPERTY);
        if (property != null) {
            setMaximumConnectionCount(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.MAXIMUM_CONNECTION_LIFETIME_PROPERTY);
        if (property != null) {
            setMaximumConnectionLifetime(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.MAXIMUM_ACTIVE_TIME_PROPERTY);
        if (property != null) {
            setMaximumActiveTime(Long.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.MINIMUM_CONNECTION_COUNT_PROPERTY);
        if (property != null) {
            setMinimumConnectionCount(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.OVERLOAD_WITHOUT_REFUSAL_LIFETIME_PROPERTY);
        if (property != null) {
            setOverloadWithoutRefusalLifetime(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.PASSWORD_PROPERTY);
        if (property != null) {
            setPassword(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.PROTOTYPE_COUNT_PROPERTY);
        if (property != null) {
            setPrototypeCount(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.RECENTLY_STARTED_THRESHOLD_PROPERTY);
        if (property != null) {
            setRecentlyStartedThreshold(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.SIMULTANEOUS_BUILD_THROTTLE_PROPERTY);
        if (property != null) {
            setSimultaneousBuildThrottle(Integer.valueOf(property.getContent().toString()).intValue());
        }
        property = reference.get(ProxoolConstants.STATISTICS_PROPERTY);
        if (property != null) {
            setStatistics(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.STATISTICS_LOG_LEVEL_PROPERTY);
        if (property != null) {
            setStatisticsLogLevel(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.TRACE_PROPERTY);
        if (property != null) {
            setTrace("true".equalsIgnoreCase(property.getContent().toString()));
        }
        property = reference.get(ProxoolConstants.DRIVER_URL_PROPERTY);
        if (property != null) {
            setDriverUrl(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.USER_PROPERTY);
        if (property != null) {
            setUser(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.VERBOSE_PROPERTY);
        if (property != null) {
            setVerbose("true".equalsIgnoreCase(property.getContent().toString()));
        }
        property = reference.get(ProxoolConstants.JMX_PROPERTY);
        if (property != null) {
            setJmx("true".equalsIgnoreCase(property.getContent().toString()));
        }
        property = reference.get(ProxoolConstants.JMX_AGENT_PROPERTY);
        if (property != null) {
            setJmxAgentId(property.getContent().toString());
        }
        property = reference.get(ProxoolConstants.TEST_BEFORE_USE_PROPERTY);
        if (property != null) {
            setTestBeforeUse("true".equalsIgnoreCase(property.getContent().toString()));
        }
        property = reference.get(ProxoolConstants.TEST_AFTER_USE_PROPERTY);
        if (property != null) {
            setTestAfterUse("true".equalsIgnoreCase(property.getContent().toString()));
        }
        // Pick up any properties that we don't recognise
        Enumeration<?> e = reference.getAll();
        while (e.hasMoreElements()) {
            StringRefAddr stringRefAddr = (StringRefAddr) e.nextElement();
            String name = stringRefAddr.getType();
            String content = stringRefAddr.getContent().toString();
            if (name.indexOf(ProxoolConstants.PROPERTY_PREFIX) != 0) {
                delegateProperties.put(name, content);
            }
        }
    }

    public void setDelegateProperties(String properties) {
        StringTokenizer stOuter = new StringTokenizer(properties, ",");
        while (stOuter.hasMoreTokens()) {
            StringTokenizer stInner = new StringTokenizer(stOuter.nextToken(), "=");
            if (stInner.countTokens() == 1) {
                // Allow blank string to be a valid value
                delegateProperties.put(stInner.nextToken().trim(), "");
            } else if (stInner.countTokens() == 2) {
                delegateProperties.put(stInner.nextToken().trim(), stInner.nextToken().trim());
            } else {
                throw new IllegalArgumentException("Unexpected delegateProperties value: '" + properties
                        + "'. Expected 'name=value'");
            }
        }
    }
}

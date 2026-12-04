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
package com.alibaba.druid.mock;

import com.alibaba.druid.mock.handler.MockExecuteHandler;
import com.alibaba.druid.mock.handler.MySqlMockExecuteHandlerImpl;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;

import javax.management.MBeanServer;
import javax.management.ObjectName;

import java.lang.management.ManagementFactory;
import java.sql.*;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

/** 为测试或演示提供 MockDriver，使上层可以在可控的 JDBC 调用环境中运行。对象持有 prefix、mockPrefix、executeHandler 等。 */
public class MockDriver implements Driver, MockDriverMBean {
    private static Log LOG;

    public static final MockExecuteHandler DEFAULT_HANDLER = new MySqlMockExecuteHandlerImpl();

    private String prefix = "jdbc:fake:";
    private String mockPrefix = "jdbc:mock:";

    private MockExecuteHandler executeHandler = DEFAULT_HANDLER;

    public static final MockDriver instance = new MockDriver();

    private final AtomicLong connectCount = new AtomicLong();
    private final AtomicLong connectionCloseCount = new AtomicLong();

    private final AtomicLong connectionIdSeed = new AtomicLong(1000L);

    private final List<MockConnection> connections = new CopyOnWriteArrayList<MockConnection>();

    private long idleTimeCount = 1000 * 60 * 3;

    private boolean logExecuteQueryEnable = true;

    private static final String MBEAN_NAME = "com.alibaba.druid:type=MockDriver";

    static {
        registerDriver(instance);
    }

    /** 读取 logExecuteQueryEnable 开关，结果来自当前对象的 logExecuteQueryEnable 字段。 */
    public boolean isLogExecuteQueryEnable() {
        return logExecuteQueryEnable;
    }

    /** 本方法向 afterConnectionClose、registerDriver 等本类调用点返回 Log。 */
    private static Log getLog() {
        if (LOG == null) {
            LOG = LogFactory.getLog(MockDriver.class);
        }

        return LOG;
    }

    /** 更新 logExecuteQueryEnable 开关，后续读取使用当前字段 logExecuteQueryEnable。 */
    public void setLogExecuteQueryEnable(boolean logExecuteQueryEnable) {
        this.logExecuteQueryEnable = logExecuteQueryEnable;
    }

    /** 读取 idleTimeCount 计数，结果来自当前对象的 idleTimeCount 字段。 */
    public long getIdleTimeCount() {
        return idleTimeCount;
    }

    /** 更新 idleTimeCount 计数，后续读取使用当前字段 idleTimeCount。 */
    public void setIdleTimeCount(long idleTimeCount) {
        this.idleTimeCount = idleTimeCount;
    }

    /** 通过 connectionIdSeed 原子递增共享状态，供并发调用更新同一对象。 */
    public long generateConnectionId() {
        return connectionIdSeed.incrementAndGet();
    }

    public void closeAllConnections() throws SQLException {
        for (int i = 0, size = this.connections.size(); i < size; ++i) {
            Connection conn = this.connections.get(size - i - 1);
            conn.close();
        }
    }

    /** 由 this.connections.size 完成返回值计算。 */
    public int getConnectionsSize() {
        return this.connections.size();
    }

    /** 返回对象持有的 connections 集合，调用方取得的是同一个容器引用。 */
    public List<MockConnection> getConnections() {
        return connections;
    }

    /** 通过 connectionCloseCount 原子递增共享状态，供并发调用更新同一对象。 */
    protected void incrementConnectionCloseCount() {
        connectionCloseCount.incrementAndGet();
    }

    /** 由 connectionCloseCount.get 完成返回值计算。 */
    public long getConnectionCloseCount() {
        return connectionCloseCount.get();
    }

    /** 通过 connectionCloseCount 原子递增共享状态，供并发调用更新同一对象。 */
    protected void afterConnectionClose(MockConnection conn) {
        connectionCloseCount.incrementAndGet();

        connections.remove(conn);

        if (getLog().isDebugEnabled()) {
            getLog().debug("conn-" + conn.getId() + " close");
        }
    }

    public static boolean registerDriver(Driver driver) {
        try {
            DriverManager.registerDriver(driver);

            try {
                MBeanServer mbeanServer = ManagementFactory.getPlatformMBeanServer();

                ObjectName objectName = new ObjectName(MBEAN_NAME);
                if (!mbeanServer.isRegistered(objectName)) {
                    mbeanServer.registerMBean(instance, objectName);
                }
            } catch (Exception ex) {
                getLog().warn("register druid-driver mbean error", ex);
            }

            return true;
        } catch (Exception e) {
            getLog().error("registerDriver error", e);
        }

        return false;
    }

    /** 向调用方提供当前对象持有的 MockExecuteHandler，底层引用保存在 executeHandler。 */
    public MockExecuteHandler getExecuteHandler() {
        return executeHandler;
    }

    /** 用传入的 MockExecuteHandler 替换当前 ExecuteHandler 属性引用。 */
    public void setExecuteHandler(MockExecuteHandler executeHandler) {
        this.executeHandler = executeHandler;
    }

    @Override
    public Connection connect(String url, Properties info) throws SQLException {
        if (!acceptsURL(url)) {
            return null;
        }

        if (info != null) {
            Object val = info.get("connectSleep");
            if (val != null) {
                long millis = Long.parseLong(val.toString());
                try {
                    Thread.sleep(millis);
                } catch (InterruptedException e) {
                    // skip
                }
            }
        }

        MockConnection conn = createMockConnection(this, url, info);

        if (getLog().isDebugEnabled()) {
            getLog().debug("connect, url " + url + ", id " + conn.getId());
        }

        if (url == null) {
            connectCount.incrementAndGet();
            connections.add(conn);
            return conn;
        }

        if (url.startsWith(prefix)) {
            String catalog = url.substring(prefix.length());
            conn.setCatalog(catalog);

            connectCount.incrementAndGet();
            connections.add(conn);
            return conn;
        }

        if (url.startsWith(mockPrefix)) {
            String catalog = url.substring(mockPrefix.length());
            conn.setCatalog(catalog);

            connectCount.incrementAndGet();
            connections.add(conn);
            return conn;
        }

        return null;
    }

    /** 本方法向 connect 等本类调用点返回 boolean。 */
    @Override
    public boolean acceptsURL(String url) throws SQLException {
        if (url == null) {
            return false;
        }

        return url.startsWith(prefix) || url.startsWith(mockPrefix);
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
        return null;
    }

    @Override
    public int getMajorVersion() {
        return 0;
    }

    @Override
    public int getMinorVersion() {
        return 0;
    }

    @Override
    public boolean jdbcCompliant() {
        return true;
    }

    /** 构造 MockResultSet 时会创建 MockResultSet。 */
    public MockResultSet createMockResultSet(MockStatementBase stmt) {
        return new MockResultSet(stmt);
    }

    public ResultSet executeQuery(MockStatementBase stmt, String sql) throws SQLException {
        if (logExecuteQueryEnable && getLog().isDebugEnabled()) {
            getLog().debug("executeQuery " + sql);
        }

        MockConnection conn = stmt.getConnection();

        long idleTimeMillis = System.currentTimeMillis() - conn.getLastActiveTimeMillis();
        if (idleTimeMillis >= this.idleTimeCount) {
            throw new SQLException("connection is idle time count");
        }

        conn.setLastActiveTimeMillis(System.currentTimeMillis());

        handleSleep(conn);

        if ("SELECT value FROM _int_1000_".equalsIgnoreCase(sql)) {
            MockResultSet rs = createMockResultSet(stmt);

            for (int i = 0; i < 1000; ++i) {
                rs.getRows().add(new Object[]{i});
            }

            return rs;
        }

        return this.executeHandler.executeQuery(stmt, sql);
    }

    public void handleSleep(MockConnection conn) {
        if (conn != null) {
            conn.handleSleep();
        }
    }

    /** 构造 ResultSet 时会创建 MockResultSet。 */
    public ResultSet createResultSet(MockPreparedStatement stmt) {
        MockResultSet rs = new MockResultSet(stmt);

        String sql = stmt.getSql();

        if ("SELECT 1".equalsIgnoreCase(sql)) {
            rs.getRows().add(new Object[]{1});
        } else if ("SELECT NOW()".equalsIgnoreCase(sql)) {
            rs.getRows().add(new Object[]{new java.sql.Timestamp(System.currentTimeMillis())});
        } else if ("SELECT ?".equalsIgnoreCase(sql)) {
            rs.getRows().add(new Object[]{stmt.getParameters().get(0)});
        }

        return rs;
    }

    /** 构造 Clob 时会创建 MockClob。 */
    protected Clob createClob(MockConnection conn) throws SQLException {
        return new MockClob();
    }

    /** 构造 Blob 时会创建 MockBlob。 */
    protected Blob createBlob(MockConnection conn) throws SQLException {
        return new MockBlob();
    }

    /** 构造 NClob 时会创建 MockNClob。 */
    protected NClob createNClob(MockConnection conn) throws SQLException {
        return new MockNClob();
    }

    /** 构造 SQLXML 时会创建 MockSQLXML。 */
    protected SQLXML createSQLXML(MockConnection conn) throws SQLException {
        return new MockSQLXML();
    }

    /** 此实现没有提供该操作，调用 getParentLogger 会抛出 SQLFeatureNotSupportedException。 */
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }

    /** 构造 MockConnection 时会创建 MockConnection。 */
    public MockConnection createMockConnection(MockDriver driver, String url, Properties connectProperties) {
        return new MockConnection(this, url, connectProperties);
    }

    /** 构造 MockPreparedStatement 时会创建 MockPreparedStatement。 */
    public MockPreparedStatement createMockPreparedStatement(MockConnection conn, String sql) {
        return new MockPreparedStatement(conn, sql);
    }

    /** 构造 MockStatement 时会创建 MockStatement。 */
    public MockStatement createMockStatement(MockConnection conn) {
        return new MockStatement(conn);
    }

    /** 构造 MockCallableStatement 时会创建 MockCallableStatement。 */
    public MockCallableStatement createMockCallableStatement(MockConnection conn, String sql) {
        return new MockCallableStatement(conn, sql);
    }
}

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

import com.alibaba.druid.util.jdbc.ConnectionBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

/** 为测试或演示提供 MockConnection，使上层可以在可控的 JDBC 调用环境中运行。对象持有 closed、driver、savepointIdSeed 等。 */
public class MockConnection extends ConnectionBase implements Connection {
    // private static final Log LOG = LogFactory.getLog(MockConnection.class);

    private boolean closed;

    private MockDriver driver;
    private int savepointIdSeed;
    private List<Savepoint> savepoints = new ArrayList<Savepoint>();

    private long id;

    private final long createdTimeMillis = System.currentTimeMillis();
    private long lastActiveTimeMillis = System.currentTimeMillis();
    private int networkTimeout;

    private SQLException error;

    private String lastSql;

    /** 以 null, null, null 委托给同类构造入口，复用其初始化逻辑。 */
    public MockConnection() {
        this(null, null, null);
    }

    /** 初始化 MockConnection，保存 driver。 */
    public MockConnection(MockDriver driver, String url, Properties connectProperties) {
        super(url, connectProperties);

        this.driver = driver;

        if (driver != null) {
            this.id = driver.generateConnectionId();
        }
    }

    public String getLastSql() {
        return lastSql;
    }

    /** 将 lastSql 文本写入当前 MockConnection 实例。 */
    public void setLastSql(String lastSql) {
        this.lastSql = lastSql;
    }

    /** 向调用方提供当前对象持有的 SQLException，底层引用保存在 error。 */
    public SQLException getError() {
        return error;
    }

    /** 用传入的 SQLException 替换当前 Error 属性引用。 */
    public void setError(SQLException error) {
        this.error = error;
    }

    /** 返回对象持有的 savepoints 集合，调用方取得的是同一个容器引用。 */
    public List<Savepoint> getSavepoints() {
        return savepoints;
    }

    /** 读取 lastActiveTimeMillis 时间（毫秒），结果来自当前对象的 lastActiveTimeMillis 字段。 */
    public long getLastActiveTimeMillis() {
        return lastActiveTimeMillis;
    }

    /** 更新 lastActiveTimeMillis 时间（毫秒），后续读取使用当前字段 lastActiveTimeMillis。 */
    public void setLastActiveTimeMillis(long lastActiveTimeMillis) {
        this.lastActiveTimeMillis = lastActiveTimeMillis;
    }

    /** 读取 createdTimeMillis 时间（毫秒），结果来自当前对象的 createdTimeMillis 字段。 */
    public long getCreatedTimeMillis() {
        return createdTimeMillis;
    }

    /** 返回 id 字段，同一属性也由 MockConnection 访问。 */
    public long getId() {
        return id;
    }

    /** 向调用方提供当前对象持有的 MockDriver，底层引用保存在 driver。 */
    public MockDriver getDriver() {
        return driver;
    }

    /** 用传入的 MockDriver 替换当前 Driver 属性引用。 */
    public void setDriver(MockDriver driver) {
        this.driver = driver;
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return (T) this;
        }

        return null;
    }

    /** 由 iface.isInstance 完成返回值计算。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return iface.isInstance(this);
    }

    @Override
    public Statement createStatement() throws SQLException {
        checkState();

        return createMockStatement();
    }

    /** 构造 MockStatement 时会创建 MockStatement。 */
    private MockStatement createMockStatement() {
        if (driver != null) {
            return driver.createMockStatement(this);
        }
        return new MockStatement(this);
    }

    @Override
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        checkState();

        return createMockPreparedStatement(sql);
    }

    @Override
    public CallableStatement prepareCall(String sql) throws SQLException {
        checkState();

        return createMockCallableStatement(sql);
    }

    @Override
    public String nativeSQL(String sql) throws SQLException {
        checkState();

        return sql;
    }

    @Override
    public void setAutoCommit(boolean autoCommit) throws SQLException {
        checkState();

        super.setAutoCommit(autoCommit);
    }

    @Override
    public void commit() throws SQLException {
        checkState();
    }

    @Override
    public void rollback() throws SQLException {
        checkState();

        this.savepoints.clear();
    }

    @Override
    public void close() throws SQLException {
        if (!closed) {
            closed = true;
            if (driver != null) {
                driver.afterConnectionClose(this);
            }
        }
    }

    /** 读取 MockConnection 上保存的 closed 标志。 */
    @Override
    public boolean isClosed() throws SQLException {
        return closed;
    }

    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
        return null;
    }

    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency) throws SQLException {
        checkState();

        MockStatement stmt = createMockStatement();

        stmt.setResultSetType(resultSetType);
        stmt.setResultSetConcurrency(resultSetConcurrency);

        return stmt;
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency)
            throws SQLException {
        checkState();

        MockPreparedStatement stmt = createMockPreparedStatement(sql);

        stmt.setResultSetType(resultSetType);
        stmt.setResultSetConcurrency(resultSetConcurrency);

        return stmt;
    }

    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        checkState();

        MockCallableStatement stmt = createMockCallableStatement(sql);

        stmt.setResultSetType(resultSetType);
        stmt.setResultSetConcurrency(resultSetConcurrency);

        return stmt;
    }

    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        return null;
    }

    @Override
    public void setTypeMap(Map<String, Class<?>> map) throws SQLException {
    }

    @Override
    public Savepoint setSavepoint() throws SQLException {
        checkState();

        MockSavepoint savepoint = new MockSavepoint();
        savepoint.setSavepointId(this.savepointIdSeed++);
        this.savepoints.add(savepoint);

        return savepoint;
    }

    @Override
    public Savepoint setSavepoint(String name) throws SQLException {
        checkState();

        MockSavepoint savepoint = new MockSavepoint();
        savepoint.setSavepointId(this.savepointIdSeed++);
        savepoint.setSavepointName(name);
        this.savepoints.add(savepoint);

        return savepoint;
    }

    /** 本类 createStatement、prepareStatement 等会调用此方法，处理其中的 checkState 步骤。 */
    public void checkState() throws SQLException {
        if (error != null) {
            throw error;
        }

        if (closed) {
            throw new MockConnectionClosedException();
        }
    }

    @Override
    public void rollback(Savepoint savepoint) throws SQLException {
        checkState();

        int index = this.savepoints.indexOf(savepoint);
        if (index == -1) {
            throw new SQLException("savepoint not contained");
        }
        for (int i = savepoints.size() - 1; i >= index; --i) {
            savepoints.remove(i);
        }
    }

    @Override
    public void releaseSavepoint(Savepoint savepoint) throws SQLException {
        checkState();

        if (savepoint == null) {
            throw new SQLException("argument is null");
        }

        int index = this.savepoints.indexOf(savepoint);
        if (index == -1) {
            throw new SQLException("savepoint not contained");
        }
        savepoints.remove(savepoint);
    }

    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency, int resultSetHoldability)
            throws SQLException {
        checkState();

        MockStatement stmt = createMockStatement();

        stmt.setResultSetType(resultSetType);
        stmt.setResultSetConcurrency(resultSetConcurrency);
        stmt.setResultSetHoldability(resultSetHoldability);

        return stmt;
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency,
                                              int resultSetHoldability) throws SQLException {
        checkState();

        MockPreparedStatement stmt = createMockPreparedStatement(sql);

        stmt.setResultSetType(resultSetType);
        stmt.setResultSetConcurrency(resultSetConcurrency);
        stmt.setResultSetHoldability(resultSetHoldability);

        return stmt;
    }

    /** 构造 MockPreparedStatement 时会创建 MockPreparedStatement。 */
    private MockPreparedStatement createMockPreparedStatement(String sql) {
        if (driver != null) {
            return driver.createMockPreparedStatement(this, sql);
        }
        return new MockPreparedStatement(this, sql);
    }

    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency,
                                         int resultSetHoldability) throws SQLException {
        checkState();

        MockCallableStatement stmt = createMockCallableStatement(sql);

        stmt.setResultSetType(resultSetType);
        stmt.setResultSetConcurrency(resultSetConcurrency);
        stmt.setResultSetHoldability(resultSetHoldability);

        return stmt;
    }

    /** 构造 MockCallableStatement 时会创建 MockCallableStatement。 */
    private MockCallableStatement createMockCallableStatement(String sql) {
        if (driver != null) {
            return driver.createMockCallableStatement(this, sql);
        }
        return new MockCallableStatement(this, sql);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
        checkState();

        return createMockPreparedStatement(sql);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
        checkState();

        return createMockPreparedStatement(sql);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
        checkState();

        return createMockPreparedStatement(sql);
    }

    /** 构造 Clob 时会创建 MockClob。 */
    @Override
    public Clob createClob() throws SQLException {
        if (driver != null) {
            return driver.createClob(this);
        }

        return new MockClob();
    }

    /** 构造 Blob 时会创建 MockBlob。 */
    @Override
    public Blob createBlob() throws SQLException {
        if (driver != null) {
            return driver.createBlob(this);
        }

        return new MockBlob();
    }

    /** 构造 NClob 时会创建 MockNClob。 */
    @Override
    public NClob createNClob() throws SQLException {
        if (driver != null) {
            return driver.createNClob(this);
        }

        return new MockNClob();
    }

    /** 构造 SQLXML 时会创建 MockSQLXML。 */
    @Override
    public SQLXML createSQLXML() throws SQLException {
        if (driver != null) {
            return driver.createSQLXML(this);
        }

        return new MockSQLXML();
    }

    @Override
    public boolean isValid(int timeout) throws SQLException {
        return false;
    }

    @Override
    public void setClientInfo(String name, String value) throws SQLClientInfoException {
    }

    @Override
    public void setClientInfo(Properties properties) throws SQLClientInfoException {
    }

    @Override
    public String getClientInfo(String name) throws SQLException {
        return null;
    }

    /** 返回 Properties 实例，供调用方继续使用。 */
    @Override
    public Properties getClientInfo() throws SQLException {
        return new Properties();
    }

    /** 构造 Array 时会创建 MockArray。 */
    @Override
    public Array createArrayOf(String typeName, Object[] elements) throws SQLException {
        return new MockArray();
    }

    /** 构造 Struct 时会创建 MockStruct。 */
    @Override
    public Struct createStruct(String typeName, Object[] attributes) throws SQLException {
        return new MockStruct();
    }

    /** 此实现没有提供该操作，调用 setSchema 会抛出 SQLFeatureNotSupportedException。 */
    public void setSchema(String schema) throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    /** 此实现没有提供该操作，调用 getSchema 会抛出 SQLFeatureNotSupportedException。 */
    public String getSchema() throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    /** 此实现没有提供该操作，调用 abort 会抛出 SQLFeatureNotSupportedException。 */
    public void abort(Executor executor) throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    /** 更新 networkTimeout 超时设置，后续读取使用当前字段 networkTimeout。 */
    public void setNetworkTimeout(Executor executor, int milliseconds) throws SQLException {
        this.networkTimeout = milliseconds;
    }

    /** 读取 networkTimeout 超时设置，结果来自当前对象的 networkTimeout 字段。 */
    public int getNetworkTimeout() throws SQLException {
        return networkTimeout;
    }

    @Override
    public void setReadOnly(boolean readOnly) throws SQLException {
        checkState();
        super.setReadOnly(readOnly);
    }

    public void handleSleep() {
        if (getConnectProperties() != null) {
            Object propertyValue = getConnectProperties().get("executeSleep");

            if (propertyValue != null) {
                long millis = Long.parseLong(propertyValue.toString());
                try {
                    Thread.sleep(millis);
                } catch (InterruptedException e) {
                    // skip
                }
            }
        }
    }
}

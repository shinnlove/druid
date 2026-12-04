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
package com.alibaba.druid.filter;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidPooledConnection;
import com.alibaba.druid.pool.DruidStatementConnection;
import com.alibaba.druid.proxy.jdbc.*;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * 每次操作的过滤器游标。尚有过滤器时推进 pos，通过相应回调传递控制权。到达链尾后，逻辑借用转给连接池，SQL 执行转给底层语句。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public class FilterChainImpl implements FilterChain {
    protected int pos;

    private final DataSourceProxy dataSource;

    private final int filterSize;

    /** 初始化 FilterChainImpl，保存数据源。 */
    public FilterChainImpl(DataSourceProxy dataSource) {
        this.dataSource = dataSource;
        this.filterSize = getFilters().size();
    }

    /** 初始化 FilterChainImpl，保存数据源、pos。 */
    public FilterChainImpl(DataSourceProxy dataSource, int pos) {
        this.dataSource = dataSource;
        this.pos = pos;
        this.filterSize = getFilters().size();
    }

    /** 返回 filterSize 字段，同一属性也由 FilterChainImpl 访问。 */
    public int getFilterSize() {
        return filterSize;
    }

    /** 返回 pos 字段，同一属性也由 FilterChainImpl、isWrapperFor 等访问。 */
    public int getPos() {
        return pos;
    }

    public void reset() {
        pos = 0;
    }

    /** 返回 FilterChainImpl 实例，供调用方继续使用。 */
    @Override
    public FilterChain cloneChain() {
        return new FilterChainImpl(dataSource, pos);
    }

    /** 读取数据源，结果来自当前对象的 dataSource 字段。 */
    public DataSourceProxy getDataSource() {
        return dataSource;
    }

    /** 检查当前对象或它包装的对象是否能以调用方要求的接口访问。 */
    @Override
    public boolean isWrapperFor(Wrapper wrapper, Class<?> iface) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .isWrapperFor(this, wrapper, iface);
        }

        if (wrapper instanceof DruidStatementConnection) {
            if (iface.isInstance(((DruidStatementConnection) wrapper).getConnection())) {
                return true;
            }
        }

        // // if driver is for jdbc 3.0
        if (iface.isInstance(wrapper)) {
            return true;
        }

        return wrapper.isWrapperFor(iface);
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    @Override
    public <T> T unwrap(Wrapper wrapper, Class<T> iface) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .unwrap(this, wrapper, iface);
        }

        if (iface == null) {
            return null;
        }

        if (wrapper instanceof DruidStatementConnection) {
            Connection conn = ((DruidStatementConnection) wrapper).getConnection();
            if (iface.isAssignableFrom(conn.getClass())) {
                return (T) conn;
            }
        }

        // if driver is for jdbc 3.0
        if (iface.isAssignableFrom(wrapper.getClass())) {
            return (T) wrapper;
        }

        return wrapper.unwrap(iface);
    }

    /** 依次交给已配置的 Filter。到达链尾后调用原始 Driver.connect，将非空连接包装成数据源可识别的 ConnectionProxyImpl。 */
    public ConnectionProxy connection_connect(Properties info) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_connect(this, info);
        }

        Driver driver = dataSource.getRawDriver();
        String url = dataSource.getRawJdbcUrl();

        Connection nativeConnection = driver.connect(url, info);

        if (nativeConnection == null) {
            return null;
        }

        Statement stmt = nativeConnection.createStatement();
        Connection conn = new DruidStatementConnection(nativeConnection, stmt);
        return new ConnectionProxyImpl(dataSource, conn, info, dataSource.createConnectionId());
    }

    /** 将 connection 的 clearWarnings 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_clearWarnings(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_clearWarnings(this, connection);
            return;
        }

        connection.getRawObject()
                .clearWarnings();
    }

    /** 将 connection 的 close 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_close(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_close(this, connection);
            return;
        }

        connection.getRawObject()
                .close();
        connection.clearAttributes();
    }

    /** 将 connection 的 commit 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_commit(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_commit(this, connection);
            return;
        }

        connection.getRawObject()
                .commit();
    }

    /** 将 connection 的 createArrayOf 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Array connection_createArrayOf(ConnectionProxy connection, String typeName, Object[] elements)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createArrayOf(this, connection, typeName, elements);
        }

        return connection.getRawObject()
                .createArrayOf(typeName, elements);

    }

    /** 将 connection 的 createBlob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Blob connection_createBlob(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createBlob(this, connection);
        }

        return connection.getRawObject()
                .createBlob();
    }

    /** 将 connection 的 createClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Clob connection_createClob(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createClob(this, connection);
        }

        return wrap(
                connection,
                connection
                        .getRawObject()
                        .createClob()
        );
    }

    /** 将 connection 的 createNClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public NClob connection_createNClob(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createNClob(this, connection);
        }

        return wrap(
                connection,
                connection
                        .getRawObject()
                        .createNClob()
        );
    }

    /** 将 connection 的 createSQLXML 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public SQLXML connection_createSQLXML(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createSQLXML(this, connection);
        }

        return connection.getRawObject()
                .createSQLXML();
    }

    /** 将 connection 的 createStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public StatementProxy connection_createStatement(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createStatement(this, connection);
        }

        Statement statement = connection.getRawObject()
                .createStatement();

        if (statement == null) {
            return null;
        }

        return new StatementProxyImpl(
                connection,
                statement,
                dataSource.createStatementId()
        );
    }

    /** 将 connection 的 createStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public StatementProxy connection_createStatement(
            ConnectionProxy connection,
            int resultSetType,
            int resultSetConcurrency) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createStatement(this, connection, resultSetType, resultSetConcurrency);
        }

        Statement statement = connection.getRawObject()
                .createStatement(resultSetType, resultSetConcurrency);

        if (statement == null) {
            return null;
        }

        return new StatementProxyImpl(connection, statement, dataSource.createStatementId());
    }

    /** 将 connection 的 createStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public StatementProxy connection_createStatement(
            ConnectionProxy connection,
            int resultSetType,
            int resultSetConcurrency,
            int resultSetHoldability) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createStatement(this, connection, resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        Statement statement = connection.getRawObject()
                .createStatement(resultSetType, resultSetConcurrency, resultSetHoldability);
        if (statement == null) {
            return null;
        }
        return new StatementProxyImpl(
                connection,
                statement,
                dataSource.createStatementId());
    }

    /** 将 connection 的 createStruct 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Struct connection_createStruct(
            ConnectionProxy connection,
            String typeName,
            Object[] attributes) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_createStruct(this, connection, typeName, attributes);
        }

        return connection.getRawObject()
                .createStruct(typeName, attributes);
    }

    /** 将 connection 的 getAutoCommit 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean connection_getAutoCommit(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getAutoCommit(this, connection);
        }

        return connection.getRawObject()
                .getAutoCommit();
    }

    /** 将 connection 的 getCatalog 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String connection_getCatalog(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getCatalog(this, connection);
        }

        return connection.getRawObject()
                .getCatalog();
    }

    /** 将 connection 的 getClientInfo 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Properties connection_getClientInfo(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getClientInfo(this, connection);
        }

        return connection.getRawObject()
                .getClientInfo();
    }

    /** 将 connection 的 getClientInfo 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String connection_getClientInfo(ConnectionProxy connection, String name) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getClientInfo(this, connection, name);
        }

        return connection.getRawObject()
                .getClientInfo(name);
    }

    /** 由 dataSource.getProxyFilters 完成返回值计算。 */
    public List<Filter> getFilters() {
        return dataSource.getProxyFilters();
    }

    /** 将 connection 的 getHoldability 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int connection_getHoldability(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getHoldability(this, connection);
        }

        return connection.getRawObject()
                .getHoldability();
    }

    /** 将 connection 的 getMetaData 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public DatabaseMetaData connection_getMetaData(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getMetaData(this, connection);
        }

        return connection.getRawObject()
                .getMetaData();
    }

    /** 将 connection 的 getTransactionIsolation 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int connection_getTransactionIsolation(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getTransactionIsolation(this, connection);
        }

        return connection.getRawObject()
                .getTransactionIsolation();
    }

    /** 将 connection 的 getTypeMap 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Map<String, Class<?>> connection_getTypeMap(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getTypeMap(this, connection);
        }

        return connection.getRawObject()
                .getTypeMap();
    }

    /** 将 connection 的 getWarnings 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public SQLWarning connection_getWarnings(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getWarnings(this, connection);
        }

        return connection.getRawObject()
                .getWarnings();
    }

    /** 将 connection 的 isClosed 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean connection_isClosed(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_isClosed(this, connection);
        }

        return connection.getRawObject()
                .isClosed();
    }

    /** 将 connection 的 isReadOnly 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean connection_isReadOnly(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_isReadOnly(this, connection);
        }

        return connection.getRawObject()
                .isReadOnly();
    }

    /** 将 connection 的 isValid 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean connection_isValid(ConnectionProxy connection, int timeout) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_isValid(this, connection, timeout);
        }

        return connection.getRawObject()
                .isValid(timeout);
    }

    /** 将 connection 的 nativeSQL 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String connection_nativeSQL(ConnectionProxy connection, String sql) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_nativeSQL(this, connection, sql);
        }

        return connection.getRawObject()
                .nativeSQL(sql);
    }

    /** 本方法向 isWrapperFor、unwrap 等本类调用点返回 Filter。 */
    private Filter nextFilter() {
        return getFilters()
                .get(pos++);
    }

    /** 将 connection 的 prepareCall 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public CallableStatementProxy connection_prepareCall(ConnectionProxy connection, String sql) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareCall(this, connection, sql);
        }

        CallableStatement statement = connection.getRawObject()
                .prepareCall(sql);

        if (statement == null) {
            return null;
        }

        return new CallableStatementProxyImpl(connection, statement, sql, dataSource.createStatementId());
    }

    /** 将 connection 的 prepareCall 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public CallableStatementProxy connection_prepareCall(
            ConnectionProxy connection,
            String sql,
            int resultSetType,
            int resultSetConcurrency) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareCall(this, connection, sql, resultSetType, resultSetConcurrency);
        }

        CallableStatement statement = connection.getRawObject()
                .prepareCall(sql, resultSetType, resultSetConcurrency);

        if (statement == null) {
            return null;
        }

        return new CallableStatementProxyImpl(connection, statement, sql, dataSource.createStatementId());
    }

    /** 将 connection 的 prepareCall 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public CallableStatementProxy connection_prepareCall(
            ConnectionProxy connection,
            String sql,
            int resultSetType,
            int resultSetConcurrency,
            int resultSetHoldability) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareCall(
                            this,
                            connection,
                            sql,
                            resultSetType,
                            resultSetConcurrency,
                            resultSetHoldability
                    );
        }

        CallableStatement statement = connection.getRawObject()
                .prepareCall(sql, resultSetType, resultSetConcurrency, resultSetHoldability);

        if (statement == null) {
            return null;
        }

        return new CallableStatementProxyImpl(connection, statement, sql, dataSource.createStatementId());
    }

    /** 将 connection 的 prepareStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(
            ConnectionProxy connection,
            String sql) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareStatement(this, connection, sql);
        }

        PreparedStatement statement = connection.getRawObject()
                .prepareStatement(sql);

        if (statement == null) {
            return null;
        }

        return new PreparedStatementProxyImpl(connection, statement, sql, dataSource.createStatementId());
    }

    /** 将 connection 的 prepareStatement 交给下一个过滤器，链尾调用底层对象的 prepareStatement。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(
            ConnectionProxy connection,
            String sql,
            int autoGeneratedKeys) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareStatement(this, connection, sql, autoGeneratedKeys);
        }

        PreparedStatement statement = connection.getRawObject().prepareStatement(sql, autoGeneratedKeys);

        if (statement == null) {
            return null;
        }

        return new PreparedStatementProxyImpl(connection, statement, sql, dataSource.createStatementId());
    }

    /** 将 connection 的 prepareStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(
            ConnectionProxy connection,
            String sql,
            int resultSetType,
            int resultSetConcurrency) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareStatement(this, connection, sql, resultSetType, resultSetConcurrency);
        }

        PreparedStatement statement
                = connection.getRawObject()
                .prepareStatement(sql, resultSetType, resultSetConcurrency);

        if (statement == null) {
            return null;
        }

        return new PreparedStatementProxyImpl(connection, statement, sql, dataSource.createStatementId());
    }

    /** 将 connection 的 prepareStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(
            ConnectionProxy connection,
            String sql,
            int resultSetType,
            int resultSetConcurrency,
            int resultSetHoldability) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareStatement(this, connection, sql, resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        PreparedStatement statement = connection.getRawObject()
                .prepareStatement(sql, resultSetType, resultSetConcurrency, resultSetHoldability);

        if (statement == null) {
            return null;
        }

        return new PreparedStatementProxyImpl(
                connection,
                statement,
                sql,
                dataSource.createStatementId()
        );
    }

    /** 将 connection 的 prepareStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(
            ConnectionProxy connection,
            String sql,
            int[] columnIndexes) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareStatement(this, connection, sql, columnIndexes);
        }

        PreparedStatement statement = connection.getRawObject()
                .prepareStatement(sql, columnIndexes);

        if (statement == null) {
            return null;
        }

        return new PreparedStatementProxyImpl(
                connection,
                statement,
                sql,
                dataSource.createStatementId()
        );
    }

    /** 将 connection 的 prepareStatement 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(ConnectionProxy connection, String sql,
                                                              String[] columnNames) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_prepareStatement(this, connection, sql, columnNames);
        }

        PreparedStatement statement = connection.getRawObject()
                .prepareStatement(sql, columnNames);
        if (statement == null) {
            return null;
        }

        return new PreparedStatementProxyImpl(connection, statement, sql, dataSource.createStatementId());
    }

    /** 将 connection 的 releaseSavepoint 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_releaseSavepoint(ConnectionProxy connection, Savepoint savepoint) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_releaseSavepoint(this, connection, savepoint);
            return;
        }

        connection.getRawObject()
                .releaseSavepoint(savepoint);
    }

    /** 将 connection 的 rollback 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_rollback(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_rollback(this, connection);
            return;
        }

        connection.getRawObject()
                .rollback();
    }

    /** 将 connection 的 rollback 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_rollback(ConnectionProxy connection, Savepoint savepoint) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_rollback(this, connection, savepoint);
            return;
        }

        connection.getRawObject()
                .rollback(savepoint);
    }

    /** 将 connection 的 setAutoCommit 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setAutoCommit(ConnectionProxy connection, boolean autoCommit) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setAutoCommit(this, connection, autoCommit);
            return;
        }

        connection.getRawObject()
                .setAutoCommit(autoCommit);
    }

    /** 将 connection 的 setCatalog 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setCatalog(ConnectionProxy connection, String catalog) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setCatalog(this, connection, catalog);
            return;
        }

        connection.getRawObject()
                .setCatalog(catalog);
    }

    /** 将 connection 的 setClientInfo 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setClientInfo(
            ConnectionProxy connection,
            Properties properties) throws SQLClientInfoException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setClientInfo(this, connection, properties);
            return;
        }

        connection.getRawObject()
                .setClientInfo(properties);
    }

    /** 将 connection 的 setClientInfo 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setClientInfo(
            ConnectionProxy connection,
            String name, String value) throws SQLClientInfoException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setClientInfo(this, connection, name, value);
            return;
        }

        connection.getRawObject()
                .setClientInfo(name, value);
    }

    /** 将 connection 的 setHoldability 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setHoldability(ConnectionProxy connection, int holdability) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setHoldability(this, connection, holdability);
            return;
        }

        connection.getRawObject()
                .setHoldability(holdability);
    }

    /** 将 connection 的 setReadOnly 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setReadOnly(ConnectionProxy connection, boolean readOnly) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setReadOnly(this, connection, readOnly);
            return;
        }

        connection.getRawObject()
                .setReadOnly(readOnly);
    }

    /** 将 connection 的 setSavepoint 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Savepoint connection_setSavepoint(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_setSavepoint(this, connection);
        }

        return connection.getRawObject()
                .setSavepoint();
    }

    /** 将 connection 的 setSavepoint 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Savepoint connection_setSavepoint(ConnectionProxy connection, String name) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_setSavepoint(this, connection, name);
        }

        return connection.getRawObject()
                .setSavepoint(name);
    }

    /** 将 connection 的 setTransactionIsolation 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setTransactionIsolation(ConnectionProxy connection, int level) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setTransactionIsolation(this, connection, level);
            return;
        }

        connection.getRawObject()
                .setTransactionIsolation(level);
    }

    /** 将 connection 的 setTypeMap 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setTypeMap(ConnectionProxy connection, Map<String, Class<?>> map) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setTypeMap(this, connection, map);
            return;
        }

        connection.getRawObject()
                .setTypeMap(map);
    }

    /** 将 connection 的 getSchema 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String connection_getSchema(ConnectionProxy connection) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getSchema(this, connection);
        }

        return connection.getRawObject()
                .getSchema();
    }

    /** 将 connection 的 setSchema 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void connection_setSchema(ConnectionProxy connection, String schema) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setSchema(this, connection, schema);
            return;
        }

        connection.getRawObject()
                .setSchema(schema);
    }

    /** 将 connection 的 abort 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    public void connection_abort(ConnectionProxy conn, Executor executor) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_abort(this, conn, executor);
            return;
        }

        conn.getRawObject()
                .abort(executor);
    }

    /** 将 connection 的 setNetworkTimeout 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    public void connection_setNetworkTimeout(ConnectionProxy conn,
                                             Executor executor,
                                             int milliseconds) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .connection_setNetworkTimeout(this, conn, executor, milliseconds);
            return;
        }

        conn.getRawObject()
                .setNetworkTimeout(executor, milliseconds);
    }

    /** 将 connection 的 getNetworkTimeout 交给下一个过滤器，链尾调用底层对象的 getNetworkTimeout。 */
    public int connection_getNetworkTimeout(ConnectionProxy conn) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .connection_getNetworkTimeout(this, conn);
        }

        return conn.getRawObject().getNetworkTimeout();
    }

    // ///////////////////////////////////////

    /** 将 resultSet 的 next 交给下一个过滤器，链尾调用底层对象的 next。 */
    @Override
    public boolean resultSet_next(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_next(this, rs);
        }

        return rs
                .getResultSetRaw().next();
    }

    /** 将 resultSet 的 close 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_close(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .resultSet_close(this, rs);
            return;
        }

        rs.getResultSetRaw()
                .close();
        rs.clearAttributes();
    }

    /** 将 resultSet 的 wasNull 交给下一个过滤器，链尾调用底层对象的 wasNull。 */
    @Override
    public boolean resultSet_wasNull(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_wasNull(this, rs);
        }

        return rs.getResultSetRaw().wasNull();
    }

    /** 将 resultSet 的 getString 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String resultSet_getString(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getString(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getString(columnIndex);
    }

    /** 将 resultSet 的 getBoolean 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_getBoolean(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBoolean(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getBoolean(columnIndex);
    }

    /** 将 resultSet 的 getByte 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public byte resultSet_getByte(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getByte(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getByte(columnIndex);
    }

    /** 将 resultSet 的 getShort 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public short resultSet_getShort(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getShort(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getShort(columnIndex);
    }

    /** 将 resultSet 的 getInt 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_getInt(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getInt(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getInt(columnIndex);
    }

    /** 将 resultSet 的 getLong 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public long resultSet_getLong(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getLong(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getLong(columnIndex);
    }

    /** 将 resultSet 的 getFloat 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public float resultSet_getFloat(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getFloat(this, resultSet, columnIndex);
        }

        return resultSet.getResultSetRaw()
                .getFloat(columnIndex);
    }

    /** 将 resultSet 的 getDouble 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public double resultSet_getDouble(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getDouble(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getDouble(columnIndex);
    }

    /** 将 resultSet 的 getBigDecimal 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @SuppressWarnings("deprecation")
    @Override
    public BigDecimal resultSet_getBigDecimal(ResultSetProxy rs, int columnIndex, int scale) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBigDecimal(this, rs, columnIndex, scale);
        }

        return rs.getResultSetRaw()
                .getBigDecimal(columnIndex, scale);
    }

    /** 将 resultSet 的 getBytes 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public byte[] resultSet_getBytes(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBytes(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getBytes(columnIndex);
    }

    /** 将 resultSet 的 getDate 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.sql.Date resultSet_getDate(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getDate(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getDate(columnIndex);
    }

    /** 将 resultSet 的 getTime 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.sql.Time resultSet_getTime(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getTime(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getTime(columnIndex);
    }

    /** 将 resultSet 的 getTimestamp 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getTimestamp(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getTimestamp(columnIndex);
    }

    /** 将 resultSet 的 getAsciiStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.InputStream resultSet_getAsciiStream(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getAsciiStream(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getAsciiStream(columnIndex);
    }

    /** 将 resultSet 的 getUnicodeStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @SuppressWarnings("deprecation")
    @Override
    public java.io.InputStream resultSet_getUnicodeStream(ResultSetProxy rs, int columnIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getUnicodeStream(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getUnicodeStream(columnIndex);
    }

    /** 将 resultSet 的 getBinaryStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.InputStream resultSet_getBinaryStream(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBinaryStream(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getBinaryStream(columnIndex);
    }

    /** 将 resultSet 的 getString 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String resultSet_getString(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getString(this, rs, columnLabel);
        }
        return rs.getResultSetRaw()
                .getString(columnLabel);
    }

    /** 将 resultSet 的 getBoolean 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_getBoolean(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBoolean(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getBoolean(columnLabel);
    }

    /** 将 resultSet 的 getByte 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public byte resultSet_getByte(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getByte(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getByte(columnLabel);
    }

    /** 将 resultSet 的 getShort 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public short resultSet_getShort(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getShort(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getShort(columnLabel);
    }

    /** 将 resultSet 的 getInt 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_getInt(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getInt(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getInt(columnLabel);
    }

    /** 将 resultSet 的 getLong 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public long resultSet_getLong(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getLong(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getLong(columnLabel);
    }

    /** 将 resultSet 的 getFloat 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public float resultSet_getFloat(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getFloat(this, rs, columnLabel);
        }
        return rs.getResultSetRaw()
                .getFloat(columnLabel);
    }

    /** 将 resultSet 的 getDouble 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public double resultSet_getDouble(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getDouble(this, rs, columnLabel);
        }
        return rs.getResultSetRaw()
                .getDouble(columnLabel);
    }

    /** 将 resultSet 的 getBigDecimal 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @SuppressWarnings("deprecation")
    @Override
    public BigDecimal resultSet_getBigDecimal(ResultSetProxy rs, String columnLabel, int scale) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBigDecimal(this, rs, columnLabel, scale);
        }

        return rs.getResultSetRaw()
                .getBigDecimal(columnLabel, scale);
    }

    /** 将 resultSet 的 getBytes 交给下一个过滤器，链尾调用底层对象的 getBytes。 */
    @Override
    public byte[] resultSet_getBytes(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBytes(this, rs, columnLabel);
        }
        return rs.getResultSetRaw().getBytes(columnLabel);
    }

    /** 将 resultSet 的 getDate 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.sql.Date resultSet_getDate(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getDate(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getDate(columnLabel);
    }

    /** 将 resultSet 的 getTime 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.sql.Time resultSet_getTime(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getTime(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getTime(columnLabel);
    }

    /** 将 resultSet 的 getTimestamp 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getTimestamp(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getTimestamp(columnLabel);
    }

    /** 将 resultSet 的 getAsciiStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.InputStream resultSet_getAsciiStream(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getAsciiStream(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getAsciiStream(columnLabel);
    }

    /** 将 resultSet 的 getUnicodeStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @SuppressWarnings("deprecation")
    @Override
    public java.io.InputStream resultSet_getUnicodeStream(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getUnicodeStream(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getUnicodeStream(columnLabel);
    }

    /** 将 resultSet 的 getBinaryStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.InputStream resultSet_getBinaryStream(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBinaryStream(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getBinaryStream(columnLabel);
    }

    /** 将 resultSet 的 getWarnings 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public SQLWarning resultSet_getWarnings(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getWarnings(this, rs);
        }

        return rs.getResultSetRaw()
                .getWarnings();
    }

    /** 将 resultSet 的 clearWarnings 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_clearWarnings(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .resultSet_clearWarnings(this, rs);
            return;
        }

        rs.getResultSetRaw()
                .clearWarnings();
    }

    /** 将 resultSet 的 getCursorName 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String resultSet_getCursorName(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getCursorName(this, rs);
        }

        return rs.getResultSetRaw()
                .getCursorName();
    }

    /** 将 resultSet 的 getMetaData 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public ResultSetMetaData resultSet_getMetaData(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getMetaData(this, rs);
        }

        ResultSetMetaData metaData = rs.getResultSetRaw()
                .getMetaData();
        if (metaData == null) {
            return null;
        }

        return new ResultSetMetaDataProxyImpl(metaData, dataSource.createMetaDataId(), rs);
    }

    /** 将 resultSet 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public Object resultSet_getObject(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getObject(this, rs, columnIndex);
        }

        Object obj = rs.getResultSetRaw().getObject(columnIndex);

        if (obj instanceof ResultSet) {
            StatementProxy statement = rs.getStatementProxy();
            return new ResultSetProxyImpl(
                    statement,
                    (ResultSet) obj,
                    dataSource.createResultSetId(),
                    statement.getLastExecuteSql()
            );
        }

        if (obj instanceof Clob) {
            return wrap(
                    rs.getStatementProxy(), (Clob) obj);
        }

        return obj;
    }

    /** 将 resultSet 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public <T> T resultSet_getObject(ResultSetProxy rs, int columnIndex, Class<T> type) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getObject(this, rs, columnIndex, type);
        }

        Object obj = rs.getResultSetRaw().getObject(columnIndex, type);

        if (obj instanceof ResultSet) {
            StatementProxy statement = rs.getStatementProxy();
            return (T) new ResultSetProxyImpl(
                    statement,
                    (ResultSet) obj,
                    dataSource.createResultSetId(),
                    statement.getLastExecuteSql()
            );
        }

        if (obj instanceof Clob) {
            return (T) wrap(
                    rs.getStatementProxy(), (Clob) obj);
        }

        return (T) obj;
    }

    /** 将 resultSet 的 getObject 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Object resultSet_getObject(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getObject(this, rs, columnLabel);
        }

        Object obj = rs.getResultSetRaw()
                .getObject(columnLabel);

        if (obj instanceof ResultSet) {
            StatementProxy stmt = rs.getStatementProxy();
            return new ResultSetProxyImpl(
                    stmt,
                    (ResultSet) obj,
                    dataSource.createResultSetId(),
                    stmt.getLastExecuteSql()
            );
        }

        if (obj instanceof Clob) {
            return wrap(rs.getStatementProxy(), (Clob) obj);
        }

        return obj;
    }

    /** 将 resultSet 的 getObject 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public <T> T resultSet_getObject(ResultSetProxy rs, String columnLabel, Class<T> type) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getObject(this, rs, columnLabel, type);
        }

        T obj = rs.getResultSetRaw()
                .getObject(columnLabel, type);

        if (obj instanceof ResultSet) {
            StatementProxy stmt = rs.getStatementProxy();
            return (T) new ResultSetProxyImpl(
                    stmt,
                    (ResultSet) obj,
                    dataSource.createResultSetId(),
                    stmt.getLastExecuteSql()
            );
        }

        if (obj instanceof Clob) {
            return (T) wrap(rs.getStatementProxy(), (Clob) obj);
        }

        return obj;
    }

    /** 将 resultSet 的 findColumn 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_findColumn(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_findColumn(this, rs, columnLabel);
        }
        return rs.getResultSetRaw()
                .findColumn(columnLabel);
    }

    /** 将 resultSet 的 getCharacterStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.Reader resultSet_getCharacterStream(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getCharacterStream(this, rs, columnIndex);
        }
        return rs.getResultSetRaw()
                .getCharacterStream(columnIndex);
    }

    /** 将 resultSet 的 getCharacterStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.Reader resultSet_getCharacterStream(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getCharacterStream(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getCharacterStream(columnLabel);
    }

    /** 将 resultSet 的 getBigDecimal 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public BigDecimal resultSet_getBigDecimal(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBigDecimal(this, rs, columnIndex);
        }

        return rs.getResultSetRaw()
                .getBigDecimal(columnIndex);
    }

    /** 将 resultSet 的 getBigDecimal 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public BigDecimal resultSet_getBigDecimal(ResultSetProxy rs, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getBigDecimal(this, rs, columnLabel);
        }

        return rs.getResultSetRaw()
                .getBigDecimal(columnLabel);
    }

    /** 将 resultSet 的 isBeforeFirst 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_isBeforeFirst(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_isBeforeFirst(this, rs);
        }

        return rs.getResultSetRaw()
                .isBeforeFirst();
    }

    /** 将 resultSet 的 isAfterLast 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_isAfterLast(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_isAfterLast(this, rs);
        }

        return rs.getResultSetRaw()
                .isAfterLast();
    }

    /** 将 resultSet 的 isFirst 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_isFirst(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_isFirst(this, rs);
        }

        return rs.getResultSetRaw()
                .isFirst();
    }

    /** 将 resultSet 的 isLast 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_isLast(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_isLast(this, rs);
        }
        return rs.getResultSetRaw()
                .isLast();
    }

    /** 将 resultSet 的 beforeFirst 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_beforeFirst(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .resultSet_beforeFirst(this, rs);
            return;
        }
        rs.getResultSetRaw()
                .beforeFirst();
    }

    /** 将 resultSet 的 afterLast 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_afterLast(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .resultSet_afterLast(this, rs);
            return;
        }

        rs.getResultSetRaw()
                .afterLast();
    }

    /** 将 resultSet 的 first 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_first(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_first(this, rs);
        }

        return rs.getResultSetRaw()
                .first();
    }

    /** 将 resultSet 的 last 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_last(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_last(this, rs);
        }

        return rs.getResultSetRaw()
                .last();
    }

    /** 将 resultSet 的 getRow 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_getRow(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getRow(this, rs);
        }

        return rs.getResultSetRaw()
                .getRow();
    }

    /** 将 resultSet 的 absolute 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_absolute(ResultSetProxy rs, int row) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_absolute(this, rs, row);
        }

        return rs.getResultSetRaw()
                .absolute(row);
    }

    /** 将 resultSet 的 relative 交给下一个过滤器，链尾调用底层对象的 relative。 */
    @Override
    public boolean resultSet_relative(ResultSetProxy rs, int rows) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_relative(this, rs, rows);
        }
        return rs.getResultSetRaw().relative(rows);
    }

    /** 将 resultSet 的 previous 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_previous(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_previous(this, rs);
        }

        return rs.getResultSetRaw()
                .previous();
    }

    /** 将 resultSet 的 setFetchDirection 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_setFetchDirection(ResultSetProxy rs, int direction) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .resultSet_setFetchDirection(this, rs, direction);
            return;
        }

        rs.getResultSetRaw()
                .setFetchDirection(direction);
    }

    /** 将 resultSet 的 getFetchDirection 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_getFetchDirection(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getFetchDirection(this, rs);
        }

        return rs.getResultSetRaw()
                .getFetchDirection();
    }

    /** 将 resultSet 的 setFetchSize 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_setFetchSize(ResultSetProxy rs, int rows) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .resultSet_setFetchSize(this, rs, rows);
            return;
        }

        rs.getResultSetRaw()
                .setFetchSize(rows);
    }

    /** 将 resultSet 的 getFetchSize 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_getFetchSize(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getFetchSize(this, rs);
        }

        return rs.getResultSetRaw()
                .getFetchSize();
    }

    /** 将 resultSet 的 getType 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_getType(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getType(this, rs);
        }

        return rs.getResultSetRaw()
                .getType();
    }

    /** 将 resultSet 的 getConcurrency 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSet_getConcurrency(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_getConcurrency(this, rs);
        }

        return rs.getResultSetRaw()
                .getConcurrency();
    }

    /** 将 resultSet 的 rowUpdated 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_rowUpdated(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_rowUpdated(this, rs);
        }

        return rs.getResultSetRaw()
                .rowUpdated();
    }

    /** 将 resultSet 的 rowInserted 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_rowInserted(ResultSetProxy rs) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_rowInserted(this, rs);
        }

        return rs.getResultSetRaw()
                .rowInserted();
    }

    /** 将 resultSet 的 rowDeleted 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSet_rowDeleted(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSet_rowDeleted(this, resultSet);
        }

        return resultSet.getResultSetRaw()
                .rowDeleted();
    }

    /** 将 resultSet 的 updateNull 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_updateNull(ResultSetProxy rs, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNull(this, rs, columnIndex);
            return;

        }

        rs.getResultSetRaw()
                .updateNull(columnIndex);
    }

    /** 将 resultSet 的 updateBoolean 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_updateBoolean(ResultSetProxy rs, int columnIndex, boolean x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter()
                    .resultSet_updateBoolean(this, rs, columnIndex, x);
            return;
        }
        rs.getResultSetRaw()
                .updateBoolean(columnIndex, x);
    }

    /** 将 resultSet 的 updateByte 交给下一个过滤器，链尾调用底层对象的 updateByte。 */
    @Override
    public void resultSet_updateByte(ResultSetProxy resultSet, int columnIndex, byte x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateByte(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateByte(columnIndex, x);
    }

    /** 将 resultSet 的 updateShort 交给下一个过滤器，链尾调用底层对象的 updateShort。 */
    @Override
    public void resultSet_updateShort(ResultSetProxy resultSet, int columnIndex, short x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateShort(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateShort(columnIndex, x);
    }

    /** 将 resultSet 的 updateInt 交给下一个过滤器，链尾调用底层对象的 updateInt。 */
    @Override
    public void resultSet_updateInt(ResultSetProxy resultSet, int columnIndex, int x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateInt(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateInt(columnIndex, x);
    }

    /** 将 resultSet 的 updateLong 交给下一个过滤器，链尾调用底层对象的 updateLong。 */
    @Override
    public void resultSet_updateLong(ResultSetProxy resultSet, int columnIndex, long x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateLong(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateLong(columnIndex, x);
    }

    /** 将 resultSet 的 updateFloat 交给下一个过滤器，链尾调用底层对象的 updateFloat。 */
    @Override
    public void resultSet_updateFloat(ResultSetProxy resultSet, int columnIndex, float x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateFloat(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateFloat(columnIndex, x);
    }

    /** 将 resultSet 的 updateDouble 交给下一个过滤器，链尾调用底层对象的 updateDouble。 */
    @Override
    public void resultSet_updateDouble(ResultSetProxy resultSet, int columnIndex, double x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateDouble(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateDouble(columnIndex, x);
    }

    /** 将 resultSet 的 updateBigDecimal 交给下一个过滤器，链尾调用底层对象的 updateBigDecimal。 */
    @Override
    public void resultSet_updateBigDecimal(ResultSetProxy resultSet,
                                           int columnIndex,
                                           BigDecimal x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBigDecimal(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateBigDecimal(columnIndex, x);
    }

    /** 将 resultSet 的 updateString 交给下一个过滤器，链尾调用底层对象的 updateString。 */
    @Override
    public void resultSet_updateString(ResultSetProxy resultSet, int columnIndex, String x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateString(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateString(columnIndex, x);
    }

    /** 将 resultSet 的 updateBytes 交给下一个过滤器，链尾调用底层对象的 updateBytes。 */
    @Override
    public void resultSet_updateBytes(ResultSetProxy resultSet, int columnIndex, byte[] x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBytes(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateBytes(columnIndex, x);
    }

    /** 将 resultSet 的 updateDate 交给下一个过滤器，链尾调用底层对象的 updateDate。 */
    @Override
    public void resultSet_updateDate(ResultSetProxy resultSet, int columnIndex, java.sql.Date x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateDate(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateDate(columnIndex, x);
    }

    /** 将 resultSet 的 updateTime 交给下一个过滤器，链尾调用底层对象的 updateTime。 */
    @Override
    public void resultSet_updateTime(ResultSetProxy resultSet, int columnIndex, java.sql.Time x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateTime(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateTime(columnIndex, x);
    }

    /** 将 resultSet 的 updateTimestamp 交给下一个过滤器，链尾调用底层对象的 updateTimestamp。 */
    @Override
    public void resultSet_updateTimestamp(ResultSetProxy resultSet, int columnIndex, java.sql.Timestamp x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateTimestamp(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateTimestamp(columnIndex, x);
    }

    /** 将 resultSet 的 updateAsciiStream 交给下一个过滤器，链尾调用底层对象的 updateAsciiStream。 */
    @Override
    public void resultSet_updateAsciiStream(ResultSetProxy resultSet,
                                            int columnIndex,
                                            java.io.InputStream x,
                                            int length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateAsciiStream(this, resultSet, columnIndex, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateAsciiStream(columnIndex, x, length);
    }

    /** 将 resultSet 的 updateBinaryStream 交给下一个过滤器，链尾调用底层对象的 updateBinaryStream。 */
    @Override
    public void resultSet_updateBinaryStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x,
                                             int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBinaryStream(this, resultSet, columnIndex, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateBinaryStream(columnIndex, x, length);
    }

    /** 将 resultSet 的 updateCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateCharacterStream。 */
    @Override
    public void resultSet_updateCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x, int length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateCharacterStream(this, resultSet, columnIndex, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateCharacterStream(columnIndex, x, length);
    }

    /** 将 resultSet 的 updateObject 交给下一个过滤器，链尾调用底层对象的 updateObject。 */
    @Override
    public void resultSet_updateObject(ResultSetProxy resultSet, int columnIndex, Object x, int scaleOrLength)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateObject(this, resultSet, columnIndex, x, scaleOrLength);
            return;
        }
        resultSet.getResultSetRaw().updateObject(columnIndex, x, scaleOrLength);
    }

    /** 将 resultSet 的 updateObject 交给下一个过滤器，链尾调用底层对象的 updateObject。 */
    @Override
    public void resultSet_updateObject(ResultSetProxy resultSet, int columnIndex, Object x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateObject(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateObject(columnIndex, x);
    }

    /** 将 resultSet 的 updateNull 交给下一个过滤器，链尾调用底层对象的 updateNull。 */
    @Override
    public void resultSet_updateNull(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNull(this, resultSet, columnLabel);
            return;
        }
        resultSet.getResultSetRaw().updateNull(columnLabel);
    }

    /** 将 resultSet 的 updateBoolean 交给下一个过滤器，链尾调用底层对象的 updateBoolean。 */
    @Override
    public void resultSet_updateBoolean(ResultSetProxy resultSet, String columnLabel, boolean x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBoolean(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateBoolean(columnLabel, x);
    }

    /** 将 resultSet 的 updateByte 交给下一个过滤器，链尾调用底层对象的 updateByte。 */
    @Override
    public void resultSet_updateByte(ResultSetProxy resultSet, String columnLabel, byte x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateByte(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateByte(columnLabel, x);
    }

    /** 将 resultSet 的 updateShort 交给下一个过滤器，链尾调用底层对象的 updateShort。 */
    @Override
    public void resultSet_updateShort(ResultSetProxy resultSet, String columnLabel, short x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateShort(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateShort(columnLabel, x);
    }

    /** 将 resultSet 的 updateInt 交给下一个过滤器，链尾调用底层对象的 updateInt。 */
    @Override
    public void resultSet_updateInt(ResultSetProxy resultSet, String columnLabel, int x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateInt(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateInt(columnLabel, x);
    }

    /** 将 resultSet 的 updateLong 交给下一个过滤器，链尾调用底层对象的 updateLong。 */
    @Override
    public void resultSet_updateLong(ResultSetProxy resultSet, String columnLabel, long x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateLong(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateLong(columnLabel, x);
    }

    /** 将 resultSet 的 updateFloat 交给下一个过滤器，链尾调用底层对象的 updateFloat。 */
    @Override
    public void resultSet_updateFloat(ResultSetProxy resultSet, String columnLabel, float x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateFloat(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateFloat(columnLabel, x);
    }

    /** 将 resultSet 的 updateDouble 交给下一个过滤器，链尾调用底层对象的 updateDouble。 */
    @Override
    public void resultSet_updateDouble(ResultSetProxy resultSet, String columnLabel, double x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateDouble(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateDouble(columnLabel, x);
    }

    /** 将 resultSet 的 updateBigDecimal 交给下一个过滤器，链尾调用底层对象的 updateBigDecimal。 */
    @Override
    public void resultSet_updateBigDecimal(ResultSetProxy resultSet, String columnLabel, BigDecimal x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBigDecimal(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateBigDecimal(columnLabel, x);
    }

    /** 将 resultSet 的 updateString 交给下一个过滤器，链尾调用底层对象的 updateString。 */
    @Override
    public void resultSet_updateString(ResultSetProxy resultSet, String columnLabel, String x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateString(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateString(columnLabel, x);
    }

    /** 将 resultSet 的 updateBytes 交给下一个过滤器，链尾调用底层对象的 updateBytes。 */
    @Override
    public void resultSet_updateBytes(ResultSetProxy resultSet, String columnLabel, byte[] x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBytes(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateBytes(columnLabel, x);
    }

    /** 将 resultSet 的 updateDate 交给下一个过滤器，链尾调用底层对象的 updateDate。 */
    @Override
    public void resultSet_updateDate(ResultSetProxy resultSet,
                                     String columnLabel,
                                     java.sql.Date x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateDate(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateDate(columnLabel, x);
    }

    /** 将 resultSet 的 updateTime 交给下一个过滤器，链尾调用底层对象的 updateTime。 */
    @Override
    public void resultSet_updateTime(ResultSetProxy resultSet,
                                     String columnLabel,
                                     java.sql.Time x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateTime(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateTime(columnLabel, x);
    }

    /** 将 resultSet 的 updateTimestamp 交给下一个过滤器，链尾调用底层对象的 updateTimestamp。 */
    @Override
    public void resultSet_updateTimestamp(ResultSetProxy resultSet, String columnLabel, java.sql.Timestamp x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateTimestamp(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateTimestamp(columnLabel, x);
    }

    /** 将 resultSet 的 updateAsciiStream 交给下一个过滤器，链尾调用底层对象的 updateAsciiStream。 */
    @Override
    public void resultSet_updateAsciiStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x,
                                            int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateAsciiStream(this, resultSet, columnLabel, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateAsciiStream(columnLabel, x, length);
    }

    /** 将 resultSet 的 updateBinaryStream 交给下一个过滤器，链尾调用底层对象的 updateBinaryStream。 */
    @Override
    public void resultSet_updateBinaryStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x,
                                             int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBinaryStream(this, resultSet, columnLabel, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateBinaryStream(columnLabel, x, length);
    }

    /** 将 resultSet 的 updateCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateCharacterStream。 */
    @Override
    public void resultSet_updateCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader,
                                                int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateCharacterStream(this, resultSet, columnLabel, reader, length);
            return;
        }
        resultSet.getResultSetRaw().updateCharacterStream(columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateObject 交给下一个过滤器，链尾调用底层对象的 updateObject。 */
    @Override
    public void resultSet_updateObject(ResultSetProxy resultSet, String columnLabel, Object x, int scaleOrLength)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateObject(this, resultSet, columnLabel, x, scaleOrLength);
            return;
        }
        resultSet.getResultSetRaw().updateObject(columnLabel, x, scaleOrLength);
    }

    /** 将 resultSet 的 updateObject 交给下一个过滤器，链尾调用底层对象的 updateObject。 */
    @Override
    public void resultSet_updateObject(ResultSetProxy resultSet, String columnLabel, Object x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateObject(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateObject(columnLabel, x);
    }

    /** 将 resultSet 的 insertRow 交给下一个过滤器，链尾调用底层对象的 insertRow。 */
    @Override
    public void resultSet_insertRow(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_insertRow(this, resultSet);
            return;
        }
        resultSet.getResultSetRaw().insertRow();
    }

    /** 将 resultSet 的 updateRow 交给下一个过滤器，链尾调用底层对象的 updateRow。 */
    @Override
    public void resultSet_updateRow(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateRow(this, resultSet);
            return;
        }
        resultSet.getResultSetRaw().updateRow();
    }

    /** 将 resultSet 的 deleteRow 交给下一个过滤器，链尾调用底层对象的 deleteRow。 */
    @Override
    public void resultSet_deleteRow(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_deleteRow(this, resultSet);
            return;
        }
        resultSet.getResultSetRaw().deleteRow();
    }

    /** 将 resultSet 的 refreshRow 交给下一个过滤器，链尾调用底层对象的 refreshRow。 */
    @Override
    public void resultSet_refreshRow(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_refreshRow(this, resultSet);
            return;
        }
        resultSet.getResultSetRaw().refreshRow();
    }

    /** 将 resultSet 的 cancelRowUpdates 交给下一个过滤器，链尾调用底层对象的 cancelRowUpdates。 */
    @Override
    public void resultSet_cancelRowUpdates(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_cancelRowUpdates(this, resultSet);
            return;
        }
        resultSet.getResultSetRaw().cancelRowUpdates();
    }

    /** 将 resultSet 的 moveToInsertRow 交给下一个过滤器，链尾调用底层对象的 moveToInsertRow。 */
    @Override
    public void resultSet_moveToInsertRow(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_moveToInsertRow(this, resultSet);
            return;
        }
        resultSet.getResultSetRaw().moveToInsertRow();
    }

    /** 将 resultSet 的 moveToCurrentRow 交给下一个过滤器，链尾调用底层对象的 moveToCurrentRow。 */
    @Override
    public void resultSet_moveToCurrentRow(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_moveToCurrentRow(this, resultSet);
            return;
        }
        resultSet.getResultSetRaw().moveToCurrentRow();
    }

    /** 将 resultSet 的 getStatement 交给下一个过滤器，链尾调用底层对象的 getStatement。 */
    @Override
    public Statement resultSet_getStatement(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getStatement(this, resultSet);
        }
        return resultSet.getResultSetRaw().getStatement();
    }

    /** 将 resultSet 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public Object resultSet_getObject(ResultSetProxy resultSet, int columnIndex, java.util.Map<String, Class<?>> map)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getObject(this, resultSet, columnIndex, map);
        }

        Object obj = resultSet.getResultSetRaw().getObject(columnIndex, map);

        if (obj instanceof ResultSet) {
            StatementProxy statement = resultSet.getStatementProxy();
            return new ResultSetProxyImpl(statement, (ResultSet) obj, dataSource.createResultSetId(),
                    statement.getLastExecuteSql());
        }

        if (obj instanceof Clob) {
            return wrap(resultSet.getStatementProxy(), (Clob) obj);
        }

        return obj;
    }

    /** 将 resultSet 的 getRef 交给下一个过滤器，链尾调用底层对象的 getRef。 */
    @Override
    public Ref resultSet_getRef(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getRef(this, resultSet, columnIndex);
        }
        return resultSet.getResultSetRaw().getRef(columnIndex);
    }

    /** 将 resultSet 的 getBlob 交给下一个过滤器，链尾调用底层对象的 getBlob。 */
    @Override
    public Blob resultSet_getBlob(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getBlob(this, resultSet, columnIndex);
        }
        return resultSet.getResultSetRaw().getBlob(columnIndex);
    }

    /** 将 resultSet 的 getClob 交给下一个过滤器，链尾调用底层对象的 getClob。 */
    @Override
    public Clob resultSet_getClob(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getClob(this, resultSet, columnIndex);
        }

        Clob clob = resultSet.getResultSetRaw().getClob(columnIndex);

        return wrap(resultSet.getStatementProxy(), clob);
    }

    /** 将 resultSet 的 getArray 交给下一个过滤器，链尾调用底层对象的 getArray。 */
    @Override
    public Array resultSet_getArray(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getArray(this, resultSet, columnIndex);
        }

        Array rawArray = resultSet.getResultSetRaw().getArray(columnIndex);

        return rawArray;
    }

    /** 将 resultSet 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public Object resultSet_getObject(ResultSetProxy resultSet, String columnLabel, java.util.Map<String, Class<?>> map)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getObject(this, resultSet, columnLabel, map);
        }

        Object obj = resultSet.getResultSetRaw().getObject(columnLabel, map);

        if (obj instanceof ResultSet) {
            StatementProxy statement = resultSet.getStatementProxy();
            return new ResultSetProxyImpl(statement, (ResultSet) obj, dataSource.createResultSetId(),
                    statement.getLastExecuteSql());
        }

        if (obj instanceof Clob) {
            return wrap(resultSet.getStatementProxy(), (Clob) obj);
        }

        return obj;
    }

    /** 将 resultSet 的 getRef 交给下一个过滤器，链尾调用底层对象的 getRef。 */
    @Override
    public Ref resultSet_getRef(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getRef(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getRef(columnLabel);
    }

    /** 将 resultSet 的 getBlob 交给下一个过滤器，链尾调用底层对象的 getBlob。 */
    @Override
    public Blob resultSet_getBlob(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getBlob(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getBlob(columnLabel);
    }

    /** 将 resultSet 的 getClob 交给下一个过滤器，链尾调用底层对象的 getClob。 */
    @Override
    public Clob resultSet_getClob(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getClob(this, resultSet, columnLabel);
        }

        Clob clob = resultSet.getResultSetRaw().getClob(columnLabel);

        return wrap(resultSet.getStatementProxy(), clob);
    }

    /** 将 resultSet 的 getArray 交给下一个过滤器，链尾调用底层对象的 getArray。 */
    @Override
    public Array resultSet_getArray(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getArray(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getArray(columnLabel);
    }

    /** 将 resultSet 的 getDate 交给下一个过滤器，链尾调用底层对象的 getDate。 */
    @Override
    public java.sql.Date resultSet_getDate(ResultSetProxy resultSet,
                                           int columnIndex,
                                           Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getDate(this, resultSet, columnIndex, cal);
        }
        return resultSet.getResultSetRaw().getDate(columnIndex, cal);
    }

    /** 将 resultSet 的 getDate 交给下一个过滤器，链尾调用底层对象的 getDate。 */
    @Override
    public java.sql.Date resultSet_getDate(ResultSetProxy resultSet, String columnLabel, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getDate(this, resultSet, columnLabel, cal);
        }
        return resultSet.getResultSetRaw().getDate(columnLabel, cal);
    }

    /** 将 resultSet 的 getTime 交给下一个过滤器，链尾调用底层对象的 getTime。 */
    @Override
    public java.sql.Time resultSet_getTime(ResultSetProxy resultSet,
                                           int columnIndex,
                                           Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getTime(this, resultSet, columnIndex, cal);
        }
        return resultSet.getResultSetRaw().getTime(columnIndex, cal);
    }

    /** 将 resultSet 的 getTime 交给下一个过滤器，链尾调用底层对象的 getTime。 */
    @Override
    public java.sql.Time resultSet_getTime(ResultSetProxy resultSet, String columnLabel, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getTime(this, resultSet, columnLabel, cal);
        }
        return resultSet.getResultSetRaw().getTime(columnLabel, cal);
    }

    /** 将 resultSet 的 getTimestamp 交给下一个过滤器，链尾调用底层对象的 getTimestamp。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy resultSet, int columnIndex, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getTimestamp(this, resultSet, columnIndex, cal);
        }
        return resultSet.getResultSetRaw().getTimestamp(columnIndex, cal);
    }

    /** 将 resultSet 的 getTimestamp 交给下一个过滤器，链尾调用底层对象的 getTimestamp。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy resultSet, String columnLabel, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getTimestamp(this, resultSet, columnLabel, cal);
        }
        return resultSet.getResultSetRaw().getTimestamp(columnLabel, cal);
    }

    /** 将 resultSet 的 getURL 交给下一个过滤器，链尾调用底层对象的 getURL。 */
    @Override
    public java.net.URL resultSet_getURL(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getURL(this, resultSet, columnIndex);
        }
        return resultSet.getResultSetRaw().getURL(columnIndex);
    }

    /** 将 resultSet 的 getURL 交给下一个过滤器，链尾调用底层对象的 getURL。 */
    @Override
    public java.net.URL resultSet_getURL(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getURL(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getURL(columnLabel);
    }

    /** 将 resultSet 的 updateRef 交给下一个过滤器，链尾调用底层对象的 updateRef。 */
    @Override
    public void resultSet_updateRef(ResultSetProxy resultSet, int columnIndex, java.sql.Ref x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateRef(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateRef(columnIndex, x);
    }

    /** 将 resultSet 的 updateRef 交给下一个过滤器，链尾调用底层对象的 updateRef。 */
    @Override
    public void resultSet_updateRef(ResultSetProxy resultSet, String columnLabel, java.sql.Ref x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateRef(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateRef(columnLabel, x);
    }

    /** 将 resultSet 的 updateBlob 交给下一个过滤器，链尾调用底层对象的 updateBlob。 */
    @Override
    public void resultSet_updateBlob(ResultSetProxy resultSet, int columnIndex, Blob x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBlob(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateBlob(columnIndex, x);
    }

    /** 将 resultSet 的 updateBlob 交给下一个过滤器，链尾调用底层对象的 updateBlob。 */
    @Override
    public void resultSet_updateBlob(ResultSetProxy resultSet, String columnLabel, Blob x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBlob(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateBlob(columnLabel, x);
    }

    /** 将 resultSet 的 updateClob 交给下一个过滤器，链尾调用底层对象的 updateClob。 */
    @Override
    public void resultSet_updateClob(ResultSetProxy resultSet, int columnIndex, Clob x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateClob(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateClob(columnIndex, x);
    }

    /** 将 resultSet 的 updateClob 交给下一个过滤器，链尾调用底层对象的 updateClob。 */
    @Override
    public void resultSet_updateClob(ResultSetProxy resultSet, String columnLabel, Clob x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateClob(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateClob(columnLabel, x);
    }

    /** 将 resultSet 的 updateArray 交给下一个过滤器，链尾调用底层对象的 updateArray。 */
    @Override
    public void resultSet_updateArray(ResultSetProxy resultSet, int columnIndex, java.sql.Array x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateArray(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateArray(columnIndex, x);
    }

    /** 将 resultSet 的 updateArray 交给下一个过滤器，链尾调用底层对象的 updateArray。 */
    @Override
    public void resultSet_updateArray(ResultSetProxy resultSet, String columnLabel, java.sql.Array x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateArray(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateArray(columnLabel, x);
    }

    /** 将 resultSet 的 getRowId 交给下一个过滤器，链尾调用底层对象的 getRowId。 */
    @Override
    public RowId resultSet_getRowId(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getRowId(this, resultSet, columnIndex);
        }
        return resultSet.getResultSetRaw().getRowId(columnIndex);
    }

    /** 将 resultSet 的 getRowId 交给下一个过滤器，链尾调用底层对象的 getRowId。 */
    @Override
    public RowId resultSet_getRowId(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getRowId(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getRowId(columnLabel);
    }

    /** 将 resultSet 的 updateRowId 交给下一个过滤器，链尾调用底层对象的 updateRowId。 */
    @Override
    public void resultSet_updateRowId(ResultSetProxy resultSet, int columnIndex, RowId x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateRowId(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateRowId(columnIndex, x);
    }

    /** 将 resultSet 的 updateRowId 交给下一个过滤器，链尾调用底层对象的 updateRowId。 */
    @Override
    public void resultSet_updateRowId(ResultSetProxy resultSet, String columnLabel, RowId x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateRowId(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateRowId(columnLabel, x);
    }

    /** 将 resultSet 的 getHoldability 交给下一个过滤器，链尾调用底层对象的 getHoldability。 */
    @Override
    public int resultSet_getHoldability(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getHoldability(this, resultSet);
        }
        return resultSet.getResultSetRaw().getHoldability();
    }

    /** 将 resultSet 的 isClosed 交给下一个过滤器，链尾调用底层对象的 isClosed。 */
    @Override
    public boolean resultSet_isClosed(ResultSetProxy resultSet) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_isClosed(this, resultSet);
        }
        return resultSet.getResultSetRaw().isClosed();
    }

    /** 将 resultSet 的 updateNString 交给下一个过滤器，链尾调用底层对象的 updateNString。 */
    @Override
    public void resultSet_updateNString(ResultSetProxy resultSet, int columnIndex, String x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNString(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateNString(columnIndex, x);
    }

    /** 将 resultSet 的 updateNString 交给下一个过滤器，链尾调用底层对象的 updateNString。 */
    @Override
    public void resultSet_updateNString(ResultSetProxy resultSet, String columnLabel, String nString)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNString(this, resultSet, columnLabel, nString);
            return;
        }
        resultSet.getResultSetRaw().updateNString(columnLabel, nString);
    }

    /** 将 resultSet 的 updateNClob 交给下一个过滤器，链尾调用底层对象的 updateNClob。 */
    @Override
    public void resultSet_updateNClob(ResultSetProxy resultSet, int columnIndex, NClob x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNClob(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateNClob(columnIndex, x);
    }

    /** 将 resultSet 的 updateNClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void resultSet_updateNClob(ResultSetProxy resultSet, String columnLabel, NClob x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNClob(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw()
                .updateNClob(columnLabel, x);
    }

    /** 将 resultSet 的 getNClob 交给下一个过滤器，链尾调用底层对象的 getNClob。 */
    @Override
    public NClob resultSet_getNClob(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getNClob(this, resultSet, columnIndex);
        }

        NClob nclob = resultSet.getResultSetRaw().getNClob(columnIndex);

        return wrap(resultSet.getStatementProxy().getConnectionProxy(), nclob);
    }

    /** 将 resultSet 的 getNClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public NClob resultSet_getNClob(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getNClob(this, resultSet, columnLabel);
        }

        NClob nclob = resultSet.getResultSetRaw()
                .getNClob(columnLabel);

        return wrap(resultSet.getStatementProxy().getConnectionProxy(), nclob);
    }

    /** 将 resultSet 的 getSQLXML 交给下一个过滤器，链尾调用底层对象的 getSQLXML。 */
    @Override
    public SQLXML resultSet_getSQLXML(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getSQLXML(this, resultSet, columnIndex);
        }

        return resultSet.getResultSetRaw().getSQLXML(columnIndex);
    }

    /** 将 resultSet 的 getSQLXML 交给下一个过滤器，链尾调用底层对象的 getSQLXML。 */
    @Override
    public SQLXML resultSet_getSQLXML(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getSQLXML(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getSQLXML(columnLabel);
    }

    /** 将 resultSet 的 updateSQLXML 交给下一个过滤器，链尾调用底层对象的 updateSQLXML。 */
    @Override
    public void resultSet_updateSQLXML(ResultSetProxy resultSet,
                                       int columnIndex,
                                       SQLXML xmlObject) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateSQLXML(this, resultSet, columnIndex, xmlObject);
            return;
        }
        resultSet.getResultSetRaw().updateSQLXML(columnIndex, xmlObject);
    }

    /** 将 resultSet 的 updateSQLXML 交给下一个过滤器，链尾调用底层对象的 updateSQLXML。 */
    @Override
    public void resultSet_updateSQLXML(ResultSetProxy resultSet, String columnLabel, SQLXML xmlObject)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateSQLXML(this, resultSet, columnLabel, xmlObject);
            return;
        }
        resultSet.getResultSetRaw().updateSQLXML(columnLabel, xmlObject);
    }

    /** 将 resultSet 的 getNString 交给下一个过滤器，链尾调用底层对象的 getNString。 */
    @Override
    public String resultSet_getNString(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getNString(this, resultSet, columnIndex);
        }
        return resultSet.getResultSetRaw().getNString(columnIndex);
    }

    /** 将 resultSet 的 getNString 交给下一个过滤器，链尾调用底层对象的 getNString。 */
    @Override
    public String resultSet_getNString(ResultSetProxy resultSet, String columnLabel) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getNString(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getNString(columnLabel);
    }

    /** 将 resultSet 的 getNCharacterStream 交给下一个过滤器，链尾调用底层对象的 getNCharacterStream。 */
    @Override
    public java.io.Reader resultSet_getNCharacterStream(ResultSetProxy resultSet, int columnIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getNCharacterStream(this, resultSet, columnIndex);
        }
        return resultSet.getResultSetRaw().getNCharacterStream(columnIndex);
    }

    /** 将 resultSet 的 getNCharacterStream 交给下一个过滤器，链尾调用底层对象的 getNCharacterStream。 */
    @Override
    public java.io.Reader resultSet_getNCharacterStream(ResultSetProxy resultSet, String columnLabel)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSet_getNCharacterStream(this, resultSet, columnLabel);
        }
        return resultSet.getResultSetRaw().getNCharacterStream(columnLabel);
    }

    /** 将 resultSet 的 updateNCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateNCharacterStream。 */
    @Override
    public void resultSet_updateNCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x,
                                                 long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNCharacterStream(this, resultSet, columnIndex, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateNCharacterStream(columnIndex, x, length);
    }

    /** 将 resultSet 的 updateNCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateNCharacterStream。 */
    @Override
    public void resultSet_updateNCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader,
                                                 long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNCharacterStream(this, resultSet, columnLabel, reader, length);
            return;
        }
        resultSet.getResultSetRaw().updateNCharacterStream(columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateAsciiStream 交给下一个过滤器，链尾调用底层对象的 updateAsciiStream。 */
    @Override
    public void resultSet_updateAsciiStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x,
                                            long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateAsciiStream(this, resultSet, columnIndex, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateAsciiStream(columnIndex, x, length);
    }

    /** 将 resultSet 的 updateBinaryStream 交给下一个过滤器，链尾调用底层对象的 updateBinaryStream。 */
    @Override
    public void resultSet_updateBinaryStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x,
                                             long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBinaryStream(this, resultSet, columnIndex, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateBinaryStream(columnIndex, x, length);
    }

    /** 将 resultSet 的 updateCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateCharacterStream。 */
    @Override
    public void resultSet_updateCharacterStream(ResultSetProxy resultSet,
                                                int columnIndex,
                                                java.io.Reader x,
                                                long length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateCharacterStream(this, resultSet, columnIndex, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateCharacterStream(columnIndex, x, length);
    }

    /** 将 resultSet 的 updateAsciiStream 交给下一个过滤器，链尾调用底层对象的 updateAsciiStream。 */
    @Override
    public void resultSet_updateAsciiStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x,
                                            long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateAsciiStream(this, resultSet, columnLabel, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateAsciiStream(columnLabel, x, length);
    }

    /** 将 resultSet 的 updateBinaryStream 交给下一个过滤器，链尾调用底层对象的 updateBinaryStream。 */
    @Override
    public void resultSet_updateBinaryStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x,
                                             long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBinaryStream(this, resultSet, columnLabel, x, length);
            return;
        }
        resultSet.getResultSetRaw().updateBinaryStream(columnLabel, x, length);
    }

    /** 将 resultSet 的 updateCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateCharacterStream。 */
    @Override
    public void resultSet_updateCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader,
                                                long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateCharacterStream(this, resultSet, columnLabel, reader, length);
            return;
        }
        resultSet.getResultSetRaw().updateCharacterStream(columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateBlob 交给下一个过滤器，链尾调用底层对象的 updateBlob。 */
    @Override
    public void resultSet_updateBlob(ResultSetProxy resultSet, int columnIndex, InputStream inputStream, long length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBlob(this, resultSet, columnIndex, inputStream, length);
            return;
        }
        resultSet.getResultSetRaw().updateBlob(columnIndex, inputStream, length);
    }

    /** 将 resultSet 的 updateBlob 交给下一个过滤器，链尾调用底层对象的 updateBlob。 */
    @Override
    public void resultSet_updateBlob(ResultSetProxy resultSet, String columnLabel, InputStream inputStream, long length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBlob(this, resultSet, columnLabel, inputStream, length);
            return;
        }
        resultSet.getResultSetRaw().updateBlob(columnLabel, inputStream, length);
    }

    /** 将 resultSet 的 updateClob 交给下一个过滤器，链尾调用底层对象的 updateClob。 */
    @Override
    public void resultSet_updateClob(ResultSetProxy resultSet, int columnIndex, Reader reader, long length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateClob(this, resultSet, columnIndex, reader, length);
            return;
        }
        resultSet.getResultSetRaw().updateClob(columnIndex, reader, length);
    }

    /** 将 resultSet 的 updateClob 交给下一个过滤器，链尾调用底层对象的 updateClob。 */
    @Override
    public void resultSet_updateClob(ResultSetProxy resultSet, String columnLabel, Reader reader, long length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateClob(this, resultSet, columnLabel, reader, length);
            return;
        }
        resultSet.getResultSetRaw().updateClob(columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateNClob 交给下一个过滤器，链尾调用底层对象的 updateNClob。 */
    @Override
    public void resultSet_updateNClob(ResultSetProxy resultSet, int columnIndex, Reader reader, long length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNClob(this, resultSet, columnIndex, reader, length);
            return;
        }
        resultSet.getResultSetRaw().updateNClob(columnIndex, reader, length);
    }

    /** 将 resultSet 的 updateNClob 交给下一个过滤器，链尾调用底层对象的 updateNClob。 */
    @Override
    public void resultSet_updateNClob(ResultSetProxy resultSet, String columnLabel, Reader reader, long length)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNClob(this, resultSet, columnLabel, reader, length);
            return;
        }
        resultSet.getResultSetRaw().updateNClob(columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateNCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateNCharacterStream。 */
    @Override
    public void resultSet_updateNCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNCharacterStream(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateNCharacterStream(columnIndex, x);
    }

    /** 将 resultSet 的 updateNCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateNCharacterStream。 */
    @Override
    public void resultSet_updateNCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNCharacterStream(this, resultSet, columnLabel, reader);
            return;
        }
        resultSet.getResultSetRaw().updateNCharacterStream(columnLabel, reader);
    }

    /** 将 resultSet 的 updateAsciiStream 交给下一个过滤器，链尾调用底层对象的 updateAsciiStream。 */
    @Override
    public void resultSet_updateAsciiStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateAsciiStream(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateAsciiStream(columnIndex, x);
    }

    /** 将 resultSet 的 updateBinaryStream 交给下一个过滤器，链尾调用底层对象的 updateBinaryStream。 */
    @Override
    public void resultSet_updateBinaryStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBinaryStream(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateBinaryStream(columnIndex, x);
    }

    /** 将 resultSet 的 updateCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateCharacterStream。 */
    @Override
    public void resultSet_updateCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateCharacterStream(this, resultSet, columnIndex, x);
            return;
        }
        resultSet.getResultSetRaw().updateCharacterStream(columnIndex, x);
    }

    /** 将 resultSet 的 updateAsciiStream 交给下一个过滤器，链尾调用底层对象的 updateAsciiStream。 */
    @Override
    public void resultSet_updateAsciiStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateAsciiStream(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateAsciiStream(columnLabel, x);
    }

    /** 将 resultSet 的 updateBinaryStream 交给下一个过滤器，链尾调用底层对象的 updateBinaryStream。 */
    @Override
    public void resultSet_updateBinaryStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBinaryStream(this, resultSet, columnLabel, x);
            return;
        }
        resultSet.getResultSetRaw().updateBinaryStream(columnLabel, x);
    }

    /** 将 resultSet 的 updateCharacterStream 交给下一个过滤器，链尾调用底层对象的 updateCharacterStream。 */
    @Override
    public void resultSet_updateCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateCharacterStream(this, resultSet, columnLabel, reader);
            return;
        }
        resultSet.getResultSetRaw().updateCharacterStream(columnLabel, reader);
    }

    /** 将 resultSet 的 updateBlob 交给下一个过滤器，链尾调用底层对象的 updateBlob。 */
    @Override
    public void resultSet_updateBlob(ResultSetProxy resultSet, int columnIndex, InputStream inputStream)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBlob(this, resultSet, columnIndex, inputStream);
            return;
        }
        resultSet.getResultSetRaw().updateBlob(columnIndex, inputStream);
    }

    /** 将 resultSet 的 updateBlob 交给下一个过滤器，链尾调用底层对象的 updateBlob。 */
    @Override
    public void resultSet_updateBlob(ResultSetProxy resultSet, String columnLabel, InputStream inputStream)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateBlob(this, resultSet, columnLabel, inputStream);
            return;
        }
        resultSet.getResultSetRaw().updateBlob(columnLabel, inputStream);
    }

    /** 将 resultSet 的 updateClob 交给下一个过滤器，链尾调用底层对象的 updateClob。 */
    @Override
    public void resultSet_updateClob(ResultSetProxy resultSet, int columnIndex, Reader reader) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateClob(this, resultSet, columnIndex, reader);
            return;
        }
        resultSet.getResultSetRaw().updateClob(columnIndex, reader);
    }

    /** 将 resultSet 的 updateClob 交给下一个过滤器，链尾调用底层对象的 updateClob。 */
    @Override
    public void resultSet_updateClob(ResultSetProxy resultSet, String columnLabel, Reader reader) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateClob(this, resultSet, columnLabel, reader);
            return;
        }
        resultSet.getResultSetRaw().updateClob(columnLabel, reader);
    }

    /** 将 resultSet 的 updateNClob 交给下一个过滤器，链尾调用底层对象的 updateNClob。 */
    @Override
    public void resultSet_updateNClob(ResultSetProxy resultSet, int columnIndex, Reader reader) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNClob(this, resultSet, columnIndex, reader);
            return;
        }
        resultSet.getResultSetRaw().updateNClob(columnIndex, reader);
    }

    /** 将 resultSet 的 updateNClob 交给下一个过滤器，链尾调用底层对象的 updateNClob。 */
    @Override
    public void resultSet_updateNClob(ResultSetProxy resultSet, String columnLabel, Reader reader) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().resultSet_updateNClob(this, resultSet, columnLabel, reader);
            return;
        }
        resultSet.getResultSetRaw().updateNClob(columnLabel, reader);
    }

    // //////////////////////////////////////// statement
    /** 将 statement 的 executeQuery 交给下一个过滤器，链尾调用底层对象的 executeQuery。 */
    @Override
    public ResultSetProxy statement_executeQuery(StatementProxy statement, String sql) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_executeQuery(this, statement, sql);
        }

        ResultSet resultSet = statement.getRawObject().executeQuery(sql);

        if (resultSet == null) {
            return null;
        }

        return new ResultSetProxyImpl(statement, resultSet, dataSource.createResultSetId(),
                statement.getLastExecuteSql());
    }

    /** 将 statement 的 executeUpdate 交给下一个过滤器，链尾调用底层对象的 executeUpdate。 */
    @Override
    public int statement_executeUpdate(StatementProxy statement, String sql) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_executeUpdate(this, statement, sql);
        }
        return statement.getRawObject().executeUpdate(sql);
    }

    /** 将 statement 的 close 交给下一个过滤器，链尾调用底层对象的 close。 */
    @Override
    public void statement_close(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_close(this, statement);
            return;
        }
        statement.getRawObject().close();
    }

    /** 将 statement 的 getMaxFieldSize 交给下一个过滤器，链尾调用底层对象的 getMaxFieldSize。 */
    @Override
    public int statement_getMaxFieldSize(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getMaxFieldSize(this, statement);
        }
        return statement.getRawObject().getMaxFieldSize();
    }

    /** 将 statement 的 setMaxFieldSize 交给下一个过滤器，链尾调用底层对象的 setMaxFieldSize。 */
    @Override
    public void statement_setMaxFieldSize(StatementProxy statement, int max) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setMaxFieldSize(this, statement, max);
            return;
        }
        statement.getRawObject().setMaxFieldSize(max);
    }

    /** 将 statement 的 getMaxRows 交给下一个过滤器，链尾调用底层对象的 getMaxRows。 */
    @Override
    public int statement_getMaxRows(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getMaxRows(this, statement);
        }
        return statement.getRawObject().getMaxRows();
    }

    /** 将 statement 的 setMaxRows 交给下一个过滤器，链尾调用底层对象的 setMaxRows。 */
    @Override
    public void statement_setMaxRows(StatementProxy statement, int max) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setMaxRows(this, statement, max);
            return;
        }
        statement.getRawObject().setMaxRows(max);
    }

    /** 将 statement 的 setEscapeProcessing 交给下一个过滤器，链尾调用底层对象的 setEscapeProcessing。 */
    @Override
    public void statement_setEscapeProcessing(StatementProxy statement, boolean enable) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setEscapeProcessing(this, statement, enable);
            return;
        }
        statement.getRawObject().setEscapeProcessing(enable);
    }

    /** 将 statement 的 getQueryTimeout 交给下一个过滤器，链尾调用底层对象的 getQueryTimeout。 */
    @Override
    public int statement_getQueryTimeout(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getQueryTimeout(this, statement);
        }
        return statement.getRawObject().getQueryTimeout();
    }

    /** 将 statement 的 setQueryTimeout 交给下一个过滤器，链尾调用底层对象的 setQueryTimeout。 */
    @Override
    public void statement_setQueryTimeout(StatementProxy statement, int seconds) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setQueryTimeout(this, statement, seconds);
            return;
        }
        statement.getRawObject().setQueryTimeout(seconds);
    }

    /** 将 statement 的 cancel 交给下一个过滤器，链尾调用底层对象的 cancel。 */
    @Override
    public void statement_cancel(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_cancel(this, statement);
            return;
        }
        statement.getRawObject().cancel();
    }

    /** 将 statement 的 getWarnings 交给下一个过滤器，链尾调用底层对象的 getWarnings。 */
    @Override
    public SQLWarning statement_getWarnings(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getWarnings(this, statement);
        }
        return statement.getRawObject().getWarnings();
    }

    /** 将 statement 的 clearWarnings 交给下一个过滤器，链尾调用底层对象的 clearWarnings。 */
    @Override
    public void statement_clearWarnings(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_clearWarnings(this, statement);
            return;
        }
        statement.getRawObject().clearWarnings();
    }

    /** 将 statement 的 setCursorName 交给下一个过滤器，链尾调用底层对象的 setCursorName。 */
    @Override
    public void statement_setCursorName(StatementProxy statement, String name) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setCursorName(this, statement, name);
            return;
        }
        statement.getRawObject().setCursorName(name);
    }

    /** 将 statement 的 execute 交给下一个过滤器，链尾调用底层对象的 execute。 */
    @Override
    public boolean statement_execute(StatementProxy statement, String sql) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_execute(this, statement, sql);
        }
        return statement.getRawObject().execute(sql);
    }

    /** 将 statement 的 getResultSet 交给下一个过滤器，链尾调用底层对象的 getResultSet。 */
    @Override
    public ResultSetProxy statement_getResultSet(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getResultSet(this, statement);
        }

        ResultSet resultSet = statement.getRawObject().getResultSet();

        if (resultSet == null) {
            return null;
        }

        return new ResultSetProxyImpl(statement, resultSet, dataSource.createResultSetId(),
                statement.getLastExecuteSql());
    }

    /** 将 statement 的 getUpdateCount 交给下一个过滤器，链尾调用底层对象的 getUpdateCount。 */
    @Override
    public int statement_getUpdateCount(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getUpdateCount(this, statement);
        }
        return statement.getRawObject().getUpdateCount();
    }

    /** 将 statement 的 getMoreResults 交给下一个过滤器，链尾调用底层对象的 getMoreResults。 */
    @Override
    public boolean statement_getMoreResults(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getMoreResults(this, statement);
        }
        return statement.getRawObject().getMoreResults();
    }

    /** 将 statement 的 setFetchDirection 交给下一个过滤器，链尾调用底层对象的 setFetchDirection。 */
    @Override
    public void statement_setFetchDirection(StatementProxy statement, int direction) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setFetchDirection(this, statement, direction);
            return;
        }
        statement.getRawObject().setFetchDirection(direction);
    }

    /** 将 statement 的 getFetchDirection 交给下一个过滤器，链尾调用底层对象的 getFetchDirection。 */
    @Override
    public int statement_getFetchDirection(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getFetchDirection(this, statement);
        }
        return statement.getRawObject().getFetchDirection();
    }

    /** 将 statement 的 setFetchSize 交给下一个过滤器，链尾调用底层对象的 setFetchSize。 */
    @Override
    public void statement_setFetchSize(StatementProxy statement, int rows) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setFetchSize(this, statement, rows);
            return;
        }
        statement.getRawObject().setFetchSize(rows);
    }

    /** 将 statement 的 getFetchSize 交给下一个过滤器，链尾调用底层对象的 getFetchSize。 */
    @Override
    public int statement_getFetchSize(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getFetchSize(this, statement);
        }
        return statement.getRawObject().getFetchSize();
    }

    /** 将 statement 的 getResultSetConcurrency 交给下一个过滤器，链尾调用底层对象的 getResultSetConcurrency。 */
    @Override
    public int statement_getResultSetConcurrency(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getResultSetConcurrency(this, statement);
        }
        return statement.getRawObject().getResultSetConcurrency();
    }

    /** 将 statement 的 getResultSetType 交给下一个过滤器，链尾调用底层对象的 getResultSetType。 */
    @Override
    public int statement_getResultSetType(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getResultSetType(this, statement);
        }
        return statement.getRawObject().getResultSetType();
    }

    /** 将 statement 的 addBatch 交给下一个过滤器，链尾调用底层对象的 addBatch。 */
    @Override
    public void statement_addBatch(StatementProxy statement, String sql) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_addBatch(this, statement, sql);
            return;
        }
        statement.getRawObject().addBatch(sql);
    }

    /** 将 statement 的 clearBatch 交给下一个过滤器，链尾调用底层对象的 clearBatch。 */
    @Override
    public void statement_clearBatch(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_clearBatch(this, statement);
            return;
        }
        statement.getRawObject().clearBatch();
    }

    /** 将 statement 的 executeBatch 交给下一个过滤器，链尾调用底层对象的 executeBatch。 */
    @Override
    public int[] statement_executeBatch(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_executeBatch(this, statement);
        }
        return statement.getRawObject().executeBatch();
    }

    /** 将 statement 的 getConnection 交给下一个过滤器，链尾调用底层对象的 getConnection。 */
    @Override
    public Connection statement_getConnection(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getConnection(this, statement);
        }
        return statement.getRawObject().getConnection();
    }

    /** 将 statement 的 getMoreResults 交给下一个过滤器，链尾调用底层对象的 getMoreResults。 */
    @Override
    public boolean statement_getMoreResults(StatementProxy statement, int current) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getMoreResults(this, statement, current);
        }
        return statement.getRawObject().getMoreResults(current);
    }

    /** 将 statement 的 getGeneratedKeys 交给下一个过滤器，链尾调用底层对象的 getGeneratedKeys。 */
    @Override
    public ResultSetProxy statement_getGeneratedKeys(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getGeneratedKeys(this, statement);
        }

        ResultSet resultSet = statement.getRawObject().getGeneratedKeys();
        if (resultSet == null) {
            return null;
        }
        return new ResultSetProxyImpl(statement, resultSet, dataSource.createResultSetId(),
                statement.getLastExecuteSql());
    }

    /** 将 statement 的 executeUpdate 交给下一个过滤器，链尾调用底层对象的 executeUpdate。 */
    @Override
    public int statement_executeUpdate(StatementProxy statement,
                                       String sql,
                                       int autoGeneratedKeys) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_executeUpdate(this, statement, sql, autoGeneratedKeys);
        }
        return statement.getRawObject().executeUpdate(sql, autoGeneratedKeys);
    }

    /** 将 statement 的 executeUpdate 交给下一个过滤器，链尾调用底层对象的 executeUpdate。 */
    @Override
    public int statement_executeUpdate(StatementProxy statement, String sql, int[] columnIndexes) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_executeUpdate(this, statement, sql, columnIndexes);
        }
        return statement.getRawObject().executeUpdate(sql, columnIndexes);
    }

    /** 将 statement 的 executeUpdate 交给下一个过滤器，链尾调用底层对象的 executeUpdate。 */
    @Override
    public int statement_executeUpdate(StatementProxy statement, String sql, String[] columnNames) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_executeUpdate(this, statement, sql, columnNames);
        }
        return statement.getRawObject().executeUpdate(sql, columnNames);
    }

    /** 将 statement 的 execute 交给下一个过滤器，链尾调用底层对象的 execute。 */
    @Override
    public boolean statement_execute(StatementProxy statement, String sql, int autoGeneratedKeys) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_execute(this, statement, sql, autoGeneratedKeys);
        }
        return statement.getRawObject().execute(sql, autoGeneratedKeys);
    }

    /** 将 statement 的 execute 交给下一个过滤器，链尾调用底层对象的 execute。 */
    @Override
    public boolean statement_execute(StatementProxy statement, String sql, int[] columnIndexes) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_execute(this, statement, sql, columnIndexes);
        }
        return statement.getRawObject().execute(sql, columnIndexes);
    }

    /** 将 statement 的 execute 交给下一个过滤器，链尾调用底层对象的 execute。 */
    @Override
    public boolean statement_execute(StatementProxy statement, String sql, String[] columnNames) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_execute(this, statement, sql, columnNames);
        }
        return statement.getRawObject().execute(sql, columnNames);
    }

    /** 将 statement 的 getResultSetHoldability 交给下一个过滤器，链尾调用底层对象的 getResultSetHoldability。 */
    @Override
    public int statement_getResultSetHoldability(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_getResultSetHoldability(this, statement);
        }
        return statement.getRawObject().getResultSetHoldability();
    }

    /** 将 statement 的 isClosed 交给下一个过滤器，链尾调用底层对象的 isClosed。 */
    @Override
    public boolean statement_isClosed(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_isClosed(this, statement);
        }
        return statement.getRawObject().isClosed();
    }

    /** 将 statement 的 setPoolable 交给下一个过滤器，链尾调用底层对象的 setPoolable。 */
    @Override
    public void statement_setPoolable(StatementProxy statement, boolean poolable) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().statement_setPoolable(this, statement, poolable);
            return;
        }
        statement.getRawObject().setPoolable(poolable);
    }

    /** 将 statement 的 isPoolable 交给下一个过滤器，链尾调用底层对象的 isPoolable。 */
    @Override
    public boolean statement_isPoolable(StatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().statement_isPoolable(this, statement);
        }
        return statement.getRawObject().isPoolable();
    }

    // ////////////////

    /** 前半段推进过滤器游标，到链尾才执行原始 PreparedStatement.executeQuery。将非空结果包上代理，使后续行读取和关闭事件仍能归属同一条语句。 */
    @Override
    public ResultSetProxy preparedStatement_executeQuery(PreparedStatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().preparedStatement_executeQuery(this, statement);
        }

        ResultSet resultSet = statement.getRawObject().executeQuery();
        if (resultSet == null) {
            return null;
        }
        return new ResultSetProxyImpl(statement, resultSet, dataSource.createResultSetId(),
                statement.getLastExecuteSql());
    }

    /** 将 preparedStatement 的 executeUpdate 交给下一个过滤器，链尾调用底层对象的 executeUpdate。 */
    @Override
    public int preparedStatement_executeUpdate(PreparedStatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().preparedStatement_executeUpdate(this, statement);
        }
        return statement.getRawObject().executeUpdate();
    }

    /** 将 preparedStatement 的 setNull 交给下一个过滤器，链尾调用底层对象的 setNull。 */
    @Override
    public void preparedStatement_setNull(PreparedStatementProxy statement, int parameterIndex, int sqlType)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNull(this, statement, parameterIndex, sqlType);
            return;
        }
        statement.getRawObject().setNull(parameterIndex, sqlType);
    }

    /** 将 preparedStatement 的 setBoolean 交给下一个过滤器，链尾调用底层对象的 setBoolean。 */
    @Override
    public void preparedStatement_setBoolean(PreparedStatementProxy statement, int parameterIndex, boolean x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBoolean(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setBoolean(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setByte 交给下一个过滤器，链尾调用底层对象的 setByte。 */
    @Override
    public void preparedStatement_setByte(PreparedStatementProxy statement, int parameterIndex, byte x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setByte(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setByte(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setShort 交给下一个过滤器，链尾调用底层对象的 setShort。 */
    @Override
    public void preparedStatement_setShort(PreparedStatementProxy statement, int parameterIndex, short x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setShort(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setShort(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setInt 交给下一个过滤器，链尾调用底层对象的 setInt。 */
    @Override
    public void preparedStatement_setInt(PreparedStatementProxy statement, int parameterIndex, int x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setInt(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setInt(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setLong 交给下一个过滤器，链尾调用底层对象的 setLong。 */
    @Override
    public void preparedStatement_setLong(PreparedStatementProxy statement, int parameterIndex, long x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setLong(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setLong(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setFloat 交给下一个过滤器，链尾调用底层对象的 setFloat。 */
    @Override
    public void preparedStatement_setFloat(PreparedStatementProxy statement, int parameterIndex, float x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setFloat(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setFloat(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setDouble 交给下一个过滤器，链尾调用底层对象的 setDouble。 */
    @Override
    public void preparedStatement_setDouble(PreparedStatementProxy statement, int parameterIndex, double x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setDouble(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setDouble(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBigDecimal 交给下一个过滤器，链尾调用底层对象的 setBigDecimal。 */
    @Override
    public void preparedStatement_setBigDecimal(PreparedStatementProxy statement, int parameterIndex, BigDecimal x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBigDecimal(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setBigDecimal(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setString 交给下一个过滤器，链尾调用底层对象的 setString。 */
    @Override
    public void preparedStatement_setString(PreparedStatementProxy statement, int parameterIndex, String x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setString(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setString(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBytes 交给下一个过滤器，链尾调用底层对象的 setBytes。 */
    @Override
    public void preparedStatement_setBytes(PreparedStatementProxy statement, int parameterIndex, byte[] x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBytes(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setBytes(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setDate 交给下一个过滤器，链尾调用底层对象的 setDate。 */
    @Override
    public void preparedStatement_setDate(PreparedStatementProxy statement, int parameterIndex, java.sql.Date x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setDate(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setDate(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setTime 交给下一个过滤器，链尾调用底层对象的 setTime。 */
    @Override
    public void preparedStatement_setTime(PreparedStatementProxy statement, int parameterIndex, java.sql.Time x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setTime(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setTime(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setTimestamp 交给下一个过滤器，链尾调用底层对象的 setTimestamp。 */
    @Override
    public void preparedStatement_setTimestamp(PreparedStatementProxy statement, int parameterIndex,
                                               java.sql.Timestamp x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setTimestamp(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setTimestamp(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setAsciiStream 交给下一个过滤器，链尾调用底层对象的 setAsciiStream。 */
    @Override
    public void preparedStatement_setAsciiStream(PreparedStatementProxy statement, int parameterIndex,
                                                 java.io.InputStream x, int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setAsciiStream(this, statement, parameterIndex, x, length);
            return;
        }
        statement.getRawObject().setAsciiStream(parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setUnicodeStream 交给下一个过滤器，链尾调用底层对象的 setUnicodeStream。 */
    @SuppressWarnings("deprecation")
    @Override
    public void preparedStatement_setUnicodeStream(PreparedStatementProxy statement, int parameterIndex,
                                                   java.io.InputStream x, int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setUnicodeStream(this, statement, parameterIndex, x, length);
            return;
        }
        statement.getRawObject().setUnicodeStream(parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setBinaryStream 交给下一个过滤器，链尾调用底层对象的 setBinaryStream。 */
    @Override
    public void preparedStatement_setBinaryStream(PreparedStatementProxy statement, int parameterIndex,
                                                  java.io.InputStream x, int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBinaryStream(this, statement, parameterIndex, x, length);
            return;
        }
        statement.getRawObject().setBinaryStream(parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 clearParameters 交给下一个过滤器，链尾调用底层对象的 clearParameters。 */
    @Override
    public void preparedStatement_clearParameters(PreparedStatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_clearParameters(this, statement);
            return;
        }
        statement.getRawObject().clearParameters();
    }

    /** 将 preparedStatement 的 setObject 交给下一个过滤器，链尾调用底层对象的 setObject。 */
    @Override
    public void preparedStatement_setObject(PreparedStatementProxy statement, int parameterIndex, Object x,
                                            int targetSqlType) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setObject(this, statement, parameterIndex, x, targetSqlType);
            return;
        }
        statement.getRawObject().setObject(parameterIndex, x, targetSqlType);
    }

    /** 将 preparedStatement 的 setObject 交给下一个过滤器，链尾调用底层对象的 setObject。 */
    @Override
    public void preparedStatement_setObject(PreparedStatementProxy statement, int parameterIndex, Object x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setObject(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setObject(parameterIndex, x);
    }

    /** 将 preparedStatement 的 execute 交给下一个过滤器，链尾调用底层对象的 execute。 */
    @Override
    public boolean preparedStatement_execute(PreparedStatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().preparedStatement_execute(this, statement);
        }
        return statement.getRawObject().execute();
    }

    /** 将 preparedStatement 的 addBatch 交给下一个过滤器，链尾调用底层对象的 addBatch。 */
    @Override
    public void preparedStatement_addBatch(PreparedStatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_addBatch(this, statement);
            return;
        }
        statement.getRawObject().addBatch();
    }

    /** 将 preparedStatement 的 setCharacterStream 交给下一个过滤器，链尾调用底层对象的 setCharacterStream。 */
    @Override
    public void preparedStatement_setCharacterStream(PreparedStatementProxy statement, int parameterIndex,
                                                     java.io.Reader reader, int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setCharacterStream(this, statement, parameterIndex, reader, length);
            return;
        }
        statement.getRawObject().setCharacterStream(parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setRef 交给下一个过滤器，链尾调用底层对象的 setRef。 */
    @Override
    public void preparedStatement_setRef(PreparedStatementProxy statement, int parameterIndex, Ref x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setRef(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setRef(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBlob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void preparedStatement_setBlob(PreparedStatementProxy statement, int parameterIndex, Blob x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBlob(this, statement, parameterIndex, x);
            return;
        }

        statement.getRawObject()
                .setBlob(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void preparedStatement_setClob(PreparedStatementProxy statement, int parameterIndex, Clob x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setClob(this, statement, parameterIndex, x);
            return;
        }

        if (x instanceof ClobProxy) {
            x = ((ClobProxy) x).getRawClob();
        }

        statement.getRawObject()
                .setClob(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setArray 交给下一个过滤器，链尾调用底层对象的 setArray。 */
    @Override
    public void preparedStatement_setArray(PreparedStatementProxy statement, int parameterIndex, Array x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setArray(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setArray(parameterIndex, x);
    }

    /** 将 preparedStatement 的 getMetaData 交给下一个过滤器，链尾调用底层对象的 getMetaData。 */
    @Override
    public ResultSetMetaData preparedStatement_getMetaData(PreparedStatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().preparedStatement_getMetaData(this, statement);
        }
        return statement.getRawObject().getMetaData();
    }

    /** 将 preparedStatement 的 setDate 交给下一个过滤器，链尾调用底层对象的 setDate。 */
    @Override
    public void preparedStatement_setDate(PreparedStatementProxy statement, int parameterIndex, java.sql.Date x,
                                          Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setDate(this, statement, parameterIndex, x, cal);
            return;
        }
        statement.getRawObject().setDate(parameterIndex, x, cal);
    }

    /** 将 preparedStatement 的 setTime 交给下一个过滤器，链尾调用底层对象的 setTime。 */
    @Override
    public void preparedStatement_setTime(PreparedStatementProxy statement, int parameterIndex, java.sql.Time x,
                                          Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setTime(this, statement, parameterIndex, x, cal);
            return;
        }
        statement.getRawObject().setTime(parameterIndex, x, cal);
    }

    /** 将 preparedStatement 的 setTimestamp 交给下一个过滤器，链尾调用底层对象的 setTimestamp。 */
    @Override
    public void preparedStatement_setTimestamp(PreparedStatementProxy statement, int parameterIndex,
                                               java.sql.Timestamp x, Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setTimestamp(this, statement, parameterIndex, x, cal);
            return;
        }
        statement.getRawObject().setTimestamp(parameterIndex, x, cal);
    }

    /** 将 preparedStatement 的 setNull 交给下一个过滤器，链尾调用底层对象的 setNull。 */
    @Override
    public void preparedStatement_setNull(PreparedStatementProxy statement, int parameterIndex, int sqlType,
                                          String typeName) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNull(this, statement, parameterIndex, sqlType, typeName);
            return;
        }
        statement.getRawObject().setNull(parameterIndex, sqlType, typeName);
    }

    /** 将 preparedStatement 的 setURL 交给下一个过滤器，链尾调用底层对象的 setURL。 */
    @Override
    public void preparedStatement_setURL(PreparedStatementProxy statement, int parameterIndex, java.net.URL x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setURL(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setURL(parameterIndex, x);
    }

    /** 将 preparedStatement 的 getParameterMetaData 交给下一个过滤器，链尾调用底层对象的 getParameterMetaData。 */
    @Override
    public ParameterMetaData preparedStatement_getParameterMetaData(PreparedStatementProxy statement)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().preparedStatement_getParameterMetaData(this, statement);
        }
        return statement.getRawObject().getParameterMetaData();
    }

    /** 将 preparedStatement 的 setRowId 交给下一个过滤器，链尾调用底层对象的 setRowId。 */
    @Override
    public void preparedStatement_setRowId(PreparedStatementProxy statement, int parameterIndex, RowId x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setRowId(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setRowId(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setNString 交给下一个过滤器，链尾调用底层对象的 setNString。 */
    @Override
    public void preparedStatement_setNString(PreparedStatementProxy statement, int parameterIndex, String value)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNString(this, statement, parameterIndex, value);
            return;
        }
        statement.getRawObject().setNString(parameterIndex, value);
    }

    /** 将 preparedStatement 的 setNCharacterStream 交给下一个过滤器，链尾调用底层对象的 setNCharacterStream。 */
    @Override
    public void preparedStatement_setNCharacterStream(PreparedStatementProxy statement, int parameterIndex,
                                                      Reader value, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNCharacterStream(this, statement, parameterIndex, value, length);
            return;
        }
        statement.getRawObject().setNCharacterStream(parameterIndex, value, length);
    }

    /** 将 preparedStatement 的 setNClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void preparedStatement_setNClob(PreparedStatementProxy statement, int parameterIndex, NClob x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNClob(this, statement, parameterIndex, x);
            return;
        }

        if (x instanceof NClobProxy) {
            x = ((NClobProxy) x).getRawNClob();
        }

        statement.getRawObject()
                .setNClob(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setClob 交给下一个过滤器，链尾调用底层对象的 setClob。 */
    @Override
    public void preparedStatement_setClob(PreparedStatementProxy statement, int parameterIndex, Reader reader,
                                          long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setClob(this, statement, parameterIndex, reader, length);
            return;
        }
        statement.getRawObject().setClob(parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setBlob 交给下一个过滤器，链尾调用底层对象的 setBlob。 */
    @Override
    public void preparedStatement_setBlob(PreparedStatementProxy statement, int parameterIndex,
                                          InputStream inputStream, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBlob(this, statement, parameterIndex, inputStream, length);
            return;
        }
        statement.getRawObject().setBlob(parameterIndex, inputStream, length);
    }

    /** 将 preparedStatement 的 setNClob 交给下一个过滤器，链尾调用底层对象的 setNClob。 */
    @Override
    public void preparedStatement_setNClob(PreparedStatementProxy statement, int parameterIndex, Reader reader,
                                           long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNClob(this, statement, parameterIndex, reader, length);
            return;
        }
        statement.getRawObject().setNClob(parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setSQLXML 交给下一个过滤器，链尾调用底层对象的 setSQLXML。 */
    @Override
    public void preparedStatement_setSQLXML(PreparedStatementProxy statement, int parameterIndex, SQLXML xmlObject)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setSQLXML(this, statement, parameterIndex, xmlObject);
            return;
        }
        statement.getRawObject().setSQLXML(parameterIndex, xmlObject);
    }

    /** 将 preparedStatement 的 setObject 交给下一个过滤器，链尾调用底层对象的 setObject。 */
    @Override
    public void preparedStatement_setObject(PreparedStatementProxy statement, int parameterIndex, Object x,
                                            int targetSqlType, int scaleOrLength) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setObject(this, statement, parameterIndex, x, targetSqlType, scaleOrLength);
            return;
        }
        statement.getRawObject().setObject(parameterIndex, x, targetSqlType, scaleOrLength);
    }

    /** 将 preparedStatement 的 setAsciiStream 交给下一个过滤器，链尾调用底层对象的 setAsciiStream。 */
    @Override
    public void preparedStatement_setAsciiStream(PreparedStatementProxy statement, int parameterIndex,
                                                 java.io.InputStream x, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setAsciiStream(this, statement, parameterIndex, x, length);
            return;
        }
        statement.getRawObject().setAsciiStream(parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setBinaryStream 交给下一个过滤器，链尾调用底层对象的 setBinaryStream。 */
    @Override
    public void preparedStatement_setBinaryStream(PreparedStatementProxy statement, int parameterIndex,
                                                  java.io.InputStream x, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBinaryStream(this, statement, parameterIndex, x, length);
            return;
        }
        statement.getRawObject().setBinaryStream(parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setCharacterStream 交给下一个过滤器，链尾调用底层对象的 setCharacterStream。 */
    @Override
    public void preparedStatement_setCharacterStream(PreparedStatementProxy statement, int parameterIndex,
                                                     java.io.Reader reader, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setCharacterStream(this, statement, parameterIndex, reader, length);
            return;
        }
        statement.getRawObject().setCharacterStream(parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setAsciiStream 交给下一个过滤器，链尾调用底层对象的 setAsciiStream。 */
    @Override
    public void preparedStatement_setAsciiStream(PreparedStatementProxy statement, int parameterIndex,
                                                 java.io.InputStream x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setAsciiStream(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setAsciiStream(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBinaryStream 交给下一个过滤器，链尾调用底层对象的 setBinaryStream。 */
    @Override
    public void preparedStatement_setBinaryStream(PreparedStatementProxy statement, int parameterIndex,
                                                  java.io.InputStream x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBinaryStream(this, statement, parameterIndex, x);
            return;
        }
        statement.getRawObject().setBinaryStream(parameterIndex, x);
    }

    /** 将 preparedStatement 的 setCharacterStream 交给下一个过滤器，链尾调用底层对象的 setCharacterStream。 */
    @Override
    public void preparedStatement_setCharacterStream(PreparedStatementProxy statement, int parameterIndex,
                                                     java.io.Reader reader) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setCharacterStream(this, statement, parameterIndex, reader);
            return;
        }
        statement.getRawObject().setCharacterStream(parameterIndex, reader);
    }

    /** 将 preparedStatement 的 setNCharacterStream 交给下一个过滤器，链尾调用底层对象的 setNCharacterStream。 */
    @Override
    public void preparedStatement_setNCharacterStream(PreparedStatementProxy statement,
                                                      int parameterIndex,
                                                      Reader value)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNCharacterStream(this, statement, parameterIndex, value);
            return;
        }
        statement.getRawObject().setNCharacterStream(parameterIndex, value);
    }

    /** 将 preparedStatement 的 setClob 交给下一个过滤器，链尾调用底层对象的 setClob。 */
    @Override
    public void preparedStatement_setClob(PreparedStatementProxy statement, int parameterIndex, Reader reader)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setClob(this, statement, parameterIndex, reader);
            return;
        }
        statement.getRawObject().setClob(parameterIndex, reader);
    }

    /** 将 preparedStatement 的 setBlob 交给下一个过滤器，链尾调用底层对象的 setBlob。 */
    @Override
    public void preparedStatement_setBlob(PreparedStatementProxy statement, int parameterIndex, InputStream inputStream)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setBlob(this, statement, parameterIndex, inputStream);
            return;
        }
        statement.getRawObject().setBlob(parameterIndex, inputStream);
    }

    /** 将 preparedStatement 的 setNClob 交给下一个过滤器，链尾调用底层对象的 setNClob。 */
    @Override
    public void preparedStatement_setNClob(PreparedStatementProxy statement, int parameterIndex, Reader reader)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().preparedStatement_setNClob(this, statement, parameterIndex, reader);
            return;
        }
        statement.getRawObject().setNClob(parameterIndex, reader);
    }

    // /////////////////////////////////////

    /** 将 callableStatement 的 registerOutParameter 交给下一个过滤器，链尾调用底层对象的 registerOutParameter。 */
    @Override
    public void callableStatement_registerOutParameter(CallableStatementProxy statement,
                                                       int parameterIndex,
                                                       int sqlType)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_registerOutParameter(this, statement, parameterIndex, sqlType);
            return;
        }
        statement.getRawObject().registerOutParameter(parameterIndex, sqlType);
    }

    /** 将 callableStatement 的 registerOutParameter 交给下一个过滤器，链尾调用底层对象的 registerOutParameter。 */
    @Override
    public void callableStatement_registerOutParameter(CallableStatementProxy statement, int parameterIndex,
                                                       int sqlType, int scale) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_registerOutParameter(this, statement, parameterIndex, sqlType, scale);
            return;
        }
        statement.getRawObject().registerOutParameter(parameterIndex, sqlType, scale);
    }

    /** 将 callableStatement 的 wasNull 交给下一个过滤器，链尾调用底层对象的 wasNull。 */
    @Override
    public boolean callableStatement_wasNull(CallableStatementProxy statement) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_wasNull(this, statement);
        }
        return statement.getRawObject().wasNull();
    }

    /** 将 callableStatement 的 getString 交给下一个过滤器，链尾调用底层对象的 getString。 */
    @Override
    public String callableStatement_getString(CallableStatementProxy statement,
                                              int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getString(this, statement, parameterIndex);
        }
        return statement.getRawObject().getString(parameterIndex);
    }

    /** 将 callableStatement 的 getBoolean 交给下一个过滤器，链尾调用底层对象的 getBoolean。 */
    @Override
    public boolean callableStatement_getBoolean(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBoolean(this, statement, parameterIndex);
        }
        return statement.getRawObject().getBoolean(parameterIndex);
    }

    /** 将 callableStatement 的 getByte 交给下一个过滤器，链尾调用底层对象的 getByte。 */
    @Override
    public byte callableStatement_getByte(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getByte(this, statement, parameterIndex);
        }
        return statement.getRawObject().getByte(parameterIndex);
    }

    /** 将 callableStatement 的 getShort 交给下一个过滤器，链尾调用底层对象的 getShort。 */
    @Override
    public short callableStatement_getShort(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getShort(this, statement, parameterIndex);
        }
        return statement.getRawObject().getShort(parameterIndex);
    }

    /** 将 callableStatement 的 getInt 交给下一个过滤器，链尾调用底层对象的 getInt。 */
    @Override
    public int callableStatement_getInt(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getInt(this, statement, parameterIndex);
        }
        return statement.getRawObject().getInt(parameterIndex);
    }

    /** 将 callableStatement 的 getLong 交给下一个过滤器，链尾调用底层对象的 getLong。 */
    @Override
    public long callableStatement_getLong(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getLong(this, statement, parameterIndex);
        }
        return statement.getRawObject().getLong(parameterIndex);
    }

    /** 将 callableStatement 的 getFloat 交给下一个过滤器，链尾调用底层对象的 getFloat。 */
    @Override
    public float callableStatement_getFloat(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getFloat(this, statement, parameterIndex);
        }
        return statement.getRawObject().getFloat(parameterIndex);
    }

    /** 将 callableStatement 的 getDouble 交给下一个过滤器，链尾调用底层对象的 getDouble。 */
    @Override
    public double callableStatement_getDouble(CallableStatementProxy statement,
                                              int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getDouble(this, statement, parameterIndex);
        }
        return statement.getRawObject().getDouble(parameterIndex);
    }

    /** 将 callableStatement 的 getBigDecimal 交给下一个过滤器，链尾调用底层对象的 getBigDecimal。 */
    @SuppressWarnings("deprecation")
    @Override
    public BigDecimal callableStatement_getBigDecimal(CallableStatementProxy statement, int parameterIndex, int scale)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBigDecimal(this, statement, parameterIndex, scale);
        }
        return statement.getRawObject().getBigDecimal(parameterIndex, scale);
    }

    /** 将 callableStatement 的 getBytes 交给下一个过滤器，链尾调用底层对象的 getBytes。 */
    @Override
    public byte[] callableStatement_getBytes(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBytes(this, statement, parameterIndex);
        }
        return statement.getRawObject().getBytes(parameterIndex);
    }

    /** 将 callableStatement 的 getDate 交给下一个过滤器，链尾调用底层对象的 getDate。 */
    @Override
    public java.sql.Date callableStatement_getDate(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getDate(this, statement, parameterIndex);
        }
        return statement.getRawObject().getDate(parameterIndex);
    }

    /** 将 callableStatement 的 getTime 交给下一个过滤器，链尾调用底层对象的 getTime。 */
    @Override
    public java.sql.Time callableStatement_getTime(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTime(this, statement, parameterIndex);
        }
        return statement.getRawObject().getTime(parameterIndex);
    }

    /** 将 callableStatement 的 getTimestamp 交给下一个过滤器，链尾调用底层对象的 getTimestamp。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTimestamp(this, statement, parameterIndex);
        }
        return statement.getRawObject().getTimestamp(parameterIndex);
    }

    /** 将 callableStatement 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public Object callableStatement_getObject(CallableStatementProxy statement,
                                              int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getObject(this, statement, parameterIndex);
        }

        Object obj = statement.getRawObject().getObject(parameterIndex);

        if (obj instanceof ResultSet) {
            return new ResultSetProxyImpl(statement, (ResultSet) obj, dataSource.createResultSetId(),
                    statement.getLastExecuteSql());
        }

        if (obj instanceof Clob) {
            return wrap(statement, (Clob) obj);
        }

        return obj;
    }

    /** 将 callableStatement 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public Object callableStatement_getObject(CallableStatementProxy statement, int parameterIndex,
                                              java.util.Map<String, Class<?>> map) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getObject(this, statement, parameterIndex, map);
        }

        Object obj = statement.getRawObject().getObject(parameterIndex, map);

        if (obj instanceof ResultSet) {
            return new ResultSetProxyImpl(statement, (ResultSet) obj, dataSource.createResultSetId(),
                    statement.getLastExecuteSql());
        }

        if (obj instanceof Clob) {
            return wrap(statement, (Clob) obj);
        }

        return obj;
    }

    /** 将 callableStatement 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public Object callableStatement_getObject(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getObject(this, statement, parameterName);
        }

        Object obj = statement.getRawObject().getObject(parameterName);

        if (obj instanceof ResultSet) {
            return new ResultSetProxyImpl(statement, (ResultSet) obj, dataSource.createResultSetId(),
                    statement.getLastExecuteSql());
        }

        if (obj instanceof Clob) {
            return wrap(statement, (Clob) obj);
        }

        return obj;
    }

    /** 将 callableStatement 的 getObject 交给下一个过滤器，链尾调用底层对象的 getObject。 */
    @Override
    public Object callableStatement_getObject(CallableStatementProxy statement, String parameterName,
                                              java.util.Map<String, Class<?>> map) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getObject(this, statement, parameterName, map);
        }

        Object obj = statement.getRawObject().getObject(parameterName, map);

        if (obj instanceof ResultSet) {
            return new ResultSetProxyImpl(statement, (ResultSet) obj, dataSource.createResultSetId(),
                    statement.getLastExecuteSql());
        }

        if (obj instanceof Clob) {
            return wrap(statement, (Clob) obj);
        }

        return obj;
    }

    /** 将 callableStatement 的 getBigDecimal 交给下一个过滤器，链尾调用底层对象的 getBigDecimal。 */
    @Override
    public BigDecimal callableStatement_getBigDecimal(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBigDecimal(this, statement, parameterIndex);
        }
        return statement.getRawObject().getBigDecimal(parameterIndex);
    }

    /** 将 callableStatement 的 getRef 交给下一个过滤器，链尾调用底层对象的 getRef。 */
    @Override
    public Ref callableStatement_getRef(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getRef(this, statement, parameterIndex);
        }
        return statement.getRawObject().getRef(parameterIndex);
    }

    /** 将 callableStatement 的 getBlob 交给下一个过滤器，链尾调用底层对象的 getBlob。 */
    @Override
    public Blob callableStatement_getBlob(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBlob(this, statement, parameterIndex);
        }
        return statement.getRawObject().getBlob(parameterIndex);
    }

    /** 将 callableStatement 的 getClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Clob callableStatement_getClob(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getClob(this, statement, parameterIndex);
        }

        Clob clob = statement.getRawObject()
                .getClob(parameterIndex);

        return wrap(statement, clob);
    }

    /** 将 callableStatement 的 getArray 交给下一个过滤器，链尾调用底层对象的 getArray。 */
    @Override
    public Array callableStatement_getArray(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getArray(this, statement, parameterIndex);
        }
        return statement.getRawObject().getArray(parameterIndex);
    }

    /** 将 callableStatement 的 getDate 交给下一个过滤器，链尾调用底层对象的 getDate。 */
    @Override
    public java.sql.Date callableStatement_getDate(CallableStatementProxy statement, int parameterIndex, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getDate(this, statement, parameterIndex, cal);
        }
        return statement.getRawObject().getDate(parameterIndex, cal);
    }

    /** 将 callableStatement 的 getTime 交给下一个过滤器，链尾调用底层对象的 getTime。 */
    @Override
    public java.sql.Time callableStatement_getTime(CallableStatementProxy statement, int parameterIndex, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTime(this, statement, parameterIndex, cal);
        }
        return statement.getRawObject().getTime(parameterIndex, cal);
    }

    /** 将 callableStatement 的 getTimestamp 交给下一个过滤器，链尾调用底层对象的 getTimestamp。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement, int parameterIndex,
                                                             Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTimestamp(this, statement, parameterIndex, cal);
        }
        return statement.getRawObject().getTimestamp(parameterIndex, cal);
    }

    /** 将 callableStatement 的 registerOutParameter 交给下一个过滤器，链尾调用底层对象的 registerOutParameter。 */
    @Override
    public void callableStatement_registerOutParameter(CallableStatementProxy statement, int parameterIndex,
                                                       int sqlType, String typeName) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_registerOutParameter(this, statement, parameterIndex, sqlType, typeName);
            return;
        }
        statement.getRawObject().registerOutParameter(parameterIndex, sqlType, typeName);
    }

    /** 将 callableStatement 的 registerOutParameter 交给下一个过滤器，链尾调用底层对象的 registerOutParameter。 */
    @Override
    public void callableStatement_registerOutParameter(CallableStatementProxy statement, String parameterName,
                                                       int sqlType) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_registerOutParameter(this, statement, parameterName, sqlType);
            return;
        }
        statement.getRawObject().registerOutParameter(parameterName, sqlType);
    }

    /** 将 callableStatement 的 registerOutParameter 交给下一个过滤器，链尾调用底层对象的 registerOutParameter。 */
    @Override
    public void callableStatement_registerOutParameter(CallableStatementProxy statement, String parameterName,
                                                       int sqlType, int scale) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_registerOutParameter(this, statement, parameterName, sqlType, scale);
            return;
        }
        statement.getRawObject().registerOutParameter(parameterName, sqlType, scale);
    }

    /** 将 callableStatement 的 registerOutParameter 交给下一个过滤器，链尾调用底层对象的 registerOutParameter。 */
    @Override
    public void callableStatement_registerOutParameter(CallableStatementProxy statement, String parameterName,
                                                       int sqlType, String typeName) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_registerOutParameter(this, statement, parameterName, sqlType, typeName);
            return;
        }
        statement.getRawObject().registerOutParameter(parameterName, sqlType, typeName);
    }

    /** 将 callableStatement 的 getURL 交给下一个过滤器，链尾调用底层对象的 getURL。 */
    @Override
    public java.net.URL callableStatement_getURL(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getURL(this, statement, parameterIndex);
        }
        return statement.getRawObject().getURL(parameterIndex);
    }

    /** 将 callableStatement 的 setURL 交给下一个过滤器，链尾调用底层对象的 setURL。 */
    @Override
    public void callableStatement_setURL(CallableStatementProxy statement, String parameterName, java.net.URL val)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setURL(this, statement, parameterName, val);
            return;
        }
        statement.getRawObject().setURL(parameterName, val);
    }

    /** 将 callableStatement 的 setNull 交给下一个过滤器，链尾调用底层对象的 setNull。 */
    @Override
    public void callableStatement_setNull(CallableStatementProxy statement, String parameterName, int sqlType)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNull(this, statement, parameterName, sqlType);
            return;
        }
        statement.getRawObject().setNull(parameterName, sqlType);
    }

    /** 将 callableStatement 的 setBoolean 交给下一个过滤器，链尾调用底层对象的 setBoolean。 */
    @Override
    public void callableStatement_setBoolean(CallableStatementProxy statement, String parameterName, boolean x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBoolean(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setBoolean(parameterName, x);
    }

    /** 将 callableStatement 的 setByte 交给下一个过滤器，链尾调用底层对象的 setByte。 */
    @Override
    public void callableStatement_setByte(CallableStatementProxy statement, String parameterName, byte x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setByte(this, statement, parameterName, x);
        }
        statement.getRawObject().setByte(parameterName, x);
    }

    /** 将 callableStatement 的 setShort 交给下一个过滤器，链尾调用底层对象的 setShort。 */
    @Override
    public void callableStatement_setShort(CallableStatementProxy statement, String parameterName, short x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setShort(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setShort(parameterName, x);
    }

    /** 将 callableStatement 的 setInt 交给下一个过滤器，链尾调用底层对象的 setInt。 */
    @Override
    public void callableStatement_setInt(CallableStatementProxy statement, String parameterName, int x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setInt(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setInt(parameterName, x);
    }

    /** 将 callableStatement 的 setLong 交给下一个过滤器，链尾调用底层对象的 setLong。 */
    @Override
    public void callableStatement_setLong(CallableStatementProxy statement, String parameterName, long x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setLong(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setLong(parameterName, x);
    }

    /** 将 callableStatement 的 setFloat 交给下一个过滤器，链尾调用底层对象的 setFloat。 */
    @Override
    public void callableStatement_setFloat(CallableStatementProxy statement, String parameterName, float x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setFloat(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setFloat(parameterName, x);
    }

    /** 将 callableStatement 的 setDouble 交给下一个过滤器，链尾调用底层对象的 setDouble。 */
    @Override
    public void callableStatement_setDouble(CallableStatementProxy statement, String parameterName, double x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setDouble(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setDouble(parameterName, x);
    }

    /** 将 callableStatement 的 setBigDecimal 交给下一个过滤器，链尾调用底层对象的 setBigDecimal。 */
    @Override
    public void callableStatement_setBigDecimal(CallableStatementProxy statement, String parameterName, BigDecimal x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBigDecimal(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setBigDecimal(parameterName, x);
    }

    /** 将 callableStatement 的 setString 交给下一个过滤器，链尾调用底层对象的 setString。 */
    @Override
    public void callableStatement_setString(CallableStatementProxy statement, String parameterName, String x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setString(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setString(parameterName, x);
    }

    /** 将 callableStatement 的 setBytes 交给下一个过滤器，链尾调用底层对象的 setBytes。 */
    @Override
    public void callableStatement_setBytes(CallableStatementProxy statement, String parameterName, byte[] x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBytes(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setBytes(parameterName, x);
    }

    /** 将 callableStatement 的 setDate 交给下一个过滤器，链尾调用底层对象的 setDate。 */
    @Override
    public void callableStatement_setDate(CallableStatementProxy statement, String parameterName, java.sql.Date x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setDate(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setDate(parameterName, x);
    }

    /** 将 callableStatement 的 setTime 交给下一个过滤器，链尾调用底层对象的 setTime。 */
    @Override
    public void callableStatement_setTime(CallableStatementProxy statement, String parameterName, java.sql.Time x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setTime(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setTime(parameterName, x);
    }

    /** 将 callableStatement 的 setTimestamp 交给下一个过滤器，链尾调用底层对象的 setTimestamp。 */
    @Override
    public void callableStatement_setTimestamp(CallableStatementProxy statement, String parameterName,
                                               java.sql.Timestamp x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setTimestamp(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setTimestamp(parameterName, x);
    }

    /** 将 callableStatement 的 setAsciiStream 交给下一个过滤器，链尾调用底层对象的 setAsciiStream。 */
    @Override
    public void callableStatement_setAsciiStream(CallableStatementProxy statement, String parameterName,
                                                 java.io.InputStream x, int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setAsciiStream(this, statement, parameterName, x, length);
            return;
        }
        statement.getRawObject().setAsciiStream(parameterName, x, length);
    }

    /** 将 callableStatement 的 setBinaryStream 交给下一个过滤器，链尾调用底层对象的 setBinaryStream。 */
    @Override
    public void callableStatement_setBinaryStream(CallableStatementProxy statement, String parameterName,
                                                  java.io.InputStream x, int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBinaryStream(this, statement, parameterName, x, length);
            return;
        }
        statement.getRawObject().setBinaryStream(parameterName, x, length);
    }

    /** 将 callableStatement 的 setObject 交给下一个过滤器，链尾调用底层对象的 setObject。 */
    @Override
    public void callableStatement_setObject(CallableStatementProxy statement, String parameterName, Object x,
                                            int targetSqlType, int scale) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setObject(this, statement, parameterName, x, targetSqlType, scale);
            return;
        }
        statement.getRawObject().setObject(parameterName, x, targetSqlType, scale);
    }

    /** 将 callableStatement 的 setObject 交给下一个过滤器，链尾调用底层对象的 setObject。 */
    @Override
    public void callableStatement_setObject(CallableStatementProxy statement, String parameterName, Object x,
                                            int targetSqlType) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setObject(this, statement, parameterName, x, targetSqlType);
            return;
        }
        statement.getRawObject().setObject(parameterName, x, targetSqlType);
    }

    /** 将 callableStatement 的 setObject 交给下一个过滤器，链尾调用底层对象的 setObject。 */
    @Override
    public void callableStatement_setObject(CallableStatementProxy statement, String parameterName, Object x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setObject(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setObject(parameterName, x);
    }

    /** 将 callableStatement 的 setCharacterStream 交给下一个过滤器，链尾调用底层对象的 setCharacterStream。 */
    @Override
    public void callableStatement_setCharacterStream(CallableStatementProxy statement, String parameterName,
                                                     java.io.Reader reader, int length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setCharacterStream(this, statement, parameterName, reader, length);
            return;
        }
        statement.getRawObject().setCharacterStream(parameterName, reader, length);
    }

    /** 将 callableStatement 的 setDate 交给下一个过滤器，链尾调用底层对象的 setDate。 */
    @Override
    public void callableStatement_setDate(CallableStatementProxy statement, String parameterName, java.sql.Date x,
                                          Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setDate(this, statement, parameterName, x, cal);
            return;
        }
        statement.getRawObject().setDate(parameterName, x, cal);
    }

    /** 将 callableStatement 的 setTime 交给下一个过滤器，链尾调用底层对象的 setTime。 */
    @Override
    public void callableStatement_setTime(CallableStatementProxy statement, String parameterName, java.sql.Time x,
                                          Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setTime(this, statement, parameterName, x, cal);
            return;
        }
        statement.getRawObject().setTime(parameterName, x, cal);
    }

    /** 将 callableStatement 的 setTimestamp 交给下一个过滤器，链尾调用底层对象的 setTimestamp。 */
    @Override
    public void callableStatement_setTimestamp(CallableStatementProxy statement, String parameterName,
                                               java.sql.Timestamp x, Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setTimestamp(this, statement, parameterName, x, cal);
            return;
        }
        statement.getRawObject().setTimestamp(parameterName, x, cal);
    }

    /** 将 callableStatement 的 setNull 交给下一个过滤器，链尾调用底层对象的 setNull。 */
    @Override
    public void callableStatement_setNull(CallableStatementProxy statement, String parameterName, int sqlType,
                                          String typeName) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNull(this, statement, parameterName, sqlType, typeName);
            return;
        }
        statement.getRawObject().setNull(parameterName, sqlType, typeName);
    }

    /** 将 callableStatement 的 getString 交给下一个过滤器，链尾调用底层对象的 getString。 */
    @Override
    public String callableStatement_getString(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getString(this, statement, parameterName);
        }
        return statement.getRawObject().getString(parameterName);
    }

    /** 将 callableStatement 的 getBoolean 交给下一个过滤器，链尾调用底层对象的 getBoolean。 */
    @Override
    public boolean callableStatement_getBoolean(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBoolean(this, statement, parameterName);
        }
        return statement.getRawObject().getBoolean(parameterName);
    }

    /** 将 callableStatement 的 getByte 交给下一个过滤器，链尾调用底层对象的 getByte。 */
    @Override
    public byte callableStatement_getByte(CallableStatementProxy statement, String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getByte(this, statement, parameterName);
        }
        return statement.getRawObject().getByte(parameterName);
    }

    /** 将 callableStatement 的 getShort 交给下一个过滤器，链尾调用底层对象的 getShort。 */
    @Override
    public short callableStatement_getShort(CallableStatementProxy statement,
                                            String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getShort(this, statement, parameterName);
        }
        return statement.getRawObject().getShort(parameterName);
    }

    /** 将 callableStatement 的 getInt 交给下一个过滤器，链尾调用底层对象的 getInt。 */
    @Override
    public int callableStatement_getInt(CallableStatementProxy statement, String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getInt(this, statement, parameterName);
        }
        return statement.getRawObject().getInt(parameterName);
    }

    /** 将 callableStatement 的 getLong 交给下一个过滤器，链尾调用底层对象的 getLong。 */
    @Override
    public long callableStatement_getLong(CallableStatementProxy statement, String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getLong(this, statement, parameterName);
        }
        return statement.getRawObject().getLong(parameterName);
    }

    /** 将 callableStatement 的 getFloat 交给下一个过滤器，链尾调用底层对象的 getFloat。 */
    @Override
    public float callableStatement_getFloat(CallableStatementProxy statement,
                                            String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getFloat(this, statement, parameterName);
        }
        return statement.getRawObject().getFloat(parameterName);
    }

    /** 将 callableStatement 的 getDouble 交给下一个过滤器，链尾调用底层对象的 getDouble。 */
    @Override
    public double callableStatement_getDouble(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getDouble(this, statement, parameterName);
        }
        return statement.getRawObject().getDouble(parameterName);
    }

    /** 将 callableStatement 的 getBytes 交给下一个过滤器，链尾调用底层对象的 getBytes。 */
    @Override
    public byte[] callableStatement_getBytes(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBytes(this, statement, parameterName);
        }
        return statement.getRawObject().getBytes(parameterName);
    }

    /** 将 callableStatement 的 getDate 交给下一个过滤器，链尾调用底层对象的 getDate。 */
    @Override
    public java.sql.Date callableStatement_getDate(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getDate(this, statement, parameterName);
        }
        return statement.getRawObject().getDate(parameterName);
    }

    /** 将 callableStatement 的 getTime 交给下一个过滤器，链尾调用底层对象的 getTime。 */
    @Override
    public java.sql.Time callableStatement_getTime(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTime(this, statement, parameterName);
        }
        return statement.getRawObject().getTime(parameterName);
    }

    /** 将 callableStatement 的 getTimestamp 交给下一个过滤器，链尾调用底层对象的 getTimestamp。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTimestamp(this, statement, parameterName);
        }
        return statement.getRawObject().getTimestamp(parameterName);
    }

    /** 将 callableStatement 的 getBigDecimal 交给下一个过滤器，链尾调用底层对象的 getBigDecimal。 */
    @Override
    public BigDecimal callableStatement_getBigDecimal(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBigDecimal(this, statement, parameterName);
        }
        return statement.getRawObject().getBigDecimal(parameterName);
    }

    /** 将 callableStatement 的 getRef 交给下一个过滤器，链尾调用底层对象的 getRef。 */
    @Override
    public Ref callableStatement_getRef(CallableStatementProxy statement, String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getRef(this, statement, parameterName);
        }
        return statement.getRawObject().getRef(parameterName);
    }

    /** 将 callableStatement 的 getBlob 交给下一个过滤器，链尾调用底层对象的 getBlob。 */
    @Override
    public Blob callableStatement_getBlob(CallableStatementProxy statement, String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getBlob(this, statement, parameterName);
        }
        return statement.getRawObject().getBlob(parameterName);
    }

    /** 将 callableStatement 的 getClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Clob callableStatement_getClob(CallableStatementProxy statement, String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getClob(this, statement, parameterName);
        }

        Clob clob = statement.getRawObject()
                .getClob(parameterName);

        return wrap(statement, clob);
    }

    /** 将 callableStatement 的 getArray 交给下一个过滤器，链尾调用底层对象的 getArray。 */
    @Override
    public Array callableStatement_getArray(CallableStatementProxy statement,
                                            String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getArray(this, statement, parameterName);
        }
        return statement.getRawObject().getArray(parameterName);
    }

    /** 将 callableStatement 的 getDate 交给下一个过滤器，链尾调用底层对象的 getDate。 */
    @Override
    public java.sql.Date callableStatement_getDate(CallableStatementProxy statement, String parameterName, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getDate(this, statement, parameterName, cal);
        }
        return statement.getRawObject().getDate(parameterName, cal);
    }

    /** 将 callableStatement 的 getTime 交给下一个过滤器，链尾调用底层对象的 getTime。 */
    @Override
    public java.sql.Time callableStatement_getTime(CallableStatementProxy statement, String parameterName, Calendar cal)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTime(this, statement, parameterName, cal);
        }
        return statement.getRawObject().getTime(parameterName, cal);
    }

    /** 将 callableStatement 的 getTimestamp 交给下一个过滤器，链尾调用底层对象的 getTimestamp。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement, String parameterName,
                                                             Calendar cal) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getTimestamp(this, statement, parameterName, cal);
        }
        return statement.getRawObject().getTimestamp(parameterName, cal);
    }

    /** 将 callableStatement 的 getURL 交给下一个过滤器，链尾调用底层对象的 getURL。 */
    @Override
    public java.net.URL callableStatement_getURL(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getURL(this, statement, parameterName);
        }
        return statement.getRawObject().getURL(parameterName);
    }

    /** 将 callableStatement 的 getRowId 交给下一个过滤器，链尾调用底层对象的 getRowId。 */
    @Override
    public RowId callableStatement_getRowId(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getRowId(this, statement, parameterIndex);
        }
        return statement.getRawObject().getRowId(parameterIndex);
    }

    /** 将 callableStatement 的 getRowId 交给下一个过滤器，链尾调用底层对象的 getRowId。 */
    @Override
    public RowId callableStatement_getRowId(CallableStatementProxy statement,
                                            String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getRowId(this, statement, parameterName);
        }
        return statement.getRawObject().getRowId(parameterName);
    }

    /** 将 callableStatement 的 setRowId 交给下一个过滤器，链尾调用底层对象的 setRowId。 */
    @Override
    public void callableStatement_setRowId(CallableStatementProxy statement, String parameterName, RowId x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setRowId(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setRowId(parameterName, x);
    }

    /** 将 callableStatement 的 setNString 交给下一个过滤器，链尾调用底层对象的 setNString。 */
    @Override
    public void callableStatement_setNString(CallableStatementProxy statement, String parameterName, String value)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNString(this, statement, parameterName, value);
            return;
        }
        statement.getRawObject().setNString(parameterName, value);
    }

    /** 将 callableStatement 的 setNCharacterStream 交给下一个过滤器，链尾调用底层对象的 setNCharacterStream。 */
    @Override
    public void callableStatement_setNCharacterStream(CallableStatementProxy statement, String parameterName,
                                                      Reader value, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNCharacterStream(this, statement, parameterName, value, length);
            return;
        }
        statement.getRawObject().setNCharacterStream(parameterName, value, length);
    }

    /** 将 callableStatement 的 setNClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void callableStatement_setNClob(CallableStatementProxy statement, String parameterName, NClob x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNClob(this, statement, parameterName, x);
            return;
        }

        if (x instanceof NClobProxy) {
            x = ((NClobProxy) x).getRawNClob();
        }

        statement.getRawObject()
                .setNClob(parameterName, x);
    }

    /** 将 callableStatement 的 setClob 交给下一个过滤器，链尾调用底层对象的 setClob。 */
    @Override
    public void callableStatement_setClob(CallableStatementProxy statement, String parameterName, Reader reader,
                                          long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setClob(this, statement, parameterName, reader, length);
            return;
        }
        statement.getRawObject().setClob(parameterName, reader, length);
    }

    /** 将 callableStatement 的 setBlob 交给下一个过滤器，链尾调用底层对象的 setBlob。 */
    @Override
    public void callableStatement_setBlob(CallableStatementProxy statement, String parameterName,
                                          InputStream inputStream, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBlob(this, statement, parameterName, inputStream, length);
            return;
        }
        statement.getRawObject().setBlob(parameterName, inputStream, length);
    }

    /** 将 callableStatement 的 setNClob 交给下一个过滤器，链尾调用底层对象的 setNClob。 */
    @Override
    public void callableStatement_setNClob(CallableStatementProxy statement, String parameterName, Reader reader,
                                           long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNClob(this, statement, parameterName, reader, length);
            return;
        }
        statement.getRawObject().setNClob(parameterName, reader, length);
    }

    /** 将 callableStatement 的 getNClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public NClob callableStatement_getNClob(CallableStatementProxy statement, int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getNClob(this, statement, parameterIndex);
        }

        NClob nclob = statement.getRawObject()
                .getNClob(parameterIndex);

        return wrap(statement.getConnectionProxy(), nclob);
    }

    /** 将 callableStatement 的 getNClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public NClob callableStatement_getNClob(CallableStatementProxy statement,
                                            String parameterName) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getNClob(this, statement, parameterName);
        }

        NClob nclob = statement.getRawObject()
                .getNClob(parameterName);

        return wrap(statement.getConnectionProxy(), nclob);
    }

    /** 将 callableStatement 的 setSQLXML 交给下一个过滤器，链尾调用底层对象的 setSQLXML。 */
    @Override
    public void callableStatement_setSQLXML(CallableStatementProxy statement, String parameterName, SQLXML xmlObject)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setSQLXML(this, statement, parameterName, xmlObject);
            return;
        }
        statement.getRawObject().setSQLXML(parameterName, xmlObject);
    }

    /** 将 callableStatement 的 getSQLXML 交给下一个过滤器，链尾调用底层对象的 getSQLXML。 */
    @Override
    public SQLXML callableStatement_getSQLXML(CallableStatementProxy statement,
                                              int parameterIndex) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getSQLXML(this, statement, parameterIndex);
        }
        return statement.getRawObject().getSQLXML(parameterIndex);
    }

    /** 将 callableStatement 的 getSQLXML 交给下一个过滤器，链尾调用底层对象的 getSQLXML。 */
    @Override
    public SQLXML callableStatement_getSQLXML(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getSQLXML(this, statement, parameterName);
        }
        return statement.getRawObject().getSQLXML(parameterName);
    }

    /** 将 callableStatement 的 getNString 交给下一个过滤器，链尾调用底层对象的 getNString。 */
    @Override
    public String callableStatement_getNString(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getNString(this, statement, parameterIndex);
        }
        return statement.getRawObject().getNString(parameterIndex);
    }

    /** 将 callableStatement 的 getNString 交给下一个过滤器，链尾调用底层对象的 getNString。 */
    @Override
    public String callableStatement_getNString(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getNString(this, statement, parameterName);
        }
        return statement.getRawObject().getNString(parameterName);
    }

    /** 将 callableStatement 的 getNCharacterStream 交给下一个过滤器，链尾调用底层对象的 getNCharacterStream。 */
    @Override
    public java.io.Reader callableStatement_getNCharacterStream(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getNCharacterStream(this, statement, parameterIndex);
        }
        return statement.getRawObject().getNCharacterStream(parameterIndex);
    }

    /** 将 callableStatement 的 getNCharacterStream 交给下一个过滤器，链尾调用底层对象的 getNCharacterStream。 */
    @Override
    public java.io.Reader callableStatement_getNCharacterStream(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getNCharacterStream(this, statement, parameterName);
        }
        return statement.getRawObject().getNCharacterStream(parameterName);
    }

    /** 将 callableStatement 的 getCharacterStream 交给下一个过滤器，链尾调用底层对象的 getCharacterStream。 */
    @Override
    public java.io.Reader callableStatement_getCharacterStream(CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getCharacterStream(this, statement, parameterIndex);
        }
        return statement.getRawObject().getCharacterStream(parameterIndex);
    }

    /** 将 callableStatement 的 getCharacterStream 交给下一个过滤器，链尾调用底层对象的 getCharacterStream。 */
    @Override
    public java.io.Reader callableStatement_getCharacterStream(CallableStatementProxy statement, String parameterName)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().callableStatement_getCharacterStream(this, statement, parameterName);
        }
        return statement.getRawObject().getCharacterStream(parameterName);
    }

    /** 将 callableStatement 的 setBlob 交给下一个过滤器，链尾调用底层对象的 setBlob。 */
    @Override
    public void callableStatement_setBlob(CallableStatementProxy statement, String parameterName, Blob x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBlob(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setBlob(parameterName, x);
    }

    /** 将 callableStatement 的 setClob 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void callableStatement_setClob(CallableStatementProxy statement, String parameterName, Clob x)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setClob(this, statement, parameterName, x);
            return;
        }

        if (x instanceof ClobProxy) {
            x = ((ClobProxy) x).getRawClob();
        }

        statement.getRawObject()
                .setClob(parameterName, x);
    }

    /** 将 callableStatement 的 setAsciiStream 交给下一个过滤器，链尾调用底层对象的 setAsciiStream。 */
    @Override
    public void callableStatement_setAsciiStream(CallableStatementProxy statement, String parameterName,
                                                 java.io.InputStream x, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setAsciiStream(this, statement, parameterName, x, length);
            return;
        }
        statement.getRawObject().setAsciiStream(parameterName, x, length);
    }

    /** 将 callableStatement 的 setBinaryStream 交给下一个过滤器，链尾调用底层对象的 setBinaryStream。 */
    @Override
    public void callableStatement_setBinaryStream(CallableStatementProxy statement, String parameterName,
                                                  java.io.InputStream x, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBinaryStream(this, statement, parameterName, x, length);
            return;
        }
        statement.getRawObject().setBinaryStream(parameterName, x, length);
    }

    /** 将 callableStatement 的 setCharacterStream 交给下一个过滤器，链尾调用底层对象的 setCharacterStream。 */
    @Override
    public void callableStatement_setCharacterStream(CallableStatementProxy statement, String parameterName,
                                                     java.io.Reader reader, long length) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setCharacterStream(this, statement, parameterName, reader, length);
            return;
        }
        statement.getRawObject().setCharacterStream(parameterName, reader, length);
    }

    /** 将 callableStatement 的 setAsciiStream 交给下一个过滤器，链尾调用底层对象的 setAsciiStream。 */
    @Override
    public void callableStatement_setAsciiStream(CallableStatementProxy statement, String parameterName,
                                                 java.io.InputStream x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setAsciiStream(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setAsciiStream(parameterName, x);
    }

    /** 将 callableStatement 的 setBinaryStream 交给下一个过滤器，链尾调用底层对象的 setBinaryStream。 */
    @Override
    public void callableStatement_setBinaryStream(CallableStatementProxy statement, String parameterName,
                                                  java.io.InputStream x) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBinaryStream(this, statement, parameterName, x);
            return;
        }
        statement.getRawObject().setBinaryStream(parameterName, x);
    }

    /** 将 callableStatement 的 setCharacterStream 交给下一个过滤器，链尾调用底层对象的 setCharacterStream。 */
    @Override
    public void callableStatement_setCharacterStream(CallableStatementProxy statement, String parameterName,
                                                     java.io.Reader reader) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setCharacterStream(this, statement, parameterName, reader);
            return;
        }
        statement.getRawObject().setCharacterStream(parameterName, reader);
    }

    /** 将 callableStatement 的 setNCharacterStream 交给下一个过滤器，链尾调用底层对象的 setNCharacterStream。 */
    @Override
    public void callableStatement_setNCharacterStream(CallableStatementProxy statement, String parameterName,
                                                      Reader value) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNCharacterStream(this, statement, parameterName, value);
            return;
        }
        statement.getRawObject().setNCharacterStream(parameterName, value);
    }

    /** 将 callableStatement 的 setClob 交给下一个过滤器，链尾调用底层对象的 setClob。 */
    @Override
    public void callableStatement_setClob(CallableStatementProxy statement, String parameterName, Reader reader)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setClob(this, statement, parameterName, reader);
            return;
        }
        statement.getRawObject().setClob(parameterName, reader);
    }

    /** 将 callableStatement 的 setBlob 交给下一个过滤器，链尾调用底层对象的 setBlob。 */
    @Override
    public void callableStatement_setBlob(CallableStatementProxy statement, String parameterName,
                                          InputStream inputStream) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setBlob(this, statement, parameterName, inputStream);
            return;
        }
        statement.getRawObject().setBlob(parameterName, inputStream);
    }

    /** 将 callableStatement 的 setNClob 交给下一个过滤器，链尾调用底层对象的 setNClob。 */
    @Override
    public void callableStatement_setNClob(CallableStatementProxy statement, String parameterName, Reader reader)
            throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().callableStatement_setNClob(this, statement, parameterName, reader);
            return;
        }
        statement.getRawObject().setNClob(parameterName, reader);
    }

    /** 将 clob 的 length 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public long clob_length(ClobProxy clob) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_length(this, clob);
        }
        return clob.getRawClob().length();
    }

    /** 将 clob 的 getSubString 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String clob_getSubString(ClobProxy clob, long pos, int length) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_getSubString(this, clob, pos, length);
        }
        return clob.getRawClob().getSubString(pos, length);
    }

    /** 将 clob 的 getCharacterStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.Reader clob_getCharacterStream(ClobProxy clob) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_getCharacterStream(this, clob);
        }
        return clob.getRawClob().getCharacterStream();
    }

    /** 将 clob 的 getAsciiStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.InputStream clob_getAsciiStream(ClobProxy clob) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_getAsciiStream(this, clob);
        }
        return clob.getRawClob().getAsciiStream();
    }

    /** 将 clob 的 position 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public long clob_position(ClobProxy clob, String searchstr, long start) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_position(this, clob, searchstr, start);
        }
        return clob.getRawClob().position(searchstr, start);
    }

    /** 将 clob 的 position 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public long clob_position(ClobProxy clob, Clob searchstr, long start) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_position(this, clob, searchstr, start);
        }
        return clob.getRawClob().position(searchstr, start);
    }

    /** 将 clob 的 setString 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int clob_setString(ClobProxy clob, long pos, String str) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_setString(this, clob, pos, str);
        }
        return clob.getRawClob().setString(pos, str);
    }

    /** 将 clob 的 setString 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int clob_setString(ClobProxy clob, long pos, String str, int offset, int len) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_setString(this, clob, pos, str, offset, len);
        }
        return clob.getRawClob().setString(pos, str, offset, len);
    }

    /** 将 clob 的 setAsciiStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.OutputStream clob_setAsciiStream(ClobProxy clob, long pos) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_setAsciiStream(this, clob, pos);
        }
        return clob.getRawClob().setAsciiStream(pos);
    }

    /** 将 clob 的 setCharacterStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public java.io.Writer clob_setCharacterStream(ClobProxy clob, long pos) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_setCharacterStream(this, clob, pos);
        }
        return clob.getRawClob().setCharacterStream(pos);
    }

    /** 将 clob 的 truncate 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void clob_truncate(ClobProxy clob, long len) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().clob_truncate(this, clob, len);
            return;
        }
        clob.getRawClob().truncate(len);
    }

    /** 将 clob 的 free 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public void clob_free(ClobProxy clob) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().clob_free(this, clob);
            return;
        }
        clob.getRawClob().free();
    }

    /** 将 clob 的 getCharacterStream 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public Reader clob_getCharacterStream(ClobProxy clob, long pos, long length) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().clob_getCharacterStream(this, clob, pos, length);
        }
        return clob.getRawClob().getCharacterStream(pos, length);
    }

    // ////////////

    /** 返回 ClobProxyImpl 实例，供调用方继续使用。 */
    public ClobProxy wrap(ConnectionProxy conn, Clob clob) {
        if (clob == null) {
            return null;
        }

        if (clob instanceof NClob) {
            return wrap(conn, (NClob) clob);
        }

        return new ClobProxyImpl(dataSource, conn, clob);
    }

    /** 返回 NClobProxyImpl 实例，供调用方继续使用。 */
    public NClobProxy wrap(ConnectionProxy conn, NClob clob) {
        if (clob == null) {
            return null;
        }

        return new NClobProxyImpl(dataSource, conn, clob);
    }

    /** 返回 ClobProxyImpl 实例，供调用方继续使用。 */
    public ClobProxy wrap(StatementProxy stmt, Clob clob) {
        if (clob == null) {
            return null;
        }

        if (clob instanceof NClob) {
            return wrap(stmt, (NClob) clob);
        }

        return new ClobProxyImpl(dataSource, stmt.getConnectionProxy(), clob);
    }

    /** 返回 NClobProxyImpl 实例，供调用方继续使用。 */
    public NClobProxy wrap(StatementProxy stmt, NClob nclob) {
        if (nclob == null) {
            return null;
        }

        return new NClobProxyImpl(dataSource, stmt.getConnectionProxy(), nclob);
    }

    /** 先让 Filter 处理一次逻辑归还，到链尾调用连接句柄自己的 recycle，最终回到持有该 holder 的池。 */
    @Override
    public void dataSource_recycle(DruidPooledConnection connection) throws SQLException {
        if (this.pos < filterSize) {
            nextFilter().dataSource_releaseConnection(this, connection);
            return;
        }

        connection.recycle();
    }

    /** 每层 Filter 都有机会观察一次逻辑借用。链尾转入 DruidDataSource.getConnectionDirect，是否需要新建物理连接由池内状态决定。 */
    @Override
    public DruidPooledConnection dataSource_connect(DruidDataSource dataSource,
                                                    long maxWaitMillis) throws SQLException {
        if (this.pos < filterSize) {
            DruidPooledConnection conn = nextFilter().dataSource_getConnection(this, dataSource, maxWaitMillis);
            return conn;
        }

        return dataSource.getConnectionDirect(maxWaitMillis);
    }

    /** 将 resultSetMetaData 的 getColumnCount 交给下一个过滤器，链尾调用底层对象的 getColumnCount。 */
    @Override
    public int resultSetMetaData_getColumnCount(ResultSetMetaDataProxy metaData) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_getColumnCount(this, metaData);
        }

        return metaData.getResultSetMetaDataRaw().getColumnCount();
    }

    /** 将 resultSetMetaData 的 isAutoIncrement 交给下一个过滤器，链尾调用底层对象的 isAutoIncrement。 */
    @Override
    public boolean resultSetMetaData_isAutoIncrement(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_isAutoIncrement(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().isAutoIncrement(column);
    }

    /** 将 resultSetMetaData 的 isCaseSensitive 交给下一个过滤器，链尾调用底层对象的 isCaseSensitive。 */
    @Override
    public boolean resultSetMetaData_isCaseSensitive(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_isCaseSensitive(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().isCaseSensitive(column);
    }

    /** 将 resultSetMetaData 的 isSearchable 交给下一个过滤器，链尾调用底层对象的 isSearchable。 */
    @Override
    public boolean resultSetMetaData_isSearchable(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_isSearchable(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().isSearchable(column);
    }

    /** 将 resultSetMetaData 的 isCurrency 交给下一个过滤器，链尾调用底层对象的 isCurrency。 */
    @Override
    public boolean resultSetMetaData_isCurrency(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_isCurrency(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().isCurrency(column);
    }

    /** 将 resultSetMetaData 的 isNullable 交给下一个过滤器，链尾调用底层对象的 isNullable。 */
    @Override
    public int resultSetMetaData_isNullable(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_isNullable(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().isNullable(column);
    }

    /** 将 resultSetMetaData 的 isSigned 交给下一个过滤器，链尾调用底层对象的 isSigned。 */
    @Override
    public boolean resultSetMetaData_isSigned(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_isSigned(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().isSigned(column);
    }

    /** 将 resultSetMetaData 的 getColumnDisplaySize 交给下一个过滤器，链尾调用底层对象的 getColumnDisplaySize。 */
    @Override
    public int resultSetMetaData_getColumnDisplaySize(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_getColumnDisplaySize(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().getColumnDisplaySize(column);
    }

    /** 将 resultSetMetaData 的 getColumnLabel 交给下一个过滤器，链尾调用底层对象的 getColumnLabel。 */
    @Override
    public String resultSetMetaData_getColumnLabel(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_getColumnLabel(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().getColumnLabel(column);
    }

    /** 将 resultSetMetaData 的 getColumnName 交给下一个过滤器，链尾调用底层对象的 getColumnName。 */
    @Override
    public String resultSetMetaData_getColumnName(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_getColumnName(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().getColumnName(column);
    }

    /** 将 resultSetMetaData 的 getSchemaName 交给下一个过滤器，链尾调用底层对象的 getSchemaName。 */
    @Override
    public String resultSetMetaData_getSchemaName(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_getSchemaName(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw().getSchemaName(column);
    }

    /** 将 resultSetMetaData 的 getPrecision 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSetMetaData_getPrecision(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter().resultSetMetaData_getPrecision(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .getPrecision(column);
    }

    /** 将 resultSetMetaData 的 getScale 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSetMetaData_getScale(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_getScale(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .getScale(column);
    }

    /** 将 resultSetMetaData 的 getTableName 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String resultSetMetaData_getTableName(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_getTableName(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .getTableName(column);
    }

    /** 将 resultSetMetaData 的 getCatalogName 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String resultSetMetaData_getCatalogName(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_getCatalogName(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .getCatalogName(column);
    }

    /** 将 resultSetMetaData 的 getColumnType 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public int resultSetMetaData_getColumnType(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_getColumnType(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .getColumnType(column);
    }

    /** 将 resultSetMetaData 的 getColumnTypeName 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String resultSetMetaData_getColumnTypeName(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_getColumnTypeName(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .getColumnTypeName(column);
    }

    /** 将 resultSetMetaData 的 isReadOnly 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSetMetaData_isReadOnly(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_isReadOnly(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .isReadOnly(column);
    }

    /** 将 resultSetMetaData 的 isWritable 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSetMetaData_isWritable(ResultSetMetaDataProxy metaData, int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_isWritable(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .isWritable(column);
    }

    /** 将 resultSetMetaData 的 isDefinitelyWritable 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public boolean resultSetMetaData_isDefinitelyWritable(ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_isDefinitelyWritable(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .isDefinitelyWritable(column);
    }

    /** 将 resultSetMetaData 的 getColumnClassName 交给下一个过滤器，链尾执行本方法中对应的 JDBC 操作。 */
    @Override
    public String resultSetMetaData_getColumnClassName(ResultSetMetaDataProxy metaData,
                                                       int column) throws SQLException {
        if (this.pos < filterSize) {
            return nextFilter()
                    .resultSetMetaData_getColumnClassName(this, metaData, column);
        }

        return metaData.getResultSetMetaDataRaw()
                .getColumnClassName(column);
    }

}

/*
 * Copyright 1999-2023 Alibaba Group Holding Ltd.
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

import java.sql.Array;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.NClob;
import java.sql.PreparedStatement;
import java.sql.SQLClientInfoException;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.SQLXML;
import java.sql.Savepoint;
import java.sql.Statement;
import java.sql.Struct;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * @author zrlw [zrlw@sina.com]
 */
public class DruidStatementConnection implements Connection {
    protected final Connection conn;
    protected final Statement statement;

    /** 初始化 DruidStatementConnection，保存 conn、语句对象。 */
    public DruidStatementConnection(Connection conn, Statement statement) {
        this.conn = conn;
        this.statement = statement;
    }

    /** 向调用方提供当前对象持有的 Connection，底层引用保存在 conn。 */
    public Connection getConnection() {
        return conn;
    }

    /** 读取语句对象，结果来自当前对象的 statement 字段。 */
    public Statement getStatement() {
        return statement;
    }

    /** 通过内部 conn 转发 unwrap，保持底层 JDBC 对象的行为。 */
    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return conn.unwrap(iface);
    }

    /** 通过内部 conn 转发 isWrapperFor，保持底层 JDBC 对象的行为。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return conn.isWrapperFor(iface);
    }

    /** 通过内部 conn 转发 createStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public Statement createStatement() throws SQLException {
        return conn.createStatement();
    }

    /** 通过内部 conn 转发 prepareStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        return conn.prepareStatement(sql);
    }

    /** 通过内部 conn 转发 prepareCall，保持底层 JDBC 对象的行为。 */
    @Override
    public CallableStatement prepareCall(String sql) throws SQLException {
        return conn.prepareCall(sql);
    }

    /** 通过内部 conn 转发 nativeSQL，保持底层 JDBC 对象的行为。 */
    @Override
    public String nativeSQL(String sql) throws SQLException {
        return conn.nativeSQL(sql);
    }

    /** 通过内部 conn 转发 setAutoCommit，保持底层 JDBC 对象的行为。 */
    @Override
    public void setAutoCommit(boolean autoCommit) throws SQLException {
        conn.setAutoCommit(autoCommit);
    }

    /** 通过内部 conn 转发 getAutoCommit，保持底层 JDBC 对象的行为。 */
    @Override
    public boolean getAutoCommit() throws SQLException {
        return conn.getAutoCommit();
    }

    /** 通过内部 conn 转发 commit，保持底层 JDBC 对象的行为。 */
    @Override
    public void commit() throws SQLException {
        conn.commit();
    }

    /** 通过内部 conn 转发 rollback，保持底层 JDBC 对象的行为。 */
    @Override
    public void rollback() throws SQLException {
        conn.rollback();
    }

    @Override
    public void close() throws SQLException {
        statement.close();
        conn.close();
    }

    /** 通过内部 conn 转发 isClosed，保持底层 JDBC 对象的行为。 */
    @Override
    public boolean isClosed() throws SQLException {
        return conn.isClosed();
    }

    /** 通过内部 conn 转发 getMetaData，保持底层 JDBC 对象的行为。 */
    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
        return conn.getMetaData();
    }

    /** 通过内部 conn 转发 setReadOnly，保持底层 JDBC 对象的行为。 */
    @Override
    public void setReadOnly(boolean readOnly) throws SQLException {
        conn.setReadOnly(readOnly);
    }

    /** 通过内部 conn 转发 isReadOnly，保持底层 JDBC 对象的行为。 */
    @Override
    public boolean isReadOnly() throws SQLException {
        return conn.isReadOnly();
    }

    /** 通过内部 conn 转发 setCatalog，保持底层 JDBC 对象的行为。 */
    @Override
    public void setCatalog(String catalog) throws SQLException {
        conn.setCatalog(catalog);
    }

    /** 通过内部 conn 转发 getCatalog，保持底层 JDBC 对象的行为。 */
    @Override
    public String getCatalog() throws SQLException {
         return conn.getCatalog();
    }

    /** 通过内部 conn 转发 setTransactionIsolation，保持底层 JDBC 对象的行为。 */
    @Override
    public void setTransactionIsolation(int level) throws SQLException {
        conn.setTransactionIsolation(level);
    }

    /** 通过内部 conn 转发 getTransactionIsolation，保持底层 JDBC 对象的行为。 */
    @Override
    public int getTransactionIsolation() throws SQLException {
        return conn.getTransactionIsolation();
    }

    /** 通过内部 conn 转发 getWarnings，保持底层 JDBC 对象的行为。 */
    @Override
    public SQLWarning getWarnings() throws SQLException {
        return conn.getWarnings();
    }

    /** 通过内部 conn 转发 clearWarnings，保持底层 JDBC 对象的行为。 */
    @Override
    public void clearWarnings() throws SQLException {
        conn.clearWarnings();
    }

    /** 通过内部 conn 转发 createStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency) throws SQLException {
        return conn.createStatement(resultSetType, resultSetConcurrency);
    }

    /** 通过内部 conn 转发 prepareStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency)
            throws SQLException {
        return conn.prepareStatement(sql, resultSetType, resultSetConcurrency);
    }

    /** 通过内部 conn 转发 prepareCall，保持底层 JDBC 对象的行为。 */
    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        return conn.prepareCall(sql, resultSetType, resultSetConcurrency);
    }

    /** 通过内部 conn 转发 getTypeMap，保持底层 JDBC 对象的行为。 */
    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        return conn.getTypeMap();
    }

    /** 通过内部 conn 转发 setTypeMap，保持底层 JDBC 对象的行为。 */
    @Override
    public void setTypeMap(Map<String, Class<?>> map) throws SQLException {
        conn.setTypeMap(map);
    }

    /** 通过内部 conn 转发 setHoldability，保持底层 JDBC 对象的行为。 */
    @Override
    public void setHoldability(int holdability) throws SQLException {
        conn.setHoldability(holdability);
    }

    /** 通过内部 conn 转发 getHoldability，保持底层 JDBC 对象的行为。 */
    @Override
    public int getHoldability() throws SQLException {
        return conn.getHoldability();
    }

    /** 通过内部 conn 转发 setSavepoint，保持底层 JDBC 对象的行为。 */
    @Override
    public Savepoint setSavepoint() throws SQLException {
        return conn.setSavepoint();
    }

    /** 通过内部 conn 转发 setSavepoint，保持底层 JDBC 对象的行为。 */
    @Override
    public Savepoint setSavepoint(String name) throws SQLException {
        return conn.setSavepoint(name);
    }

    /** 通过内部 conn 转发 rollback，保持底层 JDBC 对象的行为。 */
    @Override
    public void rollback(Savepoint savepoint) throws SQLException {
        conn.rollback(savepoint);
    }

    /** 通过内部 conn 转发 releaseSavepoint，保持底层 JDBC 对象的行为。 */
    @Override
    public void releaseSavepoint(Savepoint savepoint) throws SQLException {
        conn.releaseSavepoint(savepoint);
    }

    /** 通过内部 conn 转发 createStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency, int resultSetHoldability)
            throws SQLException {
        return conn.createStatement(resultSetType, resultSetConcurrency, resultSetHoldability);
    }

    /** 通过内部 conn 转发 prepareStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency,
            int resultSetHoldability) throws SQLException {
        return conn.prepareStatement(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
    }

    /** 通过内部 conn 转发 prepareCall，保持底层 JDBC 对象的行为。 */
    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency,
            int resultSetHoldability) throws SQLException {
        return conn.prepareCall(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
    }

    /** 通过内部 conn 转发 prepareStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
        return conn.prepareStatement(sql, autoGeneratedKeys);
    }

    /** 通过内部 conn 转发 prepareStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
        return conn.prepareStatement(sql, columnIndexes);
    }

    /** 通过内部 conn 转发 prepareStatement，保持底层 JDBC 对象的行为。 */
    @Override
    public PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
        return conn.prepareStatement(sql, columnNames);
    }

    /** 通过内部 conn 转发 createClob，保持底层 JDBC 对象的行为。 */
    @Override
    public Clob createClob() throws SQLException {
        return conn.createClob();
    }

    /** 通过内部 conn 转发 createBlob，保持底层 JDBC 对象的行为。 */
    @Override
    public Blob createBlob() throws SQLException {
        return conn.createBlob();
    }

    /** 通过内部 conn 转发 createNClob，保持底层 JDBC 对象的行为。 */
    @Override
    public NClob createNClob() throws SQLException {
        return conn.createNClob();
    }

    /** 通过内部 conn 转发 createSQLXML，保持底层 JDBC 对象的行为。 */
    @Override
    public SQLXML createSQLXML() throws SQLException {
        return conn.createSQLXML();
    }

    /** 通过内部 conn 转发 isValid，保持底层 JDBC 对象的行为。 */
    @Override
    public boolean isValid(int timeout) throws SQLException {
        return conn.isValid(timeout);
    }

    /** 通过内部 conn 转发 setClientInfo，保持底层 JDBC 对象的行为。 */
    @Override
    public void setClientInfo(String name, String value) throws SQLClientInfoException {
        conn.setClientInfo(name, value);
    }

    /** 通过内部 conn 转发 setClientInfo，保持底层 JDBC 对象的行为。 */
    @Override
    public void setClientInfo(Properties properties) throws SQLClientInfoException {
        conn.setClientInfo(properties);
    }

    /** 通过内部 conn 转发 getClientInfo，保持底层 JDBC 对象的行为。 */
    @Override
    public String getClientInfo(String name) throws SQLException {
        return conn.getClientInfo(name);
    }

    /** 通过内部 conn 转发 getClientInfo，保持底层 JDBC 对象的行为。 */
    @Override
    public Properties getClientInfo() throws SQLException {
        return conn.getClientInfo();
    }

    /** 通过内部 conn 转发 createArrayOf，保持底层 JDBC 对象的行为。 */
    @Override
    public Array createArrayOf(String typeName, Object[] elements) throws SQLException {
        return conn.createArrayOf(typeName, elements);
    }

    /** 通过内部 conn 转发 createStruct，保持底层 JDBC 对象的行为。 */
    @Override
    public Struct createStruct(String typeName, Object[] attributes) throws SQLException {
        return conn.createStruct(typeName, attributes);
    }

    /** 通过内部 conn 转发 setSchema，保持底层 JDBC 对象的行为。 */
    @Override
    public void setSchema(String schema) throws SQLException {
        conn.setSchema(schema);
        
    }

    /** 通过内部 conn 转发 getSchema，保持底层 JDBC 对象的行为。 */
    @Override
    public String getSchema() throws SQLException {
        return conn.getSchema();
    }

    @Override
    public void abort(Executor executor) throws SQLException {
        statement.close();
        conn.abort(executor);
    }

    /** 通过内部 conn 转发 setNetworkTimeout，保持底层 JDBC 对象的行为。 */
    @Override
    public void setNetworkTimeout(Executor executor, int milliseconds) throws SQLException {
        conn.setNetworkTimeout(executor, milliseconds);
    }

    /** 通过内部 conn 转发 getNetworkTimeout，保持底层 JDBC 对象的行为。 */
    @Override
    public int getNetworkTimeout() throws SQLException {
        return conn.getNetworkTimeout();
    }
}

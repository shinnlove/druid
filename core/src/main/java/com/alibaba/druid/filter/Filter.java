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
import com.alibaba.druid.proxy.jdbc.*;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Calendar;
import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * JDBC 拦截的扩展契约。connection、statement、resultSet 开头的回调对应不同层次的操作。dataSource 开头的回调还可以观察池的逻辑借还。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public interface Filter extends Wrapper {
    void init(DataSourceProxy dataSource);

    void destroy();

    void configFromProperties(Properties properties);

    boolean isWrapperFor(java.lang.Class<?> iface);

    <T> T unwrap(java.lang.Class<T> iface);

    /** 声明 connection 的 connect 回调，实现方可通过传入的 chain 继续本次操作。 */
    ConnectionProxy connection_connect(FilterChain chain, Properties info) throws SQLException;

    /** 声明 connection 的 createStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    StatementProxy connection_createStatement(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection, String sql)
            throws SQLException;

    /** 声明 connection 的 prepareCall 回调，实现方可通过传入的 chain 继续本次操作。 */
    CallableStatementProxy connection_prepareCall(FilterChain chain, ConnectionProxy connection, String sql)
            throws SQLException;

    /** 声明 connection 的 nativeSQL 回调，实现方可通过传入的 chain 继续本次操作。 */
    String connection_nativeSQL(FilterChain chain, ConnectionProxy connection, String sql) throws SQLException;

    /** 声明 connection 的 setAutoCommit 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setAutoCommit(FilterChain chain, ConnectionProxy connection, boolean autoCommit)
            throws SQLException;

    /** 声明 connection 的 getAutoCommit 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean connection_getAutoCommit(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 commit 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_commit(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 rollback 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_rollback(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 close 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_close(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 isClosed 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean connection_isClosed(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 getMetaData 回调，实现方可通过传入的 chain 继续本次操作。 */
    DatabaseMetaData connection_getMetaData(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setReadOnly 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setReadOnly(FilterChain chain, ConnectionProxy connection, boolean readOnly) throws SQLException;

    /** 声明 connection 的 isReadOnly 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean connection_isReadOnly(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setCatalog 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setCatalog(FilterChain chain, ConnectionProxy connection, String catalog) throws SQLException;

    /** 声明 connection 的 getCatalog 回调，实现方可通过传入的 chain 继续本次操作。 */
    String connection_getCatalog(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setTransactionIsolation 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setTransactionIsolation(FilterChain chain, ConnectionProxy connection, int level)
            throws SQLException;

    /** 声明 connection 的 getTransactionIsolation 回调，实现方可通过传入的 chain 继续本次操作。 */
    int connection_getTransactionIsolation(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 getWarnings 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLWarning connection_getWarnings(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 clearWarnings 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_clearWarnings(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    StatementProxy connection_createStatement(FilterChain chain, ConnectionProxy connection, int resultSetType,
                                              int resultSetConcurrency) throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection, String sql,
                                                       int resultSetType, int resultSetConcurrency) throws SQLException;

    /** 声明 connection 的 prepareCall 回调，实现方可通过传入的 chain 继续本次操作。 */
    CallableStatementProxy connection_prepareCall(FilterChain chain, ConnectionProxy connection, String sql,
                                                  int resultSetType, int resultSetConcurrency) throws SQLException;

    /** 声明 connection 的 getTypeMap 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.util.Map<String, Class<?>> connection_getTypeMap(FilterChain chain, ConnectionProxy connection)
            throws SQLException;

    /** 声明 connection 的 setTypeMap 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setTypeMap(FilterChain chain, ConnectionProxy connection, java.util.Map<String, Class<?>> map)
            throws SQLException;

    /** 声明 connection 的 setHoldability 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setHoldability(FilterChain chain, ConnectionProxy connection, int holdability) throws SQLException;

    /** 声明 connection 的 getHoldability 回调，实现方可通过传入的 chain 继续本次操作。 */
    int connection_getHoldability(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setSavepoint 回调，实现方可通过传入的 chain 继续本次操作。 */
    Savepoint connection_setSavepoint(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setSavepoint 回调，实现方可通过传入的 chain 继续本次操作。 */
    Savepoint connection_setSavepoint(FilterChain chain, ConnectionProxy connection, String name) throws SQLException;

    /** 声明 connection 的 rollback 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_rollback(FilterChain chain, ConnectionProxy connection, Savepoint savepoint) throws SQLException;

    /** 声明 connection 的 releaseSavepoint 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_releaseSavepoint(FilterChain chain, ConnectionProxy connection, Savepoint savepoint)
            throws SQLException;

    /** 声明 connection 的 createStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    StatementProxy connection_createStatement(FilterChain chain, ConnectionProxy connection, int resultSetType,
                                              int resultSetConcurrency, int resultSetHoldability) throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection, String sql,
                                                       int resultSetType, int resultSetConcurrency,
                                                       int resultSetHoldability) throws SQLException;

    /** 声明 connection 的 prepareCall 回调，实现方可通过传入的 chain 继续本次操作。 */
    CallableStatementProxy connection_prepareCall(FilterChain chain, ConnectionProxy connection, String sql,
                                                  int resultSetType, int resultSetConcurrency, int resultSetHoldability)
            throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection, String sql,
                                                       int autoGeneratedKeys) throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection, String sql,
                                                       int[] columnIndexes) throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection, String sql,
                                                       String[] columnNames) throws SQLException;

    /** 声明 connection 的 createClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Clob connection_createClob(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Blob connection_createBlob(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    NClob connection_createNClob(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLXML connection_createSQLXML(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 isValid 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean connection_isValid(FilterChain chain, ConnectionProxy connection, int timeout) throws SQLException;

    /** 声明 connection 的 setClientInfo 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setClientInfo(FilterChain chain, ConnectionProxy connection, String name, String value)
            throws SQLClientInfoException;

    /** 声明 connection 的 setClientInfo 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setClientInfo(FilterChain chain, ConnectionProxy connection, Properties properties)
            throws SQLClientInfoException;

    /** 声明 connection 的 getClientInfo 回调，实现方可通过传入的 chain 继续本次操作。 */
    String connection_getClientInfo(FilterChain chain, ConnectionProxy connection, String name) throws SQLException;

    /** 声明 connection 的 getClientInfo 回调，实现方可通过传入的 chain 继续本次操作。 */
    Properties connection_getClientInfo(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createArrayOf 回调，实现方可通过传入的 chain 继续本次操作。 */
    Array connection_createArrayOf(FilterChain chain, ConnectionProxy connection, String typeName, Object[] elements)
            throws SQLException;

    /** 声明 connection 的 createStruct 回调，实现方可通过传入的 chain 继续本次操作。 */
    Struct connection_createStruct(FilterChain chain, ConnectionProxy connection, String typeName, Object[] attributes)
            throws SQLException;

    /** 声明 connection 的 getSchema 回调，实现方可通过传入的 chain 继续本次操作。 */
    String connection_getSchema(FilterChain chain, ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setSchema 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setSchema(FilterChain chain, ConnectionProxy connection, String schema) throws SQLException;

    /** 声明 connection 的 abort 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_abort(FilterChain chain, ConnectionProxy connection, Executor executor) throws SQLException;

    /** 声明 connection 的 setNetworkTimeout 回调，实现方可通过传入的 chain 继续本次操作。 */
    void connection_setNetworkTimeout(FilterChain chain,
                                      ConnectionProxy connection,
                                      Executor executor,
                                      int milliseconds) throws SQLException;

    /** 声明 connection 的 getNetworkTimeout 回调，实现方可通过传入的 chain 继续本次操作。 */
    int connection_getNetworkTimeout(FilterChain chain, ConnectionProxy connection) throws SQLException;

    // ///////////////
    /** 声明 resultSet 的 next 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_next(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 close 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_close(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 wasNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_wasNull(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSet_getString(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_getBoolean(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte resultSet_getByte(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    short resultSet_getShort(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getInt(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    long resultSet_getLong(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    float resultSet_getFloat(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    double resultSet_getDouble(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy resultSet, int columnIndex, int scale)
            throws SQLException;

    /** 声明 resultSet 的 getBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte[] resultSet_getBytes(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    Date resultSet_getDate(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    Time resultSet_getTime(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    Timestamp resultSet_getTimestamp(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.InputStream resultSet_getAsciiStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex)
            throws SQLException;

    /** 声明 resultSet 的 getUnicodeStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.InputStream resultSet_getUnicodeStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex)
            throws SQLException;

    /** 声明 resultSet 的 getBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.InputStream resultSet_getBinaryStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex)
            throws SQLException;

    /** 声明 resultSet 的 getString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSet_getString(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_getBoolean(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte resultSet_getByte(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    short resultSet_getShort(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getInt(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    long resultSet_getLong(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    float resultSet_getFloat(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    double resultSet_getDouble(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy resultSet, String columnLabel, int scale)
            throws SQLException;

    /** 声明 resultSet 的 getBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte[] resultSet_getBytes(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Date resultSet_getDate(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Time resultSet_getTime(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Timestamp resultSet_getTimestamp(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 getAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.InputStream resultSet_getAsciiStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 getUnicodeStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.InputStream resultSet_getUnicodeStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 getBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.InputStream resultSet_getBinaryStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 getWarnings 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLWarning resultSet_getWarnings(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 clearWarnings 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_clearWarnings(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getCursorName 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSet_getCursorName(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getMetaData 回调，实现方可通过传入的 chain 继续本次操作。 */
    ResultSetMetaData resultSet_getMetaData(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object resultSet_getObject(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    <T> T resultSet_getObject(FilterChain chain,
                              ResultSetProxy resultSet,
                              int columnIndex,
                              Class<T> type) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object resultSet_getObject(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    <T> T resultSet_getObject(FilterChain chain,
                              ResultSetProxy resultSet,
                              String columnLabel,
                              Class<T> type) throws SQLException;

    /** 声明 resultSet 的 findColumn 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_findColumn(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader resultSet_getCharacterStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex)
            throws SQLException;

    /** 声明 resultSet 的 getCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader resultSet_getCharacterStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy resultSet, int columnIndex)
            throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 isBeforeFirst 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_isBeforeFirst(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isAfterLast 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_isAfterLast(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isFirst 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_isFirst(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isLast 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_isLast(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 beforeFirst 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_beforeFirst(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 afterLast 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_afterLast(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 first 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_first(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 last 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_last(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getRow 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 absolute 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_absolute(FilterChain chain, ResultSetProxy resultSet, int row) throws SQLException;

    /** 声明 resultSet 的 relative 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_relative(FilterChain chain, ResultSetProxy resultSet, int rows) throws SQLException;

    /** 声明 resultSet 的 previous 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_previous(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 setFetchDirection 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_setFetchDirection(FilterChain chain, ResultSetProxy resultSet, int direction) throws SQLException;

    /** 声明 resultSet 的 getFetchDirection 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getFetchDirection(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 setFetchSize 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_setFetchSize(FilterChain chain, ResultSetProxy resultSet, int rows) throws SQLException;

    /** 声明 resultSet 的 getFetchSize 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getFetchSize(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getType 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getType(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getConcurrency 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getConcurrency(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 rowUpdated 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_rowUpdated(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 rowInserted 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_rowInserted(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 rowDeleted 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_rowDeleted(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 updateNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNull(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 updateBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBoolean(FilterChain chain, ResultSetProxy resultSet, int columnIndex, boolean x)
            throws SQLException;

    /** 声明 resultSet 的 updateByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateByte(FilterChain chain, ResultSetProxy resultSet, int columnIndex, byte x) throws SQLException;

    /** 声明 resultSet 的 updateShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateShort(FilterChain chain, ResultSetProxy resultSet, int columnIndex, short x)
            throws SQLException;

    /** 声明 resultSet 的 updateInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateInt(FilterChain chain, ResultSetProxy resultSet, int columnIndex, int x) throws SQLException;

    /** 声明 resultSet 的 updateLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateLong(FilterChain chain, ResultSetProxy resultSet, int columnIndex, long x) throws SQLException;

    /** 声明 resultSet 的 updateFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateFloat(FilterChain chain, ResultSetProxy resultSet, int columnIndex, float x)
            throws SQLException;

    /** 声明 resultSet 的 updateDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateDouble(FilterChain chain, ResultSetProxy resultSet, int columnIndex, double x)
            throws SQLException;

    /** 声明 resultSet 的 updateBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBigDecimal(FilterChain chain, ResultSetProxy resultSet, int columnIndex, BigDecimal x)
            throws SQLException;

    /** 声明 resultSet 的 updateString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateString(FilterChain chain, ResultSetProxy resultSet, int columnIndex, String x)
            throws SQLException;

    /** 声明 resultSet 的 updateBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBytes(FilterChain chain, ResultSetProxy resultSet, int columnIndex, byte[] x)
            throws SQLException;

    /** 声明 resultSet 的 updateDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateDate(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.sql.Date x)
            throws SQLException;

    /** 声明 resultSet 的 updateTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateTime(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.sql.Time x)
            throws SQLException;

    /** 声明 resultSet 的 updateTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateTimestamp(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.sql.Timestamp x)
            throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                     java.io.InputStream x, int length) throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                      java.io.InputStream x, int length) throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                         java.io.Reader x, int length) throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateObject(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Object x,
                                int scaleOrLength) throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateObject(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Object x)
            throws SQLException;

    /** 声明 resultSet 的 updateNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNull(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBoolean(FilterChain chain, ResultSetProxy resultSet, String columnLabel, boolean x)
            throws SQLException;

    /** 声明 resultSet 的 updateByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateByte(FilterChain chain, ResultSetProxy resultSet, String columnLabel, byte x)
            throws SQLException;

    /** 声明 resultSet 的 updateShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateShort(FilterChain chain, ResultSetProxy resultSet, String columnLabel, short x)
            throws SQLException;

    /** 声明 resultSet 的 updateInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateInt(FilterChain chain, ResultSetProxy resultSet, String columnLabel, int x)
            throws SQLException;

    /** 声明 resultSet 的 updateLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateLong(FilterChain chain, ResultSetProxy resultSet, String columnLabel, long x)
            throws SQLException;

    /** 声明 resultSet 的 updateFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateFloat(FilterChain chain, ResultSetProxy resultSet, String columnLabel, float x)
            throws SQLException;

    /** 声明 resultSet 的 updateDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateDouble(FilterChain chain, ResultSetProxy resultSet, String columnLabel, double x)
            throws SQLException;

    /** 声明 resultSet 的 updateBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBigDecimal(FilterChain chain, ResultSetProxy resultSet, String columnLabel, BigDecimal x)
            throws SQLException;

    /** 声明 resultSet 的 updateString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateString(FilterChain chain, ResultSetProxy resultSet, String columnLabel, String x)
            throws SQLException;

    /** 声明 resultSet 的 updateBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBytes(FilterChain chain, ResultSetProxy resultSet, String columnLabel, byte[] x)
            throws SQLException;

    /** 声明 resultSet 的 updateDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateDate(FilterChain chain, ResultSetProxy resultSet, String columnLabel, java.sql.Date x)
            throws SQLException;

    /** 声明 resultSet 的 updateTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateTime(FilterChain chain, ResultSetProxy resultSet, String columnLabel, java.sql.Time x)
            throws SQLException;

    /** 声明 resultSet 的 updateTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateTimestamp(FilterChain chain,
                                   ResultSetProxy resultSet,
                                   String columnLabel,
                                   java.sql.Timestamp x)
            throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                     java.io.InputStream x, int length) throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                      java.io.InputStream x, int length) throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                         java.io.Reader reader, int length) throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateObject(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Object x,
                                int scaleOrLength) throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateObject(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Object x)
            throws SQLException;

    /** 声明 resultSet 的 insertRow 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_insertRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 updateRow 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 deleteRow 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_deleteRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 refreshRow 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_refreshRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 cancelRowUpdates 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_cancelRowUpdates(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 moveToInsertRow 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_moveToInsertRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 moveToCurrentRow 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_moveToCurrentRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getStatement 回调，实现方可通过传入的 chain 继续本次操作。 */
    Statement resultSet_getStatement(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object resultSet_getObject(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                               java.util.Map<String, Class<?>> map) throws SQLException;

    /** 声明 resultSet 的 getRef 回调，实现方可通过传入的 chain 继续本次操作。 */
    Ref resultSet_getRef(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Blob resultSet_getBlob(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Clob resultSet_getClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getArray 回调，实现方可通过传入的 chain 继续本次操作。 */
    Array resultSet_getArray(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object resultSet_getObject(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                               java.util.Map<String, Class<?>> map) throws SQLException;

    /** 声明 resultSet 的 getRef 回调，实现方可通过传入的 chain 继续本次操作。 */
    Ref resultSet_getRef(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Blob resultSet_getBlob(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Clob resultSet_getClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getArray 回调，实现方可通过传入的 chain 继续本次操作。 */
    Array resultSet_getArray(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Date resultSet_getDate(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Calendar cal)
            throws SQLException;

    /** 声明 resultSet 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Date resultSet_getDate(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Calendar cal)
            throws SQLException;

    /** 声明 resultSet 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Time resultSet_getTime(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Calendar cal)
            throws SQLException;

    /** 声明 resultSet 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Time resultSet_getTime(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Calendar cal)
            throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Timestamp resultSet_getTimestamp(FilterChain chain,
                                              ResultSetProxy resultSet,
                                              int columnIndex,
                                              Calendar cal)
            throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Timestamp resultSet_getTimestamp(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                              Calendar cal) throws SQLException;

    /** 声明 resultSet 的 getURL 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.net.URL resultSet_getURL(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getURL 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.net.URL resultSet_getURL(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateRef 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateRef(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.sql.Ref x)
            throws SQLException;

    /** 声明 resultSet 的 updateRef 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateRef(FilterChain chain, ResultSetProxy resultSet, String columnLabel, java.sql.Ref x)
            throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBlob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.sql.Blob x)
            throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBlob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, java.sql.Blob x)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.sql.Clob x)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, java.sql.Clob x)
            throws SQLException;

    /** 声明 resultSet 的 updateArray 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateArray(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.sql.Array x)
            throws SQLException;

    /** 声明 resultSet 的 updateArray 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateArray(FilterChain chain, ResultSetProxy resultSet, String columnLabel, java.sql.Array x)
            throws SQLException;

    /** 声明 resultSet 的 getRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    RowId resultSet_getRowId(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    RowId resultSet_getRowId(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateRowId(FilterChain chain, ResultSetProxy resultSet, int columnIndex, RowId x)
            throws SQLException;

    /** 声明 resultSet 的 updateRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateRowId(FilterChain chain, ResultSetProxy resultSet, String columnLabel, RowId x)
            throws SQLException;

    /** 声明 resultSet 的 getHoldability 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSet_getHoldability(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isClosed 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSet_isClosed(FilterChain chain, ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 updateNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNString(FilterChain chain, ResultSetProxy resultSet, int columnIndex, String nString)
            throws SQLException;

    /** 声明 resultSet 的 updateNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNString(FilterChain chain, ResultSetProxy resultSet, String columnLabel, String nString)
            throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, NClob nClob)
            throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, NClob nClob)
            throws SQLException;

    /** 声明 resultSet 的 getNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    NClob resultSet_getNClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    NClob resultSet_getNClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLXML resultSet_getSQLXML(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLXML resultSet_getSQLXML(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateSQLXML(FilterChain chain, ResultSetProxy resultSet, int columnIndex, SQLXML xmlObject)
            throws SQLException;

    /** 声明 resultSet 的 updateSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateSQLXML(FilterChain chain, ResultSetProxy resultSet, String columnLabel, SQLXML xmlObject)
            throws SQLException;

    /** 声明 resultSet 的 getNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSet_getNString(FilterChain chain, ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSet_getNString(FilterChain chain, ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader resultSet_getNCharacterStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex)
            throws SQLException;

    /** 声明 resultSet 的 getNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader resultSet_getNCharacterStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel)
            throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNCharacterStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                          java.io.Reader x, long length) throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNCharacterStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                          java.io.Reader reader, long length) throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                     java.io.InputStream x, long length) throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                      java.io.InputStream x, long length) throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                         java.io.Reader x, long length) throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                     java.io.InputStream x, long length) throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                      java.io.InputStream x, long length) throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                         Reader reader, long length) throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBlob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, InputStream inputStream,
                              long length) throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBlob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, InputStream inputStream,
                              long length) throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Reader reader, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Reader reader,
                              long length) throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Reader reader, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Reader reader,
                               long length) throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNCharacterStream(FilterChain chain,
                                          ResultSetProxy resultSet,
                                          int columnIndex,
                                          java.io.Reader x)
            throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNCharacterStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                          java.io.Reader reader) throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateAsciiStream(FilterChain chain,
                                     ResultSetProxy resultSet,
                                     int columnIndex,
                                     java.io.InputStream x)
            throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex,
                                      java.io.InputStream x) throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy resultSet, int columnIndex, java.io.Reader x)
            throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                     java.io.InputStream x) throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                      java.io.InputStream x) throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy resultSet, String columnLabel,
                                         java.io.Reader reader) throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBlob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, InputStream inputStream)
            throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateBlob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, InputStream inputStream)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Reader reader)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Reader reader)
            throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNClob(FilterChain chain, ResultSetProxy resultSet, int columnIndex, Reader reader)
            throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void resultSet_updateNClob(FilterChain chain, ResultSetProxy resultSet, String columnLabel, Reader reader)
            throws SQLException;

    // / statement

    /** 声明 statement 的 executeQuery 回调，实现方可通过传入的 chain 继续本次操作。 */
    ResultSetProxy statement_executeQuery(FilterChain chain, StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 close 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_close(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getMaxFieldSize 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getMaxFieldSize(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setMaxFieldSize 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setMaxFieldSize(FilterChain chain, StatementProxy statement, int max) throws SQLException;

    /** 声明 statement 的 getMaxRows 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getMaxRows(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setMaxRows 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setMaxRows(FilterChain chain, StatementProxy statement, int max) throws SQLException;

    /** 声明 statement 的 setEscapeProcessing 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setEscapeProcessing(FilterChain chain, StatementProxy statement, boolean enable) throws SQLException;

    /** 声明 statement 的 getQueryTimeout 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getQueryTimeout(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setQueryTimeout 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setQueryTimeout(FilterChain chain, StatementProxy statement, int seconds) throws SQLException;

    /** 声明 statement 的 cancel 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_cancel(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getWarnings 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLWarning statement_getWarnings(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 clearWarnings 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_clearWarnings(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setCursorName 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setCursorName(FilterChain chain, StatementProxy statement, String name) throws SQLException;

    /** 声明 statement 的 execute 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_execute(FilterChain chain, StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 getResultSet 回调，实现方可通过传入的 chain 继续本次操作。 */
    ResultSetProxy statement_getResultSet(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getUpdateCount 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getUpdateCount(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getMoreResults 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_getMoreResults(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setFetchDirection 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setFetchDirection(FilterChain chain, StatementProxy statement, int direction) throws SQLException;

    /** 声明 statement 的 getFetchDirection 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getFetchDirection(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setFetchSize 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setFetchSize(FilterChain chain, StatementProxy statement, int rows) throws SQLException;

    /** 声明 statement 的 getFetchSize 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getFetchSize(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getResultSetConcurrency 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getResultSetConcurrency(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getResultSetType 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getResultSetType(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 addBatch 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_addBatch(FilterChain chain, StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 clearBatch 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_clearBatch(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 executeBatch 回调，实现方可通过传入的 chain 继续本次操作。 */
    int[] statement_executeBatch(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getConnection 回调，实现方可通过传入的 chain 继续本次操作。 */
    Connection statement_getConnection(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getMoreResults 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_getMoreResults(FilterChain chain, StatementProxy statement, int current) throws SQLException;

    /** 声明 statement 的 getGeneratedKeys 回调，实现方可通过传入的 chain 继续本次操作。 */
    ResultSetProxy statement_getGeneratedKeys(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql, int autoGeneratedKeys)
            throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql, int[] columnIndexes)
            throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql, String[] columnNames)
            throws SQLException;

    /** 声明 statement 的 execute 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_execute(FilterChain chain, StatementProxy statement, String sql, int autoGeneratedKeys)
            throws SQLException;

    /** 声明 statement 的 execute 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_execute(FilterChain chain, StatementProxy statement, String sql, int[] columnIndexes)
            throws SQLException;

    /** 声明 statement 的 execute 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_execute(FilterChain chain, StatementProxy statement, String sql, String[] columnNames)
            throws SQLException;

    /** 声明 statement 的 getResultSetHoldability 回调，实现方可通过传入的 chain 继续本次操作。 */
    int statement_getResultSetHoldability(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 isClosed 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_isClosed(FilterChain chain, StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setPoolable 回调，实现方可通过传入的 chain 继续本次操作。 */
    void statement_setPoolable(FilterChain chain, StatementProxy statement, boolean poolable) throws SQLException;

    /** 声明 statement 的 isPoolable 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean statement_isPoolable(FilterChain chain, StatementProxy statement) throws SQLException;

    // ///

    /** 声明 preparedStatement 的 executeQuery 回调，实现方可通过传入的 chain 继续本次操作。 */
    ResultSetProxy preparedStatement_executeQuery(FilterChain chain, PreparedStatementProxy statement)
            throws SQLException;

    /** 声明 preparedStatement 的 executeUpdate 回调，实现方可通过传入的 chain 继续本次操作。 */
    int preparedStatement_executeUpdate(FilterChain chain, PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNull(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, int sqlType)
            throws SQLException;

    /** 声明 preparedStatement 的 setBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBoolean(FilterChain chain,
                                      PreparedStatementProxy statement,
                                      int parameterIndex,
                                      boolean x)
            throws SQLException;

    /** 声明 preparedStatement 的 setByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setByte(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, byte x)
            throws SQLException;

    /** 声明 preparedStatement 的 setShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setShort(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, short x)
            throws SQLException;

    /** 声明 preparedStatement 的 setInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setInt(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, int x)
            throws SQLException;

    /** 声明 preparedStatement 的 setLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setLong(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, long x)
            throws SQLException;

    /** 声明 preparedStatement 的 setFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setFloat(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, float x)
            throws SQLException;

    /** 声明 preparedStatement 的 setDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setDouble(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, double x)
            throws SQLException;

    /** 声明 preparedStatement 的 setBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBigDecimal(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                         BigDecimal x) throws SQLException;

    /** 声明 preparedStatement 的 setString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setString(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, String x)
            throws SQLException;

    /** 声明 preparedStatement 的 setBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBytes(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, byte[] x)
            throws SQLException;

    /** 声明 preparedStatement 的 setDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setDate(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   java.sql.Date x) throws SQLException;

    /** 声明 preparedStatement 的 setTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setTime(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   java.sql.Time x) throws SQLException;

    /** 声明 preparedStatement 的 setTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setTimestamp(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                        java.sql.Timestamp x) throws SQLException;

    /** 声明 preparedStatement 的 setAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setAsciiStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          java.io.InputStream x, int length) throws SQLException;

    /** 声明 preparedStatement 的 setUnicodeStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setUnicodeStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                            java.io.InputStream x, int length) throws SQLException;

    /** 声明 preparedStatement 的 setBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBinaryStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           java.io.InputStream x, int length) throws SQLException;

    /** 声明 preparedStatement 的 clearParameters 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_clearParameters(FilterChain chain, PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setObject(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Object x,
                                     int targetSqlType) throws SQLException;

    /** 声明 preparedStatement 的 setObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setObject(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Object x)
            throws SQLException;

    /** 声明 preparedStatement 的 execute 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean preparedStatement_execute(FilterChain chain, PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 addBatch 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_addBatch(FilterChain chain, PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setCharacterStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                              java.io.Reader reader, int length) throws SQLException;

    /** 声明 preparedStatement 的 setRef 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setRef(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Ref x)
            throws SQLException;

    /** 声明 preparedStatement 的 setBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBlob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Blob x)
            throws SQLException;

    /** 声明 preparedStatement 的 setClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Clob x)
            throws SQLException;

    /** 声明 preparedStatement 的 setArray 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setArray(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Array x)
            throws SQLException;

    /** 声明 preparedStatement 的 getMetaData 回调，实现方可通过传入的 chain 继续本次操作。 */
    ResultSetMetaData preparedStatement_getMetaData(FilterChain chain, PreparedStatementProxy statement)
            throws SQLException;

    /** 声明 preparedStatement 的 setDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setDate(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   java.sql.Date x, Calendar cal) throws SQLException;

    /** 声明 preparedStatement 的 setTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setTime(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   java.sql.Time x, Calendar cal) throws SQLException;

    /** 声明 preparedStatement 的 setTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setTimestamp(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                        java.sql.Timestamp x, Calendar cal) throws SQLException;

    /** 声明 preparedStatement 的 setNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNull(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   int sqlType, String typeName) throws SQLException;

    /** 声明 preparedStatement 的 setURL 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setURL(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                  java.net.URL x) throws SQLException;

    /** 声明 preparedStatement 的 getParameterMetaData 回调，实现方可通过传入的 chain 继续本次操作。 */
    ParameterMetaData preparedStatement_getParameterMetaData(FilterChain chain, PreparedStatementProxy statement)
            throws SQLException;

    /** 声明 preparedStatement 的 setRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setRowId(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, RowId x)
            throws SQLException;

    /** 声明 preparedStatement 的 setNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNString(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                      String value) throws SQLException;

    /** 声明 preparedStatement 的 setNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNCharacterStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                               Reader value, long length) throws SQLException;

    /** 声明 preparedStatement 的 setNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNClob(FilterChain chain,
                                    PreparedStatementProxy statement,
                                    int parameterIndex,
                                    NClob value)
            throws SQLException;

    /** 声明 preparedStatement 的 setClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   Reader reader, long length) throws SQLException;

    /** 声明 preparedStatement 的 setBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBlob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   InputStream inputStream, long length) throws SQLException;

    /** 声明 preparedStatement 的 setNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                    Reader reader, long length) throws SQLException;

    /** 声明 preparedStatement 的 setSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setSQLXML(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                     SQLXML xmlObject) throws SQLException;

    /** 声明 preparedStatement 的 setObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setObject(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Object x,
                                     int targetSqlType, int scaleOrLength) throws SQLException;

    /** 声明 preparedStatement 的 setAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setAsciiStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          java.io.InputStream x, long length) throws SQLException;

    /** 声明 preparedStatement 的 setBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBinaryStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           java.io.InputStream x, long length) throws SQLException;

    /** 声明 preparedStatement 的 setCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setCharacterStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                              java.io.Reader reader, long length) throws SQLException;

    /** 声明 preparedStatement 的 setAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setAsciiStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          java.io.InputStream x) throws SQLException;

    /** 声明 preparedStatement 的 setBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBinaryStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           java.io.InputStream x) throws SQLException;

    /** 声明 preparedStatement 的 setCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setCharacterStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                              java.io.Reader reader) throws SQLException;

    /** 声明 preparedStatement 的 setNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNCharacterStream(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                               Reader value) throws SQLException;

    /** 声明 preparedStatement 的 setClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   Reader reader) throws SQLException;

    /** 声明 preparedStatement 的 setBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setBlob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                   InputStream inputStream) throws SQLException;

    /** 声明 preparedStatement 的 setNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void preparedStatement_setNClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                    Reader reader) throws SQLException;

    // ///////////////////////////////////

    /** 声明 callableStatement 的 registerOutParameter 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                int parameterIndex, int sqlType) throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                int parameterIndex, int sqlType, int scale) throws SQLException;

    /** 声明 callableStatement 的 wasNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean callableStatement_wasNull(FilterChain chain, CallableStatementProxy statement) throws SQLException;

    /** 声明 callableStatement 的 getString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String callableStatement_getString(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean callableStatement_getBoolean(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte callableStatement_getByte(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    short callableStatement_getShort(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    int callableStatement_getInt(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    long callableStatement_getLong(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    float callableStatement_getFloat(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    double callableStatement_getDouble(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    BigDecimal callableStatement_getBigDecimal(FilterChain chain, CallableStatementProxy statement, int parameterIndex,
                                               int scale) throws SQLException;

    /** 声明 callableStatement 的 getBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte[] callableStatement_getBytes(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                      int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    BigDecimal callableStatement_getBigDecimal(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, int parameterIndex,
                                       java.util.Map<String, Class<?>> map) throws SQLException;

    /** 声明 callableStatement 的 getRef 回调，实现方可通过传入的 chain 继续本次操作。 */
    Ref callableStatement_getRef(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Blob callableStatement_getBlob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Clob callableStatement_getClob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getArray 回调，实现方可通过传入的 chain 继续本次操作。 */
    Array callableStatement_getArray(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement, int parameterIndex,
                                            Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement, int parameterIndex,
                                            Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                      int parameterIndex, Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                int parameterIndex, int sqlType, String typeName) throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                String parameterName, int sqlType) throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                String parameterName, int sqlType, int scale) throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                String parameterName, int sqlType, String typeName) throws SQLException;

    /** 声明 callableStatement 的 getURL 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.net.URL callableStatement_getURL(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 setURL 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setURL(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                  java.net.URL val) throws SQLException;

    /** 声明 callableStatement 的 setNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNull(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   int sqlType) throws SQLException;

    /** 声明 callableStatement 的 setBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBoolean(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                      boolean x) throws SQLException;

    /** 声明 callableStatement 的 setByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setByte(FilterChain chain, CallableStatementProxy statement, String parameterName, byte x)
            throws SQLException;

    /** 声明 callableStatement 的 setShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setShort(FilterChain chain, CallableStatementProxy statement, String parameterName, short x)
            throws SQLException;

    /** 声明 callableStatement 的 setInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setInt(FilterChain chain, CallableStatementProxy statement, String parameterName, int x)
            throws SQLException;

    /** 声明 callableStatement 的 setLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setLong(FilterChain chain, CallableStatementProxy statement, String parameterName, long x)
            throws SQLException;

    /** 声明 callableStatement 的 setFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setFloat(FilterChain chain, CallableStatementProxy statement, String parameterName, float x)
            throws SQLException;

    /** 声明 callableStatement 的 setDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setDouble(FilterChain chain,
                                     CallableStatementProxy statement,
                                     String parameterName,
                                     double x)
            throws SQLException;

    /** 声明 callableStatement 的 setBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBigDecimal(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                         BigDecimal x) throws SQLException;

    /** 声明 callableStatement 的 setString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setString(FilterChain chain,
                                     CallableStatementProxy statement,
                                     String parameterName,
                                     String x)
            throws SQLException;

    /** 声明 callableStatement 的 setBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBytes(FilterChain chain, CallableStatementProxy statement, String parameterName, byte[] x)
            throws SQLException;

    /** 声明 callableStatement 的 setDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setDate(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   java.sql.Date x) throws SQLException;

    /** 声明 callableStatement 的 setTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setTime(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   java.sql.Time x) throws SQLException;

    /** 声明 callableStatement 的 setTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setTimestamp(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                        java.sql.Timestamp x) throws SQLException;

    /** 声明 callableStatement 的 setAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setAsciiStream(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          java.io.InputStream x, int length) throws SQLException;

    /** 声明 callableStatement 的 setBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBinaryStream(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           java.io.InputStream x, int length) throws SQLException;

    /** 声明 callableStatement 的 setObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setObject(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                     Object x, int targetSqlType, int scale) throws SQLException;

    /** 声明 callableStatement 的 setObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setObject(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                     Object x, int targetSqlType) throws SQLException;

    /** 声明 callableStatement 的 setObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setObject(FilterChain chain,
                                     CallableStatementProxy statement,
                                     String parameterName,
                                     Object x)
            throws SQLException;

    /** 声明 callableStatement 的 setCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                              String parameterName, java.io.Reader reader, int length)
            throws SQLException;

    /** 声明 callableStatement 的 setDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setDate(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   java.sql.Date x, Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 setTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setTime(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   java.sql.Time x, Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 setTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setTimestamp(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                        java.sql.Timestamp x, Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 setNull 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNull(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   int sqlType, String typeName) throws SQLException;

    /** 声明 callableStatement 的 getString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String callableStatement_getString(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getBoolean 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean callableStatement_getBoolean(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getByte 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte callableStatement_getByte(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getShort 回调，实现方可通过传入的 chain 继续本次操作。 */
    short callableStatement_getShort(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getInt 回调，实现方可通过传入的 chain 继续本次操作。 */
    int callableStatement_getInt(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getLong 回调，实现方可通过传入的 chain 继续本次操作。 */
    long callableStatement_getLong(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getFloat 回调，实现方可通过传入的 chain 继续本次操作。 */
    float callableStatement_getFloat(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getDouble 回调，实现方可通过传入的 chain 继续本次操作。 */
    double callableStatement_getDouble(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getBytes 回调，实现方可通过传入的 chain 继续本次操作。 */
    byte[] callableStatement_getBytes(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                      String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getBigDecimal 回调，实现方可通过传入的 chain 继续本次操作。 */
    BigDecimal callableStatement_getBigDecimal(FilterChain chain,
                                               CallableStatementProxy statement,
                                               String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，实现方可通过传入的 chain 继续本次操作。 */
    Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                       java.util.Map<String, Class<?>> map) throws SQLException;

    /** 声明 callableStatement 的 getRef 回调，实现方可通过传入的 chain 继续本次操作。 */
    Ref callableStatement_getRef(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Blob callableStatement_getBlob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    Clob callableStatement_getClob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getArray 回调，实现方可通过传入的 chain 继续本次操作。 */
    Array callableStatement_getArray(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                      String parameterName, Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 getURL 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.net.URL callableStatement_getURL(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    RowId callableStatement_getRowId(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    RowId callableStatement_getRowId(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 setRowId 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setRowId(FilterChain chain, CallableStatementProxy statement, String parameterName, RowId x)
            throws SQLException;

    /** 声明 callableStatement 的 setNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNString(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                      String value) throws SQLException;

    /** 声明 callableStatement 的 setNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                               String parameterName, Reader value, long length) throws SQLException;

    /** 声明 callableStatement 的 setNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                    NClob value) throws SQLException;

    /** 声明 callableStatement 的 setClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   Reader reader, long length) throws SQLException;

    /** 声明 callableStatement 的 setBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBlob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   InputStream inputStream, long length) throws SQLException;

    /** 声明 callableStatement 的 setNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                    Reader reader, long length) throws SQLException;

    /** 声明 callableStatement 的 getNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    NClob callableStatement_getNClob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    NClob callableStatement_getNClob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 setSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setSQLXML(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                     SQLXML xmlObject) throws SQLException;

    /** 声明 callableStatement 的 getSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLXML callableStatement_getSQLXML(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getSQLXML 回调，实现方可通过传入的 chain 继续本次操作。 */
    SQLXML callableStatement_getSQLXML(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String callableStatement_getNString(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getNString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String callableStatement_getNString(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader callableStatement_getNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                         int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader callableStatement_getNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                         String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader callableStatement_getCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                        int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    java.io.Reader callableStatement_getCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                        String parameterName) throws SQLException;

    /** 声明 callableStatement 的 setBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBlob(FilterChain chain, CallableStatementProxy statement, String parameterName, Blob x)
            throws SQLException;

    /** 声明 callableStatement 的 setClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setClob(FilterChain chain, CallableStatementProxy statement, String parameterName, Clob x)
            throws SQLException;

    /** 声明 callableStatement 的 setAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setAsciiStream(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          java.io.InputStream x, long length) throws SQLException;

    /** 声明 callableStatement 的 setBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBinaryStream(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           java.io.InputStream x, long length) throws SQLException;

    /** 声明 callableStatement 的 setCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                              String parameterName, java.io.Reader reader, long length)
            throws SQLException;

    /** 声明 callableStatement 的 setAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setAsciiStream(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          java.io.InputStream x) throws SQLException;

    /** 声明 callableStatement 的 setBinaryStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBinaryStream(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           java.io.InputStream x) throws SQLException;

    /** 声明 callableStatement 的 setCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                              String parameterName, java.io.Reader reader) throws SQLException;

    /** 声明 callableStatement 的 setNCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                               String parameterName, Reader value) throws SQLException;

    /** 声明 callableStatement 的 setClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   Reader reader) throws SQLException;

    /** 声明 callableStatement 的 setBlob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setBlob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                   InputStream inputStream) throws SQLException;

    /** 声明 callableStatement 的 setNClob 回调，实现方可通过传入的 chain 继续本次操作。 */
    void callableStatement_setNClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                    Reader reader) throws SQLException;

    <T> T unwrap(FilterChain chain, Wrapper wrapper, java.lang.Class<T> iface) throws java.sql.SQLException;

    boolean isWrapperFor(FilterChain chain, Wrapper wrapper, java.lang.Class<?> iface) throws java.sql.SQLException;

    /** 声明 clob 的 free 回调，实现方可通过传入的 chain 继续本次操作。 */
    void clob_free(FilterChain chain, ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 getAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    InputStream clob_getAsciiStream(FilterChain chain, ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 getCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    Reader clob_getCharacterStream(FilterChain chain, ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 getCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    Reader clob_getCharacterStream(FilterChain chain, ClobProxy wrapper, long pos, long length) throws SQLException;

    /** 声明 clob 的 getSubString 回调，实现方可通过传入的 chain 继续本次操作。 */
    String clob_getSubString(FilterChain chain, ClobProxy wrapper, long pos, int length) throws SQLException;

    /** 声明 clob 的 length 回调，实现方可通过传入的 chain 继续本次操作。 */
    long clob_length(FilterChain chain, ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 position 回调，实现方可通过传入的 chain 继续本次操作。 */
    long clob_position(FilterChain chain, ClobProxy wrapper, String searchstr, long start) throws SQLException;

    /** 声明 clob 的 position 回调，实现方可通过传入的 chain 继续本次操作。 */
    long clob_position(FilterChain chain, ClobProxy wrapper, Clob searchstr, long start) throws SQLException;

    /** 声明 clob 的 setAsciiStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    OutputStream clob_setAsciiStream(FilterChain chain, ClobProxy wrapper, long pos) throws SQLException;

    /** 声明 clob 的 setCharacterStream 回调，实现方可通过传入的 chain 继续本次操作。 */
    Writer clob_setCharacterStream(FilterChain chain, ClobProxy wrapper, long pos) throws SQLException;

    /** 声明 clob 的 setString 回调，实现方可通过传入的 chain 继续本次操作。 */
    int clob_setString(FilterChain chain, ClobProxy wrapper, long pos, String str) throws SQLException;

    /** 声明 clob 的 setString 回调，实现方可通过传入的 chain 继续本次操作。 */
    int clob_setString(FilterChain chain, ClobProxy wrapper, long pos, String str, int offset, int len)
            throws SQLException;

    /** 声明 clob 的 truncate 回调，实现方可通过传入的 chain 继续本次操作。 */
    void clob_truncate(FilterChain chain, ClobProxy wrapper, long len) throws SQLException;

    /** 声明 dataSource 的 releaseConnection 回调，实现方可通过传入的 chain 继续本次操作。 */
    void dataSource_releaseConnection(FilterChain chain, DruidPooledConnection connection) throws SQLException;

    /** 声明 dataSource 的 getConnection 回调，实现方可通过传入的 chain 继续本次操作。 */
    DruidPooledConnection dataSource_getConnection(FilterChain chain, DruidDataSource dataSource, long maxWaitMillis)
            throws SQLException;

    // /////////////////
    /** 声明 resultSetMetaData 的 getColumnCount 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSetMetaData_getColumnCount(FilterChain chain, ResultSetMetaDataProxy metaData) throws SQLException;

    /** 声明 resultSetMetaData 的 isAutoIncrement 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isAutoIncrement(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isCaseSensitive 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isCaseSensitive(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isSearchable 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isSearchable(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isCurrency 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isCurrency(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isNullable 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSetMetaData_isNullable(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isSigned 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isSigned(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnDisplaySize 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSetMetaData_getColumnDisplaySize(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnLabel 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSetMetaData_getColumnLabel(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnName 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSetMetaData_getColumnName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getSchemaName 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSetMetaData_getSchemaName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getPrecision 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSetMetaData_getPrecision(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getScale 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSetMetaData_getScale(FilterChain chain, ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getTableName 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSetMetaData_getTableName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getCatalogName 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSetMetaData_getCatalogName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnType 回调，实现方可通过传入的 chain 继续本次操作。 */
    int resultSetMetaData_getColumnType(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnTypeName 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSetMetaData_getColumnTypeName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isReadOnly 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isReadOnly(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isWritable 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isWritable(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 isDefinitelyWritable 回调，实现方可通过传入的 chain 继续本次操作。 */
    boolean resultSetMetaData_isDefinitelyWritable(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnClassName 回调，实现方可通过传入的 chain 继续本次操作。 */
    String resultSetMetaData_getColumnClassName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException;

}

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
 * 过滤器持有的后继调用接口。同一次 JDBC 操作把当前 chain 传给下一个 Filter，末端再转给池或底层 JDBC 对象。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public interface FilterChain {
    DataSourceProxy getDataSource();

    int getFilterSize();

    int getPos();

    FilterChain cloneChain();

    <T> T unwrap(Wrapper wrapper, java.lang.Class<T> iface) throws java.sql.SQLException;

    boolean isWrapperFor(Wrapper wrapper, java.lang.Class<?> iface) throws java.sql.SQLException;

    /** 声明 connection 的 connect 回调，由过滤器链实现后续调度。 */
    ConnectionProxy connection_connect(Properties info) throws SQLException;

    /** 声明 connection 的 createStatement 回调，由过滤器链实现后续调度。 */
    StatementProxy connection_createStatement(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，由过滤器链实现后续调度。 */
    PreparedStatementProxy connection_prepareStatement(ConnectionProxy connection, String sql) throws SQLException;

    /** 声明 connection 的 prepareCall 回调，由过滤器链实现后续调度。 */
    CallableStatementProxy connection_prepareCall(ConnectionProxy connection, String sql) throws SQLException;

    /** 声明 connection 的 nativeSQL 回调，由过滤器链实现后续调度。 */
    String connection_nativeSQL(ConnectionProxy connection, String sql) throws SQLException;

    /** 声明 connection 的 setAutoCommit 回调，由过滤器链实现后续调度。 */
    void connection_setAutoCommit(ConnectionProxy connection, boolean autoCommit) throws SQLException;

    /** 声明 connection 的 getAutoCommit 回调，由过滤器链实现后续调度。 */
    boolean connection_getAutoCommit(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 commit 回调，由过滤器链实现后续调度。 */
    void connection_commit(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 rollback 回调，由过滤器链实现后续调度。 */
    void connection_rollback(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 close 回调，由过滤器链实现后续调度。 */
    void connection_close(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 isClosed 回调，由过滤器链实现后续调度。 */
    boolean connection_isClosed(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 getMetaData 回调，由过滤器链实现后续调度。 */
    DatabaseMetaData connection_getMetaData(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setReadOnly 回调，由过滤器链实现后续调度。 */
    void connection_setReadOnly(ConnectionProxy connection, boolean readOnly) throws SQLException;

    /** 声明 connection 的 isReadOnly 回调，由过滤器链实现后续调度。 */
    boolean connection_isReadOnly(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setCatalog 回调，由过滤器链实现后续调度。 */
    void connection_setCatalog(ConnectionProxy connection, String catalog) throws SQLException;

    /** 声明 connection 的 getCatalog 回调，由过滤器链实现后续调度。 */
    String connection_getCatalog(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setTransactionIsolation 回调，由过滤器链实现后续调度。 */
    void connection_setTransactionIsolation(ConnectionProxy connection, int level) throws SQLException;

    /** 声明 connection 的 getTransactionIsolation 回调，由过滤器链实现后续调度。 */
    int connection_getTransactionIsolation(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 getWarnings 回调，由过滤器链实现后续调度。 */
    SQLWarning connection_getWarnings(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 clearWarnings 回调，由过滤器链实现后续调度。 */
    void connection_clearWarnings(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createStatement 回调，由过滤器链实现后续调度。 */
    StatementProxy connection_createStatement(ConnectionProxy connection, int resultSetType, int resultSetConcurrency)
            throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，由过滤器链实现后续调度。 */
    PreparedStatementProxy connection_prepareStatement(ConnectionProxy connection, String sql, int resultSetType,
                                                       int resultSetConcurrency) throws SQLException;

    /** 声明 connection 的 prepareCall 回调，由过滤器链实现后续调度。 */
    CallableStatementProxy connection_prepareCall(ConnectionProxy connection, String sql, int resultSetType,
                                                  int resultSetConcurrency) throws SQLException;

    /** 声明 connection 的 getTypeMap 回调，由过滤器链实现后续调度。 */
    java.util.Map<String, Class<?>> connection_getTypeMap(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setTypeMap 回调，由过滤器链实现后续调度。 */
    void connection_setTypeMap(ConnectionProxy connection, java.util.Map<String, Class<?>> map) throws SQLException;

    /** 声明 connection 的 setHoldability 回调，由过滤器链实现后续调度。 */
    void connection_setHoldability(ConnectionProxy connection, int holdability) throws SQLException;

    /** 声明 connection 的 getHoldability 回调，由过滤器链实现后续调度。 */
    int connection_getHoldability(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setSavepoint 回调，由过滤器链实现后续调度。 */
    Savepoint connection_setSavepoint(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setSavepoint 回调，由过滤器链实现后续调度。 */
    Savepoint connection_setSavepoint(ConnectionProxy connection, String name) throws SQLException;

    /** 声明 connection 的 rollback 回调，由过滤器链实现后续调度。 */
    void connection_rollback(ConnectionProxy connection, Savepoint savepoint) throws SQLException;

    /** 声明 connection 的 releaseSavepoint 回调，由过滤器链实现后续调度。 */
    void connection_releaseSavepoint(ConnectionProxy connection, Savepoint savepoint) throws SQLException;

    /** 声明 connection 的 createStatement 回调，由过滤器链实现后续调度。 */
    StatementProxy connection_createStatement(ConnectionProxy connection, int resultSetType, int resultSetConcurrency,
                                              int resultSetHoldability) throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，由过滤器链实现后续调度。 */
    PreparedStatementProxy connection_prepareStatement(ConnectionProxy connection, String sql, int resultSetType,
                                                       int resultSetConcurrency, int resultSetHoldability)
            throws SQLException;

    /** 声明 connection 的 prepareCall 回调，由过滤器链实现后续调度。 */
    CallableStatementProxy connection_prepareCall(ConnectionProxy connection, String sql, int resultSetType,
                                                  int resultSetConcurrency, int resultSetHoldability)
            throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，由过滤器链实现后续调度。 */
    PreparedStatementProxy connection_prepareStatement(ConnectionProxy connection, String sql, int autoGeneratedKeys)
            throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，由过滤器链实现后续调度。 */
    PreparedStatementProxy connection_prepareStatement(ConnectionProxy connection, String sql, int[] columnIndexes)
            throws SQLException;

    /** 声明 connection 的 prepareStatement 回调，由过滤器链实现后续调度。 */
    PreparedStatementProxy connection_prepareStatement(ConnectionProxy connection, String sql, String[] columnNames)
            throws SQLException;

    /** 声明 connection 的 createClob 回调，由过滤器链实现后续调度。 */
    Clob connection_createClob(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createBlob 回调，由过滤器链实现后续调度。 */
    Blob connection_createBlob(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createNClob 回调，由过滤器链实现后续调度。 */
    NClob connection_createNClob(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createSQLXML 回调，由过滤器链实现后续调度。 */
    SQLXML connection_createSQLXML(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 isValid 回调，由过滤器链实现后续调度。 */
    boolean connection_isValid(ConnectionProxy connection, int timeout) throws SQLException;

    /** 声明 connection 的 setClientInfo 回调，由过滤器链实现后续调度。 */
    void connection_setClientInfo(ConnectionProxy connection, String name, String value) throws SQLClientInfoException;

    /** 声明 connection 的 setClientInfo 回调，由过滤器链实现后续调度。 */
    void connection_setClientInfo(ConnectionProxy connection, Properties properties) throws SQLClientInfoException;

    /** 声明 connection 的 getClientInfo 回调，由过滤器链实现后续调度。 */
    String connection_getClientInfo(ConnectionProxy connection, String name) throws SQLException;

    /** 声明 connection 的 getClientInfo 回调，由过滤器链实现后续调度。 */
    Properties connection_getClientInfo(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 createArrayOf 回调，由过滤器链实现后续调度。 */
    Array connection_createArrayOf(ConnectionProxy connection, String typeName, Object[] elements) throws SQLException;

    /** 声明 connection 的 createStruct 回调，由过滤器链实现后续调度。 */
    Struct connection_createStruct(ConnectionProxy connection, String typeName, Object[] attributes)
            throws SQLException;

    /** 声明 connection 的 getSchema 回调，由过滤器链实现后续调度。 */
    String connection_getSchema(ConnectionProxy connection) throws SQLException;

    /** 声明 connection 的 setSchema 回调，由过滤器链实现后续调度。 */
    void connection_setSchema(ConnectionProxy connection, String schema) throws SQLException;

    /** 声明 connection 的 abort 回调，由过滤器链实现后续调度。 */
    void connection_abort(ConnectionProxy connection, Executor executor) throws SQLException;

    /** 声明 connection 的 setNetworkTimeout 回调，由过滤器链实现后续调度。 */
    void connection_setNetworkTimeout(ConnectionProxy connection,
                                      Executor executor,
                                      int milliseconds) throws SQLException;

    /** 声明 connection 的 getNetworkTimeout 回调，由过滤器链实现后续调度。 */
    int connection_getNetworkTimeout(ConnectionProxy connection) throws SQLException;
    // ---------

    // ///////////////
    /** 声明 resultSet 的 next 回调，由过滤器链实现后续调度。 */
    boolean resultSet_next(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 close 回调，由过滤器链实现后续调度。 */
    void resultSet_close(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 wasNull 回调，由过滤器链实现后续调度。 */
    boolean resultSet_wasNull(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getString 回调，由过滤器链实现后续调度。 */
    String resultSet_getString(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBoolean 回调，由过滤器链实现后续调度。 */
    boolean resultSet_getBoolean(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getByte 回调，由过滤器链实现后续调度。 */
    byte resultSet_getByte(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getShort 回调，由过滤器链实现后续调度。 */
    short resultSet_getShort(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getInt 回调，由过滤器链实现后续调度。 */
    int resultSet_getInt(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getLong 回调，由过滤器链实现后续调度。 */
    long resultSet_getLong(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getFloat 回调，由过滤器链实现后续调度。 */
    float resultSet_getFloat(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getDouble 回调，由过滤器链实现后续调度。 */
    double resultSet_getDouble(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，由过滤器链实现后续调度。 */
    BigDecimal resultSet_getBigDecimal(ResultSetProxy resultSet, int columnIndex, int scale) throws SQLException;

    /** 声明 resultSet 的 getBytes 回调，由过滤器链实现后续调度。 */
    byte[] resultSet_getBytes(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date resultSet_getDate(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time resultSet_getTime(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getAsciiStream 回调，由过滤器链实现后续调度。 */
    java.io.InputStream resultSet_getAsciiStream(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getUnicodeStream 回调，由过滤器链实现后续调度。 */
    java.io.InputStream resultSet_getUnicodeStream(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBinaryStream 回调，由过滤器链实现后续调度。 */
    java.io.InputStream resultSet_getBinaryStream(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getString 回调，由过滤器链实现后续调度。 */
    String resultSet_getString(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBoolean 回调，由过滤器链实现后续调度。 */
    boolean resultSet_getBoolean(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getByte 回调，由过滤器链实现后续调度。 */
    byte resultSet_getByte(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getShort 回调，由过滤器链实现后续调度。 */
    short resultSet_getShort(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getInt 回调，由过滤器链实现后续调度。 */
    int resultSet_getInt(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getLong 回调，由过滤器链实现后续调度。 */
    long resultSet_getLong(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getFloat 回调，由过滤器链实现后续调度。 */
    float resultSet_getFloat(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getDouble 回调，由过滤器链实现后续调度。 */
    double resultSet_getDouble(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，由过滤器链实现后续调度。 */
    BigDecimal resultSet_getBigDecimal(ResultSetProxy resultSet, String columnLabel, int scale) throws SQLException;

    /** 声明 resultSet 的 getBytes 回调，由过滤器链实现后续调度。 */
    byte[] resultSet_getBytes(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date resultSet_getDate(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time resultSet_getTime(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getAsciiStream 回调，由过滤器链实现后续调度。 */
    java.io.InputStream resultSet_getAsciiStream(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getUnicodeStream 回调，由过滤器链实现后续调度。 */
    java.io.InputStream resultSet_getUnicodeStream(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBinaryStream 回调，由过滤器链实现后续调度。 */
    java.io.InputStream resultSet_getBinaryStream(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getWarnings 回调，由过滤器链实现后续调度。 */
    SQLWarning resultSet_getWarnings(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 clearWarnings 回调，由过滤器链实现后续调度。 */
    void resultSet_clearWarnings(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getCursorName 回调，由过滤器链实现后续调度。 */
    String resultSet_getCursorName(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getMetaData 回调，由过滤器链实现后续调度。 */
    ResultSetMetaData resultSet_getMetaData(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，由过滤器链实现后续调度。 */
    Object resultSet_getObject(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，由过滤器链实现后续调度。 */
    <T> T resultSet_getObject(ResultSetProxy resultSet, int columnIndex, Class<T> type) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，由过滤器链实现后续调度。 */
    Object resultSet_getObject(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，由过滤器链实现后续调度。 */
    <T> T resultSet_getObject(ResultSetProxy resultSet, String columnLabel, Class<T> type) throws SQLException;

    /** 声明 resultSet 的 findColumn 回调，由过滤器链实现后续调度。 */
    int resultSet_findColumn(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader resultSet_getCharacterStream(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader resultSet_getCharacterStream(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，由过滤器链实现后续调度。 */
    BigDecimal resultSet_getBigDecimal(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBigDecimal 回调，由过滤器链实现后续调度。 */
    BigDecimal resultSet_getBigDecimal(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 isBeforeFirst 回调，由过滤器链实现后续调度。 */
    boolean resultSet_isBeforeFirst(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isAfterLast 回调，由过滤器链实现后续调度。 */
    boolean resultSet_isAfterLast(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isFirst 回调，由过滤器链实现后续调度。 */
    boolean resultSet_isFirst(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isLast 回调，由过滤器链实现后续调度。 */
    boolean resultSet_isLast(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 beforeFirst 回调，由过滤器链实现后续调度。 */
    void resultSet_beforeFirst(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 afterLast 回调，由过滤器链实现后续调度。 */
    void resultSet_afterLast(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 first 回调，由过滤器链实现后续调度。 */
    boolean resultSet_first(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 last 回调，由过滤器链实现后续调度。 */
    boolean resultSet_last(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getRow 回调，由过滤器链实现后续调度。 */
    int resultSet_getRow(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 absolute 回调，由过滤器链实现后续调度。 */
    boolean resultSet_absolute(ResultSetProxy resultSet, int row) throws SQLException;

    /** 声明 resultSet 的 relative 回调，由过滤器链实现后续调度。 */
    boolean resultSet_relative(ResultSetProxy resultSet, int rows) throws SQLException;

    /** 声明 resultSet 的 previous 回调，由过滤器链实现后续调度。 */
    boolean resultSet_previous(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 setFetchDirection 回调，由过滤器链实现后续调度。 */
    void resultSet_setFetchDirection(ResultSetProxy resultSet, int direction) throws SQLException;

    /** 声明 resultSet 的 getFetchDirection 回调，由过滤器链实现后续调度。 */
    int resultSet_getFetchDirection(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 setFetchSize 回调，由过滤器链实现后续调度。 */
    void resultSet_setFetchSize(ResultSetProxy resultSet, int rows) throws SQLException;

    /** 声明 resultSet 的 getFetchSize 回调，由过滤器链实现后续调度。 */
    int resultSet_getFetchSize(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getType 回调，由过滤器链实现后续调度。 */
    int resultSet_getType(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getConcurrency 回调，由过滤器链实现后续调度。 */
    int resultSet_getConcurrency(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 rowUpdated 回调，由过滤器链实现后续调度。 */
    boolean resultSet_rowUpdated(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 rowInserted 回调，由过滤器链实现后续调度。 */
    boolean resultSet_rowInserted(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 rowDeleted 回调，由过滤器链实现后续调度。 */
    boolean resultSet_rowDeleted(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 updateNull 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNull(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 updateBoolean 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBoolean(ResultSetProxy resultSet, int columnIndex, boolean x) throws SQLException;

    /** 声明 resultSet 的 updateByte 回调，由过滤器链实现后续调度。 */
    void resultSet_updateByte(ResultSetProxy resultSet, int columnIndex, byte x) throws SQLException;

    /** 声明 resultSet 的 updateShort 回调，由过滤器链实现后续调度。 */
    void resultSet_updateShort(ResultSetProxy resultSet, int columnIndex, short x) throws SQLException;

    /** 声明 resultSet 的 updateInt 回调，由过滤器链实现后续调度。 */
    void resultSet_updateInt(ResultSetProxy resultSet, int columnIndex, int x) throws SQLException;

    /** 声明 resultSet 的 updateLong 回调，由过滤器链实现后续调度。 */
    void resultSet_updateLong(ResultSetProxy resultSet, int columnIndex, long x) throws SQLException;

    /** 声明 resultSet 的 updateFloat 回调，由过滤器链实现后续调度。 */
    void resultSet_updateFloat(ResultSetProxy resultSet, int columnIndex, float x) throws SQLException;

    /** 声明 resultSet 的 updateDouble 回调，由过滤器链实现后续调度。 */
    void resultSet_updateDouble(ResultSetProxy resultSet, int columnIndex, double x) throws SQLException;

    /** 声明 resultSet 的 updateBigDecimal 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBigDecimal(ResultSetProxy resultSet, int columnIndex, BigDecimal x) throws SQLException;

    /** 声明 resultSet 的 updateString 回调，由过滤器链实现后续调度。 */
    void resultSet_updateString(ResultSetProxy resultSet, int columnIndex, String x) throws SQLException;

    /** 声明 resultSet 的 updateBytes 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBytes(ResultSetProxy resultSet, int columnIndex, byte[] x) throws SQLException;

    /** 声明 resultSet 的 updateDate 回调，由过滤器链实现后续调度。 */
    void resultSet_updateDate(ResultSetProxy resultSet, int columnIndex, java.sql.Date x) throws SQLException;

    /** 声明 resultSet 的 updateTime 回调，由过滤器链实现后续调度。 */
    void resultSet_updateTime(ResultSetProxy resultSet, int columnIndex, java.sql.Time x) throws SQLException;

    /** 声明 resultSet 的 updateTimestamp 回调，由过滤器链实现后续调度。 */
    void resultSet_updateTimestamp(ResultSetProxy resultSet, int columnIndex, java.sql.Timestamp x) throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateAsciiStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x, int length)
            throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBinaryStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x, int length)
            throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x, int length)
            throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，由过滤器链实现后续调度。 */
    void resultSet_updateObject(ResultSetProxy resultSet, int columnIndex, Object x, int scaleOrLength)
            throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，由过滤器链实现后续调度。 */
    void resultSet_updateObject(ResultSetProxy resultSet, int columnIndex, Object x) throws SQLException;

    /** 声明 resultSet 的 updateNull 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNull(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateBoolean 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBoolean(ResultSetProxy resultSet, String columnLabel, boolean x) throws SQLException;

    /** 声明 resultSet 的 updateByte 回调，由过滤器链实现后续调度。 */
    void resultSet_updateByte(ResultSetProxy resultSet, String columnLabel, byte x) throws SQLException;

    /** 声明 resultSet 的 updateShort 回调，由过滤器链实现后续调度。 */
    void resultSet_updateShort(ResultSetProxy resultSet, String columnLabel, short x) throws SQLException;

    /** 声明 resultSet 的 updateInt 回调，由过滤器链实现后续调度。 */
    void resultSet_updateInt(ResultSetProxy resultSet, String columnLabel, int x) throws SQLException;

    /** 声明 resultSet 的 updateLong 回调，由过滤器链实现后续调度。 */
    void resultSet_updateLong(ResultSetProxy resultSet, String columnLabel, long x) throws SQLException;

    /** 声明 resultSet 的 updateFloat 回调，由过滤器链实现后续调度。 */
    void resultSet_updateFloat(ResultSetProxy resultSet, String columnLabel, float x) throws SQLException;

    /** 声明 resultSet 的 updateDouble 回调，由过滤器链实现后续调度。 */
    void resultSet_updateDouble(ResultSetProxy resultSet, String columnLabel, double x) throws SQLException;

    /** 声明 resultSet 的 updateBigDecimal 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBigDecimal(ResultSetProxy resultSet, String columnLabel, BigDecimal x) throws SQLException;

    /** 声明 resultSet 的 updateString 回调，由过滤器链实现后续调度。 */
    void resultSet_updateString(ResultSetProxy resultSet, String columnLabel, String x) throws SQLException;

    /** 声明 resultSet 的 updateBytes 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBytes(ResultSetProxy resultSet, String columnLabel, byte[] x) throws SQLException;

    /** 声明 resultSet 的 updateDate 回调，由过滤器链实现后续调度。 */
    void resultSet_updateDate(ResultSetProxy resultSet, String columnLabel, java.sql.Date x) throws SQLException;

    /** 声明 resultSet 的 updateTime 回调，由过滤器链实现后续调度。 */
    void resultSet_updateTime(ResultSetProxy resultSet, String columnLabel, java.sql.Time x) throws SQLException;

    /** 声明 resultSet 的 updateTimestamp 回调，由过滤器链实现后续调度。 */
    void resultSet_updateTimestamp(ResultSetProxy resultSet, String columnLabel, java.sql.Timestamp x)
            throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateAsciiStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x, int length)
            throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBinaryStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x, int length)
            throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateCharacterStream(ResultSetProxy resultSet,
                                         String columnLabel,
                                         java.io.Reader reader,
                                         int length)
            throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，由过滤器链实现后续调度。 */
    void resultSet_updateObject(ResultSetProxy resultSet, String columnLabel, Object x, int scaleOrLength)
            throws SQLException;

    /** 声明 resultSet 的 updateObject 回调，由过滤器链实现后续调度。 */
    void resultSet_updateObject(ResultSetProxy resultSet, String columnLabel, Object x) throws SQLException;

    /** 声明 resultSet 的 insertRow 回调，由过滤器链实现后续调度。 */
    void resultSet_insertRow(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 updateRow 回调，由过滤器链实现后续调度。 */
    void resultSet_updateRow(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 deleteRow 回调，由过滤器链实现后续调度。 */
    void resultSet_deleteRow(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 refreshRow 回调，由过滤器链实现后续调度。 */
    void resultSet_refreshRow(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 cancelRowUpdates 回调，由过滤器链实现后续调度。 */
    void resultSet_cancelRowUpdates(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 moveToInsertRow 回调，由过滤器链实现后续调度。 */
    void resultSet_moveToInsertRow(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 moveToCurrentRow 回调，由过滤器链实现后续调度。 */
    void resultSet_moveToCurrentRow(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getStatement 回调，由过滤器链实现后续调度。 */
    Statement resultSet_getStatement(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，由过滤器链实现后续调度。 */
    Object resultSet_getObject(ResultSetProxy resultSet, int columnIndex, java.util.Map<String, Class<?>> map)
            throws SQLException;

    /** 声明 resultSet 的 getRef 回调，由过滤器链实现后续调度。 */
    Ref resultSet_getRef(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getBlob 回调，由过滤器链实现后续调度。 */
    Blob resultSet_getBlob(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getClob 回调，由过滤器链实现后续调度。 */
    Clob resultSet_getClob(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getArray 回调，由过滤器链实现后续调度。 */
    Array resultSet_getArray(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getObject 回调，由过滤器链实现后续调度。 */
    Object resultSet_getObject(ResultSetProxy resultSet, String columnLabel, java.util.Map<String, Class<?>> map)
            throws SQLException;

    /** 声明 resultSet 的 getRef 回调，由过滤器链实现后续调度。 */
    Ref resultSet_getRef(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getBlob 回调，由过滤器链实现后续调度。 */
    Blob resultSet_getBlob(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getClob 回调，由过滤器链实现后续调度。 */
    Clob resultSet_getClob(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getArray 回调，由过滤器链实现后续调度。 */
    Array resultSet_getArray(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date resultSet_getDate(ResultSetProxy resultSet, int columnIndex, Calendar cal) throws SQLException;

    /** 声明 resultSet 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date resultSet_getDate(ResultSetProxy resultSet, String columnLabel, Calendar cal) throws SQLException;

    /** 声明 resultSet 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time resultSet_getTime(ResultSetProxy resultSet, int columnIndex, Calendar cal) throws SQLException;

    /** 声明 resultSet 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time resultSet_getTime(ResultSetProxy resultSet, String columnLabel, Calendar cal) throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy resultSet, int columnIndex, Calendar cal)
            throws SQLException;

    /** 声明 resultSet 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp resultSet_getTimestamp(ResultSetProxy resultSet, String columnLabel, Calendar cal)
            throws SQLException;

    /** 声明 resultSet 的 getURL 回调，由过滤器链实现后续调度。 */
    java.net.URL resultSet_getURL(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getURL 回调，由过滤器链实现后续调度。 */
    java.net.URL resultSet_getURL(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateRef 回调，由过滤器链实现后续调度。 */
    void resultSet_updateRef(ResultSetProxy resultSet, int columnIndex, java.sql.Ref x) throws SQLException;

    /** 声明 resultSet 的 updateRef 回调，由过滤器链实现后续调度。 */
    void resultSet_updateRef(ResultSetProxy resultSet, String columnLabel, java.sql.Ref x) throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBlob(ResultSetProxy resultSet, int columnIndex, java.sql.Blob x) throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBlob(ResultSetProxy resultSet, String columnLabel, java.sql.Blob x) throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateClob(ResultSetProxy resultSet, int columnIndex, java.sql.Clob x) throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateClob(ResultSetProxy resultSet, String columnLabel, java.sql.Clob x) throws SQLException;

    /** 声明 resultSet 的 updateArray 回调，由过滤器链实现后续调度。 */
    void resultSet_updateArray(ResultSetProxy resultSet, int columnIndex, java.sql.Array x) throws SQLException;

    /** 声明 resultSet 的 updateArray 回调，由过滤器链实现后续调度。 */
    void resultSet_updateArray(ResultSetProxy resultSet, String columnLabel, java.sql.Array x) throws SQLException;

    /** 声明 resultSet 的 getRowId 回调，由过滤器链实现后续调度。 */
    RowId resultSet_getRowId(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getRowId 回调，由过滤器链实现后续调度。 */
    RowId resultSet_getRowId(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateRowId 回调，由过滤器链实现后续调度。 */
    void resultSet_updateRowId(ResultSetProxy resultSet, int columnIndex, RowId x) throws SQLException;

    /** 声明 resultSet 的 updateRowId 回调，由过滤器链实现后续调度。 */
    void resultSet_updateRowId(ResultSetProxy resultSet, String columnLabel, RowId x) throws SQLException;

    /** 声明 resultSet 的 getHoldability 回调，由过滤器链实现后续调度。 */
    int resultSet_getHoldability(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 isClosed 回调，由过滤器链实现后续调度。 */
    boolean resultSet_isClosed(ResultSetProxy resultSet) throws SQLException;

    /** 声明 resultSet 的 updateNString 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNString(ResultSetProxy resultSet, int columnIndex, String nString) throws SQLException;

    /** 声明 resultSet 的 updateNString 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNString(ResultSetProxy resultSet, String columnLabel, String nString) throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNClob(ResultSetProxy resultSet, int columnIndex, NClob nClob) throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNClob(ResultSetProxy resultSet, String columnLabel, NClob nClob) throws SQLException;

    /** 声明 resultSet 的 getNClob 回调，由过滤器链实现后续调度。 */
    NClob resultSet_getNClob(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getNClob 回调，由过滤器链实现后续调度。 */
    NClob resultSet_getNClob(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getSQLXML 回调，由过滤器链实现后续调度。 */
    SQLXML resultSet_getSQLXML(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getSQLXML 回调，由过滤器链实现后续调度。 */
    SQLXML resultSet_getSQLXML(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateSQLXML 回调，由过滤器链实现后续调度。 */
    void resultSet_updateSQLXML(ResultSetProxy resultSet, int columnIndex, SQLXML xmlObject) throws SQLException;

    /** 声明 resultSet 的 updateSQLXML 回调，由过滤器链实现后续调度。 */
    void resultSet_updateSQLXML(ResultSetProxy resultSet, String columnLabel, SQLXML xmlObject) throws SQLException;

    /** 声明 resultSet 的 getNString 回调，由过滤器链实现后续调度。 */
    String resultSet_getNString(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getNString 回调，由过滤器链实现后续调度。 */
    String resultSet_getNString(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 getNCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader resultSet_getNCharacterStream(ResultSetProxy resultSet, int columnIndex) throws SQLException;

    /** 声明 resultSet 的 getNCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader resultSet_getNCharacterStream(ResultSetProxy resultSet, String columnLabel) throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader,
                                          long length) throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateAsciiStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBinaryStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateAsciiStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBinaryStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader,
                                         long length) throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBlob(ResultSetProxy resultSet, int columnIndex, InputStream inputStream, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBlob(ResultSetProxy resultSet, String columnLabel, InputStream inputStream, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateClob(ResultSetProxy resultSet, int columnIndex, Reader reader, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateClob(ResultSetProxy resultSet, String columnLabel, Reader reader, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNClob(ResultSetProxy resultSet, int columnIndex, Reader reader, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNClob(ResultSetProxy resultSet, String columnLabel, Reader reader, long length)
            throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x)
            throws SQLException;

    /** 声明 resultSet 的 updateNCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader)
            throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateAsciiStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x)
            throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBinaryStream(ResultSetProxy resultSet, int columnIndex, java.io.InputStream x)
            throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateCharacterStream(ResultSetProxy resultSet, int columnIndex, java.io.Reader x)
            throws SQLException;

    /** 声明 resultSet 的 updateAsciiStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateAsciiStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x)
            throws SQLException;

    /** 声明 resultSet 的 updateBinaryStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBinaryStream(ResultSetProxy resultSet, String columnLabel, java.io.InputStream x)
            throws SQLException;

    /** 声明 resultSet 的 updateCharacterStream 回调，由过滤器链实现后续调度。 */
    void resultSet_updateCharacterStream(ResultSetProxy resultSet, String columnLabel, java.io.Reader reader)
            throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBlob(ResultSetProxy resultSet, int columnIndex, InputStream inputStream) throws SQLException;

    /** 声明 resultSet 的 updateBlob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateBlob(ResultSetProxy resultSet, String columnLabel, InputStream inputStream)
            throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateClob(ResultSetProxy resultSet, int columnIndex, Reader reader) throws SQLException;

    /** 声明 resultSet 的 updateClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateClob(ResultSetProxy resultSet, String columnLabel, Reader reader) throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNClob(ResultSetProxy resultSet, int columnIndex, Reader reader) throws SQLException;

    /** 声明 resultSet 的 updateNClob 回调，由过滤器链实现后续调度。 */
    void resultSet_updateNClob(ResultSetProxy resultSet, String columnLabel, Reader reader) throws SQLException;

    // ////////////////////////////////////

    /** 声明 statement 的 executeQuery 回调，由过滤器链实现后续调度。 */
    ResultSetProxy statement_executeQuery(StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，由过滤器链实现后续调度。 */
    int statement_executeUpdate(StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 close 回调，由过滤器链实现后续调度。 */
    void statement_close(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getMaxFieldSize 回调，由过滤器链实现后续调度。 */
    int statement_getMaxFieldSize(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setMaxFieldSize 回调，由过滤器链实现后续调度。 */
    void statement_setMaxFieldSize(StatementProxy statement, int max) throws SQLException;

    /** 声明 statement 的 getMaxRows 回调，由过滤器链实现后续调度。 */
    int statement_getMaxRows(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setMaxRows 回调，由过滤器链实现后续调度。 */
    void statement_setMaxRows(StatementProxy statement, int max) throws SQLException;

    /** 声明 statement 的 setEscapeProcessing 回调，由过滤器链实现后续调度。 */
    void statement_setEscapeProcessing(StatementProxy statement, boolean enable) throws SQLException;

    /** 声明 statement 的 getQueryTimeout 回调，由过滤器链实现后续调度。 */
    int statement_getQueryTimeout(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setQueryTimeout 回调，由过滤器链实现后续调度。 */
    void statement_setQueryTimeout(StatementProxy statement, int seconds) throws SQLException;

    /** 声明 statement 的 cancel 回调，由过滤器链实现后续调度。 */
    void statement_cancel(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getWarnings 回调，由过滤器链实现后续调度。 */
    SQLWarning statement_getWarnings(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 clearWarnings 回调，由过滤器链实现后续调度。 */
    void statement_clearWarnings(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setCursorName 回调，由过滤器链实现后续调度。 */
    void statement_setCursorName(StatementProxy statement, String name) throws SQLException;

    /** 声明 statement 的 execute 回调，由过滤器链实现后续调度。 */
    boolean statement_execute(StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 getResultSet 回调，由过滤器链实现后续调度。 */
    ResultSetProxy statement_getResultSet(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getUpdateCount 回调，由过滤器链实现后续调度。 */
    int statement_getUpdateCount(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getMoreResults 回调，由过滤器链实现后续调度。 */
    boolean statement_getMoreResults(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setFetchDirection 回调，由过滤器链实现后续调度。 */
    void statement_setFetchDirection(StatementProxy statement, int direction) throws SQLException;

    /** 声明 statement 的 getFetchDirection 回调，由过滤器链实现后续调度。 */
    int statement_getFetchDirection(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setFetchSize 回调，由过滤器链实现后续调度。 */
    void statement_setFetchSize(StatementProxy statement, int rows) throws SQLException;

    /** 声明 statement 的 getFetchSize 回调，由过滤器链实现后续调度。 */
    int statement_getFetchSize(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getResultSetConcurrency 回调，由过滤器链实现后续调度。 */
    int statement_getResultSetConcurrency(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getResultSetType 回调，由过滤器链实现后续调度。 */
    int statement_getResultSetType(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 addBatch 回调，由过滤器链实现后续调度。 */
    void statement_addBatch(StatementProxy statement, String sql) throws SQLException;

    /** 声明 statement 的 clearBatch 回调，由过滤器链实现后续调度。 */
    void statement_clearBatch(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 executeBatch 回调，由过滤器链实现后续调度。 */
    int[] statement_executeBatch(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getConnection 回调，由过滤器链实现后续调度。 */
    Connection statement_getConnection(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 getMoreResults 回调，由过滤器链实现后续调度。 */
    boolean statement_getMoreResults(StatementProxy statement, int current) throws SQLException;

    /** 声明 statement 的 getGeneratedKeys 回调，由过滤器链实现后续调度。 */
    ResultSetProxy statement_getGeneratedKeys(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，由过滤器链实现后续调度。 */
    int statement_executeUpdate(StatementProxy statement, String sql, int autoGeneratedKeys) throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，由过滤器链实现后续调度。 */
    int statement_executeUpdate(StatementProxy statement, String sql, int[] columnIndexes) throws SQLException;

    /** 声明 statement 的 executeUpdate 回调，由过滤器链实现后续调度。 */
    int statement_executeUpdate(StatementProxy statement, String sql, String[] columnNames) throws SQLException;

    /** 声明 statement 的 execute 回调，由过滤器链实现后续调度。 */
    boolean statement_execute(StatementProxy statement, String sql, int autoGeneratedKeys) throws SQLException;

    /** 声明 statement 的 execute 回调，由过滤器链实现后续调度。 */
    boolean statement_execute(StatementProxy statement, String sql, int[] columnIndexes) throws SQLException;

    /** 声明 statement 的 execute 回调，由过滤器链实现后续调度。 */
    boolean statement_execute(StatementProxy statement, String sql, String[] columnNames) throws SQLException;

    /** 声明 statement 的 getResultSetHoldability 回调，由过滤器链实现后续调度。 */
    int statement_getResultSetHoldability(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 isClosed 回调，由过滤器链实现后续调度。 */
    boolean statement_isClosed(StatementProxy statement) throws SQLException;

    /** 声明 statement 的 setPoolable 回调，由过滤器链实现后续调度。 */
    void statement_setPoolable(StatementProxy statement, boolean poolable) throws SQLException;

    /** 声明 statement 的 isPoolable 回调，由过滤器链实现后续调度。 */
    boolean statement_isPoolable(StatementProxy statement) throws SQLException;

    // ////////////////////

    /** 声明 preparedStatement 的 executeQuery 回调，由过滤器链实现后续调度。 */
    ResultSetProxy preparedStatement_executeQuery(PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 executeUpdate 回调，由过滤器链实现后续调度。 */
    int preparedStatement_executeUpdate(PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setNull 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNull(PreparedStatementProxy statement, int parameterIndex, int sqlType)
            throws SQLException;

    /** 声明 preparedStatement 的 setBoolean 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBoolean(PreparedStatementProxy statement, int parameterIndex, boolean x)
            throws SQLException;

    /** 声明 preparedStatement 的 setByte 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setByte(PreparedStatementProxy statement, int parameterIndex, byte x) throws SQLException;

    /** 声明 preparedStatement 的 setShort 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setShort(PreparedStatementProxy statement, int parameterIndex, short x) throws SQLException;

    /** 声明 preparedStatement 的 setInt 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setInt(PreparedStatementProxy statement, int parameterIndex, int x) throws SQLException;

    /** 声明 preparedStatement 的 setLong 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setLong(PreparedStatementProxy statement, int parameterIndex, long x) throws SQLException;

    /** 声明 preparedStatement 的 setFloat 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setFloat(PreparedStatementProxy statement, int parameterIndex, float x) throws SQLException;

    /** 声明 preparedStatement 的 setDouble 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setDouble(PreparedStatementProxy statement, int parameterIndex, double x)
            throws SQLException;

    /** 声明 preparedStatement 的 setBigDecimal 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBigDecimal(PreparedStatementProxy statement, int parameterIndex, BigDecimal x)
            throws SQLException;

    /** 声明 preparedStatement 的 setString 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setString(PreparedStatementProxy statement, int parameterIndex, String x)
            throws SQLException;

    /** 声明 preparedStatement 的 setBytes 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBytes(PreparedStatementProxy statement, int parameterIndex, byte[] x) throws SQLException;

    /** 声明 preparedStatement 的 setDate 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setDate(PreparedStatementProxy statement, int parameterIndex, java.sql.Date x)
            throws SQLException;

    /** 声明 preparedStatement 的 setTime 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setTime(PreparedStatementProxy statement, int parameterIndex, java.sql.Time x)
            throws SQLException;

    /** 声明 preparedStatement 的 setTimestamp 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setTimestamp(PreparedStatementProxy statement, int parameterIndex, java.sql.Timestamp x)
            throws SQLException;

    /** 声明 preparedStatement 的 setAsciiStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setAsciiStream(PreparedStatementProxy statement, int parameterIndex, java.io.InputStream x,
                                          int length) throws SQLException;

    /** 声明 preparedStatement 的 setUnicodeStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setUnicodeStream(PreparedStatementProxy statement, int parameterIndex,
                                            java.io.InputStream x, int length) throws SQLException;

    /** 声明 preparedStatement 的 setBinaryStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBinaryStream(PreparedStatementProxy statement, int parameterIndex, java.io.InputStream x,
                                           int length) throws SQLException;

    /** 声明 preparedStatement 的 clearParameters 回调，由过滤器链实现后续调度。 */
    void preparedStatement_clearParameters(PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setObject 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setObject(PreparedStatementProxy statement, int parameterIndex, Object x, int targetSqlType)
            throws SQLException;

    /** 声明 preparedStatement 的 setObject 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setObject(PreparedStatementProxy statement, int parameterIndex, Object x)
            throws SQLException;

    /** 声明 preparedStatement 的 execute 回调，由过滤器链实现后续调度。 */
    boolean preparedStatement_execute(PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 addBatch 回调，由过滤器链实现后续调度。 */
    void preparedStatement_addBatch(PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setCharacterStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setCharacterStream(PreparedStatementProxy statement, int parameterIndex,
                                              java.io.Reader reader, int length) throws SQLException;

    /** 声明 preparedStatement 的 setRef 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setRef(PreparedStatementProxy statement, int parameterIndex, Ref x) throws SQLException;

    /** 声明 preparedStatement 的 setBlob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBlob(PreparedStatementProxy statement, int parameterIndex, Blob x) throws SQLException;

    /** 声明 preparedStatement 的 setClob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setClob(PreparedStatementProxy statement, int parameterIndex, Clob x) throws SQLException;

    /** 声明 preparedStatement 的 setArray 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setArray(PreparedStatementProxy statement, int parameterIndex, Array x) throws SQLException;

    /** 声明 preparedStatement 的 getMetaData 回调，由过滤器链实现后续调度。 */
    ResultSetMetaData preparedStatement_getMetaData(PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setDate 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setDate(PreparedStatementProxy statement, int parameterIndex, java.sql.Date x, Calendar cal)
            throws SQLException;

    /** 声明 preparedStatement 的 setTime 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setTime(PreparedStatementProxy statement, int parameterIndex, java.sql.Time x, Calendar cal)
            throws SQLException;

    /** 声明 preparedStatement 的 setTimestamp 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setTimestamp(PreparedStatementProxy statement, int parameterIndex, java.sql.Timestamp x,
                                        Calendar cal) throws SQLException;

    /** 声明 preparedStatement 的 setNull 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNull(PreparedStatementProxy statement, int parameterIndex, int sqlType, String typeName)
            throws SQLException;

    /** 声明 preparedStatement 的 setURL 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setURL(PreparedStatementProxy statement, int parameterIndex, java.net.URL x)
            throws SQLException;

    /** 声明 preparedStatement 的 getParameterMetaData 回调，由过滤器链实现后续调度。 */
    ParameterMetaData preparedStatement_getParameterMetaData(PreparedStatementProxy statement) throws SQLException;

    /** 声明 preparedStatement 的 setRowId 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setRowId(PreparedStatementProxy statement, int parameterIndex, RowId x) throws SQLException;

    /** 声明 preparedStatement 的 setNString 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNString(PreparedStatementProxy statement, int parameterIndex, String value)
            throws SQLException;

    /** 声明 preparedStatement 的 setNCharacterStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNCharacterStream(PreparedStatementProxy statement, int parameterIndex, Reader value,
                                               long length) throws SQLException;

    /** 声明 preparedStatement 的 setNClob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNClob(PreparedStatementProxy statement, int parameterIndex, NClob value)
            throws SQLException;

    /** 声明 preparedStatement 的 setClob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setClob(PreparedStatementProxy statement, int parameterIndex, Reader reader, long length)
            throws SQLException;

    /** 声明 preparedStatement 的 setBlob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBlob(PreparedStatementProxy statement, int parameterIndex, InputStream inputStream,
                                   long length) throws SQLException;

    /** 声明 preparedStatement 的 setNClob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNClob(PreparedStatementProxy statement, int parameterIndex, Reader reader, long length)
            throws SQLException;

    /** 声明 preparedStatement 的 setSQLXML 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setSQLXML(PreparedStatementProxy statement, int parameterIndex, SQLXML xmlObject)
            throws SQLException;

    /** 声明 preparedStatement 的 setObject 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setObject(PreparedStatementProxy statement, int parameterIndex, Object x, int targetSqlType,
                                     int scaleOrLength) throws SQLException;

    /** 声明 preparedStatement 的 setAsciiStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setAsciiStream(PreparedStatementProxy statement, int parameterIndex, java.io.InputStream x,
                                          long length) throws SQLException;

    /** 声明 preparedStatement 的 setBinaryStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBinaryStream(PreparedStatementProxy statement, int parameterIndex, java.io.InputStream x,
                                           long length) throws SQLException;

    /** 声明 preparedStatement 的 setCharacterStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setCharacterStream(PreparedStatementProxy statement, int parameterIndex,
                                              java.io.Reader reader, long length) throws SQLException;

    /** 声明 preparedStatement 的 setAsciiStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setAsciiStream(PreparedStatementProxy statement, int parameterIndex, java.io.InputStream x)
            throws SQLException;

    /** 声明 preparedStatement 的 setBinaryStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBinaryStream(PreparedStatementProxy statement, int parameterIndex, java.io.InputStream x)
            throws SQLException;

    /** 声明 preparedStatement 的 setCharacterStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setCharacterStream(PreparedStatementProxy statement, int parameterIndex,
                                              java.io.Reader reader) throws SQLException;

    /** 声明 preparedStatement 的 setNCharacterStream 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNCharacterStream(PreparedStatementProxy statement, int parameterIndex, Reader value)
            throws SQLException;

    /** 声明 preparedStatement 的 setClob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setClob(PreparedStatementProxy statement, int parameterIndex, Reader reader)
            throws SQLException;

    /** 声明 preparedStatement 的 setBlob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setBlob(PreparedStatementProxy statement, int parameterIndex, InputStream inputStream)
            throws SQLException;

    /** 声明 preparedStatement 的 setNClob 回调，由过滤器链实现后续调度。 */
    void preparedStatement_setNClob(PreparedStatementProxy statement, int parameterIndex, Reader reader)
            throws SQLException;

    // /////////////////////////////

    /** 声明 callableStatement 的 registerOutParameter 回调，由过滤器链实现后续调度。 */
    void callableStatement_registerOutParameter(CallableStatementProxy statement, int parameterIndex, int sqlType)
            throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，由过滤器链实现后续调度。 */
    void callableStatement_registerOutParameter(CallableStatementProxy statement, int parameterIndex, int sqlType,
                                                int scale) throws SQLException;

    /** 声明 callableStatement 的 wasNull 回调，由过滤器链实现后续调度。 */
    boolean callableStatement_wasNull(CallableStatementProxy statement) throws SQLException;

    /** 声明 callableStatement 的 getString 回调，由过滤器链实现后续调度。 */
    String callableStatement_getString(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getBoolean 回调，由过滤器链实现后续调度。 */
    boolean callableStatement_getBoolean(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getByte 回调，由过滤器链实现后续调度。 */
    byte callableStatement_getByte(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getShort 回调，由过滤器链实现后续调度。 */
    short callableStatement_getShort(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getInt 回调，由过滤器链实现后续调度。 */
    int callableStatement_getInt(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getLong 回调，由过滤器链实现后续调度。 */
    long callableStatement_getLong(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getFloat 回调，由过滤器链实现后续调度。 */
    float callableStatement_getFloat(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getDouble 回调，由过滤器链实现后续调度。 */
    double callableStatement_getDouble(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getBigDecimal 回调，由过滤器链实现后续调度。 */
    BigDecimal callableStatement_getBigDecimal(CallableStatementProxy statement, int parameterIndex, int scale)
            throws SQLException;

    /** 声明 callableStatement 的 getBytes 回调，由过滤器链实现后续调度。 */
    byte[] callableStatement_getBytes(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date callableStatement_getDate(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time callableStatement_getTime(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，由过滤器链实现后续调度。 */
    Object callableStatement_getObject(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getBigDecimal 回调，由过滤器链实现后续调度。 */
    BigDecimal callableStatement_getBigDecimal(CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，由过滤器链实现后续调度。 */
    Object callableStatement_getObject(CallableStatementProxy statement, int parameterIndex,
                                       java.util.Map<String, Class<?>> map) throws SQLException;

    /** 声明 callableStatement 的 getRef 回调，由过滤器链实现后续调度。 */
    Ref callableStatement_getRef(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getBlob 回调，由过滤器链实现后续调度。 */
    Blob callableStatement_getBlob(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getClob 回调，由过滤器链实现后续调度。 */
    Clob callableStatement_getClob(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getArray 回调，由过滤器链实现后续调度。 */
    Array callableStatement_getArray(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date callableStatement_getDate(CallableStatementProxy statement, int parameterIndex, Calendar cal)
            throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time callableStatement_getTime(CallableStatementProxy statement, int parameterIndex, Calendar cal)
            throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement,
                                                      int parameterIndex,
                                                      Calendar cal)
            throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，由过滤器链实现后续调度。 */
    void callableStatement_registerOutParameter(CallableStatementProxy statement, int parameterIndex, int sqlType,
                                                String typeName) throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，由过滤器链实现后续调度。 */
    void callableStatement_registerOutParameter(CallableStatementProxy statement, String parameterName, int sqlType)
            throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，由过滤器链实现后续调度。 */
    void callableStatement_registerOutParameter(CallableStatementProxy statement, String parameterName, int sqlType,
                                                int scale) throws SQLException;

    /** 声明 callableStatement 的 registerOutParameter 回调，由过滤器链实现后续调度。 */
    void callableStatement_registerOutParameter(CallableStatementProxy statement, String parameterName, int sqlType,
                                                String typeName) throws SQLException;

    /** 声明 callableStatement 的 getURL 回调，由过滤器链实现后续调度。 */
    java.net.URL callableStatement_getURL(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 setURL 回调，由过滤器链实现后续调度。 */
    void callableStatement_setURL(CallableStatementProxy statement, String parameterName, java.net.URL val)
            throws SQLException;

    /** 声明 callableStatement 的 setNull 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNull(CallableStatementProxy statement, String parameterName, int sqlType)
            throws SQLException;

    /** 声明 callableStatement 的 setBoolean 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBoolean(CallableStatementProxy statement, String parameterName, boolean x)
            throws SQLException;

    /** 声明 callableStatement 的 setByte 回调，由过滤器链实现后续调度。 */
    void callableStatement_setByte(CallableStatementProxy statement, String parameterName, byte x) throws SQLException;

    /** 声明 callableStatement 的 setShort 回调，由过滤器链实现后续调度。 */
    void callableStatement_setShort(CallableStatementProxy statement, String parameterName, short x)
            throws SQLException;

    /** 声明 callableStatement 的 setInt 回调，由过滤器链实现后续调度。 */
    void callableStatement_setInt(CallableStatementProxy statement, String parameterName, int x) throws SQLException;

    /** 声明 callableStatement 的 setLong 回调，由过滤器链实现后续调度。 */
    void callableStatement_setLong(CallableStatementProxy statement, String parameterName, long x) throws SQLException;

    /** 声明 callableStatement 的 setFloat 回调，由过滤器链实现后续调度。 */
    void callableStatement_setFloat(CallableStatementProxy statement, String parameterName, float x)
            throws SQLException;

    /** 声明 callableStatement 的 setDouble 回调，由过滤器链实现后续调度。 */
    void callableStatement_setDouble(CallableStatementProxy statement, String parameterName, double x)
            throws SQLException;

    /** 声明 callableStatement 的 setBigDecimal 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBigDecimal(CallableStatementProxy statement, String parameterName, BigDecimal x)
            throws SQLException;

    /** 声明 callableStatement 的 setString 回调，由过滤器链实现后续调度。 */
    void callableStatement_setString(CallableStatementProxy statement, String parameterName, String x)
            throws SQLException;

    /** 声明 callableStatement 的 setBytes 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBytes(CallableStatementProxy statement, String parameterName, byte[] x)
            throws SQLException;

    /** 声明 callableStatement 的 setDate 回调，由过滤器链实现后续调度。 */
    void callableStatement_setDate(CallableStatementProxy statement, String parameterName, java.sql.Date x)
            throws SQLException;

    /** 声明 callableStatement 的 setTime 回调，由过滤器链实现后续调度。 */
    void callableStatement_setTime(CallableStatementProxy statement, String parameterName, java.sql.Time x)
            throws SQLException;

    /** 声明 callableStatement 的 setTimestamp 回调，由过滤器链实现后续调度。 */
    void callableStatement_setTimestamp(CallableStatementProxy statement, String parameterName, java.sql.Timestamp x)
            throws SQLException;

    /** 声明 callableStatement 的 setAsciiStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setAsciiStream(CallableStatementProxy statement, String parameterName,
                                          java.io.InputStream x, int length) throws SQLException;

    /** 声明 callableStatement 的 setBinaryStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBinaryStream(CallableStatementProxy statement, String parameterName,
                                           java.io.InputStream x, int length) throws SQLException;

    /** 声明 callableStatement 的 setObject 回调，由过滤器链实现后续调度。 */
    void callableStatement_setObject(CallableStatementProxy statement, String parameterName, Object x,
                                     int targetSqlType, int scale) throws SQLException;

    /** 声明 callableStatement 的 setObject 回调，由过滤器链实现后续调度。 */
    void callableStatement_setObject(CallableStatementProxy statement,
                                     String parameterName,
                                     Object x,
                                     int targetSqlType)
            throws SQLException;

    /** 声明 callableStatement 的 setObject 回调，由过滤器链实现后续调度。 */
    void callableStatement_setObject(CallableStatementProxy statement, String parameterName, Object x)
            throws SQLException;

    /** 声明 callableStatement 的 setCharacterStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setCharacterStream(CallableStatementProxy statement, String parameterName,
                                              java.io.Reader reader, int length) throws SQLException;

    /** 声明 callableStatement 的 setDate 回调，由过滤器链实现后续调度。 */
    void callableStatement_setDate(CallableStatementProxy statement,
                                   String parameterName,
                                   java.sql.Date x,
                                   Calendar cal)
            throws SQLException;

    /** 声明 callableStatement 的 setTime 回调，由过滤器链实现后续调度。 */
    void callableStatement_setTime(CallableStatementProxy statement,
                                   String parameterName,
                                   java.sql.Time x,
                                   Calendar cal)
            throws SQLException;

    /** 声明 callableStatement 的 setTimestamp 回调，由过滤器链实现后续调度。 */
    void callableStatement_setTimestamp(CallableStatementProxy statement, String parameterName, java.sql.Timestamp x,
                                        Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 setNull 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNull(CallableStatementProxy statement, String parameterName, int sqlType, String typeName)
            throws SQLException;

    /** 声明 callableStatement 的 getString 回调，由过滤器链实现后续调度。 */
    String callableStatement_getString(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getBoolean 回调，由过滤器链实现后续调度。 */
    boolean callableStatement_getBoolean(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getByte 回调，由过滤器链实现后续调度。 */
    byte callableStatement_getByte(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getShort 回调，由过滤器链实现后续调度。 */
    short callableStatement_getShort(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getInt 回调，由过滤器链实现后续调度。 */
    int callableStatement_getInt(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getLong 回调，由过滤器链实现后续调度。 */
    long callableStatement_getLong(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getFloat 回调，由过滤器链实现后续调度。 */
    float callableStatement_getFloat(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getDouble 回调，由过滤器链实现后续调度。 */
    double callableStatement_getDouble(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getBytes 回调，由过滤器链实现后续调度。 */
    byte[] callableStatement_getBytes(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date callableStatement_getDate(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time callableStatement_getTime(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，由过滤器链实现后续调度。 */
    Object callableStatement_getObject(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getBigDecimal 回调，由过滤器链实现后续调度。 */
    BigDecimal callableStatement_getBigDecimal(CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getObject 回调，由过滤器链实现后续调度。 */
    Object callableStatement_getObject(CallableStatementProxy statement, String parameterName,
                                       java.util.Map<String, Class<?>> map) throws SQLException;

    /** 声明 callableStatement 的 getRef 回调，由过滤器链实现后续调度。 */
    Ref callableStatement_getRef(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getBlob 回调，由过滤器链实现后续调度。 */
    Blob callableStatement_getBlob(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getClob 回调，由过滤器链实现后续调度。 */
    Clob callableStatement_getClob(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getArray 回调，由过滤器链实现后续调度。 */
    Array callableStatement_getArray(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getDate 回调，由过滤器链实现后续调度。 */
    java.sql.Date callableStatement_getDate(CallableStatementProxy statement, String parameterName, Calendar cal)
            throws SQLException;

    /** 声明 callableStatement 的 getTime 回调，由过滤器链实现后续调度。 */
    java.sql.Time callableStatement_getTime(CallableStatementProxy statement, String parameterName, Calendar cal)
            throws SQLException;

    /** 声明 callableStatement 的 getTimestamp 回调，由过滤器链实现后续调度。 */
    java.sql.Timestamp callableStatement_getTimestamp(CallableStatementProxy statement, String parameterName,
                                                      Calendar cal) throws SQLException;

    /** 声明 callableStatement 的 getURL 回调，由过滤器链实现后续调度。 */
    java.net.URL callableStatement_getURL(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getRowId 回调，由过滤器链实现后续调度。 */
    RowId callableStatement_getRowId(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getRowId 回调，由过滤器链实现后续调度。 */
    RowId callableStatement_getRowId(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 setRowId 回调，由过滤器链实现后续调度。 */
    void callableStatement_setRowId(CallableStatementProxy statement, String parameterName, RowId x)
            throws SQLException;

    /** 声明 callableStatement 的 setNString 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNString(CallableStatementProxy statement, String parameterName, String value)
            throws SQLException;

    /** 声明 callableStatement 的 setNCharacterStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNCharacterStream(CallableStatementProxy statement, String parameterName, Reader value,
                                               long length) throws SQLException;

    /** 声明 callableStatement 的 setNClob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNClob(CallableStatementProxy statement, String parameterName, NClob value)
            throws SQLException;

    /** 声明 callableStatement 的 setClob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setClob(CallableStatementProxy statement, String parameterName, Reader reader, long length)
            throws SQLException;

    /** 声明 callableStatement 的 setBlob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBlob(CallableStatementProxy statement, String parameterName, InputStream inputStream,
                                   long length) throws SQLException;

    /** 声明 callableStatement 的 setNClob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNClob(CallableStatementProxy statement, String parameterName, Reader reader, long length)
            throws SQLException;

    /** 声明 callableStatement 的 getNClob 回调，由过滤器链实现后续调度。 */
    NClob callableStatement_getNClob(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getNClob 回调，由过滤器链实现后续调度。 */
    NClob callableStatement_getNClob(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 setSQLXML 回调，由过滤器链实现后续调度。 */
    void callableStatement_setSQLXML(CallableStatementProxy statement, String parameterName, SQLXML xmlObject)
            throws SQLException;

    /** 声明 callableStatement 的 getSQLXML 回调，由过滤器链实现后续调度。 */
    SQLXML callableStatement_getSQLXML(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getSQLXML 回调，由过滤器链实现后续调度。 */
    SQLXML callableStatement_getSQLXML(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getNString 回调，由过滤器链实现后续调度。 */
    String callableStatement_getNString(CallableStatementProxy statement, int parameterIndex) throws SQLException;

    /** 声明 callableStatement 的 getNString 回调，由过滤器链实现后续调度。 */
    String callableStatement_getNString(CallableStatementProxy statement, String parameterName) throws SQLException;

    /** 声明 callableStatement 的 getNCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader callableStatement_getNCharacterStream(CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getNCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader callableStatement_getNCharacterStream(CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 getCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader callableStatement_getCharacterStream(CallableStatementProxy statement, int parameterIndex)
            throws SQLException;

    /** 声明 callableStatement 的 getCharacterStream 回调，由过滤器链实现后续调度。 */
    java.io.Reader callableStatement_getCharacterStream(CallableStatementProxy statement, String parameterName)
            throws SQLException;

    /** 声明 callableStatement 的 setBlob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBlob(CallableStatementProxy statement, String parameterName, Blob x) throws SQLException;

    /** 声明 callableStatement 的 setClob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setClob(CallableStatementProxy statement, String parameterName, Clob x) throws SQLException;

    /** 声明 callableStatement 的 setAsciiStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setAsciiStream(CallableStatementProxy statement, String parameterName,
                                          java.io.InputStream x, long length) throws SQLException;

    /** 声明 callableStatement 的 setBinaryStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBinaryStream(CallableStatementProxy statement, String parameterName,
                                           java.io.InputStream x, long length) throws SQLException;

    /** 声明 callableStatement 的 setCharacterStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setCharacterStream(CallableStatementProxy statement, String parameterName,
                                              java.io.Reader reader, long length) throws SQLException;

    /** 声明 callableStatement 的 setAsciiStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setAsciiStream(CallableStatementProxy statement, String parameterName, java.io.InputStream x)
            throws SQLException;

    /** 声明 callableStatement 的 setBinaryStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBinaryStream(CallableStatementProxy statement,
                                           String parameterName,
                                           java.io.InputStream x)
            throws SQLException;

    /** 声明 callableStatement 的 setCharacterStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setCharacterStream(CallableStatementProxy statement, String parameterName,
                                              java.io.Reader reader) throws SQLException;

    /** 声明 callableStatement 的 setNCharacterStream 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNCharacterStream(CallableStatementProxy statement, String parameterName, Reader value)
            throws SQLException;

    /** 声明 callableStatement 的 setClob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setClob(CallableStatementProxy statement, String parameterName, Reader reader)
            throws SQLException;

    /** 声明 callableStatement 的 setBlob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setBlob(CallableStatementProxy statement, String parameterName, InputStream inputStream)
            throws SQLException;

    /** 声明 callableStatement 的 setNClob 回调，由过滤器链实现后续调度。 */
    void callableStatement_setNClob(CallableStatementProxy statement, String parameterName, Reader reader)
            throws SQLException;

    /** 声明 clob 的 free 回调，由过滤器链实现后续调度。 */
    void clob_free(ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 getAsciiStream 回调，由过滤器链实现后续调度。 */
    InputStream clob_getAsciiStream(ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 getCharacterStream 回调，由过滤器链实现后续调度。 */
    Reader clob_getCharacterStream(ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 getCharacterStream 回调，由过滤器链实现后续调度。 */
    Reader clob_getCharacterStream(ClobProxy wrapper, long pos, long length) throws SQLException;

    /** 声明 clob 的 getSubString 回调，由过滤器链实现后续调度。 */
    String clob_getSubString(ClobProxy wrapper, long pos, int length) throws SQLException;

    /** 声明 clob 的 length 回调，由过滤器链实现后续调度。 */
    long clob_length(ClobProxy wrapper) throws SQLException;

    /** 声明 clob 的 position 回调，由过滤器链实现后续调度。 */
    long clob_position(ClobProxy wrapper, String searchstr, long start) throws SQLException;

    /** 声明 clob 的 position 回调，由过滤器链实现后续调度。 */
    long clob_position(ClobProxy wrapper, Clob searchstr, long start) throws SQLException;

    /** 声明 clob 的 setAsciiStream 回调，由过滤器链实现后续调度。 */
    OutputStream clob_setAsciiStream(ClobProxy wrapper, long pos) throws SQLException;

    /** 声明 clob 的 setCharacterStream 回调，由过滤器链实现后续调度。 */
    Writer clob_setCharacterStream(ClobProxy wrapper, long pos) throws SQLException;

    /** 声明 clob 的 setString 回调，由过滤器链实现后续调度。 */
    int clob_setString(ClobProxy wrapper, long pos, String str) throws SQLException;

    /** 声明 clob 的 setString 回调，由过滤器链实现后续调度。 */
    int clob_setString(ClobProxy wrapper, long pos, String str, int offset, int len) throws SQLException;

    /** 声明 clob 的 truncate 回调，由过滤器链实现后续调度。 */
    void clob_truncate(ClobProxy wrapper, long len) throws SQLException;

    // ////

    /** 声明 dataSource 的 recycle 回调，由过滤器链实现后续调度。 */
    void dataSource_recycle(DruidPooledConnection connection) throws SQLException;

    /** 声明 dataSource 的 connect 回调，由过滤器链实现后续调度。 */
    DruidPooledConnection dataSource_connect(DruidDataSource dataSource, long maxWaitMillis) throws SQLException;

    // //////////
    /** 声明 resultSetMetaData 的 getColumnCount 回调，由过滤器链实现后续调度。 */
    int resultSetMetaData_getColumnCount(ResultSetMetaDataProxy metaData) throws SQLException;

    /** 声明 resultSetMetaData 的 isAutoIncrement 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isAutoIncrement(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isCaseSensitive 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isCaseSensitive(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isSearchable 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isSearchable(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isCurrency 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isCurrency(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isNullable 回调，由过滤器链实现后续调度。 */
    int resultSetMetaData_isNullable(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isSigned 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isSigned(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnDisplaySize 回调，由过滤器链实现后续调度。 */
    int resultSetMetaData_getColumnDisplaySize(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnLabel 回调，由过滤器链实现后续调度。 */
    String resultSetMetaData_getColumnLabel(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnName 回调，由过滤器链实现后续调度。 */
    String resultSetMetaData_getColumnName(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getSchemaName 回调，由过滤器链实现后续调度。 */
    String resultSetMetaData_getSchemaName(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getPrecision 回调，由过滤器链实现后续调度。 */
    int resultSetMetaData_getPrecision(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getScale 回调，由过滤器链实现后续调度。 */
    int resultSetMetaData_getScale(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getTableName 回调，由过滤器链实现后续调度。 */
    String resultSetMetaData_getTableName(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getCatalogName 回调，由过滤器链实现后续调度。 */
    String resultSetMetaData_getCatalogName(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnType 回调，由过滤器链实现后续调度。 */
    int resultSetMetaData_getColumnType(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnTypeName 回调，由过滤器链实现后续调度。 */
    String resultSetMetaData_getColumnTypeName(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isReadOnly 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isReadOnly(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isWritable 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isWritable(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 isDefinitelyWritable 回调，由过滤器链实现后续调度。 */
    boolean resultSetMetaData_isDefinitelyWritable(ResultSetMetaDataProxy metaData, int column) throws SQLException;

    /** 声明 resultSetMetaData 的 getColumnClassName 回调，由过滤器链实现后续调度。 */
    String resultSetMetaData_getColumnClassName(ResultSetMetaDataProxy metaData, int column) throws SQLException;
}

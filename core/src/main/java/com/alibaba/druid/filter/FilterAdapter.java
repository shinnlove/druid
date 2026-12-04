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

import javax.management.NotificationBroadcasterSupport;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Calendar;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * Filter 的透传实现。子类只覆盖关心的 JDBC 操作，其余方法通过传入的 chain 继续调用。
 *
 * 提供JdbcFilter的基本实现，使得实现一个JdbcFilter更容易。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public abstract class FilterAdapter extends NotificationBroadcasterSupport implements Filter {
    /** 默认适配器为 init 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void init(DataSourceProxy dataSource) {
    }

    /** 默认适配器为 destroy 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void destroy() {
    }

    /** 默认适配器为 configFromProperties 保留空实现，扩展只需覆盖关心的回调。 */
    public void configFromProperties(Properties properties) {
    }

    /** 检查当前对象或它包装的对象是否能以调用方要求的接口访问。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) {
        return iface == this.getClass();
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    public <T> T unwrap(Class<T> iface) {
        if (iface == this.getClass()) {
            return (T) this;
        }
        return null;
    }

    /** 将 callableStatement 的 getArray 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Array callableStatement_getArray(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getArray(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getArray 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Array callableStatement_getArray(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getArray(statement, parameterName);
    }

    /** 将 callableStatement 的 getBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public BigDecimal callableStatement_getBigDecimal(FilterChain chain, CallableStatementProxy statement,
                                                      int parameterIndex) throws SQLException {
        return chain.callableStatement_getBigDecimal(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public BigDecimal callableStatement_getBigDecimal(FilterChain chain, CallableStatementProxy statement,
                                                      int parameterIndex, int scale) throws SQLException {
        return chain.callableStatement_getBigDecimal(statement, parameterIndex, scale);
    }

    /** 将 callableStatement 的 getBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public BigDecimal callableStatement_getBigDecimal(FilterChain chain, CallableStatementProxy statement,
                                                      String parameterName) throws SQLException {
        return chain.callableStatement_getBigDecimal(statement, parameterName);
    }

    /** 将 callableStatement 的 getBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Blob callableStatement_getBlob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getBlob(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Blob callableStatement_getBlob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getBlob(statement, parameterName);
    }

    /** 将 callableStatement 的 getBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean callableStatement_getBoolean(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getBoolean(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean callableStatement_getBoolean(FilterChain chain, CallableStatementProxy statement,
                                                String parameterName) throws SQLException {
        return chain.callableStatement_getBoolean(statement, parameterName);
    }

    /** 将 callableStatement 的 getByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte callableStatement_getByte(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getByte(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte callableStatement_getByte(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getByte(statement, parameterName);
    }

    /** 将 callableStatement 的 getBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte[] callableStatement_getBytes(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getBytes(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte[] callableStatement_getBytes(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getBytes(statement, parameterName);
    }

    /** 将 callableStatement 的 getCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader callableStatement_getCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                               int parameterIndex) throws SQLException {
        return chain.callableStatement_getCharacterStream(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader callableStatement_getCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                               String parameterName) throws SQLException {
        return chain.callableStatement_getCharacterStream(statement, parameterName);
    }

    /** 将 callableStatement 的 getClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Clob callableStatement_getClob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getClob(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Clob callableStatement_getClob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getClob(statement, parameterName);
    }

    /** 将 callableStatement 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement,
                                                   int parameterIndex) throws SQLException {
        return chain.callableStatement_getDate(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement,
                                                   int parameterIndex, Calendar cal) throws SQLException {
        return chain.callableStatement_getDate(statement, parameterIndex, cal);
    }

    /** 将 callableStatement 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement,
                                                   String parameterName) throws SQLException {
        return chain.callableStatement_getDate(statement, parameterName);
    }

    /** 将 callableStatement 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date callableStatement_getDate(FilterChain chain, CallableStatementProxy statement,
                                                   String parameterName, Calendar cal) throws SQLException {
        return chain.callableStatement_getDate(statement, parameterName, cal);
    }

    /** 将 callableStatement 的 getDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public double callableStatement_getDouble(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getDouble(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public double callableStatement_getDouble(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getDouble(statement, parameterName);
    }

    /** 将 callableStatement 的 getFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public float callableStatement_getFloat(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getFloat(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public float callableStatement_getFloat(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getFloat(statement, parameterName);
    }

    /** 将 callableStatement 的 getInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int callableStatement_getInt(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getInt(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int callableStatement_getInt(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getInt(statement, parameterName);
    }

    /** 将 callableStatement 的 getLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public long callableStatement_getLong(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getLong(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public long callableStatement_getLong(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getLong(statement, parameterName);
    }

    /** 将 callableStatement 的 getNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader callableStatement_getNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                                int parameterIndex) throws SQLException {
        return chain.callableStatement_getNCharacterStream(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader callableStatement_getNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                                String parameterName) throws SQLException {
        return chain.callableStatement_getNCharacterStream(statement, parameterName);
    }

    /** 将 callableStatement 的 getNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public NClob callableStatement_getNClob(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getNClob(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public NClob callableStatement_getNClob(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getNClob(statement, parameterName);
    }

    /** 将 callableStatement 的 getNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String callableStatement_getNString(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getNString(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String callableStatement_getNString(FilterChain chain,
                                               CallableStatementProxy statement,
                                               String parameterName)
            throws SQLException {
        return chain.callableStatement_getNString(statement, parameterName);
    }

    /** 将 callableStatement 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getObject(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, int parameterIndex,
                                              java.util.Map<String, Class<?>> map) throws SQLException {
        return chain.callableStatement_getObject(statement, parameterIndex, map);
    }

    /** 将 callableStatement 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getObject(statement, parameterName);
    }

    /** 将 callableStatement 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object callableStatement_getObject(FilterChain chain, CallableStatementProxy statement,
                                              String parameterName, java.util.Map<String, Class<?>> map)
            throws SQLException {
        return chain.callableStatement_getObject(statement, parameterName, map);
    }

    /** 将 callableStatement 的 getRef 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Ref callableStatement_getRef(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getRef(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getRef 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Ref callableStatement_getRef(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getRef(statement, parameterName);
    }

    /** 将 callableStatement 的 getRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public RowId callableStatement_getRowId(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getRowId(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public RowId callableStatement_getRowId(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getRowId(statement, parameterName);
    }

    /** 将 callableStatement 的 getShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public short callableStatement_getShort(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getShort(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public short callableStatement_getShort(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getShort(statement, parameterName);
    }

    /** 将 callableStatement 的 getSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLXML callableStatement_getSQLXML(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getSQLXML(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLXML callableStatement_getSQLXML(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getSQLXML(statement, parameterName);
    }

    /** 将 callableStatement 的 getString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String callableStatement_getString(FilterChain chain, CallableStatementProxy statement, int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getString(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String callableStatement_getString(FilterChain chain, CallableStatementProxy statement, String parameterName)
            throws SQLException {
        return chain.callableStatement_getString(statement, parameterName);
    }

    /** 将 callableStatement 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement,
                                                   int parameterIndex) throws SQLException {
        return chain.callableStatement_getTime(statement, parameterIndex);
    }

    // //////////////////////////////

    /** 将 callableStatement 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement,
                                                   int parameterIndex, Calendar cal) throws SQLException {
        return chain.callableStatement_getTime(statement, parameterIndex, cal);
    }

    /** 将 callableStatement 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement,
                                                   String parameterName) throws SQLException {
        return chain.callableStatement_getTime(statement, parameterName);
    }

    /** 将 callableStatement 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time callableStatement_getTime(FilterChain chain, CallableStatementProxy statement,
                                                   String parameterName, Calendar cal) throws SQLException {
        return chain.callableStatement_getTime(statement, parameterName, cal);
    }

    /** 将 callableStatement 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                             int parameterIndex) throws SQLException {
        return chain.callableStatement_getTimestamp(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                             int parameterIndex, Calendar cal) throws SQLException {
        return chain.callableStatement_getTimestamp(statement, parameterIndex, cal);
    }

    /** 将 callableStatement 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                             String parameterName) throws SQLException {
        return chain.callableStatement_getTimestamp(statement, parameterName);
    }

    /** 将 callableStatement 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp callableStatement_getTimestamp(FilterChain chain, CallableStatementProxy statement,
                                                             String parameterName, Calendar cal) throws SQLException {
        return chain.callableStatement_getTimestamp(statement, parameterName, cal);
    }

    /** 将 callableStatement 的 getURL 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.net.URL callableStatement_getURL(FilterChain chain,
                                                 CallableStatementProxy statement,
                                                 int parameterIndex)
            throws SQLException {
        return chain.callableStatement_getURL(statement, parameterIndex);
    }

    /** 将 callableStatement 的 getURL 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.net.URL callableStatement_getURL(FilterChain chain, CallableStatementProxy statement,
                                                 String parameterName) throws SQLException {
        return chain.callableStatement_getURL(statement, parameterName);
    }

    // ///////////////
    /** 将 callableStatement 的 registerOutParameter 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                       int parameterIndex, int sqlType) throws SQLException {
        chain.callableStatement_registerOutParameter(statement, parameterIndex, sqlType);
    }

    /** 将 callableStatement 的 registerOutParameter 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                       int parameterIndex, int sqlType, int scale) throws SQLException {
        chain.callableStatement_registerOutParameter(statement, parameterIndex, sqlType, scale);
    }

    /** 将 callableStatement 的 registerOutParameter 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                       int parameterIndex, int sqlType, String typeName)
            throws SQLException {
        chain.callableStatement_registerOutParameter(statement, parameterIndex, sqlType, typeName);
    }

    /** 将 callableStatement 的 registerOutParameter 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                       String parameterName, int sqlType) throws SQLException {
        chain.callableStatement_registerOutParameter(statement, parameterName, sqlType);
    }

    /** 将 callableStatement 的 registerOutParameter 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                       String parameterName, int sqlType, int scale)
            throws SQLException {
        chain.callableStatement_registerOutParameter(statement, parameterName, sqlType, scale);
    }

    /** 将 callableStatement 的 registerOutParameter 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_registerOutParameter(FilterChain chain, CallableStatementProxy statement,
                                                       String parameterName, int sqlType, String typeName)
            throws SQLException {
        chain.callableStatement_registerOutParameter(statement, parameterName, sqlType, typeName);
    }

    /** 将 callableStatement 的 setAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setAsciiStream(FilterChain chain, CallableStatementProxy statement,
                                                 String parameterName, java.io.InputStream x) throws SQLException {
        chain.callableStatement_setAsciiStream(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setAsciiStream(FilterChain chain, CallableStatementProxy statement,
                                                 String parameterName, java.io.InputStream x, int length)
            throws SQLException {
        chain.callableStatement_setAsciiStream(statement, parameterName, x, length);
    }

    /** 将 callableStatement 的 setAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setAsciiStream(FilterChain chain, CallableStatementProxy statement,
                                                 String parameterName, java.io.InputStream x, long length)
            throws SQLException {
        chain.callableStatement_setAsciiStream(statement, parameterName, x, length);
    }

    /** 将 callableStatement 的 setBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBigDecimal(FilterChain chain, CallableStatementProxy statement,
                                                String parameterName, BigDecimal x) throws SQLException {
        chain.callableStatement_setBigDecimal(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBinaryStream(FilterChain chain, CallableStatementProxy statement,
                                                  String parameterName, java.io.InputStream x) throws SQLException {
        chain.callableStatement_setBinaryStream(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBinaryStream(FilterChain chain, CallableStatementProxy statement,
                                                  String parameterName, java.io.InputStream x, int length)
            throws SQLException {
        chain.callableStatement_setBinaryStream(statement, parameterName, x, length);
    }

    /** 将 callableStatement 的 setBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBinaryStream(FilterChain chain, CallableStatementProxy statement,
                                                  String parameterName, java.io.InputStream x, long length)
            throws SQLException {
        chain.callableStatement_setBinaryStream(statement, parameterName, x, length);
    }

    /** 将 callableStatement 的 setBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBlob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          Blob x) throws SQLException {
        chain.callableStatement_setBlob(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBlob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          InputStream inputStream) throws SQLException {
        chain.callableStatement_setBlob(statement, parameterName, inputStream);
    }

    /** 将 callableStatement 的 setBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBlob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          InputStream inputStream, long length) throws SQLException {
        chain.callableStatement_setBlob(statement, parameterName, inputStream, length);
    }

    /** 将 callableStatement 的 setBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBoolean(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                             boolean x) throws SQLException {
        chain.callableStatement_setBoolean(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setByte(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          byte x) throws SQLException {
        chain.callableStatement_setByte(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setBytes(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           byte[] x) throws SQLException {
        chain.callableStatement_setBytes(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                     String parameterName, java.io.Reader reader) throws SQLException {
        chain.callableStatement_setCharacterStream(statement, parameterName, reader);
    }

    /** 将 callableStatement 的 setCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                     String parameterName, java.io.Reader reader, int length)
            throws SQLException {
        chain.callableStatement_setCharacterStream(statement, parameterName, reader, length);
    }

    /** 将 callableStatement 的 setCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                     String parameterName, java.io.Reader reader, long length)
            throws SQLException {
        chain.callableStatement_setCharacterStream(statement, parameterName, reader, length);
    }

    /** 将 callableStatement 的 setClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          Clob x) throws SQLException {
        chain.callableStatement_setClob(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          Reader reader) throws SQLException {
        chain.callableStatement_setClob(statement, parameterName, reader);
    }

    /** 将 callableStatement 的 setClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          Reader reader, long length) throws SQLException {
        chain.callableStatement_setClob(statement, parameterName, reader, length);
    }

    /** 将 callableStatement 的 setDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setDate(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          java.sql.Date x) throws SQLException {
        chain.callableStatement_setDate(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setDate(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          java.sql.Date x, Calendar cal) throws SQLException {
        chain.callableStatement_setDate(statement, parameterName, x, cal);
    }

    /** 将 callableStatement 的 setDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setDouble(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            double x) throws SQLException {
        chain.callableStatement_setDouble(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setFloat(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           float x) throws SQLException {
        chain.callableStatement_setFloat(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setInt(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                         int x) throws SQLException {
        chain.callableStatement_setInt(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setLong(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          long x) throws SQLException {
        chain.callableStatement_setLong(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                      String parameterName, Reader value) throws SQLException {
        chain.callableStatement_setNCharacterStream(statement, parameterName, value);
    }

    /** 将 callableStatement 的 setNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNCharacterStream(FilterChain chain, CallableStatementProxy statement,
                                                      String parameterName, Reader value, long length)
            throws SQLException {
        chain.callableStatement_setNCharacterStream(statement, parameterName, value, length);
    }

    /** 将 callableStatement 的 setNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           NClob value) throws SQLException {
        chain.callableStatement_setNClob(statement, parameterName, value);
    }

    /** 将 callableStatement 的 setNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           Reader reader) throws SQLException {
        chain.callableStatement_setNClob(statement, parameterName, reader);
    }

    /** 将 callableStatement 的 setNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNClob(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           Reader reader, long length) throws SQLException {
        chain.callableStatement_setNClob(statement, parameterName, reader, length);
    }

    /** 将 callableStatement 的 setNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNString(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                             String value) throws SQLException {
        chain.callableStatement_setNString(statement, parameterName, value);
    }

    /** 将 callableStatement 的 setNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNull(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          int sqlType) throws SQLException {
        chain.callableStatement_setNull(statement, parameterName, sqlType);
    }

    /** 将 callableStatement 的 setNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setNull(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          int sqlType, String typeName) throws SQLException {
        chain.callableStatement_setNull(statement, parameterName, sqlType, typeName);
    }

    /** 将 callableStatement 的 setObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setObject(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            Object x) throws SQLException {
        chain.callableStatement_setObject(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setObject(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            Object x, int targetSqlType) throws SQLException {
        chain.callableStatement_setObject(statement, parameterName, x, targetSqlType);
    }

    /** 将 callableStatement 的 setObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setObject(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            Object x, int targetSqlType, int scale) throws SQLException {
        chain.callableStatement_setObject(statement, parameterName, x, targetSqlType, scale);
    }

    /** 将 callableStatement 的 setRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setRowId(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           RowId x) throws SQLException {
        chain.callableStatement_setRowId(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setShort(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                           short x) throws SQLException {
        chain.callableStatement_setShort(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setSQLXML(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            SQLXML xmlObject) throws SQLException {
        chain.callableStatement_setSQLXML(statement, parameterName, xmlObject);
    }

    /** 将 callableStatement 的 setString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setString(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                            String x) throws SQLException {
        chain.callableStatement_setString(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setTime(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          java.sql.Time x) throws SQLException {
        chain.callableStatement_setTime(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setTime(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                          java.sql.Time x, Calendar cal) throws SQLException {
        chain.callableStatement_setTime(statement, parameterName, x, cal);
    }

    /** 将 callableStatement 的 setTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setTimestamp(FilterChain chain, CallableStatementProxy statement,
                                               String parameterName, java.sql.Timestamp x) throws SQLException {
        chain.callableStatement_setTimestamp(statement, parameterName, x);
    }

    /** 将 callableStatement 的 setTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setTimestamp(FilterChain chain, CallableStatementProxy statement,
                                               String parameterName, java.sql.Timestamp x, Calendar cal)
            throws SQLException {
        chain.callableStatement_setTimestamp(statement, parameterName, x, cal);
    }

    /** 将 callableStatement 的 setURL 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void callableStatement_setURL(FilterChain chain, CallableStatementProxy statement, String parameterName,
                                         java.net.URL val) throws SQLException {
        chain.callableStatement_setURL(statement, parameterName, val);
    }

    /** 将 callableStatement 的 wasNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean callableStatement_wasNull(FilterChain chain, CallableStatementProxy statement) throws SQLException {
        return chain.callableStatement_wasNull(statement);
    }

    /** 将 connection 的 clearWarnings 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_clearWarnings(FilterChain chain, ConnectionProxy connection) throws SQLException {
        chain.connection_clearWarnings(connection);
    }

    /** 将 connection 的 close 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_close(FilterChain chain, ConnectionProxy connection) throws SQLException {
        chain.connection_close(connection);
    }

    /** 将 connection 的 commit 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_commit(FilterChain chain, ConnectionProxy connection) throws SQLException {
        chain.connection_commit(connection);
    }

    /** 将 connection 的 connect 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ConnectionProxy connection_connect(FilterChain chain, Properties info) throws SQLException {
        return chain.connection_connect(info);
    }

    /** 将 connection 的 createArrayOf 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Array connection_createArrayOf(FilterChain chain, ConnectionProxy connection, String typeName,
                                          Object[] elements) throws SQLException {
        return chain.connection_createArrayOf(connection, typeName, elements);
    }

    /** 将 connection 的 createBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Blob connection_createBlob(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_createBlob(connection);
    }

    /** 将 connection 的 createClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Clob connection_createClob(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_createClob(connection);
    }

    /** 将 connection 的 createNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public NClob connection_createNClob(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_createNClob(connection);
    }

    /** 将 connection 的 createSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLXML connection_createSQLXML(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_createSQLXML(connection);
    }

    /** 将 connection 的 createStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public StatementProxy connection_createStatement(FilterChain chain,
                                                     ConnectionProxy connection) throws SQLException {
        return chain.connection_createStatement(connection);
    }

    /** 将 connection 的 createStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public StatementProxy connection_createStatement(FilterChain chain, ConnectionProxy connection, int resultSetType,
                                                     int resultSetConcurrency) throws SQLException {
        return chain.connection_createStatement(connection, resultSetType, resultSetConcurrency);
    }

    /** 将 connection 的 createStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public StatementProxy connection_createStatement(FilterChain chain, ConnectionProxy connection, int resultSetType,
                                                     int resultSetConcurrency, int resultSetHoldability)
            throws SQLException {
        return chain.connection_createStatement(connection, resultSetType, resultSetConcurrency, resultSetHoldability);
    }

    /** 将 connection 的 createStruct 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Struct connection_createStruct(FilterChain chain, ConnectionProxy connection, String typeName,
                                          Object[] attributes) throws SQLException {
        return chain.connection_createStruct(connection, typeName, attributes);
    }

    /** 将 connection 的 getAutoCommit 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean connection_getAutoCommit(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getAutoCommit(connection);
    }

    /** 将 connection 的 getCatalog 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String connection_getCatalog(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getCatalog(connection);
    }

    /** 将 connection 的 getClientInfo 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Properties connection_getClientInfo(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getClientInfo(connection);
    }

    /** 将 connection 的 getClientInfo 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String connection_getClientInfo(FilterChain chain, ConnectionProxy connection, String name)
            throws SQLException {
        return chain.connection_getClientInfo(connection, name);
    }

    /** 将 connection 的 getHoldability 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int connection_getHoldability(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getHoldability(connection);
    }

    /** 将 connection 的 getMetaData 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public DatabaseMetaData connection_getMetaData(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getMetaData(connection);
    }

    /** 将 connection 的 getTransactionIsolation 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int connection_getTransactionIsolation(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getTransactionIsolation(connection);
    }

    /** 将 connection 的 getTypeMap 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Map<String, Class<?>> connection_getTypeMap(FilterChain chain, ConnectionProxy connection)
            throws SQLException {
        return chain.connection_getTypeMap(connection);
    }

    /** 将 connection 的 getWarnings 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLWarning connection_getWarnings(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getWarnings(connection);
    }

    /** 将 connection 的 isClosed 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean connection_isClosed(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_isClosed(connection);
    }

    /** 将 connection 的 isReadOnly 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean connection_isReadOnly(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_isReadOnly(connection);
    }

    /** 将 connection 的 isValid 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean connection_isValid(FilterChain chain, ConnectionProxy connection, int timeout) throws SQLException {
        return chain.connection_isValid(connection, timeout);
    }

    /** 将 connection 的 nativeSQL 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String connection_nativeSQL(FilterChain chain, ConnectionProxy connection, String sql) throws SQLException {
        return chain.connection_nativeSQL(connection, sql);
    }

    /** 将 connection 的 prepareCall 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public CallableStatementProxy connection_prepareCall(FilterChain chain, ConnectionProxy connection, String sql)
            throws SQLException {
        return chain.connection_prepareCall(connection, sql);
    }

    /** 将 connection 的 prepareCall 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public CallableStatementProxy connection_prepareCall(FilterChain chain, ConnectionProxy connection, String sql,
                                                         int resultSetType, int resultSetConcurrency)
            throws SQLException {
        return chain.connection_prepareCall(connection, sql, resultSetType, resultSetConcurrency);
    }

    /** 将 connection 的 prepareCall 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public CallableStatementProxy connection_prepareCall(FilterChain chain, ConnectionProxy connection, String sql,
                                                         int resultSetType, int resultSetConcurrency,
                                                         int resultSetHoldability) throws SQLException {
        return chain.connection_prepareCall(connection, sql, resultSetType, resultSetConcurrency, resultSetHoldability);
    }

    /** 将 connection 的 prepareStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection, String sql)
            throws SQLException {
        return chain.connection_prepareStatement(connection, sql);
    }

    /** 将 connection 的 prepareStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection,
                                                              String sql, int autoGeneratedKeys) throws SQLException {
        return chain.connection_prepareStatement(connection, sql, autoGeneratedKeys);
    }

    /** 将 connection 的 prepareStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection,
                                                              String sql, int resultSetType, int resultSetConcurrency)
            throws SQLException {
        return chain.connection_prepareStatement(connection, sql, resultSetType, resultSetConcurrency);
    }

    /** 将 connection 的 prepareStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection,
                                                              String sql, int resultSetType, int resultSetConcurrency,
                                                              int resultSetHoldability) throws SQLException {
        return chain.connection_prepareStatement(connection, sql, resultSetType, resultSetConcurrency,
                resultSetHoldability);
    }

    /** 将 connection 的 prepareStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection,
                                                              String sql, int[] columnIndexes) throws SQLException {
        return chain.connection_prepareStatement(connection, sql, columnIndexes);
    }

    /** 将 connection 的 prepareStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public PreparedStatementProxy connection_prepareStatement(FilterChain chain, ConnectionProxy connection,
                                                              String sql, String[] columnNames) throws SQLException {
        return chain.connection_prepareStatement(connection, sql, columnNames);
    }

    /** 将 connection 的 releaseSavepoint 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_releaseSavepoint(FilterChain chain, ConnectionProxy connection, Savepoint savepoint)
            throws SQLException {
        chain.connection_releaseSavepoint(connection, savepoint);
    }

    /** 将 connection 的 rollback 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_rollback(FilterChain chain, ConnectionProxy connection) throws SQLException {
        chain.connection_rollback(connection);
    }

    /** 将 connection 的 rollback 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_rollback(FilterChain chain, ConnectionProxy connection, Savepoint savepoint)
            throws SQLException {
        chain.connection_rollback(connection, savepoint);
    }

    /** 将 connection 的 setAutoCommit 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setAutoCommit(FilterChain chain, ConnectionProxy connection, boolean autoCommit)
            throws SQLException {
        chain.connection_setAutoCommit(connection, autoCommit);
    }

    /** 将 connection 的 setCatalog 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setCatalog(FilterChain chain, ConnectionProxy connection, String catalog)
            throws SQLException {
        chain.connection_setCatalog(connection, catalog);
    }

    /** 将 connection 的 setClientInfo 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setClientInfo(FilterChain chain, ConnectionProxy connection, Properties properties)
            throws SQLClientInfoException {
        chain.connection_setClientInfo(connection, properties);
    }

    /** 将 connection 的 setClientInfo 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setClientInfo(FilterChain chain, ConnectionProxy connection, String name, String value)
            throws SQLClientInfoException {
        chain.connection_setClientInfo(connection, name, value);
    }

    /** 将 connection 的 setHoldability 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setHoldability(FilterChain chain, ConnectionProxy connection, int holdability)
            throws SQLException {
        chain.connection_setHoldability(connection, holdability);
    }

    /** 将 connection 的 setReadOnly 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setReadOnly(FilterChain chain, ConnectionProxy connection, boolean readOnly)
            throws SQLException {
        chain.connection_setReadOnly(connection, readOnly);
    }

    /** 将 connection 的 setSavepoint 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Savepoint connection_setSavepoint(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_setSavepoint(connection);
    }

    /** 将 connection 的 setSavepoint 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Savepoint connection_setSavepoint(FilterChain chain, ConnectionProxy connection, String name)
            throws SQLException {
        return chain.connection_setSavepoint(connection, name);
    }

    /** 将 connection 的 setTransactionIsolation 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setTransactionIsolation(FilterChain chain, ConnectionProxy connection, int level)
            throws SQLException {
        chain.connection_setTransactionIsolation(connection, level);
    }

    /** 将 connection 的 setTypeMap 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setTypeMap(FilterChain chain, ConnectionProxy connection, Map<String, Class<?>> map)
            throws SQLException {
        chain.connection_setTypeMap(connection, map);
    }

    /** 将 connection 的 getSchema 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String connection_getSchema(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getSchema(connection);
    }

    /** 将 connection 的 setSchema 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void connection_setSchema(FilterChain chain, ConnectionProxy connection, String schema) throws SQLException {
        chain.connection_setSchema(connection, schema);
    }

    /** 将 connection 的 abort 原参数传给后续链，保留过滤器的调用次序。 */
    public void connection_abort(FilterChain chain, ConnectionProxy connection, Executor executor) throws SQLException {
        chain.connection_abort(connection, executor);
    }

    /** 将 connection 的 setNetworkTimeout 原参数传给后续链，保留过滤器的调用次序。 */
    public void connection_setNetworkTimeout(FilterChain chain,
                                             ConnectionProxy connection,
                                             Executor executor,
                                             int milliseconds) throws SQLException {
        chain.connection_setNetworkTimeout(connection, executor, milliseconds);
    }

    /** 将 connection 的 getNetworkTimeout 原参数传给后续链，保留过滤器的调用次序。 */
    public int connection_getNetworkTimeout(FilterChain chain, ConnectionProxy connection) throws SQLException {
        return chain.connection_getNetworkTimeout(connection);
    }

    /** 将本次 isWrapperFor 委托给 chain.isWrapperFor，后续过滤器可以继续处理该操作。 */
    @Override
    public boolean isWrapperFor(FilterChain chain, Wrapper wrapper, Class<?> iface) throws SQLException {
        return chain.isWrapperFor(wrapper, iface);
    }

    /** 将 preparedStatement 的 addBatch 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_addBatch(FilterChain chain, PreparedStatementProxy statement) throws SQLException {
        chain.preparedStatement_addBatch(statement);
    }

    /** 将 preparedStatement 的 clearParameters 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_clearParameters(FilterChain chain, PreparedStatementProxy statement)
            throws SQLException {
        chain.preparedStatement_clearParameters(statement);
    }

    /** 将 preparedStatement 的 execute 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean preparedStatement_execute(FilterChain chain, PreparedStatementProxy statement) throws SQLException {
        return chain.preparedStatement_execute(statement);
    }

    /** 将 preparedStatement 的 executeQuery 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ResultSetProxy preparedStatement_executeQuery(FilterChain chain, PreparedStatementProxy statement)
            throws SQLException {
        return chain.preparedStatement_executeQuery(statement);
    }

    /** 将 preparedStatement 的 executeUpdate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int preparedStatement_executeUpdate(FilterChain chain,
                                               PreparedStatementProxy statement) throws SQLException {
        return chain.preparedStatement_executeUpdate(statement);
    }

    /** 将 preparedStatement 的 getMetaData 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ResultSetMetaData preparedStatement_getMetaData(FilterChain chain, PreparedStatementProxy statement)
            throws SQLException {
        return chain.preparedStatement_getMetaData(statement);
    }

    /** 将 preparedStatement 的 getParameterMetaData 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ParameterMetaData preparedStatement_getParameterMetaData(FilterChain chain, PreparedStatementProxy statement)
            throws SQLException {
        return chain.preparedStatement_getParameterMetaData(statement);
    }

    /** 将 preparedStatement 的 setArray 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setArray(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           Array x) throws SQLException {
        chain.preparedStatement_setArray(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setAsciiStream(FilterChain chain, PreparedStatementProxy statement,
                                                 int parameterIndex, java.io.InputStream x) throws SQLException {
        chain.preparedStatement_setAsciiStream(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setAsciiStream(FilterChain chain, PreparedStatementProxy statement,
                                                 int parameterIndex, java.io.InputStream x, int length)
            throws SQLException {
        chain.preparedStatement_setAsciiStream(statement, parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setAsciiStream(FilterChain chain, PreparedStatementProxy statement,
                                                 int parameterIndex, java.io.InputStream x, long length)
            throws SQLException {
        chain.preparedStatement_setAsciiStream(statement, parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBigDecimal(FilterChain chain, PreparedStatementProxy statement,
                                                int parameterIndex, BigDecimal x) throws SQLException {
        chain.preparedStatement_setBigDecimal(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBinaryStream(FilterChain chain, PreparedStatementProxy statement,
                                                  int parameterIndex, java.io.InputStream x) throws SQLException {
        chain.preparedStatement_setBinaryStream(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBinaryStream(FilterChain chain, PreparedStatementProxy statement,
                                                  int parameterIndex, java.io.InputStream x, int length)
            throws SQLException {
        chain.preparedStatement_setBinaryStream(statement, parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBinaryStream(FilterChain chain, PreparedStatementProxy statement,
                                                  int parameterIndex, java.io.InputStream x, long length)
            throws SQLException {
        chain.preparedStatement_setBinaryStream(statement, parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBlob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          Blob x) throws SQLException {
        chain.preparedStatement_setBlob(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBlob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          InputStream inputStream) throws SQLException {
        chain.preparedStatement_setBlob(statement, parameterIndex, inputStream);
    }

    /** 将 preparedStatement 的 setBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBlob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          InputStream inputStream, long length) throws SQLException {
        chain.preparedStatement_setBlob(statement, parameterIndex, inputStream, length);
    }

    /** 将 preparedStatement 的 setBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBoolean(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                             boolean x) throws SQLException {
        chain.preparedStatement_setBoolean(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setByte(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          byte x) throws SQLException {
        chain.preparedStatement_setByte(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setBytes(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           byte[] x) throws SQLException {
        chain.preparedStatement_setBytes(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setCharacterStream(FilterChain chain, PreparedStatementProxy statement,
                                                     int parameterIndex, java.io.Reader reader) throws SQLException {
        chain.preparedStatement_setCharacterStream(statement, parameterIndex, reader);
    }

    /** 将 preparedStatement 的 setCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setCharacterStream(FilterChain chain, PreparedStatementProxy statement,
                                                     int parameterIndex, java.io.Reader reader, int length)
            throws SQLException {
        chain.preparedStatement_setCharacterStream(statement, parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setCharacterStream(FilterChain chain, PreparedStatementProxy statement,
                                                     int parameterIndex, java.io.Reader reader, long length)
            throws SQLException {
        chain.preparedStatement_setCharacterStream(statement, parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          Clob x) throws SQLException {
        chain.preparedStatement_setClob(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          Reader reader) throws SQLException {
        chain.preparedStatement_setClob(statement, parameterIndex, reader);
    }

    /** 将 preparedStatement 的 setClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          Reader reader, long length) throws SQLException {
        chain.preparedStatement_setClob(statement, parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setDate(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          java.sql.Date x) throws SQLException {
        chain.preparedStatement_setDate(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setDate(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          java.sql.Date x, Calendar cal) throws SQLException {
        chain.preparedStatement_setDate(statement, parameterIndex, x, cal);
    }

    /** 将 preparedStatement 的 setDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setDouble(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                            double x) throws SQLException {
        chain.preparedStatement_setDouble(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setFloat(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           float x) throws SQLException {
        chain.preparedStatement_setFloat(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setInt(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, int x)
            throws SQLException {
        chain.preparedStatement_setInt(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setLong(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          long x) throws SQLException {
        chain.preparedStatement_setLong(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNCharacterStream(FilterChain chain, PreparedStatementProxy statement,
                                                      int parameterIndex, Reader value) throws SQLException {
        chain.preparedStatement_setNCharacterStream(statement, parameterIndex, value);
    }

    /** 将 preparedStatement 的 setNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNCharacterStream(FilterChain chain, PreparedStatementProxy statement,
                                                      int parameterIndex, Reader value, long length)
            throws SQLException {
        chain.preparedStatement_setNCharacterStream(statement, parameterIndex, value, length);
    }

    /** 将 preparedStatement 的 setNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           NClob value) throws SQLException {
        chain.preparedStatement_setNClob(statement, parameterIndex, value);
    }

    /** 将 preparedStatement 的 setNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           Reader reader) throws SQLException {
        chain.preparedStatement_setNClob(statement, parameterIndex, reader);
    }

    /** 将 preparedStatement 的 setNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNClob(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           Reader reader, long length) throws SQLException {
        chain.preparedStatement_setNClob(statement, parameterIndex, reader, length);
    }

    /** 将 preparedStatement 的 setNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNString(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                             String value) throws SQLException {
        chain.preparedStatement_setNString(statement, parameterIndex, value);
    }

    /** 将 preparedStatement 的 setNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNull(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          int sqlType) throws SQLException {
        chain.preparedStatement_setNull(statement, parameterIndex, sqlType);
    }

    /** 将 preparedStatement 的 setNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setNull(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          int sqlType, String typeName) throws SQLException {
        chain.preparedStatement_setNull(statement, parameterIndex, sqlType, typeName);
    }

    /** 将 preparedStatement 的 setObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setObject(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                            Object x) throws SQLException {
        chain.preparedStatement_setObject(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setObject(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                            Object x, int targetSqlType) throws SQLException {
        chain.preparedStatement_setObject(statement, parameterIndex, x, targetSqlType);
    }

    /** 将 preparedStatement 的 setObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setObject(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                            Object x, int targetSqlType, int scaleOrLength) throws SQLException {
        chain.preparedStatement_setObject(statement, parameterIndex, x, targetSqlType, scaleOrLength);
    }

    /** 将 preparedStatement 的 setRef 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setRef(FilterChain chain, PreparedStatementProxy statement, int parameterIndex, Ref x)
            throws SQLException {
        chain.preparedStatement_setRef(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setRowId(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           RowId x) throws SQLException {
        chain.preparedStatement_setRowId(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setShort(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                           short x) throws SQLException {
        chain.preparedStatement_setShort(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setSQLXML(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                            SQLXML xmlObject) throws SQLException {
        chain.preparedStatement_setSQLXML(statement, parameterIndex, xmlObject);
    }

    /** 将 preparedStatement 的 setString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setString(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                            String x) throws SQLException {
        chain.preparedStatement_setString(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setTime(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          java.sql.Time x) throws SQLException {
        chain.preparedStatement_setTime(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setTime(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                          java.sql.Time x, Calendar cal) throws SQLException {
        chain.preparedStatement_setTime(statement, parameterIndex, x, cal);
    }

    /** 将 preparedStatement 的 setTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setTimestamp(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                               java.sql.Timestamp x) throws SQLException {
        chain.preparedStatement_setTimestamp(statement, parameterIndex, x);
    }

    /** 将 preparedStatement 的 setTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setTimestamp(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                               java.sql.Timestamp x, Calendar cal) throws SQLException {
        chain.preparedStatement_setTimestamp(statement, parameterIndex, x, cal);
    }

    /** 将 preparedStatement 的 setUnicodeStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setUnicodeStream(FilterChain chain, PreparedStatementProxy statement,
                                                   int parameterIndex, java.io.InputStream x, int length)
            throws SQLException {
        chain.preparedStatement_setUnicodeStream(statement, parameterIndex, x, length);
    }

    /** 将 preparedStatement 的 setURL 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void preparedStatement_setURL(FilterChain chain, PreparedStatementProxy statement, int parameterIndex,
                                         java.net.URL x) throws SQLException {
        chain.preparedStatement_setURL(statement, parameterIndex, x);
    }

    /** 将 resultSet 的 absolute 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_absolute(FilterChain chain, ResultSetProxy result, int row) throws SQLException {
        return chain.resultSet_absolute(result, row);
    }

    /** 将 resultSet 的 afterLast 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_afterLast(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_afterLast(resultSet);
    }

    /** 将 resultSet 的 beforeFirst 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_beforeFirst(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_beforeFirst(resultSet);
    }

    /** 将 resultSet 的 cancelRowUpdates 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_cancelRowUpdates(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_cancelRowUpdates(resultSet);
    }

    /** 将 resultSet 的 clearWarnings 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_clearWarnings(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_clearWarnings(resultSet);
    }

    /** 将 resultSet 的 close 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_close(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_close(resultSet);
    }

    /** 将 resultSet 的 deleteRow 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_deleteRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_deleteRow(resultSet);
    }

    /** 将 resultSet 的 findColumn 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_findColumn(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_findColumn(result, columnLabel);
    }

    /** 将 resultSet 的 first 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_first(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_first(resultSet);
    }

    /** 将 resultSet 的 getArray 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Array resultSet_getArray(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getArray(result, columnIndex);
    }

    /** 将 resultSet 的 getArray 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Array resultSet_getArray(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getArray(result, columnLabel);
    }

    /** 将 resultSet 的 getAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.InputStream resultSet_getAsciiStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getAsciiStream(result, columnIndex);
    }

    /** 将 resultSet 的 getAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.InputStream resultSet_getAsciiStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getAsciiStream(result, columnLabel);
    }

    /** 将 resultSet 的 getBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getBigDecimal(result, columnIndex);
    }

    /** 将 resultSet 的 getBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy result, int columnIndex, int scale)
            throws SQLException {
        return chain.resultSet_getBigDecimal(result, columnIndex, scale);
    }

    /** 将 resultSet 的 getBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getBigDecimal(result, columnLabel);
    }

    /** 将 resultSet 的 getBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public BigDecimal resultSet_getBigDecimal(FilterChain chain, ResultSetProxy result, String columnLabel, int scale)
            throws SQLException {
        return chain.resultSet_getBigDecimal(result, columnLabel, scale);
    }

    /** 将 resultSet 的 getBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.InputStream resultSet_getBinaryStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getBinaryStream(result, columnIndex);
    }

    /** 将 resultSet 的 getBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.InputStream resultSet_getBinaryStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getBinaryStream(result, columnLabel);
    }

    /** 将 resultSet 的 getBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Blob resultSet_getBlob(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getBlob(result, columnIndex);
    }

    /** 将 resultSet 的 getBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Blob resultSet_getBlob(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getBlob(result, columnLabel);
    }

    /** 将 resultSet 的 getBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_getBoolean(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getBoolean(result, columnIndex);
    }

    /** 将 resultSet 的 getBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_getBoolean(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getBoolean(result, columnLabel);
    }

    /** 将 resultSet 的 getByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte resultSet_getByte(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getByte(result, columnIndex);
    }

    /** 将 resultSet 的 getByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte resultSet_getByte(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getByte(result, columnLabel);
    }

    /** 将 resultSet 的 getBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte[] resultSet_getBytes(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getBytes(result, columnIndex);
    }

    /** 将 resultSet 的 getBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public byte[] resultSet_getBytes(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getBytes(result, columnLabel);
    }

    /** 将 resultSet 的 getCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader resultSet_getCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getCharacterStream(result, columnIndex);
    }

    /** 将 resultSet 的 getCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader resultSet_getCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getCharacterStream(result, columnLabel);
    }

    /** 将 resultSet 的 getClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Clob resultSet_getClob(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getClob(result, columnIndex);
    }

    /** 将 resultSet 的 getClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Clob resultSet_getClob(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getClob(result, columnLabel);
    }

    /** 将 resultSet 的 getConcurrency 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getConcurrency(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getConcurrency(resultSet);
    }

    /** 将 resultSet 的 getCursorName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSet_getCursorName(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getCursorName(resultSet);
    }

    /** 将 resultSet 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date resultSet_getDate(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getDate(result, columnIndex);
    }

    /** 将 resultSet 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date resultSet_getDate(FilterChain chain, ResultSetProxy result, int columnIndex, Calendar cal)
            throws SQLException {
        return chain.resultSet_getDate(result, columnIndex, cal);
    }

    /** 将 resultSet 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date resultSet_getDate(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getDate(result, columnLabel);
    }

    /** 将 resultSet 的 getDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Date resultSet_getDate(FilterChain chain, ResultSetProxy result, String columnLabel, Calendar cal)
            throws SQLException {
        return chain.resultSet_getDate(result, columnLabel, cal);
    }

    /** 将 resultSet 的 getDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public double resultSet_getDouble(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getDouble(result, columnIndex);
    }

    /** 将 resultSet 的 getDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public double resultSet_getDouble(FilterChain chain,
                                      ResultSetProxy result,
                                      String columnLabel) throws SQLException {
        return chain.resultSet_getDouble(result, columnLabel);
    }

    /** 将 resultSet 的 getFetchDirection 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getFetchDirection(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getFetchDirection(resultSet);
    }

    /** 将 resultSet 的 getFetchSize 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getFetchSize(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getFetchSize(resultSet);
    }

    /** 将 resultSet 的 getFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public float resultSet_getFloat(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getFloat(result, columnIndex);
    }

    /** 将 resultSet 的 getFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public float resultSet_getFloat(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getFloat(result, columnLabel);
    }

    /** 将 resultSet 的 getHoldability 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getHoldability(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getHoldability(resultSet);
    }

    /** 将 resultSet 的 getInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getInt(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getInt(result, columnIndex);
    }

    /** 将 resultSet 的 getInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getInt(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getInt(result, columnLabel);
    }

    /** 将 resultSet 的 getLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public long resultSet_getLong(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getLong(result, columnIndex);
    }

    /** 将 resultSet 的 getLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public long resultSet_getLong(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getLong(result, columnLabel);
    }

    /** 将 resultSet 的 getMetaData 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ResultSetMetaData resultSet_getMetaData(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getMetaData(resultSet);
    }

    /** 将 resultSet 的 getNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader resultSet_getNCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getNCharacterStream(result, columnIndex);
    }

    /** 将 resultSet 的 getNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader resultSet_getNCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getNCharacterStream(result, columnLabel);
    }

    /** 将 resultSet 的 getNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public NClob resultSet_getNClob(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getNClob(result, columnIndex);
    }

    /** 将 resultSet 的 getNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public NClob resultSet_getNClob(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getNClob(result, columnLabel);
    }

    /** 将 resultSet 的 getNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSet_getNString(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getNString(result, columnIndex);
    }

    /** 将 resultSet 的 getNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSet_getNString(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getNString(result, columnLabel);
    }

    /** 将 resultSet 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object resultSet_getObject(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getObject(result, columnIndex);
    }

    /** 将 resultSet 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public <T> T resultSet_getObject(FilterChain chain,
                                     ResultSetProxy result,
                                     int columnIndex,
                                     Class<T> type) throws SQLException {
        return chain.resultSet_getObject(result, columnIndex, type);
    }

    /** 将 resultSet 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object resultSet_getObject(FilterChain chain, ResultSetProxy result, int columnIndex,
                                      java.util.Map<String, Class<?>> map) throws SQLException {
        return chain.resultSet_getObject(result, columnIndex, map);
    }

    /** 将 resultSet 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object resultSet_getObject(FilterChain chain,
                                      ResultSetProxy result,
                                      String columnLabel) throws SQLException {
        return chain.resultSet_getObject(result, columnLabel);
    }

    /** 将 resultSet 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public <T> T resultSet_getObject(FilterChain chain,
                                     ResultSetProxy result,
                                     String columnLabel,
                                     Class<T> type) throws SQLException {
        return chain.resultSet_getObject(result, columnLabel, type);
    }

    /** 将 resultSet 的 getObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Object resultSet_getObject(FilterChain chain, ResultSetProxy result, String columnLabel,
                                      java.util.Map<String, Class<?>> map) throws SQLException {
        return chain.resultSet_getObject(result, columnLabel, map);
    }

    /** 将 resultSet 的 getRef 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Ref resultSet_getRef(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getRef(result, columnIndex);
    }

    /** 将 resultSet 的 getRef 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Ref resultSet_getRef(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getRef(result, columnLabel);
    }

    /** 将 resultSet 的 getRow 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getRow(resultSet);
    }

    // ////////////////

    /** 将 resultSet 的 getRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public RowId resultSet_getRowId(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getRowId(result, columnIndex);
    }

    /** 将 resultSet 的 getRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public RowId resultSet_getRowId(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getRowId(result, columnLabel);
    }

    /** 将 resultSet 的 getShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public short resultSet_getShort(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getShort(result, columnIndex);
    }

    /** 将 resultSet 的 getShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public short resultSet_getShort(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        return chain.resultSet_getShort(result, columnLabel);
    }

    /** 将 resultSet 的 getSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLXML resultSet_getSQLXML(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getSQLXML(result, columnIndex);
    }

    /** 将 resultSet 的 getSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLXML resultSet_getSQLXML(FilterChain chain,
                                      ResultSetProxy result,
                                      String columnLabel) throws SQLException {
        return chain.resultSet_getSQLXML(result, columnLabel);
    }

    /** 将 resultSet 的 getStatement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Statement resultSet_getStatement(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getStatement(resultSet);
    }

    /** 将 resultSet 的 getString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSet_getString(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        return chain.resultSet_getString(result, columnIndex);
    }

    /** 将 resultSet 的 getString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSet_getString(FilterChain chain,
                                      ResultSetProxy result,
                                      String columnLabel) throws SQLException {
        return chain.resultSet_getString(result, columnLabel);
    }

    /** 将 resultSet 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time resultSet_getTime(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getTime(result, columnIndex);
    }

    /** 将 resultSet 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time resultSet_getTime(FilterChain chain, ResultSetProxy result, int columnIndex, Calendar cal)
            throws SQLException {
        return chain.resultSet_getTime(result, columnIndex, cal);
    }

    /** 将 resultSet 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time resultSet_getTime(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getTime(result, columnLabel);
    }

    /** 将 resultSet 的 getTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Time resultSet_getTime(FilterChain chain, ResultSetProxy result, String columnLabel, Calendar cal)
            throws SQLException {
        return chain.resultSet_getTime(result, columnLabel, cal);
    }

    /** 将 resultSet 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getTimestamp(result, columnIndex);
    }

    /** 将 resultSet 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(FilterChain chain, ResultSetProxy result, int columnIndex,
                                                     Calendar cal) throws SQLException {
        return chain.resultSet_getTimestamp(result, columnIndex, cal);
    }

    /** 将 resultSet 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getTimestamp(result, columnLabel);
    }

    /** 将 resultSet 的 getTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.sql.Timestamp resultSet_getTimestamp(FilterChain chain, ResultSetProxy result, String columnLabel,
                                                     Calendar cal) throws SQLException {
        return chain.resultSet_getTimestamp(result, columnLabel, cal);
    }

    /** 将 resultSet 的 getType 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSet_getType(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getType(resultSet);
    }

    /** 将 resultSet 的 getUnicodeStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.InputStream resultSet_getUnicodeStream(FilterChain chain, ResultSetProxy result, int columnIndex)
            throws SQLException {
        return chain.resultSet_getUnicodeStream(result, columnIndex);
    }

    /** 将 resultSet 的 getUnicodeStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.InputStream resultSet_getUnicodeStream(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getUnicodeStream(result, columnLabel);
    }

    /** 将 resultSet 的 getURL 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.net.URL resultSet_getURL(FilterChain chain,
                                         ResultSetProxy result,
                                         int columnIndex) throws SQLException {
        return chain.resultSet_getURL(result, columnIndex);
    }

    /** 将 resultSet 的 getURL 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.net.URL resultSet_getURL(FilterChain chain, ResultSetProxy result, String columnLabel)
            throws SQLException {
        return chain.resultSet_getURL(result, columnLabel);
    }

    /** 将 resultSet 的 getWarnings 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLWarning resultSet_getWarnings(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_getWarnings(resultSet);
    }

    /** 将 resultSet 的 insertRow 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_insertRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_insertRow(resultSet);
    }

    /** 将 resultSet 的 isAfterLast 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_isAfterLast(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_isAfterLast(resultSet);
    }

    /** 将 resultSet 的 isBeforeFirst 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_isBeforeFirst(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_isBeforeFirst(resultSet);
    }

    /** 将 resultSet 的 isClosed 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_isClosed(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_isClosed(resultSet);
    }

    /** 将 resultSet 的 isFirst 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_isFirst(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_isFirst(resultSet);
    }

    /** 将 resultSet 的 isLast 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_isLast(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_isLast(resultSet);
    }

    /** 将 resultSet 的 last 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_last(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_last(resultSet);
    }

    /** 将 resultSet 的 moveToCurrentRow 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_moveToCurrentRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_moveToCurrentRow(resultSet);
    }

    /** 将 resultSet 的 moveToInsertRow 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_moveToInsertRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_moveToInsertRow(resultSet);
    }

    /** 将 resultSet 的 next 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_next(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_next(resultSet);
    }

    /** 将 resultSet 的 previous 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_previous(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_previous(resultSet);
    }

    /** 将 resultSet 的 refreshRow 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_refreshRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_refreshRow(resultSet);
    }

    /** 将 resultSet 的 relative 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_relative(FilterChain chain, ResultSetProxy result, int rows) throws SQLException {
        return chain.resultSet_relative(result, rows);
    }

    /** 将 resultSet 的 rowDeleted 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_rowDeleted(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_rowDeleted(resultSet);
    }

    /** 将 resultSet 的 rowInserted 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_rowInserted(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_rowInserted(resultSet);
    }

    /** 将 resultSet 的 rowUpdated 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_rowUpdated(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_rowUpdated(resultSet);
    }

    /** 将 resultSet 的 setFetchDirection 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_setFetchDirection(FilterChain chain, ResultSetProxy result, int direction)
            throws SQLException {
        chain.resultSet_setFetchDirection(result, direction);
    }

    /** 将 resultSet 的 setFetchSize 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_setFetchSize(FilterChain chain, ResultSetProxy result, int rows) throws SQLException {
        chain.resultSet_setFetchSize(result, rows);
    }

    /** 将 resultSet 的 updateArray 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateArray(FilterChain chain, ResultSetProxy result, int columnIndex, java.sql.Array x)
            throws SQLException {
        chain.resultSet_updateArray(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateArray 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateArray(FilterChain chain, ResultSetProxy result, String columnLabel, java.sql.Array x)
            throws SQLException {
        chain.resultSet_updateArray(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                            java.io.InputStream x) throws SQLException {
        chain.resultSet_updateAsciiStream(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                            java.io.InputStream x, int length) throws SQLException {
        chain.resultSet_updateAsciiStream(result, columnIndex, x, length);
    }

    /** 将 resultSet 的 updateAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                            java.io.InputStream x, long length) throws SQLException {
        chain.resultSet_updateAsciiStream(result, columnIndex, x, length);
    }

    /** 将 resultSet 的 updateAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                            java.io.InputStream x) throws SQLException {
        chain.resultSet_updateAsciiStream(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                            java.io.InputStream x, int length) throws SQLException {
        chain.resultSet_updateAsciiStream(result, columnLabel, x, length);
    }

    /** 将 resultSet 的 updateAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateAsciiStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                            java.io.InputStream x, long length) throws SQLException {
        chain.resultSet_updateAsciiStream(result, columnLabel, x, length);
    }

    /** 将 resultSet 的 updateBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBigDecimal(FilterChain chain, ResultSetProxy result, int columnIndex, BigDecimal x)
            throws SQLException {
        chain.resultSet_updateBigDecimal(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateBigDecimal 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBigDecimal(FilterChain chain, ResultSetProxy result, String columnLabel, BigDecimal x)
            throws SQLException {
        chain.resultSet_updateBigDecimal(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                             java.io.InputStream x) throws SQLException {
        chain.resultSet_updateBinaryStream(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                             java.io.InputStream x, int length) throws SQLException {
        chain.resultSet_updateBinaryStream(result, columnIndex, x, length);
    }

    /** 将 resultSet 的 updateBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                             java.io.InputStream x, long length) throws SQLException {
        chain.resultSet_updateBinaryStream(result, columnIndex, x, length);
    }

    /** 将 resultSet 的 updateBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                             java.io.InputStream x) throws SQLException {
        chain.resultSet_updateBinaryStream(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                             java.io.InputStream x, int length) throws SQLException {
        chain.resultSet_updateBinaryStream(result, columnLabel, x, length);
    }

    /** 将 resultSet 的 updateBinaryStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBinaryStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                             java.io.InputStream x, long length) throws SQLException {
        chain.resultSet_updateBinaryStream(result, columnLabel, x, length);
    }

    /** 将 resultSet 的 updateBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBlob(FilterChain chain, ResultSetProxy result, int columnIndex, InputStream inputStream)
            throws SQLException {
        chain.resultSet_updateBlob(result, columnIndex, inputStream);
    }

    /** 将 resultSet 的 updateBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBlob(FilterChain chain, ResultSetProxy result, int columnIndex,
                                     InputStream inputStream, long length) throws SQLException {
        chain.resultSet_updateBlob(result, columnIndex, inputStream, length);
    }

    /** 将 resultSet 的 updateBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBlob(FilterChain chain, ResultSetProxy result, int columnIndex, java.sql.Blob x)
            throws SQLException {
        chain.resultSet_updateBlob(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBlob(FilterChain chain, ResultSetProxy result, String columnLabel,
                                     InputStream inputStream) throws SQLException {
        chain.resultSet_updateBlob(result, columnLabel, inputStream);
    }

    /** 将 resultSet 的 updateBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBlob(FilterChain chain, ResultSetProxy result, String columnLabel,
                                     InputStream inputStream, long length) throws SQLException {
        chain.resultSet_updateBlob(result, columnLabel, inputStream, length);
    }

    /** 将 resultSet 的 updateBlob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBlob(FilterChain chain, ResultSetProxy result, String columnLabel, java.sql.Blob x)
            throws SQLException {
        chain.resultSet_updateBlob(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBoolean(FilterChain chain, ResultSetProxy result, int columnIndex, boolean x)
            throws SQLException {
        chain.resultSet_updateBoolean(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateBoolean 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBoolean(FilterChain chain, ResultSetProxy result, String columnLabel, boolean x)
            throws SQLException {
        chain.resultSet_updateBoolean(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateByte(FilterChain chain, ResultSetProxy result, int columnIndex, byte x)
            throws SQLException {
        chain.resultSet_updateByte(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateByte 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateByte(FilterChain chain, ResultSetProxy result, String columnLabel, byte x)
            throws SQLException {
        chain.resultSet_updateByte(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBytes(FilterChain chain, ResultSetProxy result, int columnIndex, byte[] x)
            throws SQLException {
        chain.resultSet_updateBytes(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateBytes 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateBytes(FilterChain chain, ResultSetProxy result, String columnLabel, byte[] x)
            throws SQLException {
        chain.resultSet_updateBytes(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                                java.io.Reader x) throws SQLException {
        chain.resultSet_updateCharacterStream(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                                java.io.Reader x, int length) throws SQLException {
        chain.resultSet_updateCharacterStream(result, columnIndex, x, length);
    }

    /** 将 resultSet 的 updateCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                                java.io.Reader x, long length) throws SQLException {
        chain.resultSet_updateCharacterStream(result, columnIndex, x, length);
    }

    /** 将 resultSet 的 updateCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                                java.io.Reader reader) throws SQLException {
        chain.resultSet_updateCharacterStream(result, columnLabel, reader);
    }

    /** 将 resultSet 的 updateCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                                java.io.Reader reader, int length) throws SQLException {
        chain.resultSet_updateCharacterStream(result, columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                                java.io.Reader reader, long length) throws SQLException {
        chain.resultSet_updateCharacterStream(result, columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateClob(FilterChain chain, ResultSetProxy result, int columnIndex, java.sql.Clob x)
            throws SQLException {
        chain.resultSet_updateClob(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateClob(FilterChain chain, ResultSetProxy result, int columnIndex, Reader reader)
            throws SQLException {
        chain.resultSet_updateClob(result, columnIndex, reader);
    }

    /** 将 resultSet 的 updateClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateClob(FilterChain chain, ResultSetProxy result, int columnIndex, Reader reader,
                                     long length) throws SQLException {
        chain.resultSet_updateClob(result, columnIndex, reader, length);
    }

    /** 将 resultSet 的 updateClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateClob(FilterChain chain, ResultSetProxy result, String columnLabel, java.sql.Clob x)
            throws SQLException {
        chain.resultSet_updateClob(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateClob(FilterChain chain, ResultSetProxy result, String columnLabel, Reader reader)
            throws SQLException {
        chain.resultSet_updateClob(result, columnLabel, reader);
    }

    /** 将 resultSet 的 updateClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateClob(FilterChain chain, ResultSetProxy result, String columnLabel, Reader reader,
                                     long length) throws SQLException {
        chain.resultSet_updateClob(result, columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateDate(FilterChain chain, ResultSetProxy result, int columnIndex, java.sql.Date x)
            throws SQLException {
        chain.resultSet_updateDate(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateDate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateDate(FilterChain chain, ResultSetProxy result, String columnLabel, java.sql.Date x)
            throws SQLException {
        chain.resultSet_updateDate(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateDouble(FilterChain chain, ResultSetProxy result, int columnIndex, double x)
            throws SQLException {
        chain.resultSet_updateDouble(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateDouble 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateDouble(FilterChain chain, ResultSetProxy result, String columnLabel, double x)
            throws SQLException {
        chain.resultSet_updateDouble(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateFloat(FilterChain chain, ResultSetProxy result, int columnIndex, float x)
            throws SQLException {
        chain.resultSet_updateFloat(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateFloat 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateFloat(FilterChain chain, ResultSetProxy result, String columnLabel, float x)
            throws SQLException {
        chain.resultSet_updateFloat(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateInt(FilterChain chain, ResultSetProxy result, int columnIndex, int x)
            throws SQLException {
        chain.resultSet_updateInt(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateInt 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateInt(FilterChain chain, ResultSetProxy result, String columnLabel, int x)
            throws SQLException {
        chain.resultSet_updateInt(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateLong(FilterChain chain, ResultSetProxy result, int columnIndex, long x)
            throws SQLException {
        chain.resultSet_updateLong(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateLong 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateLong(FilterChain chain, ResultSetProxy result, String columnLabel, long x)
            throws SQLException {
        chain.resultSet_updateLong(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                                 java.io.Reader x) throws SQLException {
        chain.resultSet_updateNCharacterStream(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNCharacterStream(FilterChain chain, ResultSetProxy result, int columnIndex,
                                                 java.io.Reader x, long length) throws SQLException {
        chain.resultSet_updateNCharacterStream(result, columnIndex, x, length);
    }

    /** 将 resultSet 的 updateNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                                 java.io.Reader reader) throws SQLException {
        chain.resultSet_updateNCharacterStream(result, columnLabel, reader);
    }

    /** 将 resultSet 的 updateNCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNCharacterStream(FilterChain chain, ResultSetProxy result, String columnLabel,
                                                 java.io.Reader reader, long length) throws SQLException {
        chain.resultSet_updateNCharacterStream(result, columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNClob(FilterChain chain, ResultSetProxy result, int columnIndex, NClob nClob)
            throws SQLException {
        chain.resultSet_updateNClob(result, columnIndex, nClob);
    }

    /** 将 resultSet 的 updateNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNClob(FilterChain chain, ResultSetProxy result, int columnIndex, Reader reader)
            throws SQLException {
        chain.resultSet_updateNClob(result, columnIndex, reader);
    }

    /** 将 resultSet 的 updateNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNClob(FilterChain chain, ResultSetProxy result, int columnIndex, Reader reader,
                                      long length) throws SQLException {
        chain.resultSet_updateNClob(result, columnIndex, reader, length);
    }

    /** 将 resultSet 的 updateNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNClob(FilterChain chain, ResultSetProxy result, String columnLabel, NClob nClob)
            throws SQLException {
        chain.resultSet_updateNClob(result, columnLabel, nClob);
    }

    /** 将 resultSet 的 updateNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNClob(FilterChain chain, ResultSetProxy result, String columnLabel, Reader reader)
            throws SQLException {
        chain.resultSet_updateNClob(result, columnLabel, reader);
    }

    /** 将 resultSet 的 updateNClob 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNClob(FilterChain chain, ResultSetProxy result, String columnLabel, Reader reader,
                                      long length) throws SQLException {
        chain.resultSet_updateNClob(result, columnLabel, reader, length);
    }

    /** 将 resultSet 的 updateNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNString(FilterChain chain, ResultSetProxy result, int columnIndex, String nString)
            throws SQLException {
        chain.resultSet_updateNString(result, columnIndex, nString);
    }

    /** 将 resultSet 的 updateNString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNString(FilterChain chain, ResultSetProxy result, String columnLabel, String nString)
            throws SQLException {
        chain.resultSet_updateNString(result, columnLabel, nString);
    }

    /** 将 resultSet 的 updateNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNull(FilterChain chain, ResultSetProxy result, int columnIndex) throws SQLException {
        chain.resultSet_updateNull(result, columnIndex);
    }

    /** 将 resultSet 的 updateNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateNull(FilterChain chain, ResultSetProxy result, String columnLabel) throws SQLException {
        chain.resultSet_updateNull(result, columnLabel);
    }

    /** 将 resultSet 的 updateObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateObject(FilterChain chain, ResultSetProxy result, int columnIndex, Object x)
            throws SQLException {
        chain.resultSet_updateObject(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateObject(FilterChain chain, ResultSetProxy result, int columnIndex, Object x,
                                       int scaleOrLength) throws SQLException {
        chain.resultSet_updateObject(result, columnIndex, x, scaleOrLength);
    }

    /** 将 resultSet 的 updateObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateObject(FilterChain chain, ResultSetProxy result, String columnLabel, Object x)
            throws SQLException {
        chain.resultSet_updateObject(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateObject 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateObject(FilterChain chain, ResultSetProxy result, String columnLabel, Object x,
                                       int scaleOrLength) throws SQLException {
        chain.resultSet_updateObject(result, columnLabel, x, scaleOrLength);
    }

    /** 将 resultSet 的 updateRef 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateRef(FilterChain chain, ResultSetProxy result, int columnIndex, java.sql.Ref x)
            throws SQLException {
        chain.resultSet_updateRef(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateRef 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateRef(FilterChain chain, ResultSetProxy result, String columnLabel, java.sql.Ref x)
            throws SQLException {
        chain.resultSet_updateRef(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateRow 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateRow(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        chain.resultSet_updateRow(resultSet);
    }

    /** 将 resultSet 的 updateRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateRowId(FilterChain chain, ResultSetProxy result, int columnIndex, RowId x)
            throws SQLException {
        chain.resultSet_updateRowId(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateRowId 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateRowId(FilterChain chain, ResultSetProxy result, String columnLabel, RowId x)
            throws SQLException {
        chain.resultSet_updateRowId(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateShort(FilterChain chain, ResultSetProxy result, int columnIndex, short x)
            throws SQLException {
        chain.resultSet_updateShort(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateShort 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateShort(FilterChain chain, ResultSetProxy result, String columnLabel, short x)
            throws SQLException {
        chain.resultSet_updateShort(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateSQLXML(FilterChain chain, ResultSetProxy result, int columnIndex, SQLXML xmlObject)
            throws SQLException {
        chain.resultSet_updateSQLXML(result, columnIndex, xmlObject);
    }

    /** 将 resultSet 的 updateSQLXML 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateSQLXML(FilterChain chain, ResultSetProxy result, String columnLabel, SQLXML xmlObject)
            throws SQLException {
        chain.resultSet_updateSQLXML(result, columnLabel, xmlObject);
    }

    /** 将 resultSet 的 updateString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateString(FilterChain chain, ResultSetProxy result, int columnIndex, String x)
            throws SQLException {
        chain.resultSet_updateString(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateString(FilterChain chain, ResultSetProxy result, String columnLabel, String x)
            throws SQLException {
        chain.resultSet_updateString(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateTime(FilterChain chain, ResultSetProxy result, int columnIndex, java.sql.Time x)
            throws SQLException {
        chain.resultSet_updateTime(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateTime 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateTime(FilterChain chain, ResultSetProxy result, String columnLabel, java.sql.Time x)
            throws SQLException {
        chain.resultSet_updateTime(result, columnLabel, x);
    }

    /** 将 resultSet 的 updateTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateTimestamp(FilterChain chain, ResultSetProxy result, int columnIndex,
                                          java.sql.Timestamp x) throws SQLException {
        chain.resultSet_updateTimestamp(result, columnIndex, x);
    }

    /** 将 resultSet 的 updateTimestamp 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void resultSet_updateTimestamp(FilterChain chain, ResultSetProxy result, String columnLabel,
                                          java.sql.Timestamp x) throws SQLException {
        chain.resultSet_updateTimestamp(result, columnLabel, x);
    }

    /** 将 resultSet 的 wasNull 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSet_wasNull(FilterChain chain, ResultSetProxy resultSet) throws SQLException {
        return chain.resultSet_wasNull(resultSet);
    }

    /** 将 statement 的 addBatch 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_addBatch(FilterChain chain, StatementProxy statement, String sql) throws SQLException {
        chain.statement_addBatch(statement, sql);
    }

    /** 将 statement 的 cancel 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_cancel(FilterChain chain, StatementProxy statement) throws SQLException {
        chain.statement_cancel(statement);
    }

    /** 将 statement 的 clearBatch 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_clearBatch(FilterChain chain, StatementProxy statement) throws SQLException {
        chain.statement_clearBatch(statement);
    }

    /** 将 statement 的 close 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_close(FilterChain chain, StatementProxy statement) throws SQLException {
        chain.statement_close(statement);
    }

    /** 将 statement 的 execute 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_execute(FilterChain chain, StatementProxy statement, String sql) throws SQLException {
        return chain.statement_execute(statement, sql);
    }

    /** 将 statement 的 execute 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_execute(FilterChain chain, StatementProxy statement, String sql, int autoGeneratedKeys)
            throws SQLException {
        return chain.statement_execute(statement, sql, autoGeneratedKeys);
    }

    /** 将 statement 的 execute 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_execute(FilterChain chain, StatementProxy statement, String sql, int[] columnIndexes)
            throws SQLException {
        return chain.statement_execute(statement, sql, columnIndexes);
    }

    /** 将 statement 的 execute 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_execute(FilterChain chain, StatementProxy statement, String sql, String[] columnNames)
            throws SQLException {
        return chain.statement_execute(statement, sql, columnNames);
    }

    /** 将 statement 的 executeBatch 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int[] statement_executeBatch(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_executeBatch(statement);
    }

    // /////////////////////////////
    /** 将 statement 的 executeQuery 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ResultSetProxy statement_executeQuery(FilterChain chain, StatementProxy statement, String sql)
            throws SQLException {
        return chain.statement_executeQuery(statement, sql);
    }

    /** 将 statement 的 executeUpdate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql) throws SQLException {
        return chain.statement_executeUpdate(statement, sql);
    }

    /** 将 statement 的 executeUpdate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql, int autoGeneratedKeys)
            throws SQLException {
        return chain.statement_executeUpdate(statement, sql, autoGeneratedKeys);
    }

    /** 将 statement 的 executeUpdate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql, int[] columnIndexes)
            throws SQLException {
        return chain.statement_executeUpdate(statement, sql, columnIndexes);
    }

    /** 将 statement 的 executeUpdate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_executeUpdate(FilterChain chain, StatementProxy statement, String sql, String[] columnNames)
            throws SQLException {
        return chain.statement_executeUpdate(statement, sql, columnNames);
    }

    /** 将 statement 的 getConnection 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Connection statement_getConnection(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getConnection(statement);
    }

    /** 将 statement 的 getFetchDirection 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getFetchDirection(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getFetchDirection(statement);
    }

    /** 将 statement 的 getFetchSize 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getFetchSize(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getFetchSize(statement);
    }

    /** 将 statement 的 getGeneratedKeys 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ResultSetProxy statement_getGeneratedKeys(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getGeneratedKeys(statement);
    }

    /** 将 statement 的 getMaxFieldSize 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getMaxFieldSize(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getMaxFieldSize(statement);
    }

    /** 将 statement 的 getMaxRows 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getMaxRows(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getMaxRows(statement);
    }

    /** 将 statement 的 getMoreResults 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_getMoreResults(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getMoreResults(statement);
    }

    /** 将 statement 的 getMoreResults 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_getMoreResults(FilterChain chain, StatementProxy statement, int current)
            throws SQLException {
        return chain.statement_getMoreResults(statement, current);
    }

    /** 将 statement 的 getQueryTimeout 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getQueryTimeout(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getQueryTimeout(statement);
    }

    /** 将 statement 的 setQueryTimeout 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setQueryTimeout(FilterChain chain,
                                          StatementProxy statement,
                                          int seconds) throws SQLException {
        chain.statement_setQueryTimeout(statement, seconds);
    }

    /** 将 statement 的 getResultSet 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public ResultSetProxy statement_getResultSet(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getResultSet(statement);
    }

    /** 将 statement 的 getResultSetConcurrency 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getResultSetConcurrency(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getResultSetConcurrency(statement);
    }

    /** 将 statement 的 getResultSetHoldability 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getResultSetHoldability(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getResultSetHoldability(statement);
    }

    /** 将 statement 的 getResultSetType 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getResultSetType(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getResultSetType(statement);
    }

    /** 将 statement 的 getUpdateCount 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int statement_getUpdateCount(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getUpdateCount(statement);
    }

    /** 将 statement 的 getWarnings 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public SQLWarning statement_getWarnings(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_getWarnings(statement);
    }

    /** 将 statement 的 clearWarnings 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_clearWarnings(FilterChain chain, StatementProxy statement) throws SQLException {
        chain.statement_clearWarnings(statement);
    }

    /** 将 statement 的 isClosed 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_isClosed(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_isClosed(statement);
    }

    /** 将 statement 的 isPoolable 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean statement_isPoolable(FilterChain chain, StatementProxy statement) throws SQLException {
        return chain.statement_isPoolable(statement);
    }

    /** 将 statement 的 setCursorName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setCursorName(FilterChain chain, StatementProxy statement, String name) throws SQLException {
        chain.statement_setCursorName(statement, name);
    }

    /** 将 statement 的 setEscapeProcessing 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setEscapeProcessing(FilterChain chain, StatementProxy statement, boolean enable)
            throws SQLException {
        chain.statement_setEscapeProcessing(statement, enable);
    }

    /** 将 statement 的 setFetchDirection 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setFetchDirection(FilterChain chain, StatementProxy statement, int direction)
            throws SQLException {
        chain.statement_setFetchDirection(statement, direction);
    }

    /** 将 statement 的 setFetchSize 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setFetchSize(FilterChain chain, StatementProxy statement, int rows) throws SQLException {
        chain.statement_setFetchSize(statement, rows);
    }

    /** 将 statement 的 setMaxFieldSize 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setMaxFieldSize(FilterChain chain, StatementProxy statement, int max) throws SQLException {
        chain.statement_setMaxFieldSize(statement, max);
    }

    /** 将 statement 的 setMaxRows 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setMaxRows(FilterChain chain, StatementProxy statement, int max) throws SQLException {
        chain.statement_setMaxRows(statement, max);
    }

    /** 将 statement 的 setPoolable 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void statement_setPoolable(FilterChain chain, StatementProxy statement, boolean poolable)
            throws SQLException {
        chain.statement_setPoolable(statement, poolable);
    }

    /** 将本次 unwrap 委托给 chain.unwrap，后续过滤器可以继续处理该操作。 */
    @Override
    public <T> T unwrap(FilterChain chain, Wrapper wrapper, Class<T> iface) throws SQLException {
        return chain.unwrap(wrapper, iface);
    }

    /** 将 clob 的 length 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public long clob_length(FilterChain chain, ClobProxy wrapper) throws SQLException {
        return chain.clob_length(wrapper);
    }

    /** 将 clob 的 getSubString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String clob_getSubString(FilterChain chain, ClobProxy wrapper, long pos, int length) throws SQLException {
        return chain.clob_getSubString(wrapper, pos, length);
    }

    /** 将 clob 的 getCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Reader clob_getCharacterStream(FilterChain chain, ClobProxy wrapper) throws SQLException {
        return chain.clob_getCharacterStream(wrapper);
    }

    /** 将 clob 的 getAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.InputStream clob_getAsciiStream(FilterChain chain, ClobProxy wrapper) throws SQLException {
        return chain.clob_getAsciiStream(wrapper);
    }

    /** 将 clob 的 position 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public long clob_position(FilterChain chain, ClobProxy wrapper, String searchstr, long start) throws SQLException {
        return chain.clob_position(wrapper, searchstr, start);
    }

    /** 将 clob 的 position 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public long clob_position(FilterChain chain, ClobProxy wrapper, Clob searchstr, long start) throws SQLException {
        return chain.clob_position(wrapper, searchstr, start);
    }

    /** 将 clob 的 setString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int clob_setString(FilterChain chain, ClobProxy wrapper, long pos, String str) throws SQLException {
        return chain.clob_setString(wrapper, pos, str);
    }

    /** 将 clob 的 setString 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int clob_setString(FilterChain chain, ClobProxy wrapper, long pos, String str, int offset, int len)
            throws SQLException {
        return chain.clob_setString(wrapper, pos, str, offset, len);
    }

    /** 将 clob 的 setAsciiStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.OutputStream clob_setAsciiStream(FilterChain chain,
                                                    ClobProxy wrapper,
                                                    long pos) throws SQLException {
        return chain.clob_setAsciiStream(wrapper, pos);
    }

    /** 将 clob 的 setCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public java.io.Writer clob_setCharacterStream(FilterChain chain, ClobProxy wrapper, long pos) throws SQLException {
        return chain.clob_setCharacterStream(wrapper, pos);
    }

    /** 将 clob 的 truncate 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void clob_truncate(FilterChain chain, ClobProxy wrapper, long len) throws SQLException {
        chain.clob_truncate(wrapper, len);
    }

    /** 将 clob 的 free 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public void clob_free(FilterChain chain, ClobProxy wrapper) throws SQLException {
        chain.clob_free(wrapper);
    }

    /** 将 clob 的 getCharacterStream 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public Reader clob_getCharacterStream(FilterChain chain, ClobProxy wrapper, long pos, long length)
            throws SQLException {
        return chain.clob_getCharacterStream(wrapper, pos, length);
    }

    // ///////////////////

    /** 将本次 dataSource_releaseConnection 委托给 chain.dataSource_recycle，后续过滤器可以继续处理该操作。 */
    @Override
    public void dataSource_releaseConnection(FilterChain chain, DruidPooledConnection connection) throws SQLException {
        chain.dataSource_recycle(connection);
    }

    /** 将本次 dataSource_getConnection 委托给 chain.dataSource_connect，后续过滤器可以继续处理该操作。 */
    @Override
    public DruidPooledConnection dataSource_getConnection(FilterChain chain, DruidDataSource dataSource,
                                                          long maxWaitMillis) throws SQLException {
        return chain.dataSource_connect(dataSource, maxWaitMillis);
    }

    // ///////////////

    /** 将 resultSetMetaData 的 getColumnCount 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSetMetaData_getColumnCount(FilterChain chain,
                                                ResultSetMetaDataProxy metaData) throws SQLException {
        return chain.resultSetMetaData_getColumnCount(metaData);
    }

    /** 将 resultSetMetaData 的 isAutoIncrement 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isAutoIncrement(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isAutoIncrement(metaData, column);
    }

    /** 将 resultSetMetaData 的 isCaseSensitive 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isCaseSensitive(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isCaseSensitive(metaData, column);
    }

    /** 将 resultSetMetaData 的 isSearchable 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isSearchable(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isSearchable(metaData, column);
    }

    /** 将 resultSetMetaData 的 isCurrency 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isCurrency(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isCurrency(metaData, column);
    }

    /** 将 resultSetMetaData 的 isNullable 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSetMetaData_isNullable(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isNullable(metaData, column);
    }

    /** 将 resultSetMetaData 的 isSigned 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isSigned(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isSigned(metaData, column);
    }

    /** 将 resultSetMetaData 的 getColumnDisplaySize 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSetMetaData_getColumnDisplaySize(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getColumnDisplaySize(metaData, column);
    }

    /** 将 resultSetMetaData 的 getColumnLabel 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSetMetaData_getColumnLabel(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getColumnLabel(metaData, column);
    }

    /** 将 resultSetMetaData 的 getColumnName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSetMetaData_getColumnName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getColumnName(metaData, column);
    }

    /** 将 resultSetMetaData 的 getSchemaName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSetMetaData_getSchemaName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getSchemaName(metaData, column);
    }

    /** 将 resultSetMetaData 的 getPrecision 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSetMetaData_getPrecision(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getPrecision(metaData, column);
    }

    /** 将 resultSetMetaData 的 getScale 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSetMetaData_getScale(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getScale(metaData, column);
    }

    /** 将 resultSetMetaData 的 getTableName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSetMetaData_getTableName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getTableName(metaData, column);
    }

    /** 将 resultSetMetaData 的 getCatalogName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSetMetaData_getCatalogName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getCatalogName(metaData, column);
    }

    /** 将 resultSetMetaData 的 getColumnType 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public int resultSetMetaData_getColumnType(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getColumnType(metaData, column);
    }

    /** 将 resultSetMetaData 的 getColumnTypeName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSetMetaData_getColumnTypeName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getColumnTypeName(metaData, column);
    }

    /** 将 resultSetMetaData 的 isReadOnly 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isReadOnly(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isReadOnly(metaData, column);
    }

    /** 将 resultSetMetaData 的 isWritable 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isWritable(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_isWritable(metaData, column);
    }

    /** 将 resultSetMetaData 的 isDefinitelyWritable 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public boolean resultSetMetaData_isDefinitelyWritable(FilterChain chain,
                                                          ResultSetMetaDataProxy metaData,
                                                          int column)
            throws SQLException {
        return chain.resultSetMetaData_isDefinitelyWritable(metaData, column);
    }

    /** 将 resultSetMetaData 的 getColumnClassName 原参数传给后续链，保留过滤器的调用次序。 */
    @Override
    public String resultSetMetaData_getColumnClassName(FilterChain chain, ResultSetMetaDataProxy metaData, int column)
            throws SQLException {
        return chain.resultSetMetaData_getColumnClassName(metaData, column);
    }
}

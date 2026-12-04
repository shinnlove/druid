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

import com.alibaba.druid.proxy.jdbc.CallableStatementProxy;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Calendar;

/**
 * @author wenshao [szujobs@hotmail.com]
 */
public class DruidPooledCallableStatement extends DruidPooledPreparedStatement implements CallableStatement {
    private CallableStatement stmt;

    public DruidPooledCallableStatement(DruidPooledConnection conn,
                                        PreparedStatementHolder holder) throws SQLException {
        super(conn, holder);
        this.stmt = (CallableStatement) holder.statement;
    }

    /** 向调用方提供当前对象持有的 CallableStatement，底层引用保存在 stmt。 */
    public CallableStatement getCallableStatementRaw() {
        return stmt;
    }

    /** 按参数序号调用底层语句的 registerOutParameter，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void registerOutParameter(int parameterIndex, int sqlType) throws SQLException {
        try {
            stmt.registerOutParameter(parameterIndex, sqlType);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 registerOutParameter，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void registerOutParameter(int parameterIndex, int sqlType, int scale) throws SQLException {
        try {
            stmt.registerOutParameter(parameterIndex, sqlType, scale);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 调用底层语句的 wasNull，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public boolean wasNull() throws SQLException {
        try {
            return stmt.wasNull();
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getString，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public String getString(int parameterIndex) throws SQLException {
        try {
            return stmt.getString(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getBoolean，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public boolean getBoolean(int parameterIndex) throws SQLException {
        try {
            return stmt.getBoolean(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getByte，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public byte getByte(int parameterIndex) throws SQLException {
        try {
            return stmt.getByte(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getShort，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public short getShort(int parameterIndex) throws SQLException {
        try {
            return stmt.getShort(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getInt，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public int getInt(int parameterIndex) throws SQLException {
        try {
            return stmt.getInt(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getLong，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public long getLong(int parameterIndex) throws SQLException {
        try {
            return stmt.getLong(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getFloat，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public float getFloat(int parameterIndex) throws SQLException {
        try {
            return stmt.getFloat(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getDouble，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public double getDouble(int parameterIndex) throws SQLException {
        try {
            return stmt.getDouble(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getBigDecimal，异常统一送入 checkException 判定并向上返回。 */
    @Override
    @Deprecated
    public BigDecimal getBigDecimal(int parameterIndex, int scale) throws SQLException {
        try {
            return stmt.getBigDecimal(parameterIndex, scale);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getBytes，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public byte[] getBytes(int parameterIndex) throws SQLException {
        try {
            return stmt.getBytes(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getDate，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Date getDate(int parameterIndex) throws SQLException {
        try {
            return stmt.getDate(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getTime，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Time getTime(int parameterIndex) throws SQLException {
        try {
            return stmt.getTime(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getTimestamp，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Timestamp getTimestamp(int parameterIndex) throws SQLException {
        try {
            return stmt.getTimestamp(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getObject，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Object getObject(int parameterIndex) throws SQLException {
        try {
            Object obj = stmt.getObject(parameterIndex);
            return wrapObject(obj);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 本方法向 getObject 等本类调用点返回 Object。 */
    private Object wrapObject(Object obj) {
        if (obj instanceof ResultSet) {
            ResultSet rs = (ResultSet) obj;

            DruidPooledResultSet poolableResultSet = new DruidPooledResultSet(this, rs);
            addResultSetTrace(poolableResultSet);

            obj = poolableResultSet;
        }

        return obj;
    }

    /** 按参数序号调用底层语句的 getBigDecimal，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public BigDecimal getBigDecimal(int parameterIndex) throws SQLException {
        try {
            return stmt.getBigDecimal(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getObject，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Object getObject(int parameterIndex, java.util.Map<String, Class<?>> map) throws SQLException {
        try {
            Object obj = stmt.getObject(parameterIndex, map);
            return wrapObject(obj);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getRef，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Ref getRef(int parameterIndex) throws SQLException {
        try {
            return stmt.getRef(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getBlob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Blob getBlob(int parameterIndex) throws SQLException {
        try {
            return stmt.getBlob(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Clob getClob(int parameterIndex) throws SQLException {
        try {
            return stmt.getClob(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getArray，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Array getArray(int parameterIndex) throws SQLException {
        try {
            return stmt.getArray(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getDate，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Date getDate(int parameterIndex, Calendar cal) throws SQLException {
        try {
            return stmt.getDate(parameterIndex, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getTime，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Time getTime(int parameterIndex, Calendar cal) throws SQLException {
        try {
            return stmt.getTime(parameterIndex, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getTimestamp，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Timestamp getTimestamp(int parameterIndex, Calendar cal) throws SQLException {
        try {
            return stmt.getTimestamp(parameterIndex, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 registerOutParameter，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void registerOutParameter(int parameterIndex, int sqlType, String typeName) throws SQLException {
        try {
            stmt.registerOutParameter(parameterIndex, sqlType, typeName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 registerOutParameter，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void registerOutParameter(String parameterName, int sqlType) throws SQLException {
        try {
            stmt.registerOutParameter(parameterName, sqlType);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 registerOutParameter，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void registerOutParameter(String parameterName, int sqlType, int scale) throws SQLException {
        try {
            stmt.registerOutParameter(parameterName, sqlType, scale);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 registerOutParameter，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void registerOutParameter(String parameterName, int sqlType, String typeName) throws SQLException {
        try {
            stmt.registerOutParameter(parameterName, sqlType, typeName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getURL，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.net.URL getURL(int parameterIndex) throws SQLException {
        try {
            return stmt.getURL(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setURL，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setURL(String parameterName, java.net.URL val) throws SQLException {
        try {
            stmt.setURL(parameterName, val);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNull，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNull(String parameterName, int sqlType) throws SQLException {
        try {
            stmt.setNull(parameterName, sqlType);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBoolean，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBoolean(String parameterName, boolean x) throws SQLException {
        try {
            stmt.setBoolean(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setByte，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setByte(String parameterName, byte x) throws SQLException {
        try {
            stmt.setByte(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setShort，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setShort(String parameterName, short x) throws SQLException {
        try {
            stmt.setShort(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setInt，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setInt(String parameterName, int x) throws SQLException {
        try {
            stmt.setInt(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setLong，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setLong(String parameterName, long x) throws SQLException {
        try {
            stmt.setLong(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setFloat，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setFloat(String parameterName, float x) throws SQLException {
        try {
            stmt.setFloat(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setDouble，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setDouble(String parameterName, double x) throws SQLException {
        try {
            stmt.setDouble(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBigDecimal，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBigDecimal(String parameterName, BigDecimal x) throws SQLException {
        try {
            stmt.setBigDecimal(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setString，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setString(String parameterName, String x) throws SQLException {
        try {
            stmt.setString(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBytes，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBytes(String parameterName, byte[] x) throws SQLException {
        try {
            stmt.setBytes(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setDate，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setDate(String parameterName, java.sql.Date x) throws SQLException {
        try {
            stmt.setDate(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setTime，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setTime(String parameterName, java.sql.Time x) throws SQLException {
        try {
            stmt.setTime(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setTimestamp，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setTimestamp(String parameterName, java.sql.Timestamp x) throws SQLException {
        try {
            stmt.setTimestamp(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setAsciiStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setAsciiStream(String parameterName, java.io.InputStream x, int length) throws SQLException {
        try {
            stmt.setAsciiStream(parameterName, x, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBinaryStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBinaryStream(String parameterName, java.io.InputStream x, int length) throws SQLException {
        try {
            stmt.setBinaryStream(parameterName, x, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setObject，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setObject(String parameterName, Object x, int targetSqlType, int scale) throws SQLException {
        try {
            stmt.setObject(parameterName, x, targetSqlType, scale);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setObject，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setObject(String parameterName, Object x, int targetSqlType) throws SQLException {
        try {
            stmt.setObject(parameterName, x, targetSqlType);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setObject，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setObject(String parameterName, Object x) throws SQLException {
        try {
            stmt.setObject(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setCharacterStream(String parameterName, java.io.Reader reader, int length) throws SQLException {
        try {
            stmt.setCharacterStream(parameterName, reader, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setDate，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setDate(String parameterName, java.sql.Date x, Calendar cal) throws SQLException {
        try {
            stmt.setDate(parameterName, x, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setTime，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setTime(String parameterName, java.sql.Time x, Calendar cal) throws SQLException {
        try {
            stmt.setTime(parameterName, x, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setTimestamp，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setTimestamp(String parameterName, java.sql.Timestamp x, Calendar cal) throws SQLException {
        try {
            stmt.setTimestamp(parameterName, x, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNull，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNull(String parameterName, int sqlType, String typeName) throws SQLException {
        try {
            stmt.setNull(parameterName, sqlType, typeName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getString，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public String getString(String parameterName) throws SQLException {
        try {
            return stmt.getString(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getBoolean，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public boolean getBoolean(String parameterName) throws SQLException {
        try {
            return stmt.getBoolean(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getByte，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public byte getByte(String parameterName) throws SQLException {
        try {
            return stmt.getByte(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getShort，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public short getShort(String parameterName) throws SQLException {
        try {
            return stmt.getShort(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getInt，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public int getInt(String parameterName) throws SQLException {
        try {
            return stmt.getInt(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getLong，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public long getLong(String parameterName) throws SQLException {
        try {
            return stmt.getLong(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getFloat，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public float getFloat(String parameterName) throws SQLException {
        try {
            return stmt.getFloat(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getDouble，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public double getDouble(String parameterName) throws SQLException {
        try {
            return stmt.getDouble(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getBytes，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public byte[] getBytes(String parameterName) throws SQLException {
        try {
            return stmt.getBytes(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getDate，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Date getDate(String parameterName) throws SQLException {
        try {
            return stmt.getDate(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getTime，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Time getTime(String parameterName) throws SQLException {
        try {
            return stmt.getTime(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getTimestamp，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Timestamp getTimestamp(String parameterName) throws SQLException {
        try {
            return stmt.getTimestamp(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getObject，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Object getObject(String parameterName) throws SQLException {
        try {
            Object obj = stmt.getObject(parameterName);
            return wrapObject(obj);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getBigDecimal，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public BigDecimal getBigDecimal(String parameterName) throws SQLException {
        try {
            return stmt.getBigDecimal(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getObject，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Object getObject(String parameterName, java.util.Map<String, Class<?>> map) throws SQLException {
        try {
            Object obj = stmt.getObject(parameterName, map);
            return wrapObject(obj);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getRef，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Ref getRef(String parameterName) throws SQLException {
        try {
            return stmt.getRef(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getBlob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Blob getBlob(String parameterName) throws SQLException {
        try {
            return stmt.getBlob(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Clob getClob(String parameterName) throws SQLException {
        try {
            return stmt.getClob(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getArray，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public Array getArray(String parameterName) throws SQLException {
        try {
            return stmt.getArray(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getDate，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Date getDate(String parameterName, Calendar cal) throws SQLException {
        try {
            return stmt.getDate(parameterName, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getTime，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Time getTime(String parameterName, Calendar cal) throws SQLException {
        try {
            return stmt.getTime(parameterName, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getTimestamp，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.sql.Timestamp getTimestamp(String parameterName, Calendar cal) throws SQLException {
        try {
            return stmt.getTimestamp(parameterName, cal);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getURL，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.net.URL getURL(String parameterName) throws SQLException {
        try {
            return stmt.getURL(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getRowId，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public RowId getRowId(int parameterIndex) throws SQLException {
        try {
            return stmt.getRowId(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getRowId，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public RowId getRowId(String parameterName) throws SQLException {
        try {
            return stmt.getRowId(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setRowId，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setRowId(String parameterName, RowId x) throws SQLException {
        try {
            stmt.setRowId(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNString，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNString(String parameterName, String value) throws SQLException {
        try {
            stmt.setNString(parameterName, value);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNCharacterStream(String parameterName, Reader value, long length) throws SQLException {
        try {
            stmt.setNCharacterStream(parameterName, value, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNClob(String parameterName, NClob value) throws SQLException {
        try {
            stmt.setNClob(parameterName, value);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setClob(String parameterName, Reader reader, long length) throws SQLException {
        try {
            stmt.setClob(parameterName, reader, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBlob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBlob(String parameterName, InputStream inputStream, long length) throws SQLException {
        try {
            stmt.setBlob(parameterName, inputStream, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNClob(String parameterName, Reader reader, long length) throws SQLException {
        try {
            stmt.setNClob(parameterName, reader, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getNClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public NClob getNClob(int parameterIndex) throws SQLException {
        try {
            return stmt.getNClob(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getNClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public NClob getNClob(String parameterName) throws SQLException {
        try {
            return stmt.getNClob(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setSQLXML，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setSQLXML(String parameterName, SQLXML xmlObject) throws SQLException {
        try {
            stmt.setSQLXML(parameterName, xmlObject);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getSQLXML，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public SQLXML getSQLXML(int parameterIndex) throws SQLException {
        try {
            return stmt.getSQLXML(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getSQLXML，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public SQLXML getSQLXML(String parameterName) throws SQLException {
        try {
            return stmt.getSQLXML(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getNString，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public String getNString(int parameterIndex) throws SQLException {
        try {
            return stmt.getNString(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getNString，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public String getNString(String parameterName) throws SQLException {
        try {
            return stmt.getNString(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getNCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.io.Reader getNCharacterStream(int parameterIndex) throws SQLException {
        try {
            return stmt.getNCharacterStream(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getNCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.io.Reader getNCharacterStream(String parameterName) throws SQLException {
        try {
            return stmt.getNCharacterStream(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数序号调用底层语句的 getCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.io.Reader getCharacterStream(int parameterIndex) throws SQLException {
        try {
            return stmt.getCharacterStream(parameterIndex);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 getCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public java.io.Reader getCharacterStream(String parameterName) throws SQLException {
        try {
            return stmt.getCharacterStream(parameterName);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBlob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBlob(String parameterName, Blob x) throws SQLException {
        try {
            stmt.setBlob(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setClob(String parameterName, Clob x) throws SQLException {
        try {
            stmt.setClob(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setAsciiStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setAsciiStream(String parameterName, java.io.InputStream x, long length) throws SQLException {
        try {
            stmt.setAsciiStream(parameterName, x, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBinaryStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBinaryStream(String parameterName, java.io.InputStream x, long length) throws SQLException {
        try {
            stmt.setBinaryStream(parameterName, x, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setCharacterStream(String parameterName, java.io.Reader reader, long length) throws SQLException {
        try {
            stmt.setCharacterStream(parameterName, reader, length);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setAsciiStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setAsciiStream(String parameterName, java.io.InputStream x) throws SQLException {
        try {
            stmt.setAsciiStream(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBinaryStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBinaryStream(String parameterName, java.io.InputStream x) throws SQLException {
        try {
            stmt.setBinaryStream(parameterName, x);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setCharacterStream(String parameterName, java.io.Reader reader) throws SQLException {
        try {
            stmt.setCharacterStream(parameterName, reader);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNCharacterStream，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNCharacterStream(String parameterName, Reader value) throws SQLException {
        try {
            stmt.setNCharacterStream(parameterName, value);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setClob(String parameterName, Reader reader) throws SQLException {
        try {
            stmt.setClob(parameterName, reader);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setBlob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setBlob(String parameterName, InputStream inputStream) throws SQLException {
        try {
            stmt.setBlob(parameterName, inputStream);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 按参数名调用底层语句的 setNClob，异常统一送入 checkException 判定并向上返回。 */
    @Override
    public void setNClob(String parameterName, Reader reader) throws SQLException {
        try {
            stmt.setNClob(parameterName, reader);
        } catch (Throwable t) {
            throw checkException(t);
        }
    }

    /** 通过内部 stmt 转发 getObject，保持底层 JDBC 对象的行为。 */
    public <T> T getObject(int parameterIndex, Class<T> type) throws SQLException {
        return stmt.getObject(parameterIndex, type);
    }

    /** 通过内部 stmt 转发 getObject，保持底层 JDBC 对象的行为。 */
    public <T> T getObject(String parameterName, Class<T> type) throws SQLException {
        return stmt.getObject(parameterName, type);
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface == CallableStatement.class || iface == PreparedStatement.class) {
            if (stmt instanceof CallableStatementProxy) {
                return stmt.unwrap(iface);
            }
            return (T) stmt;
        }

        return super.unwrap(iface);
    }
}

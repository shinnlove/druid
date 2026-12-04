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

package com.alibaba.druid.proxy.jdbc;

import com.alibaba.druid.filter.FilterChainImpl;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;

/**
 * @author kiki
 */
public class ResultSetMetaDataProxyImpl extends WrapperProxyImpl implements ResultSetMetaDataProxy {
    private final ResultSetMetaData metaData;
    private final ResultSetProxy resultSet;

    private FilterChainImpl filterChain;

    /** 初始化 ResultSetMetaDataProxyImpl，保存 metaData、结果集。 */
    public ResultSetMetaDataProxyImpl(ResultSetMetaData metaData, long id, ResultSetProxy resultSet) {
        super(metaData, id);
        this.metaData = metaData;
        this.resultSet = resultSet;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getColumnCount 执行，finally 中归还链对象。 */
    @Override
    public int getColumnCount() throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.resultSetMetaData_getColumnCount(this);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isAutoIncrement 执行，finally 中归还链对象。 */
    @Override
    public boolean isAutoIncrement(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isAutoIncrement(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isCaseSensitive 执行，finally 中归还链对象。 */
    @Override
    public boolean isCaseSensitive(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isCaseSensitive(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isSearchable 执行，finally 中归还链对象。 */
    @Override
    public boolean isSearchable(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isSearchable(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isCurrency 执行，finally 中归还链对象。 */
    @Override
    public boolean isCurrency(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isCurrency(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isNullable 执行，finally 中归还链对象。 */
    @Override
    public int isNullable(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.resultSetMetaData_isNullable(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isSigned 执行，finally 中归还链对象。 */
    @Override
    public boolean isSigned(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isSigned(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getColumnDisplaySize 执行，finally 中归还链对象。 */
    @Override
    public int getColumnDisplaySize(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.resultSetMetaData_getColumnDisplaySize(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getColumnLabel 执行，finally 中归还链对象。 */
    @Override
    public String getColumnLabel(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.resultSetMetaData_getColumnLabel(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getColumnName 执行，finally 中归还链对象。 */
    @Override
    public String getColumnName(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.resultSetMetaData_getColumnName(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getSchemaName 执行，finally 中归还链对象。 */
    @Override
    public String getSchemaName(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.resultSetMetaData_getSchemaName(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getPrecision 执行，finally 中归还链对象。 */
    @Override
    public int getPrecision(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.resultSetMetaData_getPrecision(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getScale 执行，finally 中归还链对象。 */
    @Override
    public int getScale(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.resultSetMetaData_getScale(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getTableName 执行，finally 中归还链对象。 */
    @Override
    public String getTableName(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.resultSetMetaData_getTableName(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getCatalogName 执行，finally 中归还链对象。 */
    @Override
    public String getCatalogName(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.resultSetMetaData_getCatalogName(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getColumnType 执行，finally 中归还链对象。 */
    @Override
    public int getColumnType(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        int value = chain.resultSetMetaData_getColumnType(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getColumnTypeName 执行，finally 中归还链对象。 */
    @Override
    public String getColumnTypeName(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.resultSetMetaData_getColumnTypeName(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isReadOnly 执行，finally 中归还链对象。 */
    @Override
    public boolean isReadOnly(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isReadOnly(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isWritable 执行，finally 中归还链对象。 */
    @Override
    public boolean isWritable(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isWritable(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_isDefinitelyWritable 执行，finally 中归还链对象。 */
    @Override
    public boolean isDefinitelyWritable(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        boolean value = chain.resultSetMetaData_isDefinitelyWritable(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 创建本次 JDBC 调用的过滤器链，经 resultSetMetaData_getColumnClassName 执行，finally 中归还链对象。 */
    @Override
    public String getColumnClassName(int column) throws SQLException {
        FilterChainImpl chain = createChain();
        String value = chain.resultSetMetaData_getColumnClassName(this, column);
        recycleFilterChain(chain);
        return value;
    }

    /** 构造 FilterChainImpl 时会创建 FilterChainImpl。 */
    public FilterChainImpl createChain() {
        FilterChainImpl chain = this.filterChain;
        if (chain == null) {
            chain = new FilterChainImpl(this.resultSet.getStatementProxy().getConnectionProxy().getDirectDataSource());
        } else {
            this.filterChain = null;
        }

        return chain;
    }

    /** 本类 getColumnCount、isAutoIncrement 等会调用此方法，处理其中的 recycleFilterChain 步骤。 */
    public void recycleFilterChain(FilterChainImpl chain) {
        chain.reset();
        this.filterChain = chain;
    }

    /** 读取结果集，结果来自当前对象的 resultSet 字段。 */
    @Override
    public ResultSetProxy getResultSetProxy() {
        return this.resultSet;
    }

    /** 读取保存在 this.metaData 的 ResultSetMetaData 值。 */
    @Override
    public ResultSetMetaData getResultSetMetaDataRaw() {
        return this.metaData;
    }

}

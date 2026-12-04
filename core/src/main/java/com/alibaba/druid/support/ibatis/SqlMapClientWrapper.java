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
package com.alibaba.druid.support.ibatis;

import com.ibatis.sqlmap.client.SqlMapClient;
import com.ibatis.sqlmap.client.SqlMapSession;
import com.ibatis.sqlmap.engine.execution.SqlExecutor;
import com.ibatis.sqlmap.engine.impl.ExtendedSqlMapClient;
import com.ibatis.sqlmap.engine.impl.SqlMapExecutorDelegate;
import com.ibatis.sqlmap.engine.mapping.result.ResultObjectFactory;
import com.ibatis.sqlmap.engine.mapping.statement.MappedStatement;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.SQLException;

@SuppressWarnings("deprecation")
public class SqlMapClientWrapper extends SqlMapExecutorWrapper implements SqlMapClient, ExtendedSqlMapClient {
    protected final ExtendedSqlMapClient client;

    /** 初始化 SqlMapClientWrapper，保存 client。 */
    public SqlMapClientWrapper(ExtendedSqlMapClient client) {
        super(client, client);
        this.client = client;

    }

    /** 读取保存在 this.client 的 ExtendedSqlMapClient 值。 */
    public ExtendedSqlMapClient getClient() {
        return this.client;
    }

    /** 由 client.startTransaction 完成当前操作。 */
    public void startTransaction() throws SQLException {
        client.startTransaction();
    }

    /** 由 client.startTransaction 完成当前操作。 */
    public void startTransaction(int transactionIsolation) throws SQLException {
        client.startTransaction(transactionIsolation);
    }

    /** 由 client.commitTransaction 完成当前操作。 */
    public void commitTransaction() throws SQLException {
        client.commitTransaction();
    }

    /** 由 client.endTransaction 完成当前操作。 */
    public void endTransaction() throws SQLException {
        client.endTransaction();
    }

    /** 由 client.setUserConnection 完成当前操作。 */
    public void setUserConnection(Connection connection) throws SQLException {
        client.setUserConnection(connection);
    }

    /** 由 client.getUserConnection 完成返回值计算。 */
    public Connection getUserConnection() throws SQLException {
        return client.getUserConnection();
    }

    /** 由 client.getCurrentConnection 完成返回值计算。 */
    public Connection getCurrentConnection() throws SQLException {
        return client.getCurrentConnection();
    }

    /** 由 client.getDataSource 完成返回值计算。 */
    public DataSource getDataSource() {
        return client.getDataSource();
    }

    /** 返回 SqlMapSessionWrapper 实例，供调用方继续使用。 */
    public SqlMapSession openSession() {
        SqlMapSession session = client.openSession();
        IbatisUtils.setClientImpl(session, clientImplWrapper);
        return new SqlMapSessionWrapper(client, session);
    }

    /** 返回 SqlMapSessionWrapper 实例，供调用方继续使用。 */
    public SqlMapSession openSession(Connection conn) {
        SqlMapSession session = client.openSession(conn);
        IbatisUtils.setClientImpl(session, clientImplWrapper);
        return new SqlMapSessionWrapper(client, session);
    }

    /** 返回 SqlMapSessionWrapper 实例，供调用方继续使用。 */
    public SqlMapSession getSession() {
        SqlMapSession session = client.getSession();
        IbatisUtils.setClientImpl(session, clientImplWrapper);
        return new SqlMapSessionWrapper(client, session);
    }

    /** 由 client.flushDataCache 完成当前操作。 */
    public void flushDataCache() {
        client.flushDataCache();
    }

    /** 由 client.flushDataCache 完成当前操作。 */
    public void flushDataCache(String cacheId) {
        client.flushDataCache(cacheId);
    }

    /** 由 client.getMappedStatement 完成返回值计算。 */
    public MappedStatement getMappedStatement(String id) {
        return client.getMappedStatement(id);
    }

    /** 由 client.isLazyLoadingEnabled 完成返回值计算。 */
    public boolean isLazyLoadingEnabled() {
        return client.isLazyLoadingEnabled();
    }

    /** 由 client.isEnhancementEnabled 完成返回值计算。 */
    public boolean isEnhancementEnabled() {
        return client.isEnhancementEnabled();
    }

    /** 由 client.getSqlExecutor 完成返回值计算。 */
    public SqlExecutor getSqlExecutor() {
        return client.getSqlExecutor();
    }

    /** 由 client.getDelegate 完成返回值计算。 */
    public SqlMapExecutorDelegate getDelegate() {
        return client.getDelegate();
    }

    /** 由 client.getResultObjectFactory 完成返回值计算。 */
    public ResultObjectFactory getResultObjectFactory() {
        return client.getResultObjectFactory();
    }
}

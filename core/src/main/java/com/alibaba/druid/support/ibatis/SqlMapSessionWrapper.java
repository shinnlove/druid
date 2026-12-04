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

import com.ibatis.sqlmap.client.SqlMapSession;
import com.ibatis.sqlmap.engine.impl.ExtendedSqlMapClient;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.SQLException;

@SuppressWarnings("deprecation")
public class SqlMapSessionWrapper extends SqlMapExecutorWrapper implements SqlMapSession {
    private SqlMapSession session;

    /** 初始化 SqlMapSessionWrapper，保存会话标志。 */
    public SqlMapSessionWrapper(ExtendedSqlMapClient client, SqlMapSession session) {
        super(client, session);
        this.session = session;
    }

    /** 由 session.startTransaction 完成当前操作。 */
    public void startTransaction() throws SQLException {
        session.startTransaction();
    }

    /** 由 session.startTransaction 完成当前操作。 */
    public void startTransaction(int transactionIsolation) throws SQLException {
        session.startTransaction(transactionIsolation);
    }

    /** 由 session.commitTransaction 完成当前操作。 */
    public void commitTransaction() throws SQLException {
        session.commitTransaction();
    }

    /** 由 session.endTransaction 完成当前操作。 */
    public void endTransaction() throws SQLException {
        session.endTransaction();
    }

    /** 由 session.setUserConnection 完成当前操作。 */
    public void setUserConnection(Connection connection) throws SQLException {
        session.setUserConnection(connection);
    }

    /** 由 session.getUserConnection 完成返回值计算。 */
    @Deprecated
    public Connection getUserConnection() throws SQLException {
        return session.getUserConnection();
    }

    /** 由 session.getCurrentConnection 完成返回值计算。 */
    public Connection getCurrentConnection() throws SQLException {
        return session.getCurrentConnection();
    }

    /** 由 session.getDataSource 完成返回值计算。 */
    public DataSource getDataSource() {
        return session.getDataSource();
    }

    /** 由 session.close 完成当前操作。 */
    public void close() {
        session.close();
    }
}

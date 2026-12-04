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
package com.alibaba.druid.pool.xa;

import com.alibaba.druid.pool.DruidPooledConnection;

import javax.sql.ConnectionEventListener;
import javax.sql.StatementEventListener;
import javax.sql.XAConnection;
import javax.transaction.xa.XAResource;

import java.sql.Connection;
import java.sql.SQLException;

public class DruidPooledXAConnection implements XAConnection {
    private DruidPooledConnection pooledConnection;
    private XAConnection xaConnection;

    /** 初始化 DruidPooledXAConnection，保存 pooledConnection、xaConnection。 */
    public DruidPooledXAConnection(DruidPooledConnection pooledConnection, XAConnection xaConnection) {
        this.pooledConnection = pooledConnection;
        this.xaConnection = xaConnection;

    }

    /** 向调用方提供当前对象持有的 Connection，底层引用保存在 pooledConnection。 */
    @Override
    public Connection getConnection() throws SQLException {
        return pooledConnection;
    }

    /** 由 pooledConnection.close 完成当前操作。 */
    @Override
    public void close() throws SQLException {
        pooledConnection.close();
    }

    /** 由 pooledConnection.addConnectionEventListener 完成当前操作。 */
    @Override
    public void addConnectionEventListener(ConnectionEventListener listener) {
        pooledConnection.addConnectionEventListener(listener);
    }

    /** 由 pooledConnection.removeConnectionEventListener 完成当前操作。 */
    @Override
    public void removeConnectionEventListener(ConnectionEventListener listener) {
        pooledConnection.removeConnectionEventListener(listener);
    }

    /** 由 pooledConnection.addStatementEventListener 完成当前操作。 */
    @Override
    public void addStatementEventListener(StatementEventListener listener) {
        pooledConnection.addStatementEventListener(listener);
    }

    /** 由 pooledConnection.removeStatementEventListener 完成当前操作。 */
    @Override
    public void removeStatementEventListener(StatementEventListener listener) {
        pooledConnection.removeStatementEventListener(listener);
    }

    /** 由 xaConnection.getXAResource 完成返回值计算。 */
    @Override
    public XAResource getXAResource() throws SQLException {
        return xaConnection.getXAResource();
    }

}

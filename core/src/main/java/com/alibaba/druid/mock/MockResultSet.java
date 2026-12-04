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
package com.alibaba.druid.mock;

import com.alibaba.druid.util.jdbc.ResultSetBase;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** 为测试或演示提供 MockResultSet，使上层可以在可控的 JDBC 调用环境中运行。对象持有 rowIndex、rows。 */
public class MockResultSet extends ResultSetBase implements ResultSet {
    private int rowIndex = -1;
    private List<Object[]> rows;

    /** 以 statement, new ArrayList&lt;Object[]&gt;() 委托给同类构造入口，复用其初始化逻辑。 */
    public MockResultSet(Statement statement) {
        this(statement, new ArrayList<Object[]>());
    }

    /** 初始化 MockResultSet，保存 rows。 */
    public MockResultSet(Statement statement, List<Object[]> rows) {
        super(statement);
        this.rows = rows;
        super.metaData = new MockResultSetMetaData();
    }

    /** 返回对象持有的 rows 集合，调用方取得的是同一个容器引用。 */
    public List<Object[]> getRows() {
        return rows;
    }

    @Override
    public synchronized boolean next() throws SQLException {
        if (closed) {
            throw new SQLException();
        }

        if (rowIndex < rows.size() - 1) {
            rowIndex++;
            return true;
        }
        return false;
    }

    @Override
    public ResultSetMetaData getMetaData() throws SQLException {
        if (closed) {
            throw new SQLException("resultSet closed");
        }

        return (MockResultSetMetaData) metaData;
    }

    public MockResultSetMetaData getMockMetaData() throws SQLException {
        return (MockResultSetMetaData) metaData;
    }

    public Object getObjectInternal(int columnIndex) {
        Object[] row = rows.get(rowIndex);
        Object obj = row[columnIndex - 1];
        return obj;
    }

    @Override
    public synchronized boolean previous() throws SQLException {
        if (closed) {
            throw new SQLException();
        }

        if (rowIndex >= 0) {
            rowIndex--;
            return true;
        }
        return false;
    }

    @Override
    public void updateObject(int columnIndex, Object x) throws SQLException {
        Object[] row = rows.get(rowIndex);
        row[columnIndex - 1] = x;
    }

}

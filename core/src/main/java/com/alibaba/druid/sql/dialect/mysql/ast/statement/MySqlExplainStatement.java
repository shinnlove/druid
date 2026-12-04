/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLExplainStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** mysql 方言的 EXPLAIN 语句节点，保存 describe、表名、列名等。 */
public class MySqlExplainStatement extends SQLExplainStatement implements MySqlStatement {
    private boolean describe;
    private SQLName tableName;
    private SQLName columnName;
    private SQLExpr wild;
    private SQLExpr connectionId;

    private boolean distributeInfo; // for ads

    /** 构造时将 mysql 方言传给父类作为解析或输出上下文。 */
    public MySqlExplainStatement() {
        super(DbType.mysql);
    }

    /** 通过父类构造入口传递 dbType。 */
    public MySqlExplainStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 MySqlExplainStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            // tbl_name [col_name | wild]
            if (tableName != null) {
                tableName.accept(visitor);

                if (columnName != null) {
                    columnName.accept(visitor);
                } else if (wild != null) {
                    wild.accept(visitor);
                }
            } else {
                // {explainable_stmt | FOR CONNECTION connection_id}
                if (connectionId != null) {
                    connectionId.accept(visitor);
                } else {
                    if (statement != null) {
                        statement.accept(visitor);
                    }
                }
            }
        }

        visitor.endVisit(this);
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 由 SQLUtils.toMySqlString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toMySqlString(this);
    }

    /** 读取 MySqlExplainStatement 上保存的 describe 标志。 */
    public boolean isDescribe() {
        return describe;
    }

    /** 将 describe 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDescribe(boolean describe) {
        this.describe = describe;
    }

    /** 取得表名对应的 SQLName 子结构。 */
    public SQLName getTableName() {
        return tableName;
    }

    /** 把传入的 SQLName 直接保存为表名。 */
    public void setTableName(SQLName tableName) {
        this.tableName = tableName;
    }

    /** 取得列名对应的 SQLName 子结构。 */
    public SQLName getColumnName() {
        return columnName;
    }

    /** 把传入的 SQLName 直接保存为列名。 */
    public void setColumnName(SQLName columnName) {
        this.columnName = columnName;
    }

    /** 取得 wild 对应的 SQLExpr 子结构。 */
    public SQLExpr getWild() {
        return wild;
    }

    /** 把传入的 SQLExpr 直接保存为 wild。 */
    public void setWild(SQLExpr wild) {
        this.wild = wild;
    }

    /** 取得 connectionId 对应的 SQLExpr 子结构。 */
    public SQLExpr getConnectionId() {
        return connectionId;
    }

    /** 把传入的 SQLExpr 直接保存为 connectionId。 */
    public void setConnectionId(SQLExpr connectionId) {
        this.connectionId = connectionId;
    }

    /** 读取 MySqlExplainStatement 上保存的 distributeInfo 标志。 */
    public boolean isDistributeInfo() {
        return distributeInfo;
    }

    /** 将 distributeInfo 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDistributeInfo(boolean distributeInfo) {
        this.distributeInfo = distributeInfo;
    }
}

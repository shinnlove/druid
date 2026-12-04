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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 CREATE TABLE GROUP 语句节点，保存名称节点、IF NOT EXISTS 标志、partitionNum。 */
public class SQLCreateTableGroupStatement extends SQLStatementImpl implements SQLCreateStatement {
    protected SQLName name;
    protected boolean ifNotExists;
    protected SQLExpr partitionNum;

    public SQLCreateTableGroupStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLCreateTableGroupStatement(DbType dbType) {
        super(dbType);
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String getSchemaName() {
        if (name instanceof SQLPropertyExpr) {
            return SQLUtils.toMySqlString(((SQLPropertyExpr) name).getOwner());
        }
        return null;
    }

    public void setSchemaName(String name) {
        if (name != null) {
            this.name = new SQLPropertyExpr(name, getTableGroupName());
        }
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr、SQLIdentifierExpr、SQLCharExpr，对应分支可在此方法中定位。 */
    public String getTableGroupName() {
        if (name instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) name).getName();
        } else if (name instanceof SQLIdentifierExpr) {
            return ((SQLIdentifierExpr) name).getName();
        } else if (name instanceof SQLCharExpr) {
            return ((SQLCharExpr) name).getText();
        }
        return null;
    }

    /** 取得 partitionNum 对应的 SQLExpr 子结构。 */
    public SQLExpr getPartitionNum() {
        return partitionNum;
    }

    /** 设置 partitionNum，并把传入子节点的父引用指向当前 SQLCreateTableGroupStatement，使其能回溯所属语法结构。 */
    public void setPartitionNum(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partitionNum = x;
    }

    /** 将当前 SQLCreateTableGroupStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        return children;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

}

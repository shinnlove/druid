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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ARCHIVE TABLE 语句节点，保存表节点、类型标记、spIdList 列表等。 */
public class SQLArchiveTableStatement extends SQLStatementImpl {
    private SQLName table;

    private SQLName type;
    private List<SQLIntegerExpr> spIdList = new ArrayList<SQLIntegerExpr>();
    private List<SQLIntegerExpr> pIdList = new ArrayList<SQLIntegerExpr>();

    /** 将当前 SQLArchiveTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点、类型标记、spIdList 列表、pIdList 列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.table);
            acceptChild(visitor, this.type);

            acceptChild(visitor, spIdList);
            acceptChild(visitor, pIdList);
        }
        visitor.endVisit(this);
    }

    /** 取得表节点对应的 SQLName 子结构。 */
    public SQLName getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLArchiveTableStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLName table) {
        if (table != null) {
            table.setParent(this);
        }
        this.table = table;
    }

    /** 取得类型标记对应的 SQLName 子结构。 */
    public SQLName getType() {
        return type;
    }

    /** 设置类型标记，并把传入子节点的父引用指向当前 SQLArchiveTableStatement，使其能回溯所属语法结构。 */
    public void setType(SQLName type) {
        if (type != null) {
            type.setParent(this);
        }
        this.type = type;
    }

    /** 返回对象持有的 spIdList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLIntegerExpr> getSpIdList() {
        return spIdList;
    }

    /** 返回对象持有的 pIdList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLIntegerExpr> getpIdList() {
        return pIdList;
    }
}

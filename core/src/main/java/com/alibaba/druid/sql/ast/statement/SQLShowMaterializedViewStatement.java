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
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SHOW MATERIALIZED VIEW 语句节点，保存名称节点、LIKE 匹配条件。 */
public class SQLShowMaterializedViewStatement extends SQLStatementImpl implements SQLShowStatement {
    private SQLExpr name;
    private SQLCharExpr like;

    public SQLShowMaterializedViewStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLShowMaterializedViewStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLShowMaterializedViewStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、LIKE 匹配条件，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, like);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLShowMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setName(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 取得 LIKE 匹配条件对应的 SQLExpr 子结构。 */
    public SQLExpr getLike() {
        return like;
    }

    /** 设置 LIKE 匹配条件，并把传入子节点的父引用指向当前 SQLShowMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setLike(SQLCharExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.like = x;
    }

    /** 以子节点列表形式暴露名称节点、LIKE 匹配条件，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
            children.add(like);
        }
        return children;
    }

}

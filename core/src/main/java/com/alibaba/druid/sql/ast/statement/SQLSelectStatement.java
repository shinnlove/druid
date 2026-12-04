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
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 SELECT 语句节点，保存查询节点。 */
public class SQLSelectStatement extends SQLStatementImpl {
    protected SQLSelect select;

    public SQLSelectStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLSelectStatement(DbType dbType) {
        super(dbType);
    }

    public SQLSelectStatement(SQLSelect select) {
        this.setSelect(select);
    }

    public SQLSelectStatement(SQLSelect select, DbType dbType) {
        this(dbType);
        this.setSelect(select);
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return this.select;
    }

    /** 设置查询节点，并把传入子节点的父引用指向当前 SQLSelectStatement，使其能回溯所属语法结构。 */
    public void setSelect(SQLSelect select) {
        if (select != null) {
            select.setParent(this);
        }
        this.select = select;
    }

    /** 复用同名重载，实际传入 buf。 */
    public void output(StringBuilder buf) {
        this.select.output(buf);
    }

    /** 将当前 SQLSelectStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.select != null) {
                this.select.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLSelectStatement 的副本，查询节点、h 使用各自的 clone 复制。 */
    public SQLSelectStatement clone() {
        SQLSelectStatement x = new SQLSelectStatement();
        x.dbType = dbType;
        x.afterSemi = afterSemi;
        if (select != null) {
            x.setSelect(select.clone());
        }
        if (headHints != null) {
            for (SQLCommentHint h : headHints) {
                SQLCommentHint h2 = h.clone();
                h2.setParent(x);
                if (x.headHints == null) {
                    x.headHints = new ArrayList<SQLCommentHint>(headHints.size());
                }
                x.headHints.add(h2);
            }
        }
        return x;
    }

    /** 以子节点列表形式暴露查询节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(select);
    }

    /** 比较节点时使用查询节点。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLSelectStatement that = (SQLSelectStatement) o;

        return select != null ? select.equals(that.select) : that.select == null;
    }

    /** 按查询节点组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        return select != null ? select.hashCode() : 0;
    }

    /** 由 select.computeSelecteListAlias 完成返回值计算。 */
    public List<String> computeSelecteListAlias() {
        return select.computeSelecteListAlias();
    }

    /** 由 select.addWhere 完成返回值计算。 */
    public boolean addWhere(SQLExpr where) {
        return select.addWhere(where);
    }

    public void addBeforeComment(String comment) {
        if (headHints == null && attributes == null && select.hints == null && select.getBeforeCommentsDirect() == null) {
            SQLSelectQueryBlock queryBlock = select.getQueryBlock();
            List<String> queryBlockBeforeComments = queryBlock.getBeforeCommentsDirect();
            if (queryBlockBeforeComments != null) {
                queryBlockBeforeComments.add(comment);
                return;
            }
        }
        super.addBeforeComment(comment);
    }
}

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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 EXPLAIN ANALYZE 语句节点，保存查询节点。 */
public class SQLExplainAnalyzeStatement extends SQLStatementImpl {
    protected SQLSelect select;

    public SQLExplainAnalyzeStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLExplainAnalyzeStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLExplainAnalyzeStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问查询节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, select);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露查询节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (select != null) {
            children.add(select);
        }
        return children;
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return select;
    }

    /** 把传入的 SQLSelect 直接保存为查询节点。 */
    public void setSelect(SQLSelect select) {
        this.select = select;
    }
}

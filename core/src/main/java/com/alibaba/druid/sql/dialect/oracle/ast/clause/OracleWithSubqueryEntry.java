package com.alibaba.druid.sql.dialect.oracle.ast.clause;

import com.alibaba.druid.sql.ast.statement.SQLWithSubqueryClause.Entry;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObject;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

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
/** oracle 方言的 WITH SUBQUERY ENTRY 语法节点，保存 searchClause、cycleClause。 */
public class OracleWithSubqueryEntry extends Entry implements OracleSQLObject {
    private SearchClause searchClause;
    private CycleClause cycleClause;

    /** 取得 cycleClause 的 CycleClause 表示，供解析后的节点读取使用。 */
    public CycleClause getCycleClause() {
        return cycleClause;
    }

    /** 设置 cycleClause，并把传入子节点的父引用指向当前 OracleWithSubqueryEntry，使其能回溯所属语法结构。 */
    public void setCycleClause(CycleClause cycleClause) {
        if (cycleClause != null) {
            cycleClause.setParent(this);
        }
        this.cycleClause = cycleClause;
    }

    /** 取得 searchClause 的 SearchClause 表示，供解析后的节点读取使用。 */
    public SearchClause getSearchClause() {
        return searchClause;
    }

    /** 设置 searchClause，并把传入子节点的父引用指向当前 OracleWithSubqueryEntry，使其能回溯所属语法结构。 */
    public void setSearchClause(SearchClause searchClause) {
        if (searchClause != null) {
            searchClause.setParent(this);
        }
        this.searchClause = searchClause;
    }

    /** 将当前 OracleWithSubqueryEntry 交给 OracleASTVisitor。访问器要求继续时，依次访问列清单、子查询、searchClause、cycleClause，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
            acceptChild(visitor, subQuery);
            acceptChild(visitor, searchClause);
            acceptChild(visitor, cycleClause);
        }
        visitor.endVisit(this);
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前节点内容复制到目标对象，searchClause、cycleClause 使用各自的 clone 复制。 */
    public void cloneTo(OracleWithSubqueryEntry x) {
        super.cloneTo(x);

        if (searchClause != null) {
            setSearchClause(searchClause.clone());
        }

        if (cycleClause != null) {
            setCycleClause(cycleClause.clone());
        }
    }

    /** 新建 OracleWithSubqueryEntry，交给 cloneTo 复制节点内容后返回。 */
    public OracleWithSubqueryEntry clone() {
        OracleWithSubqueryEntry x = new OracleWithSubqueryEntry();
        cloneTo(x);
        return x;
    }
}

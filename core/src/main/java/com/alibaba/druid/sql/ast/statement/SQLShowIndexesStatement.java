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

import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.List;

/** 通用 SQL 的 SHOW INDEXES 语句节点，保存表节点、提示列表、WHERE 筛选条件等。 */
public class SQLShowIndexesStatement extends SQLStatementImpl implements SQLShowStatement {
    private SQLExprTableSource table;
    private List<SQLCommentHint> hints;
    private SQLExpr where;
    private String type;

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(table)。 */
    public void setTable(SQLName table) {
        setTable(new SQLExprTableSource(table));
    }

    /** 把传入的 SQLExprTableSource 直接保存为表节点。 */
    public void setTable(SQLExprTableSource table) {
        this.table = table;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public SQLName getDatabase() {
        SQLExpr expr = table.getExpr();
        if (expr instanceof SQLPropertyExpr) {
            return (SQLName) ((SQLPropertyExpr) expr).getOwner();
        }
        return null;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 把传入的 SQLExpr 直接保存为 WHERE 筛选条件。 */
    public void setWhere(SQLExpr where) {
        this.where = where;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public String getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(String type) {
        this.type = type;
    }

    /** 由 table.setSchema 完成当前操作。 */
    public void setDatabase(String database) {
        table.setSchema(database);
    }

    /** 将当前 SQLShowIndexesStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点、WHERE 筛选条件，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, table);
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }
}

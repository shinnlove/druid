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
package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

/** odps 方言的 ADD STATISTIC 语句节点，保存表节点、statisticClause。 */
public class OdpsAddStatisticStatement extends OdpsStatementImpl implements SQLAlterStatement {
    private SQLExprTableSource table;

    private OdpsStatisticClause statisticClause;

    /** 将当前 OdpsAddStatisticStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问表节点，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, table);
        }
        visitor.endVisit(this);
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    public void setTable(SQLExprTableSource table) {
        if (table != null) {
            table.setParent(table);
        }
        this.table = table;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(table)。 */
    public void setTable(SQLName table) {
        this.setTable(new SQLExprTableSource(table));
    }

    /** 取得 statisticClause 对应的 OdpsStatisticClause 子结构。 */
    public OdpsStatisticClause getStatisticClause() {
        return statisticClause;
    }

    /** 把传入的 OdpsStatisticClause 直接保存为 statisticClause。 */
    public void setStatisticClause(OdpsStatisticClause statisticClause) {
        this.statisticClause = statisticClause;
    }
}

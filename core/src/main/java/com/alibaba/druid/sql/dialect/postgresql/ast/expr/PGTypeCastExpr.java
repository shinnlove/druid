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
package com.alibaba.druid.sql.dialect.postgresql.ast.expr;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLCastExpr;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** postgresql 方言的 TYPE CAST 表达式节点。 */
public class PGTypeCastExpr extends SQLCastExpr implements PGExpr {
    public PGTypeCastExpr() {
    }

    /** 通过父类构造入口传递 expr, dataType。 */
    public PGTypeCastExpr(SQLExpr expr, SQLDataType dataType) {
        super(expr, dataType);
    }

    /** 将当前 PGTypeCastExpr 交给 PGASTVisitor。访问器要求继续时，依次访问表达式、SQL 数据类型，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.expr);
            acceptChild(visitor, this.dataType);
        }
        visitor.endVisit(this);
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
            return;
        }

        super.accept0(visitor);
    }

    /** 构造 PGTypeCastExpr 的副本，表达式、SQL 数据类型使用各自的 clone 复制。 */
    @Override
    public PGTypeCastExpr clone() {
        PGTypeCastExpr x = new PGTypeCastExpr();
        x.isTry = isTry;
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        if (dataType != null) {
            x.setDataType(dataType.clone());
        }
        return x;
    }

    /** 由 SQLUtils.toPGString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toPGString(this);
    }
}

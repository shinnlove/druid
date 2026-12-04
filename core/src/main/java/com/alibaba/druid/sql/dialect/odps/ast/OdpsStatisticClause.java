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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

/** odps 方言的 STATISTIC 语法节点。 */
public abstract class OdpsStatisticClause extends OdpsObjectImpl {
    /** odps 方言的 COLUMN STATISTIC 语法节点，保存列节点。 */
    public abstract static class ColumnStatisticClause extends OdpsStatisticClause {
        protected SQLName column;

        /** 取得列节点对应的 SQLName 子结构。 */
        public SQLName getColumn() {
            return column;
        }

        /** 设置列节点，并把传入子节点的父引用指向当前 ColumnStatisticClause，使其能回溯所属语法结构。 */
        public void setColumn(SQLName column) {
            if (column != null) {
                column.setParent(this);
            }
            this.column = column;
        }

    }

    /** odps 方言的 NULL VALUE 语法节点。 */
    public static class NullValue extends ColumnStatisticClause {
        /** 将当前 NullValue 交给 OdpsASTVisitor。访问器要求继续时，依次访问列节点，最后回调 endVisit。 */
        @Override
        public void accept0(OdpsASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, column);
            }
            visitor.endVisit(this);
        }
    }

    /** odps 方言的 COLUMN SUM 语法节点。 */
    public static class ColumnSum extends ColumnStatisticClause {
        /** 将当前 ColumnSum 交给 OdpsASTVisitor。访问器要求继续时，依次访问列节点，最后回调 endVisit。 */
        @Override
        public void accept0(OdpsASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, column);
            }
            visitor.endVisit(this);
        }
    }

    /** odps 方言的 COLUMN MIN 语法节点。 */
    public static class ColumnMin extends ColumnStatisticClause {
        /** 将当前 ColumnMin 交给 OdpsASTVisitor。访问器要求继续时，依次访问列节点，最后回调 endVisit。 */
        @Override
        public void accept0(OdpsASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, column);
            }
            visitor.endVisit(this);
        }
    }

    /** odps 方言的 DISTINCT VALUE 语法节点。 */
    public static class DistinctValue extends ColumnStatisticClause {
        /** 将当前 DistinctValue 交给 OdpsASTVisitor。访问器要求继续时，依次访问列节点，最后回调 endVisit。 */
        @Override
        public void accept0(OdpsASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, column);
            }
            visitor.endVisit(this);
        }
    }

    /** odps 方言的 COLUMN MAX 语法节点。 */
    public static class ColumnMax extends ColumnStatisticClause {
        /** 将当前 ColumnMax 交给 OdpsASTVisitor。访问器要求继续时，依次访问列节点，最后回调 endVisit。 */
        @Override
        public void accept0(OdpsASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, column);
            }
            visitor.endVisit(this);
        }
    }

    /** odps 方言的 EXPRESSION CONDITION 表达式节点，保存表达式。 */
    public static class ExpressionCondition extends OdpsStatisticClause {
        private SQLExpr expr;

        /** 取得表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getExpr() {
            return expr;
        }

        /** 设置表达式，并把传入子节点的父引用指向当前 ExpressionCondition，使其能回溯所属语法结构。 */
        public void setExpr(SQLExpr expr) {
            if (expr != null) {
                expr.setParent(this);
            }
            this.expr = expr;
        }

        /** 将当前 ExpressionCondition 交给 OdpsASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
        @Override
        public void accept0(OdpsASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, expr);
            }
            visitor.endVisit(this);
        }
    }

    /** odps 方言的 TABLE COUNT 语法节点。 */
    public static class TableCount extends OdpsStatisticClause {
        /** 将当前 TableCount 交给 OdpsASTVisitor，最后回调 endVisit。 */
        @Override
        public void accept0(OdpsASTVisitor visitor) {
            visitor.visit(this);
            visitor.endVisit(this);
        }

    }
}

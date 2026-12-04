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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 IF 语句节点，保存条件表达式、语句列表、elseIfList 列表等。 */
public class SQLIfStatement extends SQLStatementImpl implements SQLReplaceable {
    private SQLExpr condition;
    private List<SQLStatement> statements = new ArrayList<SQLStatement>();
    private List<ElseIf> elseIfList = new ArrayList<ElseIf>();
    private Else elseItem;

    /** 构造 SQLIfStatement 的副本，stmt、o、elseItem 使用各自的 clone 复制。 */
    public SQLIfStatement clone() {
        SQLIfStatement x = new SQLIfStatement();

        for (SQLStatement stmt : statements) {
            SQLStatement stmt2 = stmt.clone();
            stmt2.setParent(x);
            x.statements.add(stmt2);
        }
        for (ElseIf o : elseIfList) {
            ElseIf o2 = o.clone();
            o2.setParent(x);
            x.elseIfList.add(o2);
        }
        if (elseItem != null) {
            x.setElseItem(elseItem.clone());
        }

        return x;
    }

    /** 将当前 SQLIfStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (condition != null) {
                condition.accept(visitor);
            }

            for (int i = 0; i < statements.size(); i++) {
                statements.get(i)
                        .accept(visitor);
            }

            for (int i = 0; i < elseIfList.size(); i++) {
                elseIfList.get(i)
                        .accept(visitor);
            }

            if (elseItem != null) {
                elseItem.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 取得条件表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getCondition() {
        return condition;
    }

    /** 设置条件表达式，并把传入子节点的父引用指向当前 SQLIfStatement，使其能回溯所属语法结构。 */
    public void setCondition(SQLExpr condition) {
        if (condition != null) {
            condition.setParent(this);
        }
        this.condition = condition;
    }

    /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getStatements() {
        return statements;
    }

    /** 追加语句对象，并把传入子节点的父引用指向当前 SQLIfStatement，使其能回溯所属语法结构。 */
    public void addStatement(SQLStatement statement) {
        if (statement != null) {
            statement.setParent(this);
        }
        this.statements.add(statement);
    }

    /** 返回对象持有的 elseIfList 集合，调用方取得的是同一个容器引用。 */
    public List<ElseIf> getElseIfList() {
        return elseIfList;
    }

    /** 取得 elseItem 的 Else 表示，供解析后的节点读取使用。 */
    public Else getElseItem() {
        return elseItem;
    }

    /** 设置 elseItem，并把传入子节点的父引用指向当前 SQLIfStatement，使其能回溯所属语法结构。 */
    public void setElseItem(Else elseItem) {
        if (elseItem != null) {
            elseItem.setParent(this);
        }
        this.elseItem = elseItem;
    }

    /** 按原子节点引用定位可替换项，可更新条件表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (condition == expr) {
            setCondition(target);
            return true;
        }

        return false;
    }

    /** 通用 SQL 的 ELSE IF 语法节点，保存条件表达式、语句列表、isConcatenated。 */
    public static class ElseIf extends SQLObjectImpl implements SQLReplaceable {
        private SQLExpr condition;
        private List<SQLStatement> statements = new ArrayList<SQLStatement>();
        private boolean isConcatenated;

        /** 读取 ElseIf 上保存的 isConcatenated 标志。 */
        public boolean isConcatenated() {
            return isConcatenated;
        }

        /** 将 isConcatenated 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setConcatenated(boolean isConcatenated) {
            this.isConcatenated = isConcatenated;
        }

        /** 将当前 ElseIf 交给 SQLASTVisitor。访问器要求继续时，依次访问条件表达式、语句列表，最后回调 endVisit。 */
        @Override
        public void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, condition);
                acceptChild(visitor, statements);
            }
            visitor.endVisit(this);
        }

        /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
        public List<SQLStatement> getStatements() {
            return statements;
        }

        /** 更新语句列表，后续读取使用当前字段 statements。 */
        public void setStatements(List<SQLStatement> statements) {
            this.statements = statements;
        }

        /** 取得条件表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getCondition() {
            return condition;
        }

        /** 设置条件表达式，并把传入子节点的父引用指向当前 ElseIf，使其能回溯所属语法结构。 */
        public void setCondition(SQLExpr condition) {
            if (condition != null) {
                condition.setParent(this);
            }
            this.condition = condition;
        }

        /** 按原子节点引用定位可替换项，可更新条件表达式。 */
        @Override
        public boolean replace(SQLExpr expr, SQLExpr target) {
            if (condition == expr) {
                setCondition(target);
                return true;
            }

            return false;
        }

        /** 构造 ElseIf 的副本，条件表达式、stmt 使用各自的 clone 复制。 */
        public ElseIf clone() {
            ElseIf x = new ElseIf();

            if (condition != null) {
                x.setCondition(condition.clone());
            }
            for (SQLStatement stmt : statements) {
                SQLStatement stmt2 = stmt.clone();
                stmt2.setParent(x);
                x.statements.add(stmt2);
            }

            return x;
        }
    }

    /** 通用 SQL 的 ELSE 语法节点，保存语句列表。 */
    public static class Else extends SQLObjectImpl {
        private List<SQLStatement> statements = new ArrayList<SQLStatement>();

        /** 将当前 Else 交给 SQLASTVisitor。访问器要求继续时，依次访问语句列表，最后回调 endVisit。 */
        @Override
        public void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, statements);
            }
            visitor.endVisit(this);
        }

        /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
        public List<SQLStatement> getStatements() {
            return statements;
        }

        /** 更新语句列表，后续读取使用当前字段 statements。 */
        public void setStatements(List<SQLStatement> statements) {
            this.statements = statements;
        }

        /** 构造 Else 的副本，stmt 使用各自的 clone 复制。 */
        public Else clone() {
            Else x = new Else();
            for (SQLStatement stmt : statements) {
                SQLStatement stmt2 = stmt.clone();
                stmt2.setParent(x);
                x.statements.add(stmt2);
            }
            return x;
        }
    }
}

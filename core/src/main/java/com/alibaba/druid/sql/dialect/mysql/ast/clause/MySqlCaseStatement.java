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
package com.alibaba.druid.sql.dialect.mysql.ast.clause;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLIfStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlStatementImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 CASE 语句节点，保存条件表达式、whenList 列表、elseItem。
 *
 * @author zz [455910092@qq.com]
 */
public class MySqlCaseStatement extends MySqlStatementImpl {
    //case expr
    private SQLExpr condition;
    //when statement list
    private List<MySqlWhenStatement> whenList = new ArrayList<MySqlWhenStatement>();
    //else statement
    private SQLIfStatement.Else elseItem;

    /** 取得条件表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getCondition() {
        return condition;
    }

    /** 把传入的 SQLExpr 直接保存为条件表达式。 */
    public void setCondition(SQLExpr condition) {
        this.condition = condition;
    }

    /** 返回对象持有的 whenList 集合，调用方取得的是同一个容器引用。 */
    public List<MySqlWhenStatement> getWhenList() {
        return whenList;
    }

    /** 更新 whenList 列表，后续读取使用当前字段 whenList。 */
    public void setWhenList(List<MySqlWhenStatement> whenList) {
        this.whenList = whenList;
    }

    /** 通过 this.whenList.add 更新内部集合，本次使用 stmt。 */
    public void addWhenStatement(MySqlWhenStatement stmt) {
        this.whenList.add(stmt);
    }

    /** 取得 elseItem 对应的 SQLIfStatement.Else 子结构。 */
    public SQLIfStatement.Else getElseItem() {
        return elseItem;
    }

    /** 把传入的 SQLIfStatement.Else 直接保存为 elseItem。 */
    public void setElseItem(SQLIfStatement.Else elseItem) {
        this.elseItem = elseItem;
    }

    /** 将当前 MySqlCaseStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问条件表达式、whenList 列表、elseItem，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, condition);
            acceptChild(visitor, whenList);
            acceptChild(visitor, elseItem);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 elseItem，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<>(whenList);
        if (elseItem != null) {
            children.add(elseItem);
        }
        return children;
    }

    /**
     * mysql 方言的 WHEN 语句节点，保存条件表达式、语句列表。
     *
     * case when statement
     *
     * @author zz
     */
    public static class MySqlWhenStatement extends MySqlObjectImpl {
        private SQLExpr condition;
        private List<SQLStatement> statements = new ArrayList<SQLStatement>();

        /** 将当前 MySqlWhenStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问条件表达式、语句列表，最后回调 endVisit。 */
        @Override
        public void accept0(MySqlASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, condition);
                acceptChild(visitor, statements);
            }
            visitor.endVisit(this);
        }

        /** 取得条件表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getCondition() {
            return condition;
        }

        /** 把传入的 SQLExpr 直接保存为条件表达式。 */
        public void setCondition(SQLExpr condition) {
            this.condition = condition;
        }

        /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
        public List<SQLStatement> getStatements() {
            return statements;
        }

        /** 更新语句列表，后续读取使用当前字段 statements。 */
        public void setStatements(List<SQLStatement> statements) {
            this.statements = statements;
        }

    }

}

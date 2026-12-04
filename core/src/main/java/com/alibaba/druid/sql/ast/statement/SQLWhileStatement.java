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

/**
 * 通用 SQL 的 WHILE 语句节点，保存条件表达式、语句列表、labelName。
 *
 * @author zz [455910092@qq.com]
 */
public class SQLWhileStatement extends SQLStatementImpl implements SQLReplaceable {
    //while expr
    private SQLExpr condition;
    private List<SQLStatement> statements = new ArrayList<SQLStatement>();
    //while label name
    private String labelName;

    /** 读取 SQLWhileStatement 保存的 labelName 字符串。 */
    public String getLabelName() {
        return labelName;
    }

    /** 将 labelName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    /** 将当前 SQLWhileStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问条件表达式、语句列表，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, condition);
            acceptChild(visitor, statements);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露条件表达式、语句列表，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        children.add(condition);
        children.addAll(this.statements);
        return children;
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

    /** 设置条件表达式，并把传入子节点的父引用指向当前 SQLWhileStatement，使其能回溯所属语法结构。 */
    public void setCondition(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.condition = x;
    }

    /** 构造 SQLWhileStatement 的副本，条件表达式、stmt 使用各自的 clone 复制。 */
    public SQLWhileStatement clone() {
        SQLWhileStatement x = new SQLWhileStatement();

        if (condition != null) {
            x.setCondition(condition.clone());
        }
        for (SQLStatement stmt : statements) {
            SQLStatement stmt2 = stmt.clone();
            stmt2.setParent(x);
            x.statements.add(stmt2);
        }
        x.labelName = labelName;
        return x;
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
}

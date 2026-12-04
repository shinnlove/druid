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
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlStatementImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 REPEAT 语句节点，保存 labelName、语句列表、条件表达式。
 *
 * @author zz [455910092@qq.com]
 */
public class MySqlRepeatStatement extends MySqlStatementImpl {
    private String labelName;

    private List<SQLStatement> statements = new ArrayList<SQLStatement>();

    private SQLExpr condition;

    /** 将当前 MySqlRepeatStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问语句列表、条件表达式，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, statements);
            acceptChild(visitor, condition);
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

    /** 读取 MySqlRepeatStatement 保存的 labelName 字符串。 */
    public String getLabelName() {
        return labelName;
    }

    /** 将 labelName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    /** 取得条件表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getCondition() {
        return condition;
    }

    /** 把传入的 SQLExpr 直接保存为条件表达式。 */
    public void setCondition(SQLExpr condition) {
        this.condition = condition;
    }
}

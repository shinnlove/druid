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
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLVariantRefExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 CALL 语句节点，保存 brace、outParameter、procedureName 等。 */
public class SQLCallStatement extends SQLStatementImpl {
    private boolean brace;

    private SQLVariantRefExpr outParameter;

    private SQLName procedureName;

    private final List<SQLExpr> parameters = new ArrayList<SQLExpr>();

    public SQLCallStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLCallStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得 outParameter 对应的 SQLVariantRefExpr 子结构。 */
    public SQLVariantRefExpr getOutParameter() {
        return outParameter;
    }

    /** 把传入的 SQLVariantRefExpr 直接保存为 outParameter。 */
    public void setOutParameter(SQLVariantRefExpr outParameter) {
        this.outParameter = outParameter;
    }

    /** 取得 procedureName 对应的 SQLName 子结构。 */
    public SQLName getProcedureName() {
        return procedureName;
    }

    /** 把传入的 SQLName 直接保存为 procedureName。 */
    public void setProcedureName(SQLName procedureName) {
        this.procedureName = procedureName;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getParameters() {
        return parameters;
    }

    /** 读取 SQLCallStatement 上保存的 brace 标志。 */
    public boolean isBrace() {
        return brace;
    }

    /** 将 brace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBrace(boolean brace) {
        this.brace = brace;
    }

    /** 将当前 SQLCallStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 outParameter、procedureName、参数列表，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.outParameter);
            acceptChild(visitor, this.procedureName);
            acceptChild(visitor, this.parameters);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 outParameter、procedureName、参数列表，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        children.add(outParameter);
        children.add(procedureName);
        children.addAll(parameters);
        return children;
    }
}

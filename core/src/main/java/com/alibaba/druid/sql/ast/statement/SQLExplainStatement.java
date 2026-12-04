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
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 EXPLAIN 语句节点，保存类型标记、format、extended 等。 */
public class SQLExplainStatement extends SQLStatementImpl {
    protected String type;
    protected String format;
    protected boolean extended;
    protected boolean dependency;
    protected boolean authorization;
    protected boolean optimizer;
    protected SQLStatement statement;
    protected List<SQLCommentHint> hints;
    protected boolean parenthesis;

    public SQLExplainStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLExplainStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得语句对象对应的 SQLStatement 子结构。 */
    public SQLStatement getStatement() {
        return statement;
    }

    /** 设置语句对象，并把传入子节点的父引用指向当前 SQLExplainStatement，使其能回溯所属语法结构。 */
    public void setStatement(SQLStatement statement) {
        if (statement != null) {
            statement.setParent(this);
        }
        this.statement = statement;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public String getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(String type) {
        this.type = type;
    }

    /** 将当前 SQLExplainStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问语句对象，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, statement);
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

    /** 以子节点列表形式暴露语句对象，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (statement != null) {
            children.add(statement);
        }
        return children;
    }

    /** 读取 SQLExplainStatement 上保存的 extended 标志。 */
    public boolean isExtended() {
        return extended;
    }

    /** 将 extended 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExtended(boolean extended) {
        this.extended = extended;
    }

    /** 读取 SQLExplainStatement 上保存的 dependency 标志。 */
    public boolean isDependency() {
        return dependency;
    }

    /** 将 dependency 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDependency(boolean dependency) {
        this.dependency = dependency;
    }

    /** 读取 SQLExplainStatement 上保存的 authorization 标志。 */
    public boolean isAuthorization() {
        return authorization;
    }

    /** 将 authorization 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAuthorization(boolean authorization) {
        this.authorization = authorization;
    }

    /** 读取 SQLExplainStatement 上保存的 optimizer 标志。 */
    public boolean isOptimizer() {
        return optimizer;
    }

    /** 将 optimizer 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOptimizer(boolean optimizer) {
        this.optimizer = optimizer;
    }

    public String getFormat() {
        return format;
    }

    /** 将 format 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setFormat(String format) {
        this.format = format;
    }

    /** 读取 SQLExplainStatement 上保存的 parenthesis 标志。 */
    public boolean isParenthesis() {
        return parenthesis;
    }

    /** 将 parenthesis 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setParenthesis(boolean parenthesis) {
        this.parenthesis = parenthesis;
    }
}

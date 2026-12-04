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
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 LOOP 语句节点，保存 labelName、语句列表。 */
public class SQLLoopStatement extends SQLStatementImpl {
    private String labelName;

    private final List<SQLStatement> statements = new ArrayList<SQLStatement>();

    /** 将当前 SQLLoopStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问语句列表，最后回调 endVisit。 */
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

    /** 返回 labelName 字段，同一属性也由 clone 访问。 */
    public String getLabelName() {
        return labelName;
    }

    /** 更新 labelName，同一字段也在 clone 中使用。 */
    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    /** 追加语句对象，并把传入子节点的父引用指向当前 SQLLoopStatement，使其能回溯所属语法结构。 */
    public void addStatement(SQLStatement stmt) {
        if (stmt != null) {
            stmt.setParent(this);
        }
        statements.add(stmt);
    }

    /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return statements;
    }

    /** 构造 SQLLoopStatement 的副本，提示元素使用各自的 clone 复制。 */
    @Override
    public SQLLoopStatement clone() {
        SQLLoopStatement x = new SQLLoopStatement();

        x.setLabelName(this.labelName);

        x.setAfterSemi(this.afterSemi);

        x.setDbType(this.dbType);

        for (SQLStatement item : statements) {
            SQLStatement item2 = item.clone();
            item2.setParent(x);
            x.statements.add(item2);
        }

        if (this.headHints != null) {
            List<SQLCommentHint> headHintsClone = new ArrayList<SQLCommentHint>(this.headHints.size());
            for (SQLCommentHint hint : headHints) {
                SQLCommentHint h2 = hint.clone();
                h2.setParent(x);
                headHintsClone.add(h2);
            }
            x.setHeadHints(headHintsClone);
        }

        return x;
    }
}

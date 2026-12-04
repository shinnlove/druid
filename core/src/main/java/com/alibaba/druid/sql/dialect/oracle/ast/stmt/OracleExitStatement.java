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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 EXIT 语句节点，保存 label、WHEN 条件。 */
public class OracleExitStatement extends OracleStatementImpl {
    private String label;

    private SQLExpr when;

    /** 取得 WHEN 条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhen() {
        return when;
    }

    /** 设置 WHEN 条件，并把传入子节点的父引用指向当前 OracleExitStatement，使其能回溯所属语法结构。 */
    public void setWhen(SQLExpr when) {
        if (when != null) {
            when.setParent(this);
        }
        this.when = when;
    }

    /** 将当前 OracleExitStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 WHEN 条件，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, when);
        }
        visitor.endVisit(this);
    }

    /** 返回 label 字段，同一属性也由 clone 访问。 */
    public String getLabel() {
        return label;
    }

    /** 更新 label，同一字段也在 clone 中使用。 */
    public void setLabel(String label) {
        this.label = label;
    }

    /** 构造 OracleExitStatement 的副本，WHEN 条件、提示元素使用各自的 clone 复制。 */
    @Override
    public OracleExitStatement clone() {
        OracleExitStatement x = new OracleExitStatement();

        x.setLabel(this.label);

        x.setAfterSemi(this.afterSemi);

        x.setDbType(this.dbType);

        if (when != null) {
            x.setWhen(when.clone());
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

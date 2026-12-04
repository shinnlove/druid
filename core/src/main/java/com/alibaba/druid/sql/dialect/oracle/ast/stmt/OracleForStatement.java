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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLForStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oracle 方言的 FOR 语句节点，保存 all、endLabel。 */
public class OracleForStatement extends SQLForStatement implements OracleStatement {
    private boolean all;

    private SQLName endLabel;

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof OracleASTVisitor) {
            accept0((OracleASTVisitor) v);
            return;
        }

        super.accept0(v);
    }

    /** 将当前 OracleForStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问索引、range、语句列表，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, index);
            acceptChild(v, range);
            acceptChild(v, statements);
        }
        v.endVisit(this);
    }

    /** 读取 OracleForStatement 上保存的 all 标志。 */
    public boolean isAll() {
        return all;
    }

    /** 将 all 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAll(boolean all) {
        this.all = all;
    }

    /** 取得 endLabel 对应的 SQLName 子结构。 */
    public SQLName getEndLabel() {
        return endLabel;
    }

    /** 设置 endLabel，并把传入子节点的父引用指向当前 OracleForStatement，使其能回溯所属语法结构。 */
    public void setEndLabel(SQLName endLabel) {
        if (endLabel != null) {
            endLabel.setParent(this);
        }
        this.endLabel = endLabel;
    }

    /** 构造 OracleForStatement 的副本，索引、range、stmt 等使用各自的 clone 复制。 */
    public OracleForStatement clone() {
        OracleForStatement x = new OracleForStatement();
        if (index != null) {
            x.setIndex(index.clone());
        }
        if (range != null) {
            x.setRange(range.clone());
        }
        for (SQLStatement stmt : statements) {
            SQLStatement stmt2 = stmt.clone();
            stmt2.setParent(x);
            x.statements.add(stmt2);
        }
        x.all = all;
        if (endLabel != null) {
            x.setEndLabel(endLabel.clone());
        }
        return x;
    }
}

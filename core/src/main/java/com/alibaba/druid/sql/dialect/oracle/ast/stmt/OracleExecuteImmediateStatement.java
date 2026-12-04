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

import com.alibaba.druid.sql.ast.SQLArgument;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLExecuteImmediateStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 EXECUTE IMMEDIATE 语句节点，保存实参列表、returnInto。 */
public class OracleExecuteImmediateStatement extends SQLExecuteImmediateStatement implements OracleStatement {
    private final List<SQLArgument> arguments = new ArrayList<SQLArgument>();

    private final List<SQLExpr> returnInto = new ArrayList<SQLExpr>();

    public OracleExecuteImmediateStatement() {
    }

    public OracleExecuteImmediateStatement(String dynamicSql) {
        this.setDynamicSql(dynamicSql);
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof OracleASTVisitor) {
            accept0((OracleASTVisitor) v);
            return;
        }
        super.accept0(v);
    }

    /** 将当前 OracleExecuteImmediateStatement 交给 OracleASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }

    /** 将当前节点内容复制到目标对象，arg 使用各自的 clone 复制。 */
    protected OracleExecuteImmediateStatement cloneTo(OracleExecuteImmediateStatement x) {
        super.cloneTo(x);

        for (SQLArgument arg : arguments) {
            SQLArgument a2 = arg.clone();
            a2.setParent(x);
            x.arguments.add(a2);
        }

        for (SQLExpr e : returnInto) {
            SQLExpr e2 = e.clone();
            e2.setParent(x);
            x.returnInto.add(e2);
        }
        return x;
    }

    /** 新建 OracleExecuteImmediateStatement，交给 cloneTo 复制节点内容后返回。 */
    public OracleExecuteImmediateStatement clone() {
        OracleExecuteImmediateStatement x = new OracleExecuteImmediateStatement();
        cloneTo(x);
        return x;
    }

    /** 返回对象持有的 arguments 集合，调用方取得的是同一个容器引用。 */
    public List<SQLArgument> getArguments() {
        return arguments;
    }

    /** 返回对象持有的 returnInto 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getReturnInto() {
        return returnInto;
    }
}

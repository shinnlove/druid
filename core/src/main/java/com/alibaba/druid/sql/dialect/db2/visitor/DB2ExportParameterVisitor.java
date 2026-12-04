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
package com.alibaba.druid.sql.dialect.db2.visitor;

import com.alibaba.druid.sql.ast.SQLOrderBy;
import com.alibaba.druid.sql.ast.expr.SQLBetweenExpr;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOpExpr;
import com.alibaba.druid.sql.ast.expr.SQLInListExpr;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectGroupByClause;
import com.alibaba.druid.sql.ast.statement.SQLSelectItem;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2CreateTableStatement;
import com.alibaba.druid.sql.visitor.ExportParameterVisitor;
import com.alibaba.druid.sql.visitor.ExportParameterVisitorUtils;

import java.util.ArrayList;
import java.util.List;

/** 将 db2 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class DB2ExportParameterVisitor extends DB2OutputVisitor implements ExportParameterVisitor {
    /**
     * true= if require parameterized sql output
     */
    private final boolean requireParameterizedOutput;

    /** 初始化 DB2ExportParameterVisitor，保存参数列表、requireParameterizedOutput。 */
    public DB2ExportParameterVisitor(final List<Object> parameters,
                                     final StringBuilder appender,
                                     final boolean wantParameterizedOutput) {
        super(appender, true);
        this.parameters = parameters;
        this.requireParameterizedOutput = wantParameterizedOutput;
    }

    /** 以 new ArrayList&lt;Object&gt;() 委托给同类构造入口，复用其初始化逻辑。 */
    public DB2ExportParameterVisitor() {
        this(new ArrayList<Object>());
    }

    /** 以 parameters, new StringBuilder(), false 委托给同类构造入口，复用其初始化逻辑。 */
    public DB2ExportParameterVisitor(final List<Object> parameters) {
        this(parameters, new StringBuilder(), false);
    }

    /** 以 new ArrayList&lt;Object&gt;(), appender, true 委托给同类构造入口，复用其初始化逻辑。 */
    public DB2ExportParameterVisitor(final StringBuilder appender) {
        this(new ArrayList<Object>(), appender, true);
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<Object> getParameters() {
        return parameters;
    }

    /** 处理 SQLSelectItem 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLSelectItem x) {
        if (requireParameterizedOutput) {
            return super.visit(x);
        }
        return false;
    }

    /** 处理 SQLOrderBy 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLOrderBy x) {
        if (requireParameterizedOutput) {
            return super.visit(x);
        }
        return false;
    }

    /** 处理 SQLSelectGroupByClause 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLSelectGroupByClause x) {
        if (requireParameterizedOutput) {
            return super.visit(x);
        }
        return false;
    }

    /** 访问 SQLMethodInvokeExpr 时读取实参列表，由此处理该语法分支。 */
    @Override
    public boolean visit(SQLMethodInvokeExpr x) {
        if (requireParameterizedOutput) {
            return super.visit(x);
        }
        ExportParameterVisitorUtils.exportParamterAndAccept(this.parameters, x.getArguments());
        return true;
    }

    /** 访问 SQLInListExpr 时读取 targetList 列表，由此处理该语法分支。 */
    @Override
    public boolean visit(SQLInListExpr x) {
        if (requireParameterizedOutput) {
            return super.visit(x);
        }

        ExportParameterVisitorUtils.exportParamterAndAccept(this.parameters, x.getTargetList());
        return true;
    }

    @Override
    public boolean visit(SQLBetweenExpr x) {
        if (requireParameterizedOutput) {
            return super.visit(x);
        }

        ExportParameterVisitorUtils.exportParameter(this.parameters, x);
        return true;
    }

    public boolean visit(SQLBinaryOpExpr x) {
        if (requireParameterizedOutput) {
            return super.visit(x);
        }
        ExportParameterVisitorUtils.exportParameter(this.parameters, x);
        return true;
    }

    /** 离开 DB2CreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DB2CreateTableStatement x) {
    }
}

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
package com.alibaba.druid.sql.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement.ValuesClause;
import com.alibaba.druid.sql.ast.statement.SQLSelectGroupByClause;
import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import com.alibaba.druid.util.FnvHash;

import java.util.List;

/** 接收通用 SQL 语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class SQLASTParameterizedVisitor extends SQLASTVisitorAdapter {
    protected DbType dbType;

    protected List<Object> parameters;
    private int replaceCount;

    /** 初始化 SQLASTParameterizedVisitor，保存数据库方言。 */
    public SQLASTParameterizedVisitor(DbType dbType) {
        this.dbType = dbType;
    }

    /** 读取 replaceCount 计数，结果来自当前对象的 replaceCount 字段。 */
    public int getReplaceCount() {
        return this.replaceCount;
    }

    /** 累计 replaceCount 计数，更新 SQLASTParameterizedVisitor 上的本次统计。 */
    public void incrementReplaceCunt() {
        replaceCount++;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    /** 初始化 SQLASTParameterizedVisitor，保存数据库方言、参数列表。 */
    public SQLASTParameterizedVisitor(DbType dbType, List<Object> parameters) {
        this.dbType = dbType;
        this.parameters = parameters;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<Object> getParameters() {
        return parameters;
    }

    /** 更新参数列表，后续读取使用当前字段 parameters。 */
    public void setParameters(List<Object> parameters) {
        this.parameters = parameters;
    }

    /** 处理 SQLTimestampExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLTimestampExpr x) {
        parameterizeAndExportPara(x);
        return false;
    }

    /** 本类 visit 会调用此方法，处理其中的 parameterizeAndExportPara 步骤。 */
    public void parameterizeAndExportPara(SQLExpr x) {
        SQLVariantRefExpr variantRefExpr = new SQLVariantRefExpr("?");
        variantRefExpr.setIndex(this.replaceCount);

        SQLUtils.replaceInParent(x, variantRefExpr);
        incrementReplaceCunt();
        ExportParameterVisitorUtils.exportParameter(this.parameters, x);
    }

    /** 本类 visit 会调用此方法，处理其中的 parameterize 步骤。 */
    public void parameterize(SQLExpr x) {
        SQLVariantRefExpr variantRefExpr = new SQLVariantRefExpr("?");
        variantRefExpr.setIndex(this.replaceCount);

        SQLUtils.replaceInParent(x, variantRefExpr);
        incrementReplaceCunt();
    }

    /** 处理 SQLCharExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLCharExpr x) {
        parameterizeAndExportPara(x);
        return false;
    }

    /** 处理 SQLIntegerExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLIntegerExpr x) {
        SQLObject parent = x.getParent();
        if (parent instanceof SQLSelectGroupByClause || parent instanceof SQLSelectOrderByItem) {
            return false;
        }
        parameterizeAndExportPara(x);
        return false;
    }

    /** 访问 SQLMethodInvokeExpr 时读取实参列表、trimOption、FROM 子句中的数据来源，由此处理该语法分支。 */
    @Override
    public boolean visit(SQLMethodInvokeExpr x) {
        List<SQLExpr> arguments = x.getArguments();
        if (x.methodNameHashCode64() == FnvHash.Constants.TRIM
                && arguments.size() == 1
                && arguments.get(0) instanceof SQLCharExpr && x.getTrimOption() == null && x.getFrom() == null) {
            parameterizeAndExportPara(x);

            if (this.parameters != null) {
                SQLCharExpr charExpr = (SQLCharExpr) arguments.get(0);
                this.parameters.add(charExpr.getText().trim());
            }

            replaceCount++;
            return false;
        }
        return true;
    }

    /** 处理 SQLNCharExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLNCharExpr x) {
        parameterizeAndExportPara(x);
        return false;
    }

    /** 处理 SQLNullExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLNullExpr x) {
        SQLObject parent = x.getParent();
        if (parent instanceof SQLInsertStatement || parent instanceof ValuesClause || parent instanceof SQLInListExpr ||
                (parent instanceof SQLBinaryOpExpr && ((SQLBinaryOpExpr) parent).getOperator() == SQLBinaryOperator.Equality)) {
            parameterize(x);

            if (this.parameters != null) {
                if (parent instanceof SQLBinaryOpExpr) {
                    ExportParameterVisitorUtils.exportParameter(parameters, x);
                } else {
                    this.parameters.add(null);
                }
            }
            return false;
        }

        return false;
    }

    /** 处理 SQLNumberExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLNumberExpr x) {
        parameterizeAndExportPara(x);
        return false;
    }

    /** 处理 SQLHexExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(SQLHexExpr x) {
        parameterizeAndExportPara(x);
        return false;
    }
}

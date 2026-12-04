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
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.List;

/**
 * 通用 SQL 的 PARTITION OF 语法节点，保存 parentTable、useDefault、列名等。
 *
 * @author lizongbo
 */
public class SQLPartitionOf extends SQLObjectImpl {
    protected SQLExprTableSource parentTable;
    private boolean useDefault;
    private SQLName columnName;
    private SQLName constraintName;
    private SQLExpr checkExpr;
    private SQLExpr defaultExpr;
    private List<SQLExpr> forValuesFrom;
    private List<SQLExpr> forValuesTo;
    private List<SQLExpr> forValuesIn;

    private SQLExpr forValuesModulus;

    private SQLExpr forValuesRemainder;

    /** 取得 parentTable 对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getParentTable() {
        return parentTable;
    }

    /** 把传入的 SQLExprTableSource 直接保存为 parentTable。 */
    public void setParentTable(SQLExprTableSource parentTable) {
        this.parentTable = parentTable;
    }

    /** 读取 SQLPartitionOf 上保存的 useDefault 标志。 */
    public boolean isUseDefault() {
        return useDefault;
    }

    /** 将 useDefault 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUseDefault(boolean useDefault) {
        this.useDefault = useDefault;
    }

    /** 返回对象持有的 forValuesFrom 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getForValuesFrom() {
        return forValuesFrom;
    }

    /** 将 forValuesFrom 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setForValuesFrom(List<SQLExpr> forValuesFrom) {
        this.forValuesFrom = forValuesFrom;
    }

    /** 返回对象持有的 forValuesTo 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getForValuesTo() {
        return forValuesTo;
    }

    /** 将 forValuesTo 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setForValuesTo(List<SQLExpr> forValuesTo) {
        this.forValuesTo = forValuesTo;
    }

    /** 返回对象持有的 forValuesIn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getForValuesIn() {
        return forValuesIn;
    }

    /** 将 forValuesIn 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setForValuesIn(List<SQLExpr> forValuesIn) {
        this.forValuesIn = forValuesIn;
    }

    /** 取得列名对应的 SQLName 子结构。 */
    public SQLName getColumnName() {
        return columnName;
    }

    /** 把传入的 SQLName 直接保存为列名。 */
    public void setColumnName(SQLName columnName) {
        this.columnName = columnName;
    }

    /** 取得 constraintName 对应的 SQLName 子结构。 */
    public SQLName getConstraintName() {
        return constraintName;
    }

    /** 把传入的 SQLName 直接保存为 constraintName。 */
    public void setConstraintName(SQLName constraintName) {
        this.constraintName = constraintName;
    }

    /** 取得 checkExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getCheckExpr() {
        return checkExpr;
    }

    /** 把传入的 SQLExpr 直接保存为 checkExpr。 */
    public void setCheckExpr(SQLExpr checkExpr) {
        this.checkExpr = checkExpr;
    }

    /** 取得默认表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getDefaultExpr() {
        return defaultExpr;
    }

    /** 把传入的 SQLExpr 直接保存为默认表达式。 */
    public void setDefaultExpr(SQLExpr defaultExpr) {
        this.defaultExpr = defaultExpr;
    }

    /** 取得 forValuesModulus 对应的 SQLExpr 子结构。 */
    public SQLExpr getForValuesModulus() {
        return forValuesModulus;
    }

    /** 把传入的 SQLExpr 直接保存为 forValuesModulus。 */
    public void setForValuesModulus(SQLExpr forValuesModulus) {
        this.forValuesModulus = forValuesModulus;
    }

    /** 取得 forValuesRemainder 对应的 SQLExpr 子结构。 */
    public SQLExpr getForValuesRemainder() {
        return forValuesRemainder;
    }

    /** 把传入的 SQLExpr 直接保存为 forValuesRemainder。 */
    public void setForValuesRemainder(SQLExpr forValuesRemainder) {
        this.forValuesRemainder = forValuesRemainder;
    }

    /** 将当前 SQLPartitionOf 交给 SQLASTVisitor。访问器要求继续时，依次访问 parentTable、列名、constraintName、checkExpr 等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, parentTable);
            if (columnName != null) {
                acceptChild(v, columnName);
            }
            if (constraintName != null) {
                acceptChild(v, constraintName);
            }
            if (checkExpr != null) {
                acceptChild(v, checkExpr);
            }
            if (defaultExpr != null) {
                acceptChild(v, defaultExpr);
            }
            if (forValuesFrom != null) {
                acceptChild(v, forValuesFrom);
            }
            if (forValuesTo != null) {
                acceptChild(v, forValuesTo);
            }
            if (forValuesIn != null) {
                acceptChild(v, forValuesIn);
            }
            if (forValuesModulus != null) {
                acceptChild(v, forValuesModulus);
            }
            if (forValuesRemainder != null) {
                acceptChild(v, forValuesRemainder);
            }
        }
        v.endVisit(this);
    }
}

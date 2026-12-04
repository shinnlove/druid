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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 通用 SQL 的 DESCRIBE 语句节点，保存 object、列节点、extended 等。 */
public class SQLDescribeStatement extends SQLStatementImpl implements SQLReplaceable {
    protected SQLName object;
    protected SQLName column;
    protected boolean extended;
    protected boolean formatted;

    // for odps
    protected SQLObjectType objectType;
    protected List<SQLExpr> partition = new ArrayList<SQLExpr>();

    /** 取得 object 对应的 SQLName 子结构。 */
    public SQLName getObject() {
        return object;
    }

    /** 把传入的 SQLName 直接保存为 object。 */
    public void setObject(SQLName object) {
        this.object = object;
    }

    /** 取得列节点对应的 SQLName 子结构。 */
    public SQLName getColumn() {
        return column;
    }

    /** 设置列节点，并把传入子节点的父引用指向当前 SQLDescribeStatement，使其能回溯所属语法结构。 */
    public void setColumn(SQLName column) {
        if (column != null) {
            column.setParent(this);
        }
        this.column = column;
    }

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPartition() {
        return partition;
    }

    /** 更新分区定义，后续读取使用当前字段 partition。 */
    public void setPartition(List<SQLExpr> partition) {
        this.partition = partition;
    }

    /** 取得 objectType 对应的 SQLObjectType 子结构。 */
    public SQLObjectType getObjectType() {
        return objectType;
    }

    /** 把传入的 SQLObjectType 直接保存为 objectType。 */
    public void setObjectType(SQLObjectType objectType) {
        this.objectType = objectType;
    }

    /** 读取 SQLDescribeStatement 上保存的 extended 标志。 */
    public boolean isExtended() {
        return extended;
    }

    /** 将 extended 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExtended(boolean extended) {
        this.extended = extended;
    }

    /** 读取 SQLDescribeStatement 上保存的 formatted 标志。 */
    public boolean isFormatted() {
        return formatted;
    }

    /** 将 formatted 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFormatted(boolean formatted) {
        this.formatted = formatted;
    }

    /** 将当前 SQLDescribeStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 object、列节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, object);
            acceptChild(visitor, column);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 object，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Arrays.<SQLObject>asList(this.object, column);

    }

    /** 按原子节点引用定位可替换项，可更新 object、列节点。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (object == expr) {
            setObject((SQLName) target);
            return true;
        }

        if (column == expr) {
            setColumn((SQLName) target);
            return true;
        }

        return false;
    }
}

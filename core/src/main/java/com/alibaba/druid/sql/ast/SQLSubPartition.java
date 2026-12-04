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

import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributesImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SUB PARTITION 语法节点，保存名称节点、值列表、tableSpace 等。 */
public class SQLSubPartition extends OracleSegmentAttributesImpl {
    protected SQLName name;
    protected SQLPartitionValue values;
    protected SQLName tableSpace;

    // for mysql
    protected SQLExpr dataDirectory;
    protected SQLExpr indexDirectory;
    protected SQLExpr maxRows;
    protected SQLExpr minRows;
    protected SQLExpr engine;
    protected SQLExpr comment;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLSubPartition，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得值列表对应的 SQLPartitionValue 子结构。 */
    public SQLPartitionValue getValues() {
        return values;
    }

    /** 设置值列表，并把传入子节点的父引用指向当前 SQLSubPartition，使其能回溯所属语法结构。 */
    public void setValues(SQLPartitionValue values) {
        if (values != null) {
            values.setParent(this);
        }
        this.values = values;
    }

    /** 取得 tableSpace 对应的 SQLName 子结构。 */
    public SQLName getTableSpace() {
        return tableSpace;
    }

    /** 设置 tableSpace，并把传入子节点的父引用指向当前 SQLSubPartition，使其能回溯所属语法结构。 */
    public void setTableSpace(SQLName tableSpace) {
        if (tableSpace != null) {
            tableSpace.setParent(this);
        }
        this.tableSpace = tableSpace;
    }

    /** 取得 dataDirectory 对应的 SQLExpr 子结构。 */
    public SQLExpr getDataDirectory() {
        return dataDirectory;
    }

    /** 把传入的 SQLExpr 直接保存为 dataDirectory。 */
    public void setDataDirectory(SQLExpr dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    /** 取得 indexDirectory 对应的 SQLExpr 子结构。 */
    public SQLExpr getIndexDirectory() {
        return indexDirectory;
    }

    /** 把传入的 SQLExpr 直接保存为 indexDirectory。 */
    public void setIndexDirectory(SQLExpr indexDirectory) {
        this.indexDirectory = indexDirectory;
    }

    /** 取得 maxRows 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxRows() {
        return maxRows;
    }

    /** 把传入的 SQLExpr 直接保存为 maxRows。 */
    public void setMaxRows(SQLExpr maxRows) {
        this.maxRows = maxRows;
    }

    /** 取得 minRows 对应的 SQLExpr 子结构。 */
    public SQLExpr getMinRows() {
        return minRows;
    }

    /** 把传入的 SQLExpr 直接保存为 minRows。 */
    public void setMinRows(SQLExpr minRows) {
        this.minRows = minRows;
    }

    /** 取得存储引擎对应的 SQLExpr 子结构。 */
    public SQLExpr getEngine() {
        return engine;
    }

    /** 把传入的 SQLExpr 直接保存为存储引擎。 */
    public void setEngine(SQLExpr engine) {
        this.engine = engine;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 把传入的 SQLExpr 直接保存为注释。 */
    public void setComment(SQLExpr comment) {
        this.comment = comment;
    }

    /** 将当前 SQLSubPartition 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、tableSpace、值列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, tableSpace);
            acceptChild(visitor, values);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLSubPartition 的副本，名称节点、值列表、tableSpace 使用各自的 clone 复制。 */
    public SQLSubPartition clone() {
        SQLSubPartition x = new SQLSubPartition();

        if (name != null) {
            x.setName(name.clone());
        }

        if (values != null) {
            x.setValues(values.clone());
        }

        if (tableSpace != null) {
            x.setTableSpace(tableSpace.clone());
        }

        return x;
    }
}

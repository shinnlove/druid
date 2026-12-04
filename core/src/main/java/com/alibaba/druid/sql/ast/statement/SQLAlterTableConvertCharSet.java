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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ALTER TABLE CONVERT CHAR SET 语法节点，保存字符集、排序规则。 */
public class SQLAlterTableConvertCharSet extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLExpr charset;
    private SQLExpr collate;

    public SQLAlterTableConvertCharSet() {
    }

    /** 取得字符集对应的 SQLExpr 子结构。 */
    public SQLExpr getCharset() {
        return charset;
    }

    /** 设置字符集，并把传入子节点的父引用指向当前 SQLAlterTableConvertCharSet，使其能回溯所属语法结构。 */
    public void setCharset(SQLExpr charset) {
        if (charset != null) {
            charset.setParent(this);
        }
        this.charset = charset;
    }

    /** 取得排序规则对应的 SQLExpr 子结构。 */
    public SQLExpr getCollate() {
        return collate;
    }

    /** 设置排序规则，并把传入子节点的父引用指向当前 SQLAlterTableConvertCharSet，使其能回溯所属语法结构。 */
    public void setCollate(SQLExpr collate) {
        if (collate != null) {
            collate.setParent(this);
        }
        this.collate = collate;
    }

    /** 将当前 SQLAlterTableConvertCharSet 交给 SQLASTVisitor。访问器要求继续时，依次访问字符集、排序规则，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, charset);
            acceptChild(visitor, collate);
        }
        visitor.endVisit(this);
    }

}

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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLCharacterDataType;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 CHAR 表达式节点，保存排序规则。 */
public class SQLCharExpr extends SQLTextLiteralExpr implements SQLValuableExpr, Comparable<SQLCharExpr> {
    public static final SQLDataType DATA_TYPE = new SQLCharacterDataType("char");

    protected String collate;

    public SQLCharExpr() {
    }

    /** 初始化 SQLCharExpr，保存文本。 */
    public SQLCharExpr(String text) {
        this.text = text;
    }

    /** 初始化 SQLCharExpr，保存文本、父节点。 */
    public SQLCharExpr(String text, SQLObject parent) {
        this.text = text;
        this.parent = parent;
    }

    /** 读取排序规则，结果来自当前对象的 collate 字段。 */
    public String getCollate() {
        return collate;
    }

    /** 更新排序规则，后续读取使用当前字段 collate。 */
    public void setCollate(String collate) {
        this.collate = collate;
    }

    /** 由 this.accept 完成当前操作。 */
    public void output(StringBuilder buf) {
        this.accept(new SQLASTOutputVisitor(buf));
    }

    /** 将当前 SQLCharExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取文本，结果来自当前对象的 text 字段。 */
    @Override
    public Object getValue() {
        return this.text;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this);
    }

    /** 构造 SQLCharExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLCharExpr clone() {
        SQLCharExpr expr = new SQLCharExpr(this.text);
        expr.setCollate(collate);
        return expr;
    }

    /** 返回固定的 DATA_TYPE 标识，供调用方区分当前实现。 */
    public SQLDataType computeDataType() {
        return DATA_TYPE;
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }

    /** 返回 SQLDateExpr 实例，供调用方继续使用。 */
    public SQLDateExpr toDate() {
        return new SQLDateExpr(this.text);
    }

    /** 返回 SQLDateTimeExpr 实例，供调用方继续使用。 */
    public SQLDateTimeExpr toDateTime() {
        return new SQLDateTimeExpr(this.text);
    }

    /** 返回 SQLTimestampExpr 实例，供调用方继续使用。 */
    public SQLTimestampExpr toTimestamp() {
        String text = this.text;
        if (text.length() == 10) {
            text += " 00:00:00";
        }
        return new SQLTimestampExpr(text);
    }

    /** 复用同名重载，实际传入 o.text。 */
    @Override
    public int compareTo(SQLCharExpr o) {
        return this.text.compareTo(o.text);
    }
}

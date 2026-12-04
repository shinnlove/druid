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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 JSON 表达式节点。 */
public class SQLJSONExpr extends SQLTypeExpr {
    public SQLJSONExpr() {
        super(new SQLDataTypeImpl(SQLDataType.Constants.JSON));
    }

    /** 初始化 SQLJSONExpr，保存值。 */
    public SQLJSONExpr(String value) {
        this();
        this.value = value;
    }

    /** 构造 SQLJSONExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLJSONExpr clone() {
        SQLJSONExpr x = new SQLJSONExpr(getValue());
        return x;
    }

    /** 本方法向 clone 等本类调用点返回 String。 */
    public String getValue() {
        return (String) value;
    }

    /** 更新值，后续读取使用当前字段 value。 */
    public void setValue(String literal) {
        this.value = literal;
    }

    /** 比较节点时使用值。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLJSONExpr that = (SQLJSONExpr) o;

        return value != null ? value.equals(that.value) : that.value == null;
    }

    /** 按值组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        return value != null ? value.hashCode() : 0;
    }

    /** 将当前 SQLJSONExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, (DbType) null);
    }
}

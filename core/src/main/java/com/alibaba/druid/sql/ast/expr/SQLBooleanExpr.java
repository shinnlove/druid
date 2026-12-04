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

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 BOOLEAN 表达式节点，保存值。 */
public final class SQLBooleanExpr extends SQLTypeExpr {
    public static final SQLDataType DATA_TYPE = new SQLDataTypeImpl(SQLDataType.Constants.BOOLEAN);

    private boolean value;

    public SQLBooleanExpr() {
        super(new SQLDataTypeImpl(SQLDataType.Constants.BOOLEAN));
    }

    /** 初始化 SQLBooleanExpr，保存值。 */
    public SQLBooleanExpr(boolean value) {
        this();
        this.value = value;
    }

    public boolean getBooleanValue() {
        return getValue();
    }

    /** 本方法向 getBooleanValue、output 等本类调用点返回 Boolean。 */
    public Boolean getValue() {
        return (Boolean) value;
    }

    /** 更新值，后续读取使用当前字段 value。 */
    public void setValue(boolean value) {
        this.value = value;
    }

    /** 将当前 SQLBooleanExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    /** 由 buf.append 完成当前操作。 */
    public void output(StringBuilder buf) {
        buf.append(getValue() ? "true" : "false");
    }

    /** 按本方法选取的相等性字段组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (getValue() ? 1231 : 1237);
        return result;
    }

    /** 比较节点时使用值。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SQLBooleanExpr other = (SQLBooleanExpr) obj;
        if (value != other.value) {
            return false;
        }
        return true;
    }

    /** 构造 SQLBooleanExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLBooleanExpr clone() {
        return new SQLBooleanExpr(getValue());
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List getChildren() {
        return Collections.emptyList();
    }

    /** 列举通用 SQL 节点的 Type 取值，包括 ON_OFF。 */
    public static enum Type {
        ON_OFF
    }
}

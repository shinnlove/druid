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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 REAL 表达式节点。 */
public class SQLRealExpr extends SQLNumericLiteralExpr implements SQLValuableExpr {
    public SQLRealExpr() {
        super(new SQLDataTypeImpl(SQLDataType.Constants.REAL));
    }

    /** 初始化 SQLRealExpr，保存值。 */
    public SQLRealExpr(float value) {
        this();
        this.value = value;
    }

    public SQLRealExpr(String value) {
        this();
        this.value = Float.valueOf(value);
    }

    /** 构造 SQLRealExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLRealExpr clone() {
        return new SQLRealExpr(getValue());
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }

    @Override
    public Number getNumber() {
        return getValue();
    }

    /** 本方法向 clone、getNumber 等本类调用点返回 Float。 */
    public Float getValue() {
        return (Float) value;
    }

    /** 更新值，后续读取使用当前字段 value。 */
    public void setValue(Float value) {
        this.value = value;
    }

    /** 将当前 SQLRealExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    /** 更新值，后续读取使用当前字段 value。 */
    public void setValue(float value) {
        this.value = value;
    }

    /** 比较节点时使用 getValue。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLRealExpr that = (SQLRealExpr) o;

        return Float.compare(that.getValue(), getValue()) == 0;
    }

    @Override
    public int hashCode() {
        return (getValue() != +0.0f ? Float.floatToIntBits(getValue()) : 0);
    }

    @Override
    public void setNumber(Number number) {
        if (number == null) {
            value = null;
            return;
        }

        this.setValue(number.floatValue());
    }

}

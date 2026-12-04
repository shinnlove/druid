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

/** 通用 SQL 的 DOUBLE 表达式节点，保存值。 */
public class SQLDoubleExpr extends SQLNumericLiteralExpr implements SQLValuableExpr, Comparable<SQLDoubleExpr> {
    private double value;

    public SQLDoubleExpr() {
        super(new SQLDataTypeImpl(SQLDataType.Constants.DOUBLE));
    }

    public SQLDoubleExpr(String value) {
        this();
        this.value = Double.parseDouble(value);
    }

    /** 初始化 SQLDoubleExpr，保存值。 */
    public SQLDoubleExpr(double value) {
        this();
        this.value = value;
    }

    /** 构造 SQLDoubleExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLDoubleExpr clone() {
        return new SQLDoubleExpr(value);
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }

    /** 读取值，结果来自当前对象的 value 字段。 */
    @Override
    public Double getNumber() {
        return value;
    }

    /** 读取值，结果来自当前对象的 value 字段。 */
    public Double getValue() {
        return value;
    }

    /** 更新值，后续读取使用当前字段 value。 */
    public void setValue(double value) {
        this.value = value;
    }

    /** 将当前 SQLDoubleExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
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

        SQLDoubleExpr that = (SQLDoubleExpr) o;

        return Double.compare(that.value, value) == 0;
    }

    @Override
    public int hashCode() {
        long temp = Double.doubleToLongBits(value);
        return (int) (temp ^ (temp >>> 32));
    }

    @Override
    public void setNumber(Number number) {
        if (number == null) {
            this.setValue(Double.NaN);
            return;
        }

        this.setValue(number.doubleValue());
    }

    /** 由 Double.compare 完成返回值计算。 */
    @Override
    public int compareTo(SQLDoubleExpr o) {
        return Double.compare(value, o.value);
    }
}

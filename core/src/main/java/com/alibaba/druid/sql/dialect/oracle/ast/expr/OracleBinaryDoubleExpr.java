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
package com.alibaba.druid.sql.dialect.oracle.ast.expr;

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.ast.expr.SQLNumericLiteralExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oracle 方言的 BINARY DOUBLE 表达式节点。 */
public class OracleBinaryDoubleExpr extends SQLNumericLiteralExpr implements OracleExpr {
    public OracleBinaryDoubleExpr() {
        super(new SQLDataTypeImpl(SQLDataType.Constants.DOUBLE));
    }

    /** 初始化 OracleBinaryDoubleExpr，保存值。 */
    public OracleBinaryDoubleExpr(Double value) {
        this();
        this.value = value;
    }

    @Override
    public Number getNumber() {
        return getValue();
    }

    /** 本方法向 getNumber、clone 等本类调用点返回 Double。 */
    public Double getValue() {
        return (Double) value;
    }

    /** 更新值，后续读取使用当前字段 value。 */
    public void setValue(Double value) {
        this.value = value;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleBinaryDoubleExpr 交给 OracleASTVisitor，最后回调 endVisit。 */
    public void accept0(OracleASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 按值组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((value == null) ? 0 : value.hashCode());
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
        OracleBinaryDoubleExpr other = (OracleBinaryDoubleExpr) obj;
        if (value == null) {
            if (other.value != null) {
                return false;
            }
        } else if (!value.equals(other.value)) {
            return false;
        }
        return true;
    }

    @Override
    public void setNumber(Number number) {
        if (number == null) {
            value = null;
            return;
        }

        this.setValue(number.doubleValue());
    }

    /** 构造 OracleBinaryDoubleExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public OracleBinaryDoubleExpr clone() {
        return new OracleBinaryDoubleExpr(getValue());
    }
}

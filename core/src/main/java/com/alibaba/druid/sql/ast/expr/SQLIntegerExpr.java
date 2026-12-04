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

import com.alibaba.druid.FastsqlException;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.math.BigDecimal;
import java.math.BigInteger;

/** 通用 SQL 的 INTEGER 表达式节点，保存数值、类型标记。 */
public class SQLIntegerExpr extends SQLNumericLiteralExpr implements Comparable<SQLIntegerExpr> {
    public static final SQLDataType DATA_TYPE = new SQLDataTypeImpl("bigint");

    private Number number;
    private String type;

    /** 初始化 SQLIntegerExpr，保存数值。 */
    public SQLIntegerExpr(Number number) {
        this();
        this.number = number;
    }

    /** 初始化 SQLIntegerExpr，保存数值、父节点。 */
    public SQLIntegerExpr(Number number, SQLObject parent) {
        this();
        this.number = number;
        this.parent = parent;
    }

    public SQLIntegerExpr() {
        super(new SQLDataTypeImpl(SQLDataType.Constants.INT));
    }

    /** 读取数值，结果来自当前对象的 number 字段。 */
    public Number getNumber() {
        return this.number;
    }

    /** 更新数值，后续读取使用当前字段 number。 */
    public void setNumber(Number number) {
        this.number = number;
    }

    /** 由 buf.append 完成当前操作。 */
    public void output(StringBuilder buf) {
        buf.append(this.number.toString());
    }

    /** 将当前 SQLIntegerExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public String getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(String type) {
        this.type = type;
    }

    /** 按数值组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((number == null) ? 0 : number.hashCode());
        return result;
    }

    /** 比较节点时使用数值。 */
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
        SQLIntegerExpr other = (SQLIntegerExpr) obj;
        if (number == null) {
            if (other.number != null) {
                return false;
            }
        } else if (!number.equals(other.number)) {
            return false;
        }
        return true;
    }

    /** 读取数值，结果来自当前对象的 number 字段。 */
    @Override
    public Object getValue() {
        return this.number;
    }

    /** 构造 SQLIntegerExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLIntegerExpr clone() {
        return new SQLIntegerExpr(this.number);
    }

    /** 返回固定的 DATA_TYPE 标识，供调用方区分当前实现。 */
    public SQLDataType computeDataType() {
        return DATA_TYPE;
    }

    public void decrement() {
        if (number instanceof Integer) {
            number = Integer.valueOf((Integer) number.intValue() - 1);
        } else if (number instanceof Long) {
            number = Long.valueOf((Long) number.longValue() - 1);
        } else {
            throw new FastsqlException("decrement not support.");
        }
    }

    /** 根据运行时类型分别处理 SQLIntegerExpr，对应分支可在此方法中定位。 */
    public static boolean isZero(SQLExpr expr) {
        if (expr instanceof SQLIntegerExpr) {
            Number number = ((SQLIntegerExpr) expr).getNumber();
            return number != null && number.intValue() == 0;
        }
        return false;
    }

    /** 返回 SQLIntegerExpr 实例，供调用方继续使用。 */
    public static SQLIntegerExpr substract(SQLIntegerExpr a, SQLIntegerExpr b) {
        int val = a.number.intValue() - b.number.intValue();
        return new SQLIntegerExpr(val);
    }

    public static SQLIntegerExpr least(SQLIntegerExpr a, SQLIntegerExpr b) {
        if (a == null) {
            return b;
        }

        if (a.number.intValue() <= b.number.intValue()) {
            return a;
        }

        return b;
    }

    public static SQLIntegerExpr greatst(SQLIntegerExpr a, SQLIntegerExpr b) {
        if (a.number.intValue() >= b.number.intValue()) {
            return a;
        }

        return b;
    }

    /** 返回 SQLIntegerExpr 实例，供调用方继续使用。 */
    public static SQLIntegerExpr ofIntOrLong(long value) {
        if (value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE) {
            return new SQLIntegerExpr((int) value);
        }

        return new SQLIntegerExpr(value);
    }

    /** 返回 SQLIntegerExpr 实例，供调用方继续使用。 */
    public static SQLIntegerExpr add(long a, long b) {
        long r = a + b;

        if (a > 0 && b > 0 && r <= 0) {
            return new SQLIntegerExpr(BigInteger.valueOf(a).add(BigInteger.valueOf(b)));
        }

        return new SQLIntegerExpr(r);
    }

    /** 根据运行时类型分别处理 BigDecimal、Float、Double，对应分支可在此方法中定位。 */
    @Override
    public int compareTo(SQLIntegerExpr o) {
        if (this.number instanceof Integer && o.number instanceof Integer) {
            return ((Integer) this.number).compareTo((Integer) o.number);
        }

        if (this.number instanceof Long && o.number instanceof Long) {
            return ((Long) this.number).compareTo((Long) o.number);
        }

        if (this.number instanceof BigDecimal && o.number instanceof BigDecimal) {
            return ((BigDecimal) this.number).compareTo((BigDecimal) o.number);
        }

        if (this.number instanceof Float && o.number instanceof Float) {
            return ((Float) this.number).compareTo((Float) o.number);
        }

        if (this.number instanceof Double && o.number instanceof Double) {
            return ((Double) this.number).compareTo((Double) o.number);
        }

        return -1;
    }

    /** 返回 SQLIntegerExpr 实例，供调用方继续使用。 */
    public SQLIntegerExpr negative() {
        Number number = this.number;
        if (number instanceof Integer) {
            number = -number.intValue();
        } else if (number instanceof Long) {
            number = -number.longValue();
        } else if (number instanceof BigInteger) {
            number = ((BigInteger) number).negate();
        } else {
            throw new UnsupportedOperationException();
        }
        return new SQLIntegerExpr(number);
    }
}

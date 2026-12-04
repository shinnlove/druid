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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.expr.SQLLiteralExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** oracle 方言的 INTERVAL 表达式节点，保存值、类型标记、精度等。 */
public class OracleIntervalExpr extends SQLExprImpl implements SQLLiteralExpr, OracleExpr, SQLReplaceable {
    private SQLExpr value;
    private OracleIntervalType type;
    private SQLExpr precision;
    private Integer factionalSecondsPrecision;
    private OracleIntervalType toType;
    private SQLExpr toFactionalSecondsPrecision;

    public OracleIntervalExpr() {
    }

    /** 构造 OracleIntervalExpr 的副本，值使用各自的 clone 复制。 */
    @Override
    public OracleIntervalExpr clone() {
        OracleIntervalExpr x = new OracleIntervalExpr();
        if (value != null) {
            x.setValue(value.clone());
        }
        x.type = type;
        x.precision = precision;
        x.factionalSecondsPrecision = factionalSecondsPrecision;
        x.toType = toType;
        x.toFactionalSecondsPrecision = toFactionalSecondsPrecision;
        return x;
    }

    /** 按原子节点引用定位可替换项，可更新值、精度、toFactionalSecondsPrecision。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.value == expr) {
            setValue(target);
            return true;
        }

        if (this.precision == expr) {
            setPrecision(target);
            return true;
        }

        if (this.toFactionalSecondsPrecision == expr) {
            setToFactionalSecondsPrecision(target);
            return true;
        }

        return false;
    }

    /** 以子节点列表形式暴露值，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.value);
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return this.value;
    }

    /** 设置值，并把传入子节点的父引用指向当前 OracleIntervalExpr，使其能回溯所属语法结构。 */
    public void setValue(SQLExpr value) {
        if (value != null) {
            value.setParent(this);
        }
        this.value = value;
    }

    /** 取得类型标记对应的 OracleIntervalType 子结构。 */
    public OracleIntervalType getType() {
        return this.type;
    }

    /** 把传入的 OracleIntervalType 直接保存为类型标记。 */
    public void setType(OracleIntervalType type) {
        this.type = type;
    }

    /** 取得精度对应的 SQLExpr 子结构。 */
    public SQLExpr getPrecision() {
        return this.precision;
    }

    /** 复用同名重载，实际传入 new SQLIntegerExpr(precision)。 */
    public void setPrecision(Integer precision) {
        this.setPrecision(new SQLIntegerExpr(precision));
    }

    /** 设置精度，并把传入子节点的父引用指向当前 OracleIntervalExpr，使其能回溯所属语法结构。 */
    public void setPrecision(SQLExpr precision) {
        if (precision != null) {
            precision.setParent(this);
        }
        this.precision = precision;
    }

    /** 读取保存在 this.factionalSecondsPrecision 的 Integer 值。 */
    public Integer getFactionalSecondsPrecision() {
        return this.factionalSecondsPrecision;
    }

    /** 将 factionalSecondsPrecision 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setFactionalSecondsPrecision(Integer factionalSecondsPrecision) {
        this.factionalSecondsPrecision = factionalSecondsPrecision;
    }

    /** 取得 toType 对应的 OracleIntervalType 子结构。 */
    public OracleIntervalType getToType() {
        return this.toType;
    }

    /** 把传入的 OracleIntervalType 直接保存为 toType。 */
    public void setToType(OracleIntervalType toType) {
        this.toType = toType;
    }

    /** 取得 toFactionalSecondsPrecision 对应的 SQLExpr 子结构。 */
    public SQLExpr getToFactionalSecondsPrecision() {
        return this.toFactionalSecondsPrecision;
    }

    /** 设置 toFactionalSecondsPrecision，并把传入子节点的父引用指向当前 OracleIntervalExpr，使其能回溯所属语法结构。 */
    public void setToFactionalSecondsPrecision(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.toFactionalSecondsPrecision = x;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleIntervalExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问值、精度、toFactionalSecondsPrecision，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, value);
            this.acceptChild(visitor, precision);
            this.acceptChild(visitor, toFactionalSecondsPrecision);
        }
        visitor.endVisit(this);
    }

    /** 按 factionalSecondsPrecision、精度、toFactionalSecondsPrecision 等组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((factionalSecondsPrecision == null) ? 0 : factionalSecondsPrecision.hashCode());
        result = prime * result + ((precision == null) ? 0 : precision.hashCode());
        result = prime * result + ((toFactionalSecondsPrecision == null) ? 0 : toFactionalSecondsPrecision.hashCode());
        result = prime * result + ((toType == null) ? 0 : toType.hashCode());
        result = prime * result + ((type == null) ? 0 : type.hashCode());
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        return result;
    }

    /** 比较节点时使用 factionalSecondsPrecision、精度、toFactionalSecondsPrecision 等。 */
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
        OracleIntervalExpr other = (OracleIntervalExpr) obj;
        if (factionalSecondsPrecision == null) {
            if (other.factionalSecondsPrecision != null) {
                return false;
            }
        } else if (!factionalSecondsPrecision.equals(other.factionalSecondsPrecision)) {
            return false;
        }
        if (precision == null) {
            if (other.precision != null) {
                return false;
            }
        } else if (!precision.equals(other.precision)) {
            return false;
        }
        if (toFactionalSecondsPrecision == null) {
            if (other.toFactionalSecondsPrecision != null) {
                return false;
            }
        } else if (!toFactionalSecondsPrecision.equals(other.toFactionalSecondsPrecision)) {
            return false;
        }
        if (toType != other.toType) {
            return false;
        }
        if (type != other.type) {
            return false;
        }
        if (value == null) {
            if (other.value != null) {
                return false;
            }
        } else if (!value.equals(other.value)) {
            return false;
        }
        return true;
    }

}

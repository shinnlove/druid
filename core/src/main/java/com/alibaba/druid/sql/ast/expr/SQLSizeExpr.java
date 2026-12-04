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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 SIZE 表达式节点，保存值、unit。 */
public class SQLSizeExpr extends SQLExprImpl {
    private SQLExpr value;
    private Unit unit;

    public SQLSizeExpr() {
    }

    public SQLSizeExpr(String value, char unit) {
        this.unit = Unit.valueOf(Character.toString(unit).toUpperCase());
        if (value.indexOf('.') == -1) {
            this.value = new SQLIntegerExpr(Integer.parseInt(value));
        } else {
            this.value = new SQLNumberExpr(new BigDecimal(value));
        }
    }

    /** 初始化 SQLSizeExpr，保存值、unit。 */
    public SQLSizeExpr(SQLExpr value, Unit unit) {
        super();
        this.value = value;
        this.unit = unit;
    }

    /** 将当前 SQLSizeExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.value != null) {
                this.value.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露值，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(value);
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return value;
    }

    /** 把传入的 SQLExpr 直接保存为值。 */
    public void setValue(SQLExpr value) {
        this.value = value;
    }

    /** 取得 unit 的 Unit 表示，供解析后的节点读取使用。 */
    public Unit getUnit() {
        return unit;
    }

    /** 用传入的 Unit 替换当前 Unit 属性引用。 */
    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    /** 列举通用 SQL 节点的 Unit 取值，包括 B、K、M 等。 */
    public static enum Unit {
        B, K, M, G, T, P, E
    }

    /** 构造 SQLSizeExpr 的副本，值使用各自的 clone 复制。 */
    public SQLSizeExpr clone() {
        SQLSizeExpr x = new SQLSizeExpr();

        if (value != null) {
            x.setValue(value.clone());
        }
        x.unit = unit;

        return x;
    }

    /** 比较节点时使用值、unit。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLSizeExpr that = (SQLSizeExpr) o;

        if (value != null ? !value.equals(that.value) : that.value != null) {
            return false;
        }
        return unit == that.unit;
    }

    /** 按值、unit 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = value != null ? value.hashCode() : 0;
        result = 31 * result + (unit != null ? unit.hashCode() : 0);
        return result;
    }
}

/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.dialect.postgresql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** postgresql 方言的 ATTR 表达式节点，保存名称节点、值、mode。 */
public class PGAttrExpr extends PGExprImpl implements SQLReplaceable {
    private SQLExpr name;
    private SQLExpr value;
    private PGExprMode mode;

    /** 列举 postgresql 方言节点的 PGExprMode 取值，包括 EMPTY、EQ。 */
    public static enum PGExprMode {
        EMPTY,
        EQ
    }

    /** 构造 PGAttrExpr 的副本，名称节点、值使用各自的 clone 复制。 */
    public PGAttrExpr clone() {
        PGAttrExpr x = new PGAttrExpr();
        if (value != null) {
            x.setName(name.clone());
            x.setValue(value.clone());
            x.setMode(this.mode);
        }
        return x;
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 把传入的 SQLExpr 直接保存为名称节点。 */
    public void setName(SQLExpr name) {
        this.name = name;
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() { return value; }

    /** 把传入的 SQLExpr 直接保存为值。 */
    public void setValue(SQLExpr value) { this.value = value; }

    /** 取得 mode 对应的 PGExprMode 子结构。 */
    public PGExprMode getMode() { return this.mode; }

    /** 把传入的 PGExprMode 直接保存为 mode。 */
    public void setMode(PGExprMode mode) { this.mode = mode; }

    /** 将当前 PGAttrExpr 交给 PGASTVisitor。访问器要求继续时，依次访问值，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, value);
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新值。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.value == expr) {
            setValue(target);
            return true;
        }

        return false;
    }

    /** 以子节点列表形式暴露值，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Collections.singletonList(value);
    }

    /** 按名称节点、值、mode 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        result = prime * result + ((mode == null) ? 0 : mode.hashCode());
        return result;
    }

    /** 比较节点时使用名称节点、值、mode。 */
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
        PGAttrExpr other = (PGAttrExpr) obj;

        return Objects.equals(this.name, other.name) &&
               Objects.equals(this.value, other.value) &&
               Objects.equals(this.mode, other.mode);
    }

}

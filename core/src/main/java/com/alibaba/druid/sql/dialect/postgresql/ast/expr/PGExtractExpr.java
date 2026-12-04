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
package com.alibaba.druid.sql.dialect.postgresql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;

import java.util.Collections;
import java.util.List;

/** postgresql 方言的 EXTRACT 表达式节点，保存字段、来源节点。 */
public class PGExtractExpr extends PGExprImpl implements SQLReplaceable {
    private PGDateField field;
    private SQLExpr source;

    /** 构造 PGExtractExpr 的副本，来源节点使用各自的 clone 复制。 */
    public PGExtractExpr clone() {
        PGExtractExpr x = new PGExtractExpr();
        x.field = field;
        if (source != null) {
            x.setSource(source.clone());
        }
        return x;
    }

    /** 取得字段对应的 PGDateField 子结构。 */
    public PGDateField getField() {
        return field;
    }

    /** 把传入的 PGDateField 直接保存为字段。 */
    public void setField(PGDateField field) {
        this.field = field;
    }

    /** 取得来源节点对应的 SQLExpr 子结构。 */
    public SQLExpr getSource() {
        return source;
    }

    /** 设置来源节点，并把传入子节点的父引用指向当前 PGExtractExpr，使其能回溯所属语法结构。 */
    public void setSource(SQLExpr source) {
        if (source != null) {
            source.setParent(this);
        }
        this.source = source;
    }

    /** 按原子节点引用定位可替换项，可更新来源节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.source == expr) {
            setSource(target);
            return true;
        }

        return false;
    }

    /** 将当前 PGExtractExpr 交给 PGASTVisitor。访问器要求继续时，依次访问来源节点，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, source);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露来源节点，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(source);
    }

    /** 按字段、来源节点组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((field == null) ? 0 : field.hashCode());
        result = prime * result + ((source == null) ? 0 : source.hashCode());
        return result;
    }

    /** 比较节点时使用字段、来源节点。 */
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
        PGExtractExpr other = (PGExtractExpr) obj;
        if (field != other.field) {
            return false;
        }
        if (source == null) {
            if (other.source != null) {
                return false;
            }
        } else if (!source.equals(other.source)) {
            return false;
        }
        return true;
    }

}

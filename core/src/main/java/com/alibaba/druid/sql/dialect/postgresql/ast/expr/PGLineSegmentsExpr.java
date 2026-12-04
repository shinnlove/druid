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

/** postgresql 方言的 LINE SEGMENTS 表达式节点，保存值。 */
public class PGLineSegmentsExpr extends PGExprImpl implements SQLReplaceable {
    private SQLExpr value;

    /** 构造 PGLineSegmentsExpr 的副本，值使用各自的 clone 复制。 */
    public PGLineSegmentsExpr clone() {
        PGLineSegmentsExpr x = new PGLineSegmentsExpr();
        if (value != null) {
            x.setValue(value.clone());
        }
        return x;
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return value;
    }

    /** 把传入的 SQLExpr 直接保存为值。 */
    public void setValue(SQLExpr value) {
        this.value = value;
    }

    /** 将当前 PGLineSegmentsExpr 交给 PGASTVisitor。访问器要求继续时，依次访问值，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, value);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露值，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(value);
    }

    /** 按值组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((value == null) ? 0 : value.hashCode());
        return result;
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
        PGLineSegmentsExpr other = (PGLineSegmentsExpr) obj;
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

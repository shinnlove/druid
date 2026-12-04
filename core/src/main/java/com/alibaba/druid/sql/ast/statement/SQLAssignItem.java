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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.List;

/** 通用 SQL 的 ASSIGN ITEM 语法节点，保存目标节点、值。 */
public class SQLAssignItem extends SQLExprImpl implements SQLReplaceable {
    private SQLExpr target;
    private SQLExpr value;

    public SQLAssignItem() {
    }

    /** 比较节点时使用目标节点、值。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLAssignItem that = (SQLAssignItem) o;

        if (target != null ? !target.equals(that.target) : that.target != null) {
            return false;
        }
        return value != null ? value.equals(that.value) : that.value == null;
    }

    /** 按目标节点、值组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = target != null ? target.hashCode() : 0;
        result = 31 * result + (value != null ? value.hashCode() : 0);
        return result;
    }

    public SQLAssignItem(SQLExpr target, SQLExpr value) {
        setTarget(target);
        setValue(value);
    }

    /** 构造 SQLAssignItem 的副本，目标节点、值使用各自的 clone 复制。 */
    public SQLAssignItem clone() {
        SQLAssignItem x = new SQLAssignItem();
        if (target != null) {
            x.setTarget(target.clone());
        }
        if (value != null) {
            x.setValue(value.clone());
        }
        return x;
    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    @Override
    public List<SQLObject> getChildren() {
        return null;
    }

    /** 取得目标节点对应的 SQLExpr 子结构。 */
    public SQLExpr getTarget() {
        return target;
    }

    /** 设置目标节点，并把传入子节点的父引用指向当前 SQLAssignItem，使其能回溯所属语法结构。 */
    public void setTarget(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.target = x;
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return value;
    }

    /** 设置值，并把传入子节点的父引用指向当前 SQLAssignItem，使其能回溯所属语法结构。 */
    public void setValue(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.value = x;
    }

    /** 将当前 SQLAssignItem 交给 SQLASTVisitor。访问器要求继续时，依次访问目标节点、值，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.target);
            acceptChild(visitor, this.value);
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新目标节点、值。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.target == expr) {
            setTarget(target);
            return true;
        }

        if (this.value == expr) {
            setValue(target);
            return true;
        }
        return false;
    }
}

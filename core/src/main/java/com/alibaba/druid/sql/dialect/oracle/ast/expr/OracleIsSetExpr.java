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
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** oracle 方言的 IS SET 表达式节点，保存 nestedTable。 */
public class OracleIsSetExpr extends SQLExprImpl implements OracleExpr, SQLReplaceable {
    private SQLExpr nestedTable;

    public OracleIsSetExpr() {
    }

    /** 初始化 OracleIsSetExpr，保存 nestedTable。 */
    public OracleIsSetExpr(SQLExpr nestedTable) {
        this.nestedTable = nestedTable;
    }

    /** 构造 OracleIsSetExpr 的副本，nestedTable 使用各自的 clone 复制。 */
    public OracleIsSetExpr clone() {
        OracleIsSetExpr x = new OracleIsSetExpr();
        if (nestedTable != null) {
            x.setNestedTable(nestedTable.clone());
        }
        return x;
    }

    /** 按原子节点引用定位可替换项，可更新 nestedTable。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.nestedTable == expr) {
            setNestedTable(target);
            return true;
        }
        return false;
    }

    /** 取得 nestedTable 对应的 SQLExpr 子结构。 */
    public SQLExpr getNestedTable() {
        return nestedTable;
    }

    /** 设置 nestedTable，并把传入子节点的父引用指向当前 OracleIsSetExpr，使其能回溯所属语法结构。 */
    public void setNestedTable(SQLExpr nestedTable) {
        if (nestedTable != null) {
            nestedTable.setParent(this);
        }
        this.nestedTable = nestedTable;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleIsSetExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问 nestedTable，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, nestedTable);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 nestedTable，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.nestedTable);
    }

    /** 按 nestedTable 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((nestedTable == null) ? 0 : nestedTable.hashCode());
        return result;
    }

    /** 比较节点时使用 nestedTable。 */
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
        OracleIsSetExpr other = (OracleIsSetExpr) obj;
        if (nestedTable == null) {
            if (other.nestedTable != null) {
                return false;
            }
        } else if (!nestedTable.equals(other.nestedTable)) {
            return false;
        }
        return true;
    }

}

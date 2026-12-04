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

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 IDENTIFIER 表达式节点，保存名称节点、hashCode64、resolvedColumn 等。 */
public final class SQLIdentifierExpr extends SQLExprImpl implements SQLName, Comparable<SQLIdentifierExpr> {
    protected String name;
    protected long hashCode64;

    private SQLObject resolvedColumn;
    private SQLObject resolvedOwnerObject;

    protected String collate;

    public SQLIdentifierExpr() {
    }

    /** 初始化 SQLIdentifierExpr，保存名称节点。 */
    public SQLIdentifierExpr(String name) {
        this.name = name;
    }

    /** 初始化 SQLIdentifierExpr，保存名称节点、hashCode64。 */
    public SQLIdentifierExpr(String name, long hash_lower) {
        this.name = name;
        this.hashCode64 = hash_lower;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getSimpleName() {
        return name;
    }

    public String getLowerName() {
        if (name == null) {
            return null;
        }

        return name.toLowerCase();
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return this.name;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public void setName(String name) {
        this.name = name;
        this.hashCode64 = 0L;

        if (parent instanceof SQLPropertyExpr) {
            SQLPropertyExpr propertyExpr = (SQLPropertyExpr) parent;
            propertyExpr.computeHashCode64();
        }
    }

    /** 读取排序规则，结果来自当前对象的 collate 字段。 */
    public String getCollate() {
        return collate;
    }

    /** 更新排序规则，后续读取使用当前字段 collate。 */
    public void setCollate(String collate) {
        this.collate = collate;
    }

    /** 本方法向 computeDataType 等本类调用点返回 long。 */
    public long nameHashCode64() {
        return hashCode64();
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    @Override
    public long hashCode64() {
        if (hashCode64 == 0
                && name != null) {
            if (collate != null) {
                hashCode64 = FnvHash.hashCode64(name + collate);
            } else {
                hashCode64 = FnvHash.hashCode64(name);
            }
        }
        return hashCode64;
    }

    /** 由 buf.append 完成当前操作。 */
    public void output(StringBuilder buf) {
        buf.append(this.name);
    }

    /** 将当前 SQLIdentifierExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    @Override
    public int hashCode() {
        long value = hashCode64();
        return (int) (value ^ (value >>> 32));
    }

    /** 比较节点时使用 hashCode64。 */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) obj).equals(this);
        }

        if (!(obj instanceof SQLIdentifierExpr)) {
            return false;
        }

        SQLIdentifierExpr other = (SQLIdentifierExpr) obj;
        return this.hashCode64() == other.hashCode64();
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String toString() {
        return this.name;
    }

    /** 构造 SQLIdentifierExpr 的副本，提示元素使用各自的 clone 复制。 */
    public SQLIdentifierExpr clone() {
        SQLIdentifierExpr x = new SQLIdentifierExpr(this.name, hashCode64);
        x.resolvedColumn = resolvedColumn;
        x.resolvedOwnerObject = resolvedOwnerObject;

        if (hint != null) {
            x.hint = hint.clone();
        }
        x.collate = collate;
        return x;
    }

    /** 返回 SQLIdentifierExpr 实例，供调用方继续使用。 */
    public SQLIdentifierExpr simplify() {
        String normalized = SQLUtils.normalize(name);
        if (normalized != name) {
            return new SQLIdentifierExpr(normalized, hashCode64);
        }
        return this;
    }

    /** 由 SQLUtils.normalize 完成返回值计算。 */
    public String normalizedName() {
        return SQLUtils.normalize(name);
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition、SQLSelectItem、SQLIdentifierExpr 等，对应分支可在此方法中定位。 */
    public SQLColumnDefinition getResolvedColumn() {
        if (resolvedColumn instanceof SQLColumnDefinition) {
            return (SQLColumnDefinition) resolvedColumn;
        }

        if (resolvedColumn instanceof SQLSelectItem) {
            SQLSelectItem selectItem = (SQLSelectItem) resolvedColumn;
            final SQLExpr expr = selectItem.getExpr();
            if (expr instanceof SQLIdentifierExpr && expr != this) {
                return ((SQLIdentifierExpr) expr).getResolvedColumn();
            } else if (expr instanceof SQLPropertyExpr) {
                return ((SQLPropertyExpr) expr).getResolvedColumn();
            }
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLSelectItem，对应分支可在此方法中定位。 */
    public SQLSelectItem getResolvedSelectItem() {
        if (resolvedColumn instanceof SQLSelectItem) {
            return (SQLSelectItem) resolvedColumn;
        }

        return null;
    }

    /** 取得 resolvedColumn 对应的 SQLObject 子结构。 */
    public SQLObject getResolvedColumnObject() {
        return resolvedColumn;
    }

    /** 把传入的 SQLColumnDefinition 直接保存为 resolvedColumn。 */
    public void setResolvedColumn(SQLColumnDefinition resolvedColumn) {
        this.resolvedColumn = resolvedColumn;
    }

    /** 把传入的 SQLObject 直接保存为 resolvedColumn。 */
    public void setResolvedColumn(SQLObject resolvedColumn) {
        this.resolvedColumn = resolvedColumn;
    }

    /** 把传入的 SQLSelectItem 直接保存为 resolvedColumn。 */
    public void setResolvedColumn(SQLSelectItem selectItem) {
        this.resolvedColumn = selectItem;
    }

    /** 根据运行时类型分别处理 SQLTableSource，对应分支可在此方法中定位。 */
    public SQLTableSource getResolvedTableSource() {
        if (resolvedOwnerObject instanceof SQLTableSource) {
            return (SQLTableSource) resolvedOwnerObject;
        }

        return null;
    }

    /** 把传入的 SQLTableSource 直接保存为 resolvedOwnerObject。 */
    public void setResolvedTableSource(SQLTableSource resolvedTableSource) {
        this.resolvedOwnerObject = resolvedTableSource;
    }

    /** 取得 resolvedOwnerObject 对应的 SQLObject 子结构。 */
    public SQLObject getResolvedOwnerObject() {
        return resolvedOwnerObject;
    }

    /** 把传入的 SQLObject 直接保存为 resolvedOwnerObject。 */
    public void setResolvedOwnerObject(SQLObject resolvedOwnerObject) {
        this.resolvedOwnerObject = resolvedOwnerObject;
    }

    /** 根据运行时类型分别处理 SQLParameter，对应分支可在此方法中定位。 */
    public SQLParameter getResolvedParameter() {
        if (resolvedColumn instanceof SQLParameter) {
            return (SQLParameter) this.resolvedColumn;
        }
        return null;
    }

    /** 把传入的 SQLParameter 直接保存为 resolvedColumn。 */
    public void setResolvedParameter(SQLParameter resolvedParameter) {
        this.resolvedColumn = resolvedParameter;
    }

    /** 根据运行时类型分别处理 SQLDeclareItem，对应分支可在此方法中定位。 */
    public SQLDeclareItem getResolvedDeclareItem() {
        if (resolvedColumn instanceof SQLDeclareItem) {
            return (SQLDeclareItem) this.resolvedColumn;
        }
        return null;
    }

    /** 把传入的 SQLDeclareItem 直接保存为 resolvedColumn。 */
    public void setResolvedDeclareItem(SQLDeclareItem resolvedDeclareItem) {
        this.resolvedColumn = resolvedDeclareItem;
    }

    /** 按 SQLSelectItem、SQLSubqueryTableSource 等对象类型分派，相关处理可继续读 getResolvedColumn、nameHashCode64。 */
    public SQLDataType computeDataType() {
        SQLColumnDefinition resolvedColumn = getResolvedColumn();
        if (resolvedColumn != null) {
            return resolvedColumn.getDataType();
        }

        if (this.resolvedColumn instanceof SQLSelectItem) {
            if (((SQLSelectItem) this.resolvedColumn).getExpr() != this) {
                return ((SQLSelectItem) this.resolvedColumn).computeDataType();
            }
            return null;
        }

        SQLSelectQueryBlock queryBlock = null;
        if (resolvedOwnerObject instanceof SQLSubqueryTableSource) {
            SQLSelect select = ((SQLSubqueryTableSource) resolvedOwnerObject).getSelect();
            queryBlock = select.getFirstQueryBlock();
        } else if (resolvedOwnerObject instanceof SQLUnionQueryTableSource) {
            SQLUnionQuery union = ((SQLUnionQueryTableSource) resolvedOwnerObject).getUnion();
            queryBlock = union.getFirstQueryBlock();
        } else if (resolvedOwnerObject instanceof SQLWithSubqueryClause.Entry) {
            queryBlock = ((SQLWithSubqueryClause.Entry) resolvedOwnerObject)
                    .getSubQuery()
                    .getFirstQueryBlock();
        }

        if (queryBlock != null) {
            SQLSelectItem selectItem = queryBlock.findSelectItem(nameHashCode64());
            if (selectItem != null) {
                return selectItem.computeDataType();
            }
        }

        for (SQLObject parent = this.parent; parent != null; parent = parent.getParent()) {
            if (parent instanceof SQLCreateFunctionStatement) {
                SQLCreateFunctionStatement createFunction = (SQLCreateFunctionStatement) parent;
                SQLParameter parameter = createFunction.getParameter(this.name);
                return parameter != null ? parameter.computeDataType() : null;
            }
        }

        return null;
    }

    /** 由 SQLUtils.nameEquals 完成返回值计算。 */
    public boolean nameEquals(String name) {
        return SQLUtils.nameEquals(this.name, name);
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public static boolean matchIgnoreCase(SQLExpr expr, String name) {
        if (!(expr instanceof SQLIdentifierExpr)) {
            return false;
        }
        SQLIdentifierExpr ident = (SQLIdentifierExpr) expr;
        return ident.getName().equalsIgnoreCase(name);
    }

    /** 由 this.normalizedName 完成返回值计算。 */
    @Override
    public int compareTo(SQLIdentifierExpr o) {
        return this.normalizedName()
                .compareTo(
                        o.normalizedName());
    }
}

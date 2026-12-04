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
import java.util.Objects;

/** 通用 SQL 的 PROPERTY 表达式节点，保存限定名的所属对象、splitString、名称节点等。 */
public class SQLPropertyExpr extends SQLExprImpl implements SQLName, SQLReplaceable, Comparable<SQLPropertyExpr> {
    protected SQLExpr owner;
    private String splitString;
    protected String name;

    protected long nameHashCod64;
    protected long hashCode64;

    protected SQLObject resolvedColumn;
    protected SQLObject resolvedOwnerObject;

    /** 以 new SQLPropertyExpr(owner2, owner), name 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLPropertyExpr(String owner2, String owner, String name) {
        this(new SQLPropertyExpr(owner2, owner), name);
    }

    /** 以 new SQLIdentifierExpr(owner), name 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLPropertyExpr(String owner, String name) {
        this(new SQLIdentifierExpr(owner), name);
    }

    /** 初始化 SQLPropertyExpr，保存名称节点。 */
    public SQLPropertyExpr(SQLExpr owner, String name) {
        setOwner(owner);
        this.name = name;
    }

    /** 初始化 SQLPropertyExpr，保存名称节点、nameHashCod64。 */
    public SQLPropertyExpr(SQLExpr owner, String name, long nameHashCod64) {
        setOwner(owner);
        this.name = name;
        this.nameHashCod64 = nameHashCod64;
    }

    public SQLPropertyExpr() {
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getSimpleName() {
        return name;
    }

    /** 取得限定名的所属对象对应的 SQLExpr 子结构。 */
    public SQLExpr getOwner() {
        return this.owner;
    }

    /** 返回 splitString 字段，同一属性也由 equals 访问。 */
    public String getSplitString() {
        return splitString;
    }

    /** 更新 splitString，同一字段也在 equals 中使用。 */
    public void setSplitString(String splitString) {
        this.splitString = splitString;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    @Deprecated
    public String getOwnernName() {
        if (owner instanceof SQLName) {
            return ((SQLName) owner).toString();
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public String getOwnerName() {
        if (owner instanceof SQLName) {
            return ((SQLName) owner).toString();
        }

        return null;
    }

    /** 设置限定名的所属对象，并把传入子节点的父引用指向当前 SQLPropertyExpr，使其能回溯所属语法结构。 */
    public void setOwner(SQLExpr owner) {
        if (owner != null) {
            owner.setParent(this);
        }

        if (parent instanceof SQLPropertyExpr) {
            SQLPropertyExpr propertyExpr = (SQLPropertyExpr) parent;
            propertyExpr.computeHashCode64();
        }

        this.owner = owner;
        this.hashCode64 = 0;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    protected void computeHashCode64() {
        long hash;
        if (owner instanceof SQLName) {
            hash = ((SQLName) owner).hashCode64();

            hash ^= '.';
            hash *= FnvHash.PRIME;
        } else if (owner == null) {
            hash = FnvHash.BASIC;
        } else {
            hash = FnvHash.fnv1a_64_lower(owner.toString());

            hash ^= '.';
            hash *= FnvHash.PRIME;
        }
        if (splitString != null) {
            hash = FnvHash.hashCode64(hash, splitString);
        }
        hash = FnvHash.hashCode64(hash, name);
        hashCode64 = hash;
    }

    /** 本类 SQLPropertyExpr、replace 会调用此方法，处理其中的 setOwner 步骤。 */
    public void setOwner(String owner) {
        if (owner == null) {
            this.owner = null;
            return;
        }

        if (owner.indexOf('.') != -1) {
            SQLExpr ownerExpr = SQLUtils.toSQLExpr(owner);
            this.setOwner(ownerExpr);
        } else {
            this.setOwner(new SQLIdentifierExpr(owner));
        }
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return this.name;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public void setName(String name) {
        this.name = name;
        this.hashCode64 = 0;
        this.nameHashCod64 = 0;

        if (parent instanceof SQLPropertyExpr) {
            SQLPropertyExpr propertyExpr = (SQLPropertyExpr) parent;
            propertyExpr.computeHashCode64();
        }
    }

    public void output(StringBuilder buf) {
        this.owner.output(buf);
        buf.append(".");
        buf.append(this.name);
    }

    /** 将当前 SQLPropertyExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.owner != null) {
                this.owner.accept(visitor);
            }
        }

        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露限定名的所属对象，供外部统一遍历。 */
    @Override
    public List getChildren() {
        return Collections.singletonList(this.owner);
    }

    @Override
    public int hashCode() {
        long hash = hashCode64();
        return (int) (hash ^ (hash >>> 32));
    }

    /** 本方法向 hashCode 等本类调用点返回 long。 */
    public long hashCode64() {
        if (hashCode64 == 0) {
            computeHashCode64();
        }

        return hashCode64;
    }

    /** 比较节点时使用 nameHashCode64、getResolvedOwnerObject、getResolvedColumn。 */
    public boolean equals(SQLIdentifierExpr other) {
        if (other == null) {
            return false;
        }

        if (this.nameHashCode64() != other.nameHashCode64()) {
            return false;
        }

        return resolvedOwnerObject != null
                && resolvedOwnerObject == other.getResolvedOwnerObject()
                && resolvedColumn != null
                && resolvedColumn == other.getResolvedColumn();
    }

    /** 比较节点时使用 nameHashCode64、splitString、限定名的所属对象。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof SQLPropertyExpr)) {
            return false;
        }

        SQLPropertyExpr other = (SQLPropertyExpr) obj;
        if (this.nameHashCode64() != other.nameHashCode64()) {
            return false;
        }

        if (!Objects.equals(this.splitString, other.splitString)) {
            return false;
        }
        if (owner == null) {
            if (other.owner != null) {
                return false;
            }
        } else if (!owner.equals(other.owner)) {
            return false;
        }

        return true;
    }

    /** 构造 SQLPropertyExpr 的副本，限定名的所属对象使用各自的 clone 复制。 */
    public SQLPropertyExpr clone() {
        SQLExpr owner_x = null;
        if (owner != null) {
            owner_x = owner.clone();
        }

        SQLPropertyExpr x = new SQLPropertyExpr(owner_x, name, nameHashCod64);

        x.hashCode64 = hashCode64;
        x.resolvedColumn = resolvedColumn;
        x.resolvedOwnerObject = resolvedOwnerObject;

        return x;
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public boolean matchOwner(String alias) {
        if (owner instanceof SQLIdentifierExpr) {
            return ((SQLIdentifierExpr) owner).getName().equalsIgnoreCase(alias);
        }

        return false;
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    public long nameHashCode64() {
        if (nameHashCod64 == 0
                && name != null) {
            nameHashCod64 = FnvHash.hashCode64(name);
        }
        return nameHashCod64;
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr、SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String normalizedName() {
        String ownerName;
        if (owner instanceof SQLIdentifierExpr) {
            ownerName = ((SQLIdentifierExpr) owner).normalizedName();
        } else if (owner instanceof SQLPropertyExpr) {
            ownerName = ((SQLPropertyExpr) owner).normalizedName();
        } else {
            ownerName = owner.toString();
        }

        return ownerName + '.' + SQLUtils.normalize(name);
    }

    /** 根据运行时类型分别处理 SQLColumnDefinition、SQLSelectItem、SQLIdentifierExpr 等，对应分支可在此方法中定位。 */
    public SQLColumnDefinition getResolvedColumn() {
        if (resolvedColumn instanceof SQLColumnDefinition) {
            return (SQLColumnDefinition) resolvedColumn;
        }

        if (resolvedColumn instanceof SQLSelectItem) {
            SQLSelectItem selectItem = (SQLSelectItem) resolvedColumn;
            final SQLExpr expr = selectItem.getExpr();
            if (expr instanceof SQLIdentifierExpr) {
                return ((SQLIdentifierExpr) expr).getResolvedColumn();
            } else if (expr instanceof SQLPropertyExpr && expr != this) {
                return ((SQLPropertyExpr) expr).getResolvedColumn();
            }
        }

        return null;
    }

    /** 把传入的 SQLColumnDefinition 直接保存为 resolvedColumn。 */
    public void setResolvedColumn(SQLColumnDefinition resolvedColumn) {
        this.resolvedColumn = resolvedColumn;
    }

    /** 把传入的 SQLSelectItem 直接保存为 resolvedColumn。 */
    public void setResolvedColumn(SQLSelectItem resolvedColumn) {
        this.resolvedColumn = resolvedColumn;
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

    /** 把传入的 SQLCreateProcedureStatement 直接保存为 resolvedOwnerObject。 */
    public void setResolvedProcedure(SQLCreateProcedureStatement stmt) {
        this.resolvedOwnerObject = stmt;
    }

    /** 把传入的 SQLObject 直接保存为 resolvedOwnerObject。 */
    public void setResolvedOwnerObject(SQLObject resolvedOwnerObject) {
        this.resolvedOwnerObject = resolvedOwnerObject;
    }

    /** 根据运行时类型分别处理 SQLCreateProcedureStatement，对应分支可在此方法中定位。 */
    public SQLCreateProcedureStatement getResolvedProcudure() {
        if (this.resolvedOwnerObject instanceof SQLCreateProcedureStatement) {
            return (SQLCreateProcedureStatement) this.resolvedOwnerObject;
        }

        return null;
    }

    /** 取得 resolvedOwnerObject 对应的 SQLObject 子结构。 */
    public SQLObject getResolvedOwnerObject() {
        return resolvedOwnerObject;
    }

    /** 按 SQLColumnDefinition、SQLSelectItem 等对象类型分派，相关处理可继续读 nameHashCode64。 */
    public SQLDataType computeDataType() {
        if (resolvedColumn instanceof SQLColumnDefinition) {
            return ((SQLColumnDefinition) resolvedColumn).getDataType();
        }

        if (resolvedColumn instanceof SQLSelectItem) {
            if (((SQLSelectItem) resolvedColumn).getExpr() != this) {
                return ((SQLSelectItem) resolvedColumn).computeDataType();
            }
            return null;
        }

        if (resolvedOwnerObject == null) {
            return null;
        }

        if (resolvedOwnerObject instanceof SQLSubqueryTableSource) {
            SQLSelect select = ((SQLSubqueryTableSource) resolvedOwnerObject).getSelect();
            SQLSelectQueryBlock queryBlock = select.getFirstQueryBlock();
            if (queryBlock == null) {
                return null;
            }
            SQLSelectItem selectItem = queryBlock.findSelectItem(nameHashCode64());
            if (selectItem != null) {
                return selectItem.computeDataType();
            }
        } else if (resolvedOwnerObject instanceof SQLUnionQueryTableSource) {
            SQLSelectQueryBlock queryBlock = ((SQLUnionQueryTableSource) resolvedOwnerObject).getUnion().getFirstQueryBlock();
            if (queryBlock == null) {
                return null;
            }
            SQLSelectItem selectItem = queryBlock.findSelectItem(nameHashCode64());
            if (selectItem != null) {
                return selectItem.computeDataType();
            }
        } else if (resolvedOwnerObject instanceof SQLExprTableSource) {
            SQLExpr expr = ((SQLExprTableSource) resolvedOwnerObject).getExpr();
            if (expr instanceof SQLName) {
                String referencedTableName = ((SQLName) expr).getSimpleName();

                SQLSelect select = null;
                for (SQLObject parent = resolvedOwnerObject.getParent(); parent != null; parent = parent.getParent()) {
                    if (parent instanceof SQLSelect) {
                        select = (SQLSelect) parent;
                        break;
                    }
                }
                if (select != null) {
                    SQLWithSubqueryClause.Entry queryEntry = select.findWithSubQueryEntry(referencedTableName);
                    if (queryEntry != null) {
                        SQLSelectQueryBlock firstQueryBlock = queryEntry.getSubQuery().getFirstQueryBlock();
                        if (firstQueryBlock != null) {
                            return firstQueryBlock.findSelectItemAndComputeDataType(this.name);
                        }
                        // ignore
                    }

                    for (SQLObject parent = select.getParent(); parent != null; parent = parent.getParent()) {
                        if (parent instanceof SQLSelect) {
                            queryEntry = ((SQLSelect) parent).findWithSubQueryEntry(referencedTableName);
                            if (queryEntry != null) {
                                return queryEntry.getSubQuery().findSelectItemAndComputeDataType(this.name);
                            }
                            break;
                        }
                    }
                }
                // skip
            }
        }

        return null;
    }

    /** 由 SQLUtils.nameEquals 完成返回值计算。 */
    public boolean nameEquals(String name) {
        return SQLUtils.nameEquals(this.name, name);
    }

    /** 返回 SQLPropertyExpr 实例，供调用方继续使用。 */
    public SQLPropertyExpr simplify() {
        String normalizedName = SQLUtils.normalize(name);
        SQLExpr normalizedOwner = this.owner;
        if (normalizedOwner instanceof SQLIdentifierExpr) {
            normalizedOwner = ((SQLIdentifierExpr) normalizedOwner).simplify();
        }

        if (normalizedName != name || normalizedOwner != owner) {
            return new SQLPropertyExpr(normalizedOwner, normalizedName, hashCode64);
        }

        return this;
    }

    public String toString() {
        if (owner == null) {
            return this.name;
        }

        if (splitString == null) {
            return owner.toString() + '.' + name;
        } else {
            return owner.toString() + splitString + name;
        }
    }

    /** 按原子节点引用定位可替换项，可更新限定名的所属对象。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (expr == owner) {
            setOwner(target);
            return true;
        }
        return false;
    }

    @Override
    public int compareTo(SQLPropertyExpr o) {
        int r = SQLExprComparor.compareTo(owner, o.owner);
        if (r != 0) {
            return r;
        }

        return name.compareTo(o.name);
    }
}

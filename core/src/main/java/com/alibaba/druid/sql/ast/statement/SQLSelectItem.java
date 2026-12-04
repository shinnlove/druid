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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObject;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SELECT ITEM 语法节点，保存 connectByRoot、aliasHashCode64、aliasList 列表。 */
public class SQLSelectItem extends SQLAliasedExpr implements SQLReplaceable {
    protected boolean connectByRoot;
    protected transient long aliasHashCode64;
    protected List<String> aliasList;

    public SQLSelectItem() {
    }

    /** 以 expr, null 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLSelectItem(SQLExpr expr) {
        this(expr, null);
    }

    /** 以 new SQLIntegerExpr(value), null 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLSelectItem(int value) {
        this(new SQLIntegerExpr(value), null);
    }

    /** 初始化 SQLSelectItem，保存表达式、别名。 */
    public SQLSelectItem(SQLExpr expr, String alias) {
        this.expr = expr;
        this.alias = alias;

        if (expr != null) {
            expr.setParent(this);
        }
    }

    /** 初始化 SQLSelectItem，保存 connectByRoot、表达式、别名。 */
    public SQLSelectItem(SQLExpr expr, String alias, boolean connectByRoot) {
        this.connectByRoot = connectByRoot;
        this.expr = expr;
        this.alias = alias;

        if (expr != null) {
            expr.setParent(this);
        }
    }

    /** 初始化 SQLSelectItem，保存 connectByRoot、表达式、aliasList 列表。 */
    public SQLSelectItem(SQLExpr expr, List<String> aliasList, boolean connectByRoot) {
        this.connectByRoot = connectByRoot;
        this.expr = expr;
        this.aliasList = aliasList;

        if (expr != null) {
            expr.setParent(this);
        }
    }

    public void output(StringBuilder buf) {
        if (this.connectByRoot) {
            buf.append(" CONNECT_BY_ROOT ");
        }
        this.expr.output(buf);
        if ((this.alias != null) && (this.alias.length() != 0)) {
            buf.append(" AS ");
            buf.append(this.alias);
        }
    }

    /** 将当前 SQLSelectItem 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            if (expr != null) {
                expr.accept(v);
            }
        }
        v.endVisit(this);
    }

    /** 比较节点时使用 connectByRoot、alias_hash、表达式等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLSelectItem that = (SQLSelectItem) o;

        if (connectByRoot != that.connectByRoot) {
            return false;
        }
        if (alias_hash() != that.alias_hash()) {
            return false;
        }
        if (expr != null ? !expr.equals(that.expr) : that.expr != null) {
            return false;
        }

        return aliasList != null
                ? aliasList.equals(that.aliasList)
                : that.aliasList == null;
    }

    /** 按表达式、别名、aliasList 列表组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = expr != null ? expr.hashCode() : 0;
        result = 31 * result + (alias != null ? alias.hashCode() : 0);
        result = 31 * result + (connectByRoot ? 1 : 0);
        result = 31 * result + (int) (alias_hash() ^ (alias_hash() >>> 32));
        result = 31 * result + (aliasList != null ? aliasList.hashCode() : 0);
        return result;
    }

    /** 读取 SQLSelectItem 上保存的 connectByRoot 标志。 */
    public boolean isConnectByRoot() {
        return connectByRoot;
    }

    /** 更新 connectByRoot，同一字段也在 SQLSelectItem、output 中使用。 */
    public void setConnectByRoot(boolean connectByRoot) {
        this.connectByRoot = connectByRoot;
    }

    /** 新建 SQLSelectItem，交给 cloneTo 复制节点内容后返回。 */
    public SQLSelectItem clone() {
        SQLSelectItem x = new SQLSelectItem();
        cloneTo(x);
        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    protected void cloneTo(SQLSelectItem x) {
        super.cloneTo(x);
        x.connectByRoot = connectByRoot;
        if (aliasList != null) {
            x.aliasList = new ArrayList<String>(aliasList);
        }
    }

    public boolean match(String alias) {
        if (alias == null) {
            return false;
        }

        long hash = FnvHash.hashCode64(alias);
        return match(hash);
    }

    /** 本方法向 equals、hashCode 等本类调用点返回 long。 */
    public long alias_hash() {
        if (this.aliasHashCode64 == 0) {
            this.aliasHashCode64 = FnvHash.hashCode64(alias);
        }
        return aliasHashCode64;
    }

    /** 按 SQLAllColumnExpr、SQLIdentifierExpr 等对象类型分派，相关处理可继续读 alias_hash、getParent。 */
    public boolean match(long alias_hash) {
        long hash = alias_hash();

        if (hash == alias_hash) {
            return true;
        }

        if (expr instanceof SQLAllColumnExpr) {
            SQLTableSource resolvedTableSource = ((SQLAllColumnExpr) expr).getResolvedTableSource();
            if (resolvedTableSource != null
                    && resolvedTableSource.findColumn(alias_hash) != null) {
                return true;
            }
            return false;
        }

        if (expr instanceof SQLIdentifierExpr) {
            return ((SQLIdentifierExpr) expr).nameHashCode64() == alias_hash;
        }

        if (expr instanceof SQLPropertyExpr) {
            String ident = ((SQLPropertyExpr) expr).getName();
            if ("*".equals(ident)) {
                SQLTableSource resolvedTableSource = ((SQLPropertyExpr) expr).getResolvedTableSource();
                if (resolvedTableSource == null) {
                    return false;
                }

                boolean isParentTableSource = false;
                if (resolvedTableSource instanceof SQLSubqueryTableSource) {
                    for (SQLObject parent = this.getParent(); parent != null; parent = parent.getParent()) {
                        if (parent == resolvedTableSource) {
                            isParentTableSource = true;
                            break;
                        }
                    }
                }

                return (!isParentTableSource)
                        && resolvedTableSource.findColumn(alias_hash) != null;
            }

            return alias == null && ((SQLPropertyExpr) expr).nameHashCode64() == alias_hash;
        }

        return false;
    }

    /** 返回对象持有的 aliasList 集合，调用方取得的是同一个容器引用。 */
    public List<String> getAliasList() {
        return aliasList;
    }

    /** 根据运行时类型分别处理 OracleSQLObject，对应分支可在此方法中定位。 */
    public String toString() {
        DbType dbType = null;
        if (parent instanceof OracleSQLObject) {
            dbType = DbType.oracle;
        }
        return SQLUtils.toSQLString(this, dbType);
    }

    public boolean isUDTFSelectItem() {
        return aliasList != null && aliasList.size() > 0;
    }
}

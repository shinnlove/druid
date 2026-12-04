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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.statement.SQLUpdateStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 UPDATE 语句节点，保存提示列表、only、别名等。 */
public class OracleUpdateStatement extends SQLUpdateStatement implements OracleStatement, SQLReplaceable {
    private List<SQLHint> hints = new ArrayList<SQLHint>(1);
    private boolean only;
    private String alias;

    private final List<SQLExpr> returningInto = new ArrayList<SQLExpr>();

    /** 构造时将 oracle 方言传给父类作为解析或输出上下文。 */
    public OracleUpdateStatement() {
        super(DbType.oracle);
    }

    /** 返回对象持有的 returningInto 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getReturningInto() {
        return returningInto;
    }

    /** 追加 returningInto，并把传入子节点的父引用指向当前 OracleUpdateStatement，使其能回溯所属语法结构。 */
    public void addReturningInto(SQLExpr returningInto) {
        if (returningInto == null) {
            return;
        }
        returningInto.setParent(this);
        this.returningInto.add(returningInto);
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof OracleASTVisitor) {
            accept0((OracleASTVisitor) visitor);
            return;
        }

        super.accept(visitor);
    }

    /** 将当前 OracleUpdateStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问提示列表、表来源、子项列表、WHERE 筛选条件等，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.hints);
            acceptChild(visitor, tableSource);
            acceptChild(visitor, items);
            acceptChild(visitor, where);
            acceptChild(visitor, returning);
            acceptChild(visitor, returningInto);
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        boolean replace = super.replace(expr, target);
        if (replace) {
            return true;
        }

        for (int i = returningInto.size() - 1; i >= 0; i--) {
            if (returningInto.get(i) == expr) {
                target.setParent(this);
                returningInto.set(i, target);
                return true;
            }
        }

        return false;
    }

    /** 读取别名，结果来自当前对象的 alias 字段。 */
    public String getAlias() {
        return this.alias;
    }

    /** 更新别名，后续读取使用当前字段 alias。 */
    public void setAlias(String alias) {
        this.alias = alias;
    }

    /** 读取 OracleUpdateStatement 上保存的 only 标志。 */
    public boolean isOnly() {
        return this.only;
    }

    /** 将 only 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnly(boolean only) {
        this.only = only;
    }

    public int getHintsSize() {
        if (hints == null) {
            return 0;
        }

        return hints.size();
    }

    public List<SQLHint> getHints() {
        if (hints == null) {
            hints = new ArrayList<SQLHint>(2);
        }
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLHint> hints) {
        this.hints = hints;
    }

    /** 比较节点时使用 getWith、getItems、getWhere 等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        OracleUpdateStatement that = (OracleUpdateStatement) o;

        if (with != null ? !with.equals(that.getWith()) : that.getWith() != null) {
            return false;
        }
        if (!items.equals(that.getItems())) {
            return false;
        }
        if (where != null ? !where.equals(that.getWhere()) : that.getWhere() != null) {
            return false;
        }
        if (from != null ? !from.equals(that.getFrom()) : that.getFrom() != null) {
            return false;
        }
        if (hints != null ? !hints.equals(that.hints) : that.hints != null) {
            return false;
        }
        if (tableSource != null ? !tableSource.equals(that.tableSource) : that.tableSource != null) {
            return false;
        }
        if (returning != null ? !returning.equals(that.returning) : that.returning != null) {
            return false;
        }
        return orderBy != null ? orderBy.equals(that.orderBy) : that.orderBy == null;
    }

    /** 按 with、子项列表、WHERE 筛选条件等组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = with != null ? with.hashCode() : 0;
        result = 31 * result + items.hashCode();
        result = 31 * result + (where != null ? where.hashCode() : 0);
        result = 31 * result + (from != null ? from.hashCode() : 0);
        result = 31 * result + (tableSource != null ? tableSource.hashCode() : 0);
        result = 31 * result + (returning != null ? returning.hashCode() : 0);
        result = 31 * result + (orderBy != null ? orderBy.hashCode() : 0);
        result = 31 * result + (hints != null ? hints.hashCode() : 0);
        return result;
    }

}

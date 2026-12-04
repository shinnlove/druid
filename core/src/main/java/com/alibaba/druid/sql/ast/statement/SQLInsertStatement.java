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
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 INSERT 语句节点，保存 with、upsert。 */
public class SQLInsertStatement extends SQLInsertInto implements SQLStatement {
    protected SQLWithSubqueryClause with;
    protected boolean upsert; // for phoenix

    public SQLInsertStatement() {
    }

    /** 将当前节点内容复制到目标对象，with 使用各自的 clone 复制。 */
    public void cloneTo(SQLInsertStatement x) {
        super.cloneTo(x);
        x.dbType = dbType;
        x.upsert = upsert;
        x.afterSemi = afterSemi;

        if (with != null) {
            x.setWith(with.clone());
        }
    }

    /** 新建 SQLInsertStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLInsertStatement clone() {
        SQLInsertStatement x = new SQLInsertStatement();
        cloneTo(x);
        return x;
    }

    /** 将当前 SQLInsertStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 with、表来源、列清单、valuesList 列表等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, with);
            this.acceptChild(visitor, tableSource);
            this.acceptChild(visitor, columns);
            this.acceptChild(visitor, valuesList);
            this.acceptChild(visitor, query);
        }

        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表来源、列清单、valuesList 列表、查询主体，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();

        children.add(tableSource);
        children.addAll(this.columns);
        children.addAll(this.valuesList);
        if (query != null) {
            children.add(query);
        }

        return children;
    }

    /** 读取 SQLInsertStatement 上保存的 upsert 标志。 */
    public boolean isUpsert() {
        return upsert;
    }

    /** 将 upsert 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUpsert(boolean upsert) {
        this.upsert = upsert;
    }

    /** 通用 SQL 的 VALUES 语法节点，保存值列表、originalString、replaceCount 计数。 */
    public static class ValuesClause extends SQLObjectImpl implements SQLReplaceable {
        private final List values;
        private transient String originalString;
        private transient int replaceCount;

        /** 以 new ArrayList&lt;SQLExpr&gt;() 委托给同类构造入口，复用其初始化逻辑。 */
        public ValuesClause() {
            this(new ArrayList<SQLExpr>());
        }

        /** 构造 ValuesClause 的副本，将当前实现选择保留的内容带入返回节点。 */
        public ValuesClause clone() {
            ValuesClause x = new ValuesClause(new ArrayList<SQLExpr>(this.values.size()));
            for (Object v : values) {
                x.addValue(v);
            }
            return x;
        }

        /** 按原子节点引用定位可替换项，可更新父节点。 */
        public boolean replace(SQLExpr expr, SQLExpr target) {
            for (int i = 0; i < values.size(); i++) {
                if (values.get(i) == expr) {
                    target.setParent(this);
                    values.set(i, target);
                    return true;
                }
            }

            return false;
        }

        /** 初始化 ValuesClause，保存值列表。 */
        public ValuesClause(List<SQLExpr> values) {
            this.values = values;
            for (int i = 0; i < values.size(); ++i) {
                values.get(i).setParent(this);
            }
        }

        /** 初始化 ValuesClause，保存值列表、父节点。 */
        public ValuesClause(List values, SQLObject parent) {
            this.values = values;
            for (int i = 0; i < values.size(); ++i) {
                Object val = values.get(i);
                if (val instanceof SQLObject) {
                    ((SQLObject) val).setParent(this);
                }
            }
            this.parent = parent;
        }

        /** 追加值，并把传入子节点的父引用指向当前 ValuesClause，使其能回溯所属语法结构。 */
        public void addValue(Object value) {
            if (value instanceof SQLObject) {
                ((SQLObject) value).setParent(this);
            }
            values.add(value);
        }

        /** 追加值，并把传入子节点的父引用指向当前 ValuesClause，使其能回溯所属语法结构。 */
        public void addValue(SQLExpr value) {
            value.setParent(this);
            values.add(value);
        }

        /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
        public List<SQLExpr> getValues() {
            return values;
        }

        /** 将当前 ValuesClause 交给 SQLASTVisitor，最后回调 endVisit。 */
        @Override
        protected void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                for (int i = 0; i < values.size(); i++) {
                    Object item = values.get(i);
                    if (item instanceof SQLObject) {
                        SQLObject value = (SQLObject) item;
                        value.accept(visitor);
                    }
                }
            }

            visitor.endVisit(this);
        }

        /** 读取 ValuesClause 保存的 originalString 字符串。 */
        public String getOriginalString() {
            return originalString;
        }

        /** 将 originalString 文本保存在当前语法节点上，供访问该节点时读取。 */
        public void setOriginalString(String originalString) {
            this.originalString = originalString;
        }

        /** 读取 replaceCount 计数，结果来自当前对象的 replaceCount 字段。 */
        public int getReplaceCount() {
            return replaceCount;
        }

        /** 累计 replaceCount 计数，更新 ValuesClause 上的本次统计。 */
        public void incrementReplaceCount() {
            this.replaceCount++;
        }
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    @Override
    public DbType getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 读取 SQLInsertStatement 上保存的 afterSemi 标志。 */
    @Override
    public boolean isAfterSemi() {
        return afterSemi;
    }

    /** 将 afterSemi 标志保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setAfterSemi(boolean afterSemi) {
        this.afterSemi = afterSemi;
    }

    /** 取得 with 对应的 SQLWithSubqueryClause 子结构。 */
    public SQLWithSubqueryClause getWith() {
        return with;
    }

    /** 设置 with，并把传入子节点的父引用指向当前 SQLInsertStatement，使其能回溯所属语法结构。 */
    public void setWith(SQLWithSubqueryClause with) {
        if (with != null) {
            with.setParent(this);
        }
        this.with = with;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, dbType);
    }
}

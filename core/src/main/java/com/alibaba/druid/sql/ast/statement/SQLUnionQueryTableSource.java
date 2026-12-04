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

import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 UNION QUERY 表来源节点，保存集合查询、列清单。 */
public class SQLUnionQueryTableSource extends SQLTableSourceImpl {
    private SQLUnionQuery union;
    protected List<SQLName> columns = new ArrayList<SQLName>();

    public SQLUnionQueryTableSource() {
    }

    /** 通过父类构造入口传递 alias。 */
    public SQLUnionQueryTableSource(String alias) {
        super(alias);
    }

    public SQLUnionQueryTableSource(SQLUnionQuery union, String alias) {
        super(alias);
        this.setUnion(union);
    }

    public SQLUnionQueryTableSource(SQLUnionQuery union) {
        this.setUnion(union);
    }

    /** 将当前 SQLUnionQueryTableSource 交给 SQLASTVisitor。访问器要求继续时，依次访问集合查询、列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, union);
            acceptChild(visitor, columns);
            super.accept0(visitor);
        }
        visitor.endVisit(this);
    }

    public void output(StringBuilder buf) {
        buf.append("(");
        this.union.output(buf);
        buf.append(")");
    }

    /** 取得集合查询对应的 SQLUnionQuery 子结构。 */
    public SQLUnionQuery getUnion() {
        return union;
    }

    /** 设置集合查询，并把传入子节点的父引用指向当前 SQLUnionQueryTableSource，使其能回溯所属语法结构。 */
    public void setUnion(SQLUnionQuery union) {
        if (union != null) {
            union.setParent(this);
        }
        this.union = union;
    }

    /** 构造 SQLUnionQueryTableSource 的副本，集合查询、flashback 使用各自的 clone 复制。 */
    @Override
    public SQLUnionQueryTableSource clone() {
        SQLUnionQueryTableSource x = new SQLUnionQueryTableSource(this.union.clone(), alias);

        if (this.flashback != null) {
            x.setFlashback(this.flashback.clone());
        }

        if (this.hints != null) {
            for (SQLHint e : this.hints) {
                SQLHint e2 = e.clone();
                e2.setParent(x);
                x.getHints().add(e2);
            }
        }

        return x;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 比较节点时使用集合查询、列清单。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }

        SQLUnionQueryTableSource that = (SQLUnionQueryTableSource) o;

        if (union != null ? !union.equals(that.union) : that.union != null) {
            return false;
        }
        return columns != null ? columns.equals(that.columns) : that.columns == null;
    }

    /** 按集合查询、列清单组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (union != null ? union.hashCode() : 0);
        result = 31 * result + (columns != null ? columns.hashCode() : 0);
        return result;
    }

    public SQLTableSource findTableSourceWithColumn(long columnNameHash, String columnName, int option) {
        if (union == null) {
            return null;
        }

        final SQLSelectQueryBlock firstQueryBlock = union.getFirstQueryBlock();
        if (firstQueryBlock != null) {
            final SQLSelectItem selectItem = firstQueryBlock.findSelectItem(columnNameHash);
            if (selectItem != null) {
                return this;
            }
        }
        return null;
    }

}

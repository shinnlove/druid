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
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 通用 SQL 的 LIMIT 语法节点，保存行数、偏移量、by 等。
 *
 * Created by wenshao on 16/9/25.
 */
public final class SQLLimit extends SQLObjectImpl implements SQLReplaceable {
    private SQLExpr rowCount;
    private SQLExpr offset;
    private List<SQLExpr> by;

    private boolean offsetClause;

    public SQLLimit() {
    }

    public SQLLimit(int rowCount) {
        this.setRowCount(new SQLIntegerExpr(rowCount));
    }

    public SQLLimit(SQLExpr rowCount) {
        this.setRowCount(rowCount);
    }

    public SQLLimit(SQLExpr offset, SQLExpr rowCount) {
        this.setOffset(offset);
        this.setRowCount(rowCount);
    }

    /** 取得行数对应的 SQLExpr 子结构。 */
    public SQLExpr getRowCount() {
        return rowCount;
    }

    /** 设置行数，并把传入子节点的父引用指向当前 SQLLimit，使其能回溯所属语法结构。 */
    public void setRowCount(SQLExpr rowCount) {
        if (rowCount != null) {
            rowCount.setParent(this);
        }
        this.rowCount = rowCount;
    }

    /** 复用同名重载，实际传入 new SQLIntegerExpr(rowCount)。 */
    public void setRowCount(int rowCount) {
        this.setRowCount(new SQLIntegerExpr(rowCount));
    }

    /** 取得偏移量对应的 SQLExpr 子结构。 */
    public SQLExpr getOffset() {
        return offset;
    }

    /** 复用同名重载，实际传入 new SQLIntegerExpr(offset)。 */
    public void setOffset(int offset) {
        this.setOffset(new SQLIntegerExpr(offset));
    }

    /** 设置偏移量，并把传入子节点的父引用指向当前 SQLLimit，使其能回溯所属语法结构。 */
    public void setOffset(SQLExpr offset) {
        if (offset != null) {
            offset.setParent(this);
        }
        this.offset = offset;
    }

    /** 读取 SQLLimit 上保存的 offsetClause 标志。 */
    public boolean isOffsetClause() {
        return offsetClause;
    }

    /** 将 offsetClause 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOffsetClause(boolean offsetClause) {
        this.offsetClause = offsetClause;
    }

    public void merge(SQLLimit other) {
        if (other == null) {
            return;
        }

        if (other.offset != null) {
            if (this.offset == null) {
                this.offset = other.offset.clone();
            }
        }

        if (other.rowCount != null) {
            if (this.rowCount == null) {
                this.rowCount = other.rowCount.clone();
            }
        }

        if (other.by != null) {
            for (SQLExpr item : other.by) {
                addBy(item.clone());
            }
        }
    }

    /** 将当前 SQLLimit 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (offset != null) {
                offset.accept(visitor);
            }

            if (rowCount != null) {
                rowCount.accept(visitor);
            }

            if (by != null) {
                for (SQLExpr item : by) {
                    item.accept(visitor);
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLLimit 的副本，偏移量、行数使用各自的 clone 复制。 */
    public SQLLimit clone() {
        SQLLimit x = new SQLLimit();

        if (offset != null) {
            x.setOffset(offset.clone());
        }

        if (rowCount != null) {
            x.setRowCount(rowCount.clone());
        }

        if (by != null) {
            for (SQLExpr item : by) {
                x.addBy(item);
            }
        }

        if (attributes != null) {
            x.attributes = (HashMap) ((HashMap) attributes).clone();
        }

        return x;
    }

    /** 追加 by，并把传入子节点的父引用指向当前 SQLLimit，使其能回溯所属语法结构。 */
    public void addBy(SQLExpr item) {
        if (item == null) {
            return;
        }

        if (by == null) {
            by = new ArrayList<>(1);
        }
        by.add(item);
        item.setParent(this);
    }

    /** 返回对象持有的 by 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getBy() {
        return by;
    }

    /** 按原子节点引用定位可替换项，可更新行数、偏移量。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (rowCount == expr) {
            setRowCount(target);
            return true;
        }

        if (offset == expr) {
            setOffset(target);
            return true;
        }

        return false;
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLLimit limit = (SQLLimit) o;

        if (rowCount != null ? !rowCount.equals(limit.rowCount) : limit.rowCount != null) {
            return false;
        }
        return offset != null ? offset.equals(limit.offset) : limit.offset == null;
    }

    /** 按行数、偏移量组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = rowCount != null ? rowCount.hashCode() : 0;
        result = 31 * result + (offset != null ? offset.hashCode() : 0);
        return result;
    }
}

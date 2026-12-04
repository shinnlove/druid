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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLLimit;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLOrderBy;
import com.alibaba.druid.sql.ast.statement.SQLDeleteStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 DELETE 语句节点，保存 lowPriority、quick、ignore 等。 */
public class MySqlDeleteStatement extends SQLDeleteStatement {
    private boolean lowPriority;
    private boolean quick;
    private boolean ignore;
    private SQLOrderBy orderBy;
    private SQLLimit limit;
    // for petadata
    private boolean forceAllPartitions;
    private SQLName forcePartition;

    private List<SQLCommentHint> hints;

    private boolean fulltextDictionary;

    /** 构造时将 mysql 方言传给父类作为解析或输出上下文。 */
    public MySqlDeleteStatement() {
        super(DbType.mysql);
    }

    /** 构造 MySqlDeleteStatement 的副本，USING 子句、ORDER BY 排序子句、LIMIT 结果集范围使用各自的 clone 复制。 */
    public MySqlDeleteStatement clone() {
        MySqlDeleteStatement x = new MySqlDeleteStatement();
        cloneTo(x);

        x.lowPriority = lowPriority;
        x.quick = quick;
        x.ignore = ignore;
        x.fulltextDictionary = fulltextDictionary;

        if (using != null) {
            x.setUsing(using.clone());
        }
        if (orderBy != null) {
            x.setOrderBy(orderBy.clone());
        }
        if (limit != null) {
            x.setLimit(limit.clone());
        }

        return x;
    }

    public List<SQLCommentHint> getHints() {
        if (hints == null) {
            hints = new ArrayList<SQLCommentHint>();
        }
        return hints;
    }

    public int getHintsSize() {
        if (hints == null) {
            return 0;
        }

        return hints.size();
    }

    /** 读取 MySqlDeleteStatement 上保存的 lowPriority 标志。 */
    public boolean isLowPriority() {
        return lowPriority;
    }

    /** 将 lowPriority 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLowPriority(boolean lowPriority) {
        this.lowPriority = lowPriority;
    }

    /** 读取 MySqlDeleteStatement 上保存的 quick 标志。 */
    public boolean isQuick() {
        return quick;
    }

    /** 将 quick 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setQuick(boolean quick) {
        this.quick = quick;
    }

    /** 读取 MySqlDeleteStatement 上保存的 ignore 标志。 */
    public boolean isIgnore() {
        return ignore;
    }

    /** 将 ignore 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIgnore(boolean ignore) {
        this.ignore = ignore;
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 把传入的 SQLOrderBy 直接保存为 ORDER BY 排序子句。 */
    public void setOrderBy(SQLOrderBy orderBy) {
        this.orderBy = orderBy;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 设置 LIMIT 结果集范围，并把传入子节点的父引用指向当前 MySqlDeleteStatement，使其能回溯所属语法结构。 */
    public void setLimit(SQLLimit limit) {
        if (limit != null) {
            limit.setParent(this);
        }
        this.limit = limit;
    }

    /** 读取 MySqlDeleteStatement 上保存的 fulltextDictionary 标志。 */
    public boolean isFulltextDictionary() {
        return fulltextDictionary;
    }

    /** 将 fulltextDictionary 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFulltextDictionary(boolean fulltextDictionary) {
        this.fulltextDictionary = fulltextDictionary;
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 MySqlDeleteStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    protected void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (with != null) {
                with.accept(visitor);
            }

            if (tableSource != null) {
                tableSource.accept(visitor);
            }

            if (where != null) {
                where.accept(visitor);
            }

            if (from != null) {
                from.accept(visitor);
            }

            if (using != null) {
                using.accept(visitor);
            }

            if (orderBy != null) {
                orderBy.accept(visitor);
            }

            if (limit != null) {
                limit.accept(visitor);
            }
        }

        visitor.endVisit(this);
    }

    /** 读取 MySqlDeleteStatement 上保存的 forceAllPartitions 标志。 */
    public boolean isForceAllPartitions() {
        return forceAllPartitions;
    }

    /** 将 forceAllPartitions 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForceAllPartitions(boolean forceAllPartitions) {
        this.forceAllPartitions = forceAllPartitions;
    }

    /** 取得 forcePartition 对应的 SQLName 子结构。 */
    public SQLName getForcePartition() {
        return forcePartition;
    }

    /** 设置 forcePartition，并把传入子节点的父引用指向当前 MySqlDeleteStatement，使其能回溯所属语法结构。 */
    public void setForcePartition(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.forcePartition = x;
    }
}
